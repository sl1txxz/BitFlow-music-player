package com.example.player

import android.content.ComponentName
import android.content.Context
import android.os.SystemClock
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.local.SongEntity
import com.example.data.model.RepeatMode
import com.example.data.repository.MusicRepository
import com.example.widget.EchoXLyricsWidgetProvider
import com.example.widget.EchoXWidgetProvider
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlaybackUiState(
    val currentSong: SongEntity? = null,
    val queue: List<SongEntity> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val playbackSpeed: Float = 1.0f,
    val playbackPitch: Float = 1.0f
)

data class PlaybackProgress(
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
)

class PlaybackController(
    private val context: Context,
    private val repository: MusicRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    private val _progressState = MutableStateFlow(PlaybackProgress())
    val progressState: StateFlow<PlaybackProgress> = _progressState.asStateFlow()

    private val _playbackErrors = MutableSharedFlow<String>()
    val playbackErrors: SharedFlow<String> = _playbackErrors.asSharedFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var progressJob: Job? = null
    private var lastRecordedSongId: Long = -1L
    private var codecRecoveryMediaId: String? = null
    private var codecRecoveryAttempts: Int = 0
    private var pendingSeekTargetMs: Long? = null
    private var pendingSeekUntilMs: Long = 0L

    private var pendingQueue: List<SongEntity>? = null
    private var pendingStartIndex: Int = 0
    private var pendingAutoPlay: Boolean = true

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) {
                codecRecoveryMediaId = null
                codecRecoveryAttempts = 0
                startProgressLoop()
            } else {
                progressJob?.cancel()
                syncPositionFromPlayer()
            }
            val current = _state.value
            EchoXWidgetProvider.updateAllWidgets(context, current.currentSong, isPlaying)
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            codecRecoveryMediaId = null
            codecRecoveryAttempts = 0
            pendingSeekTargetMs = null
            pendingSeekUntilMs = 0L
            val controller = mediaController ?: return
            val index = controller.currentMediaItemIndex
            val queue = _state.value.queue
            val song = queue.getOrNull(index)
            val duration = song?.durationMs ?: controller.duration.coerceAtLeast(0L)
            _progressState.value = PlaybackProgress(positionMs = 0L, durationMs = duration)
            _state.update {
                it.copy(
                    currentSong = song,
                    currentIndex = index,
                    positionMs = 0L,
                    durationMs = duration
                )
            }
            if (song != null && song.id != lastRecordedSongId) {
                lastRecordedSongId = song.id
                scope.launch { repository.recordPlay(song.id) }
            }
            EchoXWidgetProvider.updateAllWidgets(context, song, _state.value.isPlaying)
        }

        override fun onPositionDiscontinuity(
            oldPosition: Player.PositionInfo,
            newPosition: Player.PositionInfo,
            reason: Int
        ) {
            if (reason == Player.DISCONTINUITY_REASON_SEEK ||
                reason == Player.DISCONTINUITY_REASON_SEEK_ADJUSTMENT
            ) {
                val target = pendingSeekTargetMs
                val settledPos = newPosition.positionMs.coerceAtLeast(0L)
                if (target == null ||
                    kotlin.math.abs(settledPos - target) <= 600L ||
                    SystemClock.elapsedRealtime() >= pendingSeekUntilMs
                ) {
                    pendingSeekTargetMs = null
                    pendingSeekUntilMs = 0L
                    syncPositionFromPlayer()
                }
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            syncPositionFromPlayer()
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            _state.update { it.copy(shuffleEnabled = shuffleModeEnabled) }
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            _state.update { it.copy(repeatMode = fromMedia3RepeatMode(repeatMode)) }
        }

        override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {
            _state.update {
                it.copy(
                    playbackSpeed = playbackParameters.speed,
                    playbackPitch = playbackParameters.pitch
                )
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val currentMediaId = mediaController?.currentMediaItem?.mediaId
            if (currentMediaId != null && PlaybackService.isRecoverableCodecError(error)) {
                if (codecRecoveryMediaId != currentMediaId) {
                    codecRecoveryMediaId = currentMediaId
                    codecRecoveryAttempts = 0
                }
                if (codecRecoveryAttempts < PlaybackService.MAX_CODEC_RECOVERY_ATTEMPTS) {
                    codecRecoveryAttempts += 1
                    return
                }
            }
            scope.launch {
                _playbackErrors.emit(
                    "Unable to play track: ${error.localizedMessage ?: "Unsupported or missing file"}"
                )
            }
        }
    }

    fun connect() {
        if (controllerFuture != null || mediaController != null) return
        val sessionToken = SessionToken(
            context,
            ComponentName(context, PlaybackService::class.java)
        )
        val future = MediaController.Builder(context, sessionToken)
            .setListener(
                object : MediaController.Listener {
                    override fun onDisconnected(controller: MediaController) {
                        controller.removeListener(playerListener)
                        if (mediaController === controller) {
                            mediaController = null
                        }
                        controllerFuture = null
                        progressJob?.cancel()
                        _state.update { it.copy(isPlaying = false) }
                    }
                }
            )
            .buildAsync()
        controllerFuture = future
        future.addListener(
            {
                try {
                    val controller = future.get()
                    mediaController = controller
                    controller.addListener(playerListener)
                    syncFullStateFromPlayer(controller)

                    pendingQueue?.let { queue ->
                        val startIdx = pendingStartIndex
                        val autoPlay = pendingAutoPlay
                        pendingQueue = null
                        applyQueueToController(controller, queue, startIdx, autoPlay)
                    }
                } catch (_: Exception) {
                    controllerFuture = null
                }
            },
            MoreExecutors.directExecutor()
        )
    }

    fun playQueue(songs: List<SongEntity>, startIndex: Int = 0, shuffle: Boolean? = null) {
        if (songs.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, songs.lastIndex)
        val controller = mediaController
        if (controller == null) {
            pendingQueue = songs
            pendingStartIndex = safeIndex
            pendingAutoPlay = true
            val selectedSong = songs[safeIndex]
            _progressState.value = PlaybackProgress(positionMs = 0L, durationMs = selectedSong.durationMs)
            _state.update {
                it.copy(
                    queue = songs,
                    currentIndex = safeIndex,
                    currentSong = selectedSong,
                    durationMs = selectedSong.durationMs,
                    shuffleEnabled = shuffle ?: it.shuffleEnabled
                )
            }
            connect()
            return
        }
        if (shuffle != null) {
            controller.shuffleModeEnabled = shuffle
        }
        applyQueueToController(controller, songs, safeIndex, autoPlay = true)
    }

    fun playNext(song: SongEntity) {
        val controller = mediaController
        val currentQueue = _state.value.queue.toMutableList()
        if (currentQueue.isEmpty() || controller == null) {
            playQueue(listOf(song), 0)
            return
        }
        val insertIndex = (controller.currentMediaItemIndex + 1).coerceAtMost(currentQueue.size)
        currentQueue.add(insertIndex, song)
        _state.update { it.copy(queue = currentQueue) }
        controller.addMediaItem(insertIndex, song.toMediaItem())
    }

    fun addToQueue(song: SongEntity) {
        val controller = mediaController
        val currentQueue = _state.value.queue.toMutableList()
        if (currentQueue.isEmpty() || controller == null) {
            playQueue(listOf(song), 0)
            return
        }
        currentQueue.add(song)
        _state.update { it.copy(queue = currentQueue) }
        controller.addMediaItem(song.toMediaItem())
    }

    fun togglePlayPause() {
        val controller = mediaController ?: run {
            val currentQueue = _state.value.queue
            if (currentQueue.isNotEmpty()) {
                val idx = _state.value.currentIndex.coerceIn(0, currentQueue.lastIndex)
                playQueue(currentQueue, idx)
            } else {
                connect()
            }
            return
        }
        if (controller.isPlaying) {
            controller.pause()
        } else {
            if (controller.playbackState == Player.STATE_IDLE && controller.mediaItemCount > 0) {
                controller.prepare()
            }
            controller.play()
        }
    }

    fun toggleOrStartFromWidget(fallbackSongs: List<SongEntity>) {
        val controller = mediaController
        if (controller != null && controller.mediaItemCount > 0) {
            togglePlayPause()
            return
        }
        val queueToStart = _state.value.queue.ifEmpty { fallbackSongs }
        if (queueToStart.isNotEmpty()) {
            val idx = _state.value.currentIndex.coerceIn(0, queueToStart.lastIndex)
            playQueue(queueToStart, idx)
        } else {
            connect()
        }
    }

    fun skipNextOrStartFromWidget(fallbackSongs: List<SongEntity>) {
        val controller = mediaController
        if (controller != null && controller.mediaItemCount > 0) {
            skipNext()
            return
        }
        val queueToStart = _state.value.queue.ifEmpty { fallbackSongs }
        if (queueToStart.isNotEmpty()) {
            val nextIdx = if (_state.value.currentIndex >= 0) {
                (_state.value.currentIndex + 1) % queueToStart.size
            } else {
                0
            }
            playQueue(queueToStart, nextIdx)
        } else {
            connect()
        }
    }

    fun skipNext() {
        val controller = mediaController ?: run {
            connect()
            return
        }
        if (controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
        } else if (controller.mediaItemCount > 0) {
            controller.seekTo(0, 0L)
        }
    }

    fun skipPrevious() {
        val controller = mediaController ?: run {
            connect()
            return
        }
        if (controller.currentPosition > 3000L) {
            controller.seekTo(0L)
        } else if (controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
        } else {
            controller.seekTo(0L)
        }
    }

    fun seekTo(positionMs: Long) {
        val controller = mediaController ?: run {
            connect()
            return
        }
        val clamped = positionMs.coerceAtLeast(0L)
        pendingSeekTargetMs = clamped
        pendingSeekUntilMs = SystemClock.elapsedRealtime() + 850L
        controller.seekTo(clamped)
        val duration = _progressState.value.durationMs.takeIf { it > 0L } ?: _state.value.durationMs
        _progressState.value = PlaybackProgress(positionMs = clamped, durationMs = duration)
        _state.update { it.copy(positionMs = clamped) }
        EchoXLyricsWidgetProvider.onPlaybackPositionTick(
            context = context,
            song = _state.value.currentSong,
            isPlaying = _state.value.isPlaying,
            positionMs = clamped
        )
    }

    fun skipToQueueIndex(index: Int) {
        val controller = mediaController ?: run {
            connect()
            return
        }
        if (index in 0 until controller.mediaItemCount) {
            pendingSeekTargetMs = null
            pendingSeekUntilMs = 0L
            controller.seekTo(index, 0L)
            if (!controller.isPlaying) {
                controller.play()
            }
        }
    }

    fun toggleShuffle(): Boolean {
        val newValue = !_state.value.shuffleEnabled
        mediaController?.shuffleModeEnabled = newValue
        _state.update { it.copy(shuffleEnabled = newValue) }
        return newValue
    }

    fun cycleRepeatMode(): RepeatMode {
        val next = when (_state.value.repeatMode) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        mediaController?.repeatMode = toMedia3RepeatMode(next)
        _state.update { it.copy(repeatMode = next) }
        return next
    }

    fun setPlaybackSpeed(speed: Float): Float {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        val pitch = _state.value.playbackPitch
        _state.update { it.copy(playbackSpeed = clamped) }
        mediaController?.playbackParameters = PlaybackParameters(clamped, pitch)
        return clamped
    }

    fun setPlaybackPitch(pitch: Float): Float {
        val clamped = pitch.coerceIn(0.5f, 2.0f)
        val speed = _state.value.playbackSpeed
        _state.update { it.copy(playbackPitch = clamped) }
        mediaController?.playbackParameters = PlaybackParameters(speed, clamped)
        return clamped
    }

    fun resetPlaybackParameters() {
        _state.update { it.copy(playbackSpeed = 1.0f, playbackPitch = 1.0f) }
        mediaController?.playbackParameters = PlaybackParameters(1.0f, 1.0f)
    }

    fun updateCurrentSongMetadata(
        songId: Long,
        title: String,
        artist: String,
        album: String,
        albumArtist: String,
        genre: String,
        customArtUri: String?,
        composer: String? = null,
        year: Int? = null,
        trackNumber: Int? = null
    ) {
        _state.update { current ->
            val updatedQueue = current.queue.map { item ->
                if (item.id == songId) {
                    item.copy(
                        title = title,
                        artist = artist,
                        album = album,
                        albumArtist = albumArtist,
                        composer = composer ?: item.composer,
                        year = year ?: item.year,
                        trackNumber = trackNumber ?: item.trackNumber,
                        genre = genre,
                        customArtUri = customArtUri,
                        metadataEdited = true
                    )
                } else item
            }
            val updatedCurrent = if (current.currentSong?.id == songId) {
                current.currentSong.copy(
                    title = title,
                    artist = artist,
                    album = album,
                    albumArtist = albumArtist,
                    composer = composer ?: current.currentSong.composer,
                    year = year ?: current.currentSong.year,
                    trackNumber = trackNumber ?: current.currentSong.trackNumber,
                    genre = genre,
                    customArtUri = customArtUri,
                    metadataEdited = true
                )
            } else current.currentSong
            current.copy(currentSong = updatedCurrent, queue = updatedQueue)
        }
        val after = _state.value
        EchoXWidgetProvider.updateAllWidgets(context, after.currentSong, after.isPlaying)
    }

    fun updateSongFavorite(songId: Long, favorite: Boolean) {
        _state.update { current ->
            val updatedQueue = current.queue.map { item ->
                if (item.id == songId) item.copy(isFavorite = favorite) else item
            }
            val updatedCurrent = if (current.currentSong?.id == songId) {
                current.currentSong.copy(isFavorite = favorite)
            } else {
                current.currentSong
            }
            current.copy(currentSong = updatedCurrent, queue = updatedQueue)
        }
        val after = _state.value
        if (after.currentSong?.id == songId) {
            EchoXWidgetProvider.updateAllWidgets(context, after.currentSong, after.isPlaying)
        }
    }

    fun applyInitialPreferences(
        shuffleEnabled: Boolean,
        repeatMode: RepeatMode,
        speed: Float,
        pitch: Float
    ) {
        val safeSpeed = speed.coerceIn(0.5f, 2.0f)
        val safePitch = pitch.coerceIn(0.5f, 2.0f)
        val current = _state.value
        if (current.shuffleEnabled != shuffleEnabled ||
            current.repeatMode != repeatMode ||
            current.playbackSpeed != safeSpeed ||
            current.playbackPitch != safePitch
        ) {
            _state.update {
                it.copy(
                    shuffleEnabled = shuffleEnabled,
                    repeatMode = repeatMode,
                    playbackSpeed = safeSpeed,
                    playbackPitch = safePitch
                )
            }
        }
        mediaController?.let { controller ->
            if (controller.shuffleModeEnabled != shuffleEnabled) {
                controller.shuffleModeEnabled = shuffleEnabled
            }
            val targetRepeat = toMedia3RepeatMode(repeatMode)
            if (controller.repeatMode != targetRepeat) {
                controller.repeatMode = targetRepeat
            }
            val params = controller.playbackParameters
            if (params.speed != safeSpeed || params.pitch != safePitch) {
                controller.playbackParameters = PlaybackParameters(safeSpeed, safePitch)
            }
        }
    }

    private fun applyQueueToController(
        controller: MediaController,
        songs: List<SongEntity>,
        startIndex: Int,
        autoPlay: Boolean
    ) {
        val items = songs.map { it.toMediaItem() }
        val song = songs[startIndex]
        _progressState.value = PlaybackProgress(positionMs = 0L, durationMs = song.durationMs)
        _state.update {
            it.copy(
                queue = songs,
                currentIndex = startIndex,
                currentSong = song,
                positionMs = 0L,
                durationMs = song.durationMs
            )
        }
        controller.playbackParameters = PlaybackParameters(
            _state.value.playbackSpeed,
            _state.value.playbackPitch
        )
        controller.setMediaItems(items, startIndex, 0L)
        controller.prepare()
        if (autoPlay) {
            controller.play()
        }
        if (song.id != lastRecordedSongId) {
            lastRecordedSongId = song.id
            scope.launch { repository.recordPlay(song.id) }
        }
        EchoXWidgetProvider.updateAllWidgets(context, song, autoPlay)
    }

    private fun syncFullStateFromPlayer(controller: MediaController) {
        val index = controller.currentMediaItemIndex
        val currentQueue = _state.value.queue
        val song = currentQueue.getOrNull(index)
        controller.playbackParameters = PlaybackParameters(
            _state.value.playbackSpeed,
            _state.value.playbackPitch
        )
        val pos = controller.currentPosition.coerceAtLeast(0L)
        val dur = song?.durationMs ?: controller.duration.coerceAtLeast(0L)
        _progressState.value = PlaybackProgress(positionMs = pos, durationMs = dur)
        _state.update {
            it.copy(
                currentSong = song ?: it.currentSong,
                currentIndex = if (song != null) index else it.currentIndex,
                isPlaying = controller.isPlaying,
                positionMs = pos,
                durationMs = dur,
                shuffleEnabled = controller.shuffleModeEnabled,
                repeatMode = fromMedia3RepeatMode(controller.repeatMode)
            )
        }
        EchoXWidgetProvider.updateAllWidgets(context, song ?: _state.value.currentSong, controller.isPlaying)
        if (controller.isPlaying) {
            startProgressLoop()
        }
    }

    private fun syncPositionFromPlayer() {
        val controller = mediaController ?: return
        val pos = controller.currentPosition.coerceAtLeast(0L)
        val pendingTarget = pendingSeekTargetMs
        if (pendingTarget != null) {
            val settled = kotlin.math.abs(pos - pendingTarget) <= 450L
            val expired = SystemClock.elapsedRealtime() >= pendingSeekUntilMs
            if (!settled && !expired) {
                return
            }
            pendingSeekTargetMs = null
            pendingSeekUntilMs = 0L
        }
        val duration = controller.duration.takeIf { it > 0L } ?: _state.value.currentSong?.durationMs ?: 0L
        val currentProgress = _progressState.value
        if (currentProgress.positionMs != pos || currentProgress.durationMs != duration) {
            _progressState.value = PlaybackProgress(positionMs = pos, durationMs = duration)
        }
        if (_state.value.durationMs != duration) {
            _state.update { it.copy(durationMs = duration) }
        }
        EchoXLyricsWidgetProvider.onPlaybackPositionTick(
            context = context,
            song = _state.value.currentSong,
            isPlaying = _state.value.isPlaying,
            positionMs = pos
        )
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                syncPositionFromPlayer()
                delay(160L)
            }
        }
    }

    private fun SongEntity.toMediaItem(): MediaItem {
        val metadataBuilder = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .setAlbumArtist(albumArtist.ifBlank { artist })
            .setComposer(composer.ifBlank { null })

        if (!artUri.isNullOrBlank()) {
            metadataBuilder.setArtworkUri(artUri.toUri())
        }

        return MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(uri.toUri())
            .setMediaMetadata(metadataBuilder.build())
            .build()
    }

    private fun toMedia3RepeatMode(mode: RepeatMode): Int = when (mode) {
        RepeatMode.OFF -> Player.REPEAT_MODE_OFF
        RepeatMode.ALL -> Player.REPEAT_MODE_ALL
        RepeatMode.ONE -> Player.REPEAT_MODE_ONE
    }

    private fun fromMedia3RepeatMode(mode: Int): RepeatMode = when (mode) {
        Player.REPEAT_MODE_ALL -> RepeatMode.ALL
        Player.REPEAT_MODE_ONE -> RepeatMode.ONE
        else -> RepeatMode.OFF
    }

    fun release() {
        progressJob?.cancel()
        mediaController?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        mediaController = null
    }
}

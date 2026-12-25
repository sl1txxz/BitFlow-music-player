package com.example.player

import android.app.PendingIntent
import android.content.ContentProvider
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ProviderInfo
import android.content.res.AssetFileDescriptor
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSourceBitmapLoader
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.CacheBitmapLoader
import androidx.media3.session.CommandButton
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.example.MainActivity
import com.example.SonoraApplication
import com.example.data.model.RepeatMode
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private var exoPlayer: ExoPlayer? = null
    private val equalizerController = EqualizerController()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var favoritesObserverJob: Job? = null
    private var eqObserverJob: Job? = null
    @Volatile
    private var favoriteSongIds: Set<Long> = emptySet()
    private var codecRecoveryMediaId: String? = null
    private var codecRecoveryAttempts: Int = 0
    private var codecRecoveryJob: Job? = null

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        val sonoraApp = application as? SonoraApplication
        val audioAttributes = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .setUsage(C.USAGE_MEDIA)
            .build()

        val renderersFactory = DefaultRenderersFactory(this)
            .setEnableDecoderFallback(true)

        val player = ExoPlayer.Builder(this, renderersFactory)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()
        exoPlayer = player

        val sessionActivityIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val sessionCallback = object : MediaSession.Callback {
            override fun onConnect(
                session: MediaSession,
                controller: MediaSession.ControllerInfo
            ): MediaSession.ConnectionResult {
                val sessionCommands = MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS
                    .buildUpon()
                    .add(SessionCommand(ACTION_TOGGLE_FAVORITE, Bundle.EMPTY))
                    .add(SessionCommand(ACTION_TOGGLE_SHUFFLE, Bundle.EMPTY))
                    .add(SessionCommand(ACTION_CYCLE_REPEAT, Bundle.EMPTY))
                    .build()
                return MediaSession.ConnectionResult.AcceptedResultBuilder(session, controller)
                    .setAvailableSessionCommands(sessionCommands)
                    .setMediaButtonPreferences(currentQuickSettingsButtons(player))
                    .build()
            }

            override fun onCustomCommand(
                session: MediaSession,
                controller: MediaSession.ControllerInfo,
                customCommand: SessionCommand,
                args: Bundle
            ): ListenableFuture<SessionResult> {
                when (customCommand.customAction) {
                    ACTION_TOGGLE_FAVORITE -> {
                        val currentSongId = player.currentMediaItem?.mediaId?.toLongOrNull()
                        if (currentSongId != null && sonoraApp != null) {
                            val nextFavorite = !favoriteSongIds.contains(currentSongId)
                            favoriteSongIds = if (nextFavorite) {
                                favoriteSongIds + currentSongId
                            } else {
                                favoriteSongIds - currentSongId
                            }
                            refreshQuickSettingsButtons()
                            serviceScope.launch(Dispatchers.IO) {
                                sonoraApp.musicRepository.setFavorite(currentSongId, nextFavorite)
                            }
                        }
                        return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
                    }

                    ACTION_TOGGLE_SHUFFLE -> {
                        val nextShuffle = !player.shuffleModeEnabled
                        player.shuffleModeEnabled = nextShuffle
                        refreshQuickSettingsButtons()
                        if (sonoraApp != null) {
                            serviceScope.launch {
                                sonoraApp.preferencesRepository.setShuffleEnabled(nextShuffle)
                            }
                        }
                        return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
                    }

                    ACTION_CYCLE_REPEAT -> {
                        val nextRepeat = nextMedia3RepeatMode(player.repeatMode)
                        player.repeatMode = nextRepeat
                        refreshQuickSettingsButtons()
                        if (sonoraApp != null) {
                            val domainRepeat = when (nextRepeat) {
                                Player.REPEAT_MODE_ALL -> RepeatMode.ALL
                                Player.REPEAT_MODE_ONE -> RepeatMode.ONE
                                else -> RepeatMode.OFF
                            }
                            serviceScope.launch {
                                sonoraApp.preferencesRepository.setRepeatMode(domainRepeat)
                            }
                        }
                        return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
                    }
                }
                return super.onCustomCommand(session, controller, customCommand, args)
            }
        }

        player.addListener(
            object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    if (isPlaying) {
                        codecRecoveryMediaId = null
                        codecRecoveryAttempts = 0
                    }
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    codecRecoveryJob?.cancel()
                    codecRecoveryJob = null
                    codecRecoveryMediaId = null
                    codecRecoveryAttempts = 0
                    refreshQuickSettingsButtons()
                }

                override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                    refreshQuickSettingsButtons()
                }

                override fun onRepeatModeChanged(repeatMode: Int) {
                    refreshQuickSettingsButtons()
                }

                override fun onAudioSessionIdChanged(audioSessionId: Int) {
                    equalizerController.attachToAudioSession(audioSessionId)
                }

                override fun onPlayerError(error: PlaybackException) {
                    if (!isRecoverableCodecError(error)) return
                    val currentMediaId = player.currentMediaItem?.mediaId ?: return
                    if (codecRecoveryMediaId != currentMediaId) {
                        codecRecoveryMediaId = currentMediaId
                        codecRecoveryAttempts = 0
                    }
                    if (codecRecoveryAttempts >= MAX_CODEC_RECOVERY_ATTEMPTS) return
                    codecRecoveryAttempts += 1
                    val attempt = codecRecoveryAttempts
                    val resumePositionMs = player.currentPosition.coerceAtLeast(0L)
                    val shouldResume = player.playWhenReady
                    codecRecoveryJob?.cancel()
                    codecRecoveryJob = serviceScope.launch {
                        delay(codecRecoveryBackoffMs(attempt))
                        val activePlayer = exoPlayer ?: return@launch
                        if (activePlayer.currentMediaItem?.mediaId != currentMediaId) return@launch
                        activePlayer.prepare()
                        if (resumePositionMs > 0L) {
                            activePlayer.seekTo(resumePositionMs)
                        }
                        activePlayer.playWhenReady = shouldResume
                    }
                }
            }
        )

        if (player.audioSessionId != C.AUDIO_SESSION_ID_UNSET && player.audioSessionId > 0) {
            equalizerController.attachToAudioSession(player.audioSessionId)
        }

        val sessionContext = buildMediaSessionContext(this)
        mediaSession = MediaSession.Builder(sessionContext, player)
            .setBitmapLoader(CacheBitmapLoader(DataSourceBitmapLoader.Builder(this).build()))
            .setSessionActivity(sessionActivityIntent)
            .setCallback(sessionCallback)
            .setMediaButtonPreferences(currentQuickSettingsButtons(player))
            .build()

        favoritesObserverJob = serviceScope.launch {
            sonoraApp?.database?.musicDao()?.observeFavoriteSongs()?.collect { favorites ->
                val updatedIds = favorites.map { it.id }.toSet()
                if (updatedIds != favoriteSongIds) {
                    favoriteSongIds = updatedIds
                    refreshQuickSettingsButtons()
                }
            }
        }

        eqObserverJob = serviceScope.launch {
            sonoraApp?.preferencesRepository?.preferencesFlow?.collect { prefs ->
                equalizerController.updateSettings(
                    enabled = prefs.eqEnabled,
                    bandsDb = prefs.eqBandsDb,
                    preampDb = prefs.eqPreampDb
                )
            }
        }
    }

    private fun currentQuickSettingsButtons(player: Player): List<CommandButton> {
        val currentSongId = player.currentMediaItem?.mediaId?.toLongOrNull()
        val isFavorite = currentSongId != null && favoriteSongIds.contains(currentSongId)
        return buildQuickSettingsCommandButtons(
            isFavorite = isFavorite,
            shuffleEnabled = player.shuffleModeEnabled,
            repeatMode = player.repeatMode
        )
    }

    @OptIn(UnstableApi::class)
    private fun refreshQuickSettingsButtons() {
        val session = mediaSession ?: return
        val player = exoPlayer ?: return
        session.setMediaButtonPreferences(currentQuickSettingsButtons(player))
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || player.mediaItemCount == 0 || !player.playWhenReady || player.playbackState == Player.STATE_ENDED) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        codecRecoveryJob?.cancel()
        codecRecoveryJob = null
        favoritesObserverJob?.cancel()
        eqObserverJob?.cancel()
        equalizerController.release()
        serviceScope.cancel()
        val session = mediaSession
        if (session != null) {
            session.player.release()
            session.release()
            mediaSession = null
        } else {
            exoPlayer?.release()
        }
        exoPlayer = null
        super.onDestroy()
    }

    internal companion object {
        internal const val ACTION_TOGGLE_FAVORITE = "com.bitflow.music.app.action.SESSION_TOGGLE_FAVORITE"
        internal const val ACTION_TOGGLE_SHUFFLE = "com.bitflow.music.app.action.SESSION_TOGGLE_SHUFFLE"
        internal const val ACTION_CYCLE_REPEAT = "com.bitflow.music.app.action.SESSION_CYCLE_REPEAT"

        internal const val MAX_CODEC_RECOVERY_ATTEMPTS = 2

        internal fun codecRecoveryBackoffMs(attempt: Int): Long = when {
            attempt <= 1 -> 250L
            else -> 650L
        }

        internal fun isRecoverableCodecError(error: PlaybackException): Boolean {
            val code = error.errorCode
            if (code == PlaybackException.ERROR_CODE_DECODING_RESOURCES_RECLAIMED ||
                code == PlaybackException.ERROR_CODE_DECODING_FAILED ||
                code == PlaybackException.ERROR_CODE_DECODER_INIT_FAILED
            ) {
                return true
            }
            var cause: Throwable? = error
            while (cause != null) {
                val msg = cause.message.orEmpty()
                if (msg.contains("resource manager", ignoreCase = true) ||
                    msg.contains("codec reclaimed", ignoreCase = true) ||
                    msg.contains("reclaimed", ignoreCase = true)
                ) {
                    return true
                }
                cause = cause.cause
            }
            return false
        }

        internal fun nextMedia3RepeatMode(currentMode: Int): Int = when (currentMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }

        @OptIn(UnstableApi::class)
        internal fun buildQuickSettingsCommandButtons(
            isFavorite: Boolean,
            shuffleEnabled: Boolean,
            repeatMode: Int
        ): List<CommandButton> {
            val likeButton = CommandButton.Builder(
                if (isFavorite) CommandButton.ICON_HEART_FILLED else CommandButton.ICON_HEART_UNFILLED
            )
                .setDisplayName(if (isFavorite) "Unlike" else "Like")
                .setSessionCommand(SessionCommand(ACTION_TOGGLE_FAVORITE, Bundle.EMPTY))
                .setSlots(CommandButton.SLOT_OVERFLOW)
                .build()

            val shuffleButton = CommandButton.Builder(
                if (shuffleEnabled) CommandButton.ICON_SHUFFLE_ON else CommandButton.ICON_SHUFFLE_OFF
            )
                .setDisplayName(if (shuffleEnabled) "Randomizer on" else "Randomizer off")
                .setSessionCommand(SessionCommand(ACTION_TOGGLE_SHUFFLE, Bundle.EMPTY))
                .setSlots(CommandButton.SLOT_OVERFLOW)
                .build()

            val repeatIcon = when (repeatMode) {
                Player.REPEAT_MODE_ONE -> CommandButton.ICON_REPEAT_ONE
                Player.REPEAT_MODE_ALL -> CommandButton.ICON_REPEAT_ALL
                else -> CommandButton.ICON_REPEAT_OFF
            }
            val repeatLabel = when (repeatMode) {
                Player.REPEAT_MODE_ONE -> "Loop one"
                Player.REPEAT_MODE_ALL -> "Loop all"
                else -> "Loop off"
            }
            val repeatButton = CommandButton.Builder(repeatIcon)
                .setDisplayName(repeatLabel)
                .setSessionCommand(SessionCommand(ACTION_CYCLE_REPEAT, Bundle.EMPTY))
                .setSlots(CommandButton.SLOT_OVERFLOW)
                .build()

            return listOf(likeButton, shuffleButton, repeatButton)
        }

        private const val CAR_CONNECTION_AUTHORITY = "androidx.car.app.connection"
        private const val CAR_CONNECTION_COLUMN = "CarConnectionState"

        internal fun buildMediaSessionContext(base: Context): Context {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return base

            val hasCarConnectionProvider = runCatching {
                base.packageManager.resolveContentProvider(CAR_CONNECTION_AUTHORITY, 0) != null
            }.getOrDefault(false)
            if (hasCarConnectionProvider) return base

            val appContext = base.applicationContext ?: base
            val realResolver = appContext.contentResolver
            val proxyProvider = CarConnectionFallbackProvider(realResolver).apply {
                attachInfo(
                    appContext,
                    ProviderInfo().apply {
                        authority = "$CAR_CONNECTION_AUTHORITY;settings;media"
                        packageName = appContext.packageName
                        name = CarConnectionFallbackProvider::class.java.name
                        exported = false
                    }
                )
            }
            val wrappedResolver = ContentResolver.wrap(proxyProvider)
            return object : ContextWrapper(appContext) {
                override fun getApplicationContext(): Context = this
                override fun getContentResolver(): ContentResolver = wrappedResolver
            }
        }
    }

    internal class CarConnectionFallbackProvider(
        private val realResolver: ContentResolver
    ) : ContentProvider() {

        override fun onCreate(): Boolean = true

        override fun query(
            uri: Uri,
            projection: Array<out String>?,
            selection: String?,
            selectionArgs: Array<out String>?,
            sortOrder: String?
        ): Cursor? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) {
                return MatrixCursor(arrayOf(CAR_CONNECTION_COLUMN))
            }
            return runCatching {
                realResolver.query(uri, projection, selection, selectionArgs, sortOrder)
            }.getOrNull()
        }

        override fun query(
            uri: Uri,
            projection: Array<out String>?,
            queryArgs: Bundle?,
            cancellationSignal: CancellationSignal?
        ): Cursor? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) {
                return MatrixCursor(arrayOf(CAR_CONNECTION_COLUMN))
            }
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                runCatching {
                    realResolver.query(uri, projection, queryArgs, cancellationSignal)
                }.getOrNull()
            } else {
                super.query(uri, projection, queryArgs, cancellationSignal)
            }
        }

        override fun call(authority: String, method: String, arg: String?, extras: Bundle?): Bundle? {
            if (authority == CAR_CONNECTION_AUTHORITY) return null
            val targetUri = Uri.Builder().scheme(ContentResolver.SCHEME_CONTENT).authority(authority).build()
            return runCatching {
                realResolver.call(targetUri, method, arg, extras)
            }.getOrNull()
        }

        override fun call(method: String, arg: String?, extras: Bundle?): Bundle? = null

        override fun getType(uri: Uri): String? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) return null
            return runCatching { realResolver.getType(uri) }.getOrNull()
        }

        override fun openAssetFile(uri: Uri, mode: String): AssetFileDescriptor? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) return null
            return realResolver.openAssetFileDescriptor(uri, mode)
        }

        override fun openAssetFile(
            uri: Uri,
            mode: String,
            signal: CancellationSignal?
        ): AssetFileDescriptor? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) return null
            return realResolver.openAssetFileDescriptor(uri, mode, signal)
        }

        override fun openTypedAssetFile(
            uri: Uri,
            mimeTypeFilter: String,
            opts: Bundle?
        ): AssetFileDescriptor? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) return null
            return realResolver.openTypedAssetFileDescriptor(uri, mimeTypeFilter, opts)
        }

        override fun openTypedAssetFile(
            uri: Uri,
            mimeTypeFilter: String,
            opts: Bundle?,
            signal: CancellationSignal?
        ): AssetFileDescriptor? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) return null
            return realResolver.openTypedAssetFileDescriptor(uri, mimeTypeFilter, opts, signal)
        }

        override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) return null
            return realResolver.openFileDescriptor(uri, mode)
        }

        override fun openFile(
            uri: Uri,
            mode: String,
            signal: CancellationSignal?
        ): ParcelFileDescriptor? {
            if (uri.authority == CAR_CONNECTION_AUTHORITY) return null
            return realResolver.openFileDescriptor(uri, mode, signal)
        }

        override fun insert(uri: Uri, values: ContentValues?): Uri? = null

        override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

        override fun update(
            uri: Uri,
            values: ContentValues?,
            selection: String?,
            selectionArgs: Array<out String>?
        ): Int = 0
    }
}

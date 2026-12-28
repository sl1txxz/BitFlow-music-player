/*
 * Adapted from Retro Music Player (https://github.com/RetroMusicPlayer/RetroMusicPlayer)
 * Original file: activities/tageditor/TagWriter.kt
 * Licensed under the GNU General Public License v3.0 (GPL-3.0).
 *
 * Adapted for BitFlow with structured results, scoped-storage (Android 11+)
 * MediaStore write-request staging, SAF URI support, safe temp file handling,
 * and embedded tag reading via jaudiotagger.
 */
package com.example.data.tags

import android.app.PendingIntent
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.net.toUri
import com.example.data.local.SongEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.audio.exceptions.CannotReadException
import org.jaudiotagger.audio.exceptions.CannotWriteException
import org.jaudiotagger.audio.exceptions.InvalidAudioFrameException
import org.jaudiotagger.audio.exceptions.ReadOnlyFileException
import org.jaudiotagger.tag.FieldDataInvalidException
import org.jaudiotagger.tag.FieldKey
import org.jaudiotagger.tag.TagException
import org.jaudiotagger.tag.images.AndroidArtwork
import org.jaudiotagger.tag.images.Artwork
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/**
 * Artwork payload passed to [TagWriter].
 *
 * Set [artwork] to embed a new cover image, or [deleteArtwork] = true to strip embedded artwork.
 */
data class ArtworkInfo(
    val albumId: Long,
    val artwork: Bitmap? = null,
    val deleteArtwork: Boolean = false
)

/**
 * Metadata payload passed to [TagWriter], adapted from Retro Music Player's `AudioTagInfo`.
 */
data class AudioTagInfo(
    val filePaths: List<String>,
    val fieldKeyValueMap: Map<FieldKey, String>?,
    val artworkInfo: ArtworkInfo? = null
)

/**
 * Full tag snapshot read from an audio file (with fallback to Room [SongEntity] fields).
 */
data class EditableAudioTags(
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val albumArtist: String = "",
    val composer: String = "",
    val genre: String = "",
    val year: String = "",
    val trackNumber: String = "",
    val discNumber: String = "",
    val comment: String = "",
    val lyrics: String = "",
    val fileFormat: String = "",
    val bitrateLabel: String = "",
    val sampleRateLabel: String = "",
    val embeddedArtworkBytes: ByteArray? = null,
    val fileWritable: Boolean = true,
    val readFromEmbeddedFile: Boolean = false
) {
    fun toFieldKeyMap(): Map<FieldKey, String> = linkedMapOf(
        FieldKey.TITLE to title.trim(),
        FieldKey.ARTIST to artist.trim(),
        FieldKey.ALBUM to album.trim(),
        FieldKey.ALBUM_ARTIST to albumArtist.trim(),
        FieldKey.COMPOSER to composer.trim(),
        FieldKey.GENRE to genre.trim(),
        FieldKey.YEAR to year.trim(),
        FieldKey.TRACK to trackNumber.trim(),
        FieldKey.DISC_NO to discNumber.trim(),
        FieldKey.COMMENT to comment.trim(),
        FieldKey.LYRICS to lyrics
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EditableAudioTags) return false
        return title == other.title &&
            artist == other.artist &&
            album == other.album &&
            albumArtist == other.albumArtist &&
            composer == other.composer &&
            genre == other.genre &&
            year == other.year &&
            trackNumber == other.trackNumber &&
            discNumber == other.discNumber &&
            comment == other.comment &&
            lyrics == other.lyrics &&
            fileFormat == other.fileFormat &&
            bitrateLabel == other.bitrateLabel &&
            sampleRateLabel == other.sampleRateLabel &&
            fileWritable == other.fileWritable &&
            readFromEmbeddedFile == other.readFromEmbeddedFile &&
            ((embeddedArtworkBytes == null && other.embeddedArtworkBytes == null) ||
                (embeddedArtworkBytes != null && other.embeddedArtworkBytes != null &&
                    embeddedArtworkBytes.contentEquals(other.embeddedArtworkBytes)))
    }

    override fun hashCode(): Int {
        var result = title.hashCode()
        result = 31 * result + artist.hashCode()
        result = 31 * result + album.hashCode()
        result = 31 * result + albumArtist.hashCode()
        result = 31 * result + composer.hashCode()
        result = 31 * result + genre.hashCode()
        result = 31 * result + year.hashCode()
        result = 31 * result + trackNumber.hashCode()
        result = 31 * result + discNumber.hashCode()
        result = 31 * result + comment.hashCode()
        result = 31 * result + lyrics.hashCode()
        result = 31 * result + fileFormat.hashCode()
        result = 31 * result + bitrateLabel.hashCode()
        result = 31 * result + sampleRateLabel.hashCode()
        result = 31 * result + (embeddedArtworkBytes?.contentHashCode() ?: 0)
        result = 31 * result + fileWritable.hashCode()
        result = 31 * result + readFromEmbeddedFile.hashCode()
        return result
    }

    companion object {
        fun fromSong(song: SongEntity): EditableAudioTags {
            return EditableAudioTags(
                title = song.title,
                artist = song.artist,
                album = song.album,
                albumArtist = song.albumArtist,
                composer = song.composer,
                genre = song.genre,
                year = if (song.year > 0) song.year.toString() else "",
                trackNumber = if (song.trackNumber > 0) song.trackNumber.toString() else "",
                fileFormat = inferExtension(song.displayName, song.mimeType).uppercase()
            )
        }
    }
}

sealed interface TagWriteOutcome {
    data class Success(
        val wroteEmbeddedFile: Boolean,
        val message: String,
        val scannedPaths: List<String> = emptyList()
    ) : TagWriteOutcome

    /**
     * Returned on Android 11+ when a MediaStore audio file needs explicit user approval via
     * [MediaStore.createWriteRequest] before BitFlow can overwrite it with [stagedCacheFile].
     */
    data class RequiresWritePermission(
        val pendingIntent: PendingIntent,
        val targetUri: Uri,
        val stagedCacheFile: File,
        val filePathForScan: String?,
        val albumId: Long,
        val albumArtFile: File?,
        val wroteArtwork: Boolean,
        val deletedArtwork: Boolean
    ) : TagWriteOutcome

    data class Failure(
        val message: String,
        val cause: Throwable? = null
    ) : TagWriteOutcome
}

private fun inferExtension(displayName: String, mimeType: String): String {
    val fromName = displayName.substringAfterLast('.', "").lowercase()
    if (fromName.length in 2..5 && fromName.all { it.isLetterOrDigit() }) {
        return fromName
    }
    return when (mimeType.lowercase()) {
        "audio/mpeg", "audio/mp3" -> "mp3"
        "audio/flac", "audio/x-flac" -> "flac"
        "audio/mp4", "audio/m4a", "audio/x-m4a", "audio/aac" -> "m4a"
        "audio/ogg", "audio/vorbis" -> "ogg"
        "audio/opus" -> "opus"
        "audio/wav", "audio/x-wav" -> "wav"
        else -> "mp3"
    }
}

class TagWriter {

    companion object {
        private const val TAG = "TagWriter"
        private const val MAX_ARTWORK_DIM_PX = 1024
        private val ALBUM_ART_CONTENT_URI: Uri = "content://media/external/audio/albumart".toUri()

        /**
         * Triggers Android MediaScanner for updated audio file paths.
         */
        suspend fun scan(
            context: Context,
            toBeScanned: List<String?>?,
            onCompleted: ((scannedCount: Int) -> Unit)? = null
        ) {
            val validPaths = toBeScanned?.filterNotNull()?.filter { it.isNotBlank() }.orEmpty()
            if (validPaths.isEmpty()) {
                Log.i(TAG, "scan: Empty path list")
                return
            }
            var completed = 0
            MediaScannerConnection.scanFile(
                context,
                validPaths.toTypedArray(),
                null
            ) { path, uri ->
                completed++
                Log.d(TAG, "Scanned $path -> $uri ($completed/${validPaths.size})")
                if (completed >= validPaths.size) {
                    onCompleted?.invoke(completed)
                }
            }
        }

        /**
         * Reads embedded tags directly from a [SongEntity]'s URI using jaudiotagger,
         * falling back to stored library metadata if the file cannot be parsed.
         */
        suspend fun readTags(context: Context, song: SongEntity): EditableAudioTags =
            withContext(Dispatchers.IO) {
                val base = EditableAudioTags.fromSong(song)
                val uri = runCatching { song.uri.toUri() }.getOrNull() ?: return@withContext base
                val ext = inferExtension(song.displayName, song.mimeType)
                val tempFile = createTagCacheFile(context, "read_${song.id}", ext)
                try {
                    val copied = copyUriToFile(context, uri, tempFile)
                    if (!copied) return@withContext base

                    val audioFile = AudioFileIO.read(tempFile)
                    val tag = audioFile.tag
                    val header = audioFile.audioHeader
                    val artBytes = runCatching { tag?.firstArtwork?.binaryData }.getOrNull()

                    EditableAudioTags(
                        title = tag?.getFirst(FieldKey.TITLE).orEmpty().ifBlank { base.title },
                        artist = tag?.getFirst(FieldKey.ARTIST).orEmpty().ifBlank { base.artist },
                        album = tag?.getFirst(FieldKey.ALBUM).orEmpty().ifBlank { base.album },
                        albumArtist = tag?.getFirst(FieldKey.ALBUM_ARTIST).orEmpty().ifBlank { base.albumArtist },
                        composer = tag?.getFirst(FieldKey.COMPOSER).orEmpty().ifBlank { base.composer },
                        genre = tag?.getFirst(FieldKey.GENRE).orEmpty().ifBlank { base.genre },
                        year = tag?.getFirst(FieldKey.YEAR).orEmpty().ifBlank { base.year },
                        trackNumber = tag?.getFirst(FieldKey.TRACK).orEmpty().ifBlank { base.trackNumber },
                        discNumber = tag?.getFirst(FieldKey.DISC_NO).orEmpty(),
                        comment = tag?.getFirst(FieldKey.COMMENT).orEmpty(),
                        lyrics = tag?.getFirst(FieldKey.LYRICS).orEmpty(),
                        fileFormat = header?.format?.takeIf { it.isNotBlank() } ?: ext.uppercase(),
                        bitrateLabel = header?.bitRate?.takeIf { it.isNotBlank() }?.let { "$it kbps" }.orEmpty(),
                        sampleRateLabel = header?.sampleRateAsNumber?.takeIf { it > 0 }?.let { "$it Hz" }.orEmpty(),
                        embeddedArtworkBytes = artBytes,
                        fileWritable = canResolveDirectPath(context, uri) || song.sourceType == "SAF" || song.sourceType == "MEDIA_STORE",
                        readFromEmbeddedFile = true
                    )
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to read embedded tags for song ${song.id}: ${e.message}")
                    base
                } finally {
                    runCatching { tempFile.delete() }
                }
            }

        /**
         * Writes metadata tags and optional cover artwork directly to writable file paths
         * (adapted from Retro Music Player's `TagWriter.writeTagsToFiles`).
         */
        suspend fun writeTagsToFiles(
            context: Context,
            info: AudioTagInfo,
            onCompleted: ((scannedCount: Int) -> Unit)? = null
        ): TagWriteOutcome = withContext(Dispatchers.IO) {
            if (info.filePaths.isEmpty()) {
                return@withContext TagWriteOutcome.Failure("No file paths provided")
            }
            val preparedArt = prepareArtwork(context, info.artworkInfo)
            var wroteArtwork = false
            var deletedArtwork = false
            var modifiedCount = 0
            var lastError: Throwable? = null

            for (filePath in info.filePaths) {
                try {
                    val file = File(filePath)
                    if (!file.exists()) {
                        lastError = IOException("Audio file not found: $filePath")
                        continue
                    }
                    val result = applyTagsToFile(
                        file = file,
                        fieldKeyValueMap = info.fieldKeyValueMap,
                        artworkInfo = info.artworkInfo,
                        preparedArtwork = preparedArt.artwork
                    )
                    wroteArtwork = wroteArtwork || result.wroteArtwork
                    deletedArtwork = deletedArtwork || result.deletedArtwork
                    modifiedCount++
                } catch (e: FieldDataInvalidException) {
                    Log.e(TAG, "Invalid tag field data for $filePath", e)
                    return@withContext TagWriteOutcome.Failure(
                        message = "Invalid tag value for this audio format.",
                        cause = e
                    )
                } catch (e: Exception) {
                    when (e) {
                        is CannotReadException,
                        is IOException,
                        is CannotWriteException,
                        is TagException,
                        is ReadOnlyFileException,
                        is InvalidAudioFrameException -> {
                            Log.e(TAG, "Could not write tags to $filePath", e)
                            lastError = e
                        }
                        else -> throw e
                    }
                }
            }

            if (modifiedCount == 0) {
                return@withContext TagWriteOutcome.Failure(
                    message = "Could not write tags to file.",
                    cause = lastError
                )
            }

            val albumId = info.artworkInfo?.albumId ?: 0L
            if (albumId > 0L) {
                if (wroteArtwork && preparedArt.file != null) {
                    insertAlbumArt(context, albumId, preparedArt.file.path)
                } else if (deletedArtwork) {
                    deleteAlbumArt(context, albumId)
                }
            }
            scan(context, info.filePaths, onCompleted)
            TagWriteOutcome.Success(
                wroteEmbeddedFile = true,
                message = "Saved tags to audio file",
                scannedPaths = info.filePaths
            )
        }

        /**
         * Scoped-storage tag writer for Android 11+ (R+), adapted from Retro Music Player's
         * `TagWriter.writeTagsToFilesR`. Copies origin files into cache, applies jaudiotagger
         * edits, and returns the staged cache files for writing back via [MediaStore.createWriteRequest].
         */
        @RequiresApi(Build.VERSION_CODES.R)
        suspend fun writeTagsToFilesR(context: Context, info: AudioTagInfo): List<File> =
            withContext(Dispatchers.IO) {
                val cacheFiles = mutableListOf<File>()
                val preparedArt = prepareArtwork(context, info.artworkInfo)
                var wroteArtwork = false
                var deletedArtwork = false

                for ((index, filePath) in info.filePaths.withIndex()) {
                    val originFile = File(filePath)
                    val ext = originFile.extension.ifBlank { "mp3" }
                    val cacheFile = createTagCacheFile(context, "stage_${System.nanoTime()}_$index", ext)
                    try {
                        originFile.inputStream().use { input ->
                            cacheFile.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        }
                        val result = applyTagsToFile(
                            file = cacheFile,
                            fieldKeyValueMap = info.fieldKeyValueMap,
                            artworkInfo = info.artworkInfo,
                            preparedArtwork = preparedArt.artwork
                        )
                        wroteArtwork = wroteArtwork || result.wroteArtwork
                        deletedArtwork = deletedArtwork || result.deletedArtwork
                        cacheFiles.add(cacheFile)
                    } catch (e: FieldDataInvalidException) {
                        Log.e(TAG, "Invalid tag field data while staging $filePath", e)
                        runCatching { cacheFile.delete() }
                        return@withContext emptyList()
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed staging tags for $filePath", e)
                        runCatching { cacheFile.delete() }
                    }
                }

                val albumId = info.artworkInfo?.albumId ?: 0L
                if (albumId > 0L) {
                    if (wroteArtwork && preparedArt.file != null) {
                        insertAlbumArt(context, albumId, preparedArt.file.path)
                    } else if (deletedArtwork) {
                        deleteAlbumArt(context, albumId)
                    }
                }
                cacheFiles
            }

        /**
         * High-level entry point for BitFlow: writes tags from [EditableAudioTags] to a [SongEntity].
         *
         * Handles:
         * - Direct writable files (API < 30 or accessible paths)
         * - Android 11+ Scoped Storage (`MediaStore.createWriteRequest`) by staging a tagged copy
         * - SAF `content://` document URIs by staging and streaming back through `ContentResolver`
         */
        suspend fun writeTagsForSong(
            context: Context,
            song: SongEntity,
            tags: EditableAudioTags,
            newCoverUri: Uri? = null,
            deleteEmbeddedArtwork: Boolean = false
        ): TagWriteOutcome = withContext(Dispatchers.IO) {
            val targetUri = runCatching { song.uri.toUri() }.getOrNull()
                ?: return@withContext TagWriteOutcome.Failure("Invalid audio URI.")

            val bitmap = if (newCoverUri != null) decodeBoundedBitmap(context, newCoverUri) else null
            val artworkInfo = when {
                bitmap != null -> ArtworkInfo(albumId = song.albumId, artwork = bitmap, deleteArtwork = false)
                deleteEmbeddedArtwork -> ArtworkInfo(albumId = song.albumId, artwork = null, deleteArtwork = true)
                else -> null
            }

            val ext = inferExtension(song.displayName, song.mimeType)
            val stagedFile = createTagCacheFile(context, "edit_${song.id}_${System.currentTimeMillis()}", ext)
            val preparedArt = prepareArtwork(context, artworkInfo)

            try {
                if (!copyUriToFile(context, targetUri, stagedFile)) {
                    runCatching { stagedFile.delete() }
                    return@withContext TagWriteOutcome.Failure("Could not open audio file for tag editing.")
                }

                val applyResult = applyTagsToFile(
                    file = stagedFile,
                    fieldKeyValueMap = tags.toFieldKeyMap(),
                    artworkInfo = artworkInfo,
                    preparedArtwork = preparedArt.artwork
                )

                val directPath = resolveFilePath(context, targetUri)

                // Try writing directly via ContentResolver (works for SAF writable URIs & owned MediaStore items)
                val wroteDirectly = tryWriteFileToUri(context, stagedFile, targetUri)
                if (wroteDirectly) {
                    finalizeAfterWrite(
                        context = context,
                        albumId = song.albumId,
                        albumArtFile = preparedArt.file,
                        wroteArtwork = applyResult.wroteArtwork,
                        deletedArtwork = applyResult.deletedArtwork,
                        scanPath = directPath
                    )
                    runCatching { stagedFile.delete() }
                    return@withContext TagWriteOutcome.Success(
                        wroteEmbeddedFile = true,
                        message = "Saved tags to audio file",
                        scannedPaths = listOfNotNull(directPath)
                    )
                }

                // On Android 11+, request user permission via MediaStore.createWriteRequest
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && isMediaStoreAudioUri(targetUri)) {
                    val pendingIntent = runCatching {
                        MediaStore.createWriteRequest(context.contentResolver, listOf(targetUri))
                    }.getOrNull()
                    if (pendingIntent != null) {
                        return@withContext TagWriteOutcome.RequiresWritePermission(
                            pendingIntent = pendingIntent,
                            targetUri = targetUri,
                            stagedCacheFile = stagedFile,
                            filePathForScan = directPath,
                            albumId = song.albumId,
                            albumArtFile = preparedArt.file,
                            wroteArtwork = applyResult.wroteArtwork,
                            deletedArtwork = applyResult.deletedArtwork
                        )
                    }
                }

                // Legacy writable file fallback
                if (!directPath.isNullOrBlank()) {
                    val targetFile = File(directPath)
                    if (targetFile.exists() && targetFile.canWrite()) {
                        stagedFile.inputStream().use { input ->
                            FileOutputStream(targetFile, false).use { output ->
                                input.copyTo(output)
                            }
                        }
                        finalizeAfterWrite(
                            context = context,
                            albumId = song.albumId,
                            albumArtFile = preparedArt.file,
                            wroteArtwork = applyResult.wroteArtwork,
                            deletedArtwork = applyResult.deletedArtwork,
                            scanPath = directPath
                        )
                        runCatching { stagedFile.delete() }
                        return@withContext TagWriteOutcome.Success(
                            wroteEmbeddedFile = true,
                            message = "Saved tags to audio file",
                            scannedPaths = listOf(directPath)
                        )
                    }
                }

                runCatching { stagedFile.delete() }
                TagWriteOutcome.Failure("Permission required or audio file is read-only; saved in BitFlow library.")
            } catch (e: FieldDataInvalidException) {
                runCatching { stagedFile.delete() }
                TagWriteOutcome.Failure("Invalid tag value for this audio format.", e)
            } catch (e: Exception) {
                Log.e(TAG, "Failed writing tags for song ${song.id}", e)
                runCatching { stagedFile.delete() }
                TagWriteOutcome.Failure("Saved in library only (file tag write failed).", e)
            } finally {
                runCatching { bitmap?.recycle() }
            }
        }

        /**
         * Completes a pending Android 11+ scoped-storage write after the user approves
         * [MediaStore.createWriteRequest].
         */
        suspend fun commitStagedWrite(
            context: Context,
            pending: TagWriteOutcome.RequiresWritePermission
        ): TagWriteOutcome = withContext(Dispatchers.IO) {
            try {
                if (!pending.stagedCacheFile.exists()) {
                    return@withContext TagWriteOutcome.Failure("Staged tag file was removed before commit.")
                }
                val wrote = tryWriteFileToUri(context, pending.stagedCacheFile, pending.targetUri)
                if (!wrote) {
                    return@withContext TagWriteOutcome.Failure("Failed to write updated audio file.")
                }
                finalizeAfterWrite(
                    context = context,
                    albumId = pending.albumId,
                    albumArtFile = pending.albumArtFile,
                    wroteArtwork = pending.wroteArtwork,
                    deletedArtwork = pending.deletedArtwork,
                    scanPath = pending.filePathForScan
                )
                TagWriteOutcome.Success(
                    wroteEmbeddedFile = true,
                    message = "Saved tags to audio file",
                    scannedPaths = listOfNotNull(pending.filePathForScan)
                )
            } finally {
                runCatching { pending.stagedCacheFile.delete() }
                runCatching { pending.albumArtFile?.delete() }
            }
        }

        private data class PreparedArtwork(val artwork: Artwork?, val file: File?)
        private data class ApplyResult(val wroteArtwork: Boolean, val deletedArtwork: Boolean)

        private fun prepareArtwork(context: Context, artworkInfo: ArtworkInfo?): PreparedArtwork {
            val bitmap = artworkInfo?.artwork ?: return PreparedArtwork(null, null)
            return try {
                val albumArtFile = createAlbumArtFile(context).canonicalFile
                FileOutputStream(albumArtFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
                }
                val artwork = AndroidArtwork.createArtworkFromFile(albumArtFile)
                PreparedArtwork(artwork = artwork, file = albumArtFile)
            } catch (e: IOException) {
                Log.w(TAG, "Failed preparing artwork file", e)
                PreparedArtwork(null, null)
            }
        }

        private fun applyTagsToFile(
            file: File,
            fieldKeyValueMap: Map<FieldKey, String>?,
            artworkInfo: ArtworkInfo?,
            preparedArtwork: Artwork?
        ): ApplyResult {
            val audioFile = AudioFileIO.read(file)
            val tag = audioFile.tagOrCreateAndSetDefault
            var wroteArtwork = false
            var deletedArtwork = false

            if (fieldKeyValueMap != null) {
                for ((key, newValue) in fieldKeyValueMap) {
                    try {
                        val currentValue = tag.getFirst(key)
                        if (currentValue != newValue) {
                            if (newValue.isEmpty()) {
                                tag.deleteField(key)
                            } else {
                                tag.setField(key, newValue)
                            }
                        }
                    } catch (e: FieldDataInvalidException) {
                        throw e
                    } catch (e: Exception) {
                        Log.w(TAG, "Skipped unsupported tag field $key: ${e.message}")
                    }
                }
            }

            if (artworkInfo != null) {
                if (artworkInfo.deleteArtwork) {
                    tag.deleteArtworkField()
                    deletedArtwork = true
                } else if (preparedArtwork != null) {
                    tag.deleteArtworkField()
                    tag.setField(preparedArtwork)
                    wroteArtwork = true
                }
            }

            audioFile.commit()
            return ApplyResult(wroteArtwork = wroteArtwork, deletedArtwork = deletedArtwork)
        }

        private suspend fun finalizeAfterWrite(
            context: Context,
            albumId: Long,
            albumArtFile: File?,
            wroteArtwork: Boolean,
            deletedArtwork: Boolean,
            scanPath: String?
        ) {
            if (albumId > 0L) {
                if (wroteArtwork && albumArtFile != null) {
                    insertAlbumArt(context, albumId, albumArtFile.path)
                } else if (deletedArtwork) {
                    deleteAlbumArt(context, albumId)
                }
            }
            if (!scanPath.isNullOrBlank()) {
                scan(context, listOf(scanPath))
            }
        }

        private fun createTagCacheFile(context: Context, prefix: String, extension: String): File {
            val dir = File(context.cacheDir, "tag_editor").apply { mkdirs() }
            val safeExt = extension.trimStart('.').ifBlank { "mp3" }
            return File(dir, "$prefix.$safeExt")
        }

        private fun createAlbumArtFile(context: Context): File {
            val dir = File(context.cacheDir, "tag_editor_art").apply { mkdirs() }
            return File(dir, "cover_${System.currentTimeMillis()}.jpg")
        }

        private fun copyUriToFile(context: Context, uri: Uri, destination: File): Boolean {
            return runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(destination, false).use { output ->
                        input.copyTo(output)
                    }
                } != null
            }.getOrElse {
                Log.w(TAG, "copyUriToFile failed for $uri: ${it.message}")
                false
            }
        }

        private fun tryWriteFileToUri(context: Context, source: File, destination: Uri): Boolean {
            return runCatching {
                context.contentResolver.openOutputStream(destination, "rwt")?.use { output ->
                    source.inputStream().use { input ->
                        input.copyTo(output)
                    }
                    output.flush()
                } != null
            }.getOrElse {
                Log.d(TAG, "Direct ContentResolver write unavailable for $destination: ${it.message}")
                false
            }
        }

        private fun isMediaStoreAudioUri(uri: Uri): Boolean {
            return uri.scheme == "content" &&
                uri.authority == MediaStore.AUTHORITY &&
                uri.path?.contains("/audio/") == true
        }

        private fun canResolveDirectPath(context: Context, uri: Uri): Boolean {
            return !resolveFilePath(context, uri).isNullOrBlank()
        }

        private fun resolveFilePath(context: Context, uri: Uri): String? {
            if (uri.scheme == "file") return uri.path
            if (!isMediaStoreAudioUri(uri)) return null
            return runCatching {
                @Suppress("DEPRECATION")
                val projection = arrayOf(MediaStore.Audio.Media.DATA)
                context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
            }.getOrNull()
        }

        private fun decodeBoundedBitmap(context: Context, uri: Uri): Bitmap? {
            return runCatching {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return null
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
                var sampleSize = 1
                while (bounds.outWidth / sampleSize > MAX_ARTWORK_DIM_PX ||
                    bounds.outHeight / sampleSize > MAX_ARTWORK_DIM_PX
                ) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
                    ?: return null
                if (decoded.width > MAX_ARTWORK_DIM_PX || decoded.height > MAX_ARTWORK_DIM_PX) {
                    val ratio = MAX_ARTWORK_DIM_PX.toFloat() / maxOf(decoded.width, decoded.height)
                    val targetW = (decoded.width * ratio).toInt().coerceAtLeast(1)
                    val targetH = (decoded.height * ratio).toInt().coerceAtLeast(1)
                    Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                        if (it !== decoded) decoded.recycle()
                    }
                } else {
                    decoded
                }
            }.getOrNull()
        }

        internal fun insertAlbumArt(context: Context, albumId: Long, path: String) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) return
            runCatching {
                val resolver = context.contentResolver
                resolver.delete(ContentUris.withAppendedId(ALBUM_ART_CONTENT_URI, albumId), null, null)
                val values = ContentValues().apply {
                    put("album_id", albumId)
                    put("_data", path)
                }
                resolver.insert(ALBUM_ART_CONTENT_URI, values)
            }.onFailure {
                Log.d(TAG, "Album art MediaStore update skipped: ${it.message}")
            }
        }

        internal fun deleteAlbumArt(context: Context, albumId: Long) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) return
            runCatching {
                context.contentResolver.delete(
                    ContentUris.withAppendedId(ALBUM_ART_CONTENT_URI, albumId),
                    null,
                    null
                )
            }.onFailure {
                Log.d(TAG, "Album art MediaStore delete skipped: ${it.message}")
            }
        }

        /**
         * Helper to convert a Bitmap into a JPEG byte array for UI preview or testing.
         */
        internal fun encodeBitmapToJpeg(bitmap: Bitmap, quality: Int = 92): ByteArray {
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
            return out.toByteArray()
        }
    }
}

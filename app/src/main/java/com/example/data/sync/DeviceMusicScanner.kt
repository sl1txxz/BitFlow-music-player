package com.example.data.sync

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Size
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import com.example.data.local.SongEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume
import kotlin.math.max
import kotlin.math.roundToInt

class DeviceMusicScanner(private val context: Context) {

    companion object {
        const val SOURCE_MEDIA_STORE = "MEDIA_STORE"
        const val SOURCE_SAF = "SAF"
        private const val MAX_ALBUM_ART_PX = 800
        private const val ALBUM_ART_JPEG_QUALITY = 90
        private const val NO_ART_PREFS = "echo_art_probe_cache"

        fun requiredAudioPermission(): String {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_AUDIO
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }
        }
    }

    private sealed interface EmbeddedArtResult {
        data class Found(val uri: String) : EmbeddedArtResult
        data object NoArt : EmbeddedArtResult
        data object OpenFailed : EmbeddedArtResult
    }

    private val noArtPrefs by lazy {
        context.getSharedPreferences(NO_ART_PREFS, Context.MODE_PRIVATE)
    }

    fun hasAudioPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            requiredAudioPermission()
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun triggerMediaScanAndWait() = withContext(Dispatchers.IO) {
        val musicDirs = listOfNotNull(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)?.absolutePath,
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)?.absolutePath
        ).filter { File(it).exists() }

        if (musicDirs.isEmpty()) return@withContext

        withTimeoutOrNull(4_000L) {
            suspendCancellableCoroutine { continuation ->
                MediaScannerConnection.scanFile(
                    context,
                    musicDirs.toTypedArray(),
                    arrayOf("audio/*")
                ) { _, _ ->
                    if (continuation.isActive) {
                        continuation.resume(Unit)
                    }
                }
            }
        }
    }

    suspend fun scanMediaStoreAudio(): List<SongEntity> = withContext(Dispatchers.IO) {
        if (!hasAudioPermission()) return@withContext emptyList()

        val songs = mutableListOf<SongEntity>()
        val albumArtCache = HashMap<Long, String?>()
        val resolver = context.contentResolver

        val projection = buildList {
            add(MediaStore.Audio.Media._ID)
            add(MediaStore.Audio.Media.TITLE)
            add(MediaStore.Audio.Media.ARTIST)
            add(MediaStore.Audio.Media.ALBUM)
            add(MediaStore.Audio.Media.ALBUM_ID)
            add(MediaStore.Audio.Media.COMPOSER)
            add(MediaStore.Audio.Media.YEAR)
            add(MediaStore.Audio.Media.TRACK)
            add(MediaStore.Audio.Media.DURATION)
            add(MediaStore.Audio.Media.DATE_ADDED)
            add(MediaStore.Audio.Media.DATE_MODIFIED)
            add(MediaStore.Audio.Media.SIZE)
            add(MediaStore.Audio.Media.MIME_TYPE)
            add(MediaStore.Audio.Media.DISPLAY_NAME)
            @Suppress("DEPRECATION")
            add(MediaStore.Audio.Media.DATA)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                add(MediaStore.Audio.Media.ALBUM_ARTIST)
                add(MediaStore.Audio.Media.GENRE)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(MediaStore.Audio.Media.RELATIVE_PATH)
            }
        }.toTypedArray()

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} > 0"
        val collectionUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        resolver.query(collectionUri, projection, selection, null, null)?.use { cursor ->
            val idIdx = cursor.getColumnIndex(MediaStore.Audio.Media._ID)
            val titleIdx = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE)
            val artistIdx = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST)
            val albumIdx = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM)
            val albumIdIdx = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ID)
            val composerIdx = cursor.getColumnIndex(MediaStore.Audio.Media.COMPOSER)
            val yearIdx = cursor.getColumnIndex(MediaStore.Audio.Media.YEAR)
            val trackIdx = cursor.getColumnIndex(MediaStore.Audio.Media.TRACK)
            val durationIdx = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION)
            val dateAddedIdx = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED)
            val dateModifiedIdx = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_MODIFIED)
            val sizeIdx = cursor.getColumnIndex(MediaStore.Audio.Media.SIZE)
            val mimeIdx = cursor.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE)
            val displayNameIdx = cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME)
            @Suppress("DEPRECATION")
            val dataIdx = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
            val albumArtistIdx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ARTIST)
            } else -1
            val genreIdx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                cursor.getColumnIndex(MediaStore.Audio.Media.GENRE)
            } else -1
            val relPathIdx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
            } else -1

            while (cursor.moveToNext()) {
                if (idIdx < 0) continue
                val id = cursor.getLong(idIdx)
                val contentUri = ContentUris.withAppendedId(collectionUri, id)
                val displayName = if (displayNameIdx >= 0) cursor.getString(displayNameIdx).orEmpty() else ""
                val filePath = if (dataIdx >= 0) cursor.getString(dataIdx) else null
                val rawTitle = if (titleIdx >= 0) cursor.getString(titleIdx).orEmpty() else ""
                val title = rawTitle.ifBlank { displayName.substringBeforeLast('.').ifBlank { "Untitled Track" } }
                val rawArtist = if (artistIdx >= 0) cursor.getString(artistIdx).orEmpty() else ""
                val artist = normalizeTag(rawArtist, "Unknown Artist")
                val rawAlbum = if (albumIdx >= 0) cursor.getString(albumIdx).orEmpty() else ""
                val album = normalizeTag(rawAlbum, "Unknown Album")
                val albumId = if (albumIdIdx >= 0) cursor.getLong(albumIdIdx) else 0L
                val rawAlbumArtist = if (albumArtistIdx >= 0) cursor.getString(albumArtistIdx).orEmpty() else ""
                val albumArtist = normalizeTag(rawAlbumArtist, "")
                val rawGenre = if (genreIdx >= 0) cursor.getString(genreIdx).orEmpty() else ""
                val genre = normalizeTag(rawGenre, "")
                val rawComposer = if (composerIdx >= 0) cursor.getString(composerIdx).orEmpty() else ""
                val composer = normalizeTag(rawComposer, "")
                val year = if (yearIdx >= 0) cursor.getInt(yearIdx).coerceAtLeast(0) else 0
                val rawTrack = if (trackIdx >= 0) cursor.getInt(trackIdx) else 0
                val trackNumber = rawTrack % 1000
                val durationMs = if (durationIdx >= 0) cursor.getLong(durationIdx).coerceAtLeast(0L) else 0L
                val dateAddedSec = if (dateAddedIdx >= 0) cursor.getLong(dateAddedIdx) else 0L
                val dateModifiedSec = if (dateModifiedIdx >= 0) cursor.getLong(dateModifiedIdx) else 0L
                val sizeBytes = if (sizeIdx >= 0) cursor.getLong(sizeIdx) else 0L
                val mimeType = if (mimeIdx >= 0) cursor.getString(mimeIdx).orEmpty() else "audio/*"
                val relPath = if (relPathIdx >= 0) cursor.getString(relPathIdx).orEmpty() else ""
                val folderName = relPath.trim('/').substringAfterLast('/', "Device Music")

                val verifiedArtUri = if (albumId > 0L) {
                    if (albumArtCache.containsKey(albumId)) {
                        albumArtCache[albumId]
                    } else {
                        probeAlbumArt(id, albumId, contentUri, filePath, dateModifiedSec, sizeBytes).also {
                            albumArtCache[albumId] = it
                        }
                    }
                } else {
                    probeAlbumArt(id, albumId, contentUri, filePath, dateModifiedSec, sizeBytes)
                }

                songs.add(
                    SongEntity(
                        id = id,
                        uri = contentUri.toString(),
                        title = title,
                        artist = artist,
                        album = album,
                        albumId = albumId,
                        albumArtist = albumArtist,
                        genre = genre,
                        composer = composer,
                        year = year,
                        trackNumber = trackNumber,
                        durationMs = durationMs,
                        dateAddedSec = dateAddedSec,
                        dateModifiedSec = dateModifiedSec,
                        sizeBytes = sizeBytes,
                        mimeType = mimeType,
                        displayName = displayName.ifBlank { title },
                        folderName = folderName.ifBlank { "Device Music" },
                        sourceType = SOURCE_MEDIA_STORE,
                        artUri = verifiedArtUri
                    )
                )
            }
        }

        songs
    }

    suspend fun extractSongsFromSafUris(uris: List<Uri>): List<SongEntity> = withContext(Dispatchers.IO) {
        val result = mutableListOf<SongEntity>()
        for (uri in uris) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Temporary permission still usable for current session
            }
            val doc = DocumentFile.fromSingleUri(context, uri)
            extractSafSong(uri, doc?.name, doc?.lastModified() ?: System.currentTimeMillis(), doc?.length() ?: 0L)
                ?.let { result.add(it) }
        }
        result
    }

    suspend fun extractSongsFromSafTree(treeUri: Uri): List<SongEntity> = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Ignore if picker didn't grant persistable access
        }

        val root = DocumentFile.fromTreeUri(context, treeUri) ?: return@withContext emptyList()
        val audioDocs = mutableListOf<DocumentFile>()
        collectAudioDocuments(root, audioDocs)

        audioDocs.mapNotNull { doc ->
            extractSafSong(
                uri = doc.uri,
                fileName = doc.name,
                lastModifiedMs = doc.lastModified(),
                sizeBytes = doc.length(),
                folderName = doc.parentFile?.name ?: root.name ?: "Imported Folder"
            )
        }
    }

    private fun collectAudioDocuments(dir: DocumentFile, out: MutableList<DocumentFile>) {
        if (!dir.isDirectory) return
        dir.listFiles().forEach { child ->
            if (child.isDirectory) {
                collectAudioDocuments(child, out)
            } else if (isAudioFile(child)) {
                out.add(child)
            }
        }
    }

    private fun isAudioFile(file: DocumentFile): Boolean {
        val mime = file.type.orEmpty()
        if (mime.startsWith("audio/")) return true
        val ext = file.name.orEmpty().substringAfterLast('.', "").lowercase()
        return ext in setOf("mp3", "m4a", "aac", "flac", "wav", "ogg", "opus", "wma", "aiff")
    }

    private fun extractSafSong(
        uri: Uri,
        fileName: String?,
        lastModifiedMs: Long,
        sizeBytes: Long,
        folderName: String = "Imported"
    ): SongEntity? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val fallbackTitle = fileName?.substringBeforeLast('.')?.ifBlank { null } ?: "Audio Track"
            val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                ?.trim()?.ifBlank { null } ?: fallbackTitle
            val artist = normalizeTag(
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST).orEmpty(),
                "Unknown Artist"
            )
            val album = normalizeTag(
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM).orEmpty(),
                "Unknown Album"
            )
            val albumArtist = normalizeTag(
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST).orEmpty(),
                ""
            )
            val genre = normalizeTag(
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE).orEmpty(),
                ""
            )
            val composer = normalizeTag(
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_COMPOSER).orEmpty(),
                ""
            )
            val year = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_YEAR)
                ?.take(4)?.toIntOrNull() ?: 0
            val trackNumber = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER)
                ?.substringBefore('/')?.trim()?.toIntOrNull() ?: 0
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L

            val stableId = -(uri.toString().hashCode().toLong() and 0x7FFFFFFFL).coerceAtLeast(1L)
            val artPresence = EmbeddedArtInspector.detect(context, uri, null)
            val artBytes = if (artPresence != EmbeddedArtPresence.ABSENT) {
                runCatching { retriever.embeddedPicture }.getOrNull()
            } else {
                null
            }
            val artUri = if (artBytes != null && artBytes.isNotEmpty()) {
                saveSafArtCache(stableId, artBytes)
            } else {
                null
            }

            val modSec = if (lastModifiedMs > 0L) lastModifiedMs / 1000L else System.currentTimeMillis() / 1000L
            SongEntity(
                id = stableId,
                uri = uri.toString(),
                title = title,
                artist = artist,
                album = album,
                albumId = kotlin.math.abs(album.hashCode().toLong()),
                albumArtist = albumArtist,
                genre = genre,
                composer = composer,
                year = year,
                trackNumber = trackNumber,
                durationMs = durationMs,
                dateAddedSec = System.currentTimeMillis() / 1000L,
                dateModifiedSec = modSec,
                sizeBytes = sizeBytes,
                mimeType = context.contentResolver.getType(uri) ?: "audio/*",
                displayName = fileName ?: title,
                folderName = folderName,
                sourceType = SOURCE_SAF,
                artUri = artUri
            )
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun saveSafArtCache(songId: Long, bytes: ByteArray): String? {
        return try {
            val cacheDir = File(context.filesDir, "album_art_cache").apply { mkdirs() }
            val artFile = File(cacheDir, "saf_${kotlin.math.abs(songId)}.jpg")
            decodeAndSaveJpeg(bytes, artFile)
        } catch (_: Exception) {
            null
        }
    }

    private fun probeAlbumArt(
        songId: Long,
        albumId: Long,
        songUri: Uri,
        filePath: String?,
        dateModifiedSec: Long,
        sizeBytes: Long
    ): String? {
        val cacheDir = File(context.filesDir, "album_art_cache").apply { mkdirs() }
        val cacheFileName = if (albumId > 0L) "album_${albumId}.jpg" else "song_${songId}.jpg"
        val cachedFile = File(cacheDir, cacheFileName)
        if (cachedFile.exists() && cachedFile.length() > 0L) {
            return Uri.fromFile(cachedFile).toString()
        }

        val fingerprint = "${dateModifiedSec}_${sizeBytes}"
        if (isMarkedNoArt(cacheFileName, fingerprint)) {
            return null
        }

        val albumArtUri = if (albumId > 0L) {
            ContentUris.withAppendedId(
                "content://media/external/audio/albumart".toUri(),
                albumId
            )
        } else {
            null
        }

        // Tier 1: Android 10+ ContentResolver.loadThumbnail up to 800x800 JPEG
        // (avoids calling MediaMetadataRetriever.getEmbeddedPicture in the app process)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val bitmap = context.contentResolver.loadThumbnail(
                    songUri,
                    Size(MAX_ALBUM_ART_PX, MAX_ALBUM_ART_PX),
                    null
                )
                try {
                    saveResizedJpeg(bitmap, cachedFile)?.let {
                        clearNoArtMark(cacheFileName)
                        return it
                    }
                } finally {
                    bitmap.recycle()
                }
            } catch (_: Throwable) {
                // Continue to next fallback tier
            }
        }

        // Tier 2: MediaStore album art lookup (decoded & resized up to 800px JPEG)
        if (albumArtUri != null) {
            try {
                context.contentResolver.openInputStream(albumArtUri)?.use { input ->
                    val bytes = input.readBytes()
                    if (bytes.isNotEmpty()) {
                        decodeAndSaveJpeg(bytes, cachedFile)?.let {
                            clearNoArtMark(cacheFileName)
                            return it
                        }
                    }
                }
            } catch (_: Throwable) {
                // Continue to next fallback tier
            }
        }

        // Tier 3: Raw MediaStore content URI fallback if file descriptor exists
        if (albumArtUri != null) {
            val hasMediaStoreArt = try {
                context.contentResolver.openAssetFileDescriptor(albumArtUri, "r")?.use { fd ->
                    fd.length != 0L
                } ?: false
            } catch (_: Throwable) {
                false
            }
            if (hasMediaStoreArt) {
                clearNoArtMark(cacheFileName)
                return albumArtUri.toString()
            }
        }

        // Tier 4: Embedded picture via MediaMetadataRetriever only when container header
        // indicates artwork may exist (prevents native getEmbeddedPicture JNI errors on artless files)
        val artPresence = EmbeddedArtInspector.detect(context, songUri, filePath)
        val shouldTryRetriever = when (artPresence) {
            EmbeddedArtPresence.PRESENT -> true
            EmbeddedArtPresence.ABSENT -> false
            EmbeddedArtPresence.UNKNOWN -> Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
        }
        if (shouldTryRetriever) {
            val uriResult = extractEmbeddedArtViaUri(songUri, cachedFile)
            if (uriResult is EmbeddedArtResult.Found) {
                clearNoArtMark(cacheFileName)
                return uriResult.uri
            }
            // Only fall back to filesystem path when opening the content URI itself failed,
            // not when the file opened cleanly and simply contained no embedded picture.
            if (uriResult is EmbeddedArtResult.OpenFailed && !filePath.isNullOrBlank()) {
                val pathResult = extractEmbeddedArtViaPath(filePath, cachedFile)
                if (pathResult is EmbeddedArtResult.Found) {
                    clearNoArtMark(cacheFileName)
                    return pathResult.uri
                }
            }
        }

        if (dateModifiedSec > 0L || sizeBytes > 0L) {
            markNoArt(cacheFileName, fingerprint)
        }
        return null
    }

    private fun isMarkedNoArt(cacheKey: String, fingerprint: String): Boolean {
        return noArtPrefs.getString(cacheKey, null) == fingerprint
    }

    private fun markNoArt(cacheKey: String, fingerprint: String) {
        noArtPrefs.edit().putString(cacheKey, fingerprint).apply()
    }

    private fun clearNoArtMark(cacheKey: String) {
        if (noArtPrefs.contains(cacheKey)) {
            noArtPrefs.edit().remove(cacheKey).apply()
        }
    }

    private fun extractEmbeddedArtViaUri(songUri: Uri, outFile: File): EmbeddedArtResult {
        val retriever = MediaMetadataRetriever()
        return try {
            try {
                retriever.setDataSource(context, songUri)
            } catch (_: Throwable) {
                return EmbeddedArtResult.OpenFailed
            }
            val embedded = retriever.embeddedPicture
            if (embedded != null && embedded.isNotEmpty()) {
                decodeAndSaveJpeg(embedded, outFile)?.let { EmbeddedArtResult.Found(it) }
                    ?: EmbeddedArtResult.NoArt
            } else {
                EmbeddedArtResult.NoArt
            }
        } catch (_: Throwable) {
            EmbeddedArtResult.NoArt
        } finally {
            try {
                retriever.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun extractEmbeddedArtViaPath(filePath: String, outFile: File): EmbeddedArtResult {
        val file = File(filePath)
        if (!file.exists() || !file.canRead()) return EmbeddedArtResult.OpenFailed
        val retriever = MediaMetadataRetriever()
        return try {
            try {
                retriever.setDataSource(filePath)
            } catch (_: Throwable) {
                return EmbeddedArtResult.OpenFailed
            }
            val embedded = retriever.embeddedPicture
            if (embedded != null && embedded.isNotEmpty()) {
                decodeAndSaveJpeg(embedded, outFile)?.let { EmbeddedArtResult.Found(it) }
                    ?: EmbeddedArtResult.NoArt
            } else {
                EmbeddedArtResult.NoArt
            }
        } catch (_: Throwable) {
            EmbeddedArtResult.NoArt
        } finally {
            try {
                retriever.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun decodeAndSaveJpeg(bytes: ByteArray, outFile: File): String? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            // Fallback: persist original bytes when decoder cannot inspect bounds (e.g., stubbed tests)
            outFile.writeBytes(bytes)
            return if (outFile.exists() && outFile.length() > 0L) Uri.fromFile(outFile).toString() else null
        }

        var sampleSize = 1
        val maxSide = max(bounds.outWidth, bounds.outHeight)
        while ((maxSide / sampleSize) > MAX_ALBUM_ART_PX * 2) {
            sampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) ?: return null
        return try {
            saveResizedJpeg(decoded, outFile)
        } finally {
            decoded.recycle()
        }
    }

    private fun saveResizedJpeg(source: Bitmap, outFile: File): String? {
        val maxSide = max(source.width, source.height)
        val scaled = if (maxSide > MAX_ALBUM_ART_PX) {
            val scale = MAX_ALBUM_ART_PX.toFloat() / maxSide.toFloat()
            val targetW = (source.width * scale).roundToInt().coerceAtLeast(1)
            val targetH = (source.height * scale).roundToInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(source, targetW, targetH, true)
        } else {
            source
        }
        return try {
            FileOutputStream(outFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, ALBUM_ART_JPEG_QUALITY, out)
            }
            if (outFile.exists() && outFile.length() > 0L) {
                Uri.fromFile(outFile).toString()
            } else {
                null
            }
        } finally {
            if (scaled !== source) {
                scaled.recycle()
            }
        }
    }

    private fun normalizeTag(raw: String, fallback: String): String {
        val trimmed = raw.trim()
        return if (trimmed.isBlank() || trimmed.equals("<unknown>", ignoreCase = true)) {
            fallback
        } else {
            trimmed
        }
    }
}

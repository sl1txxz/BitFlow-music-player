package com.example.data.sync

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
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

class DeviceMusicScanner(private val context: Context) {

    companion object {
        const val SOURCE_MEDIA_STORE = "MEDIA_STORE"
        const val SOURCE_SAF = "SAF"

        fun requiredAudioPermission(): String {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_AUDIO
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }
        }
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
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                add(MediaStore.Audio.Media.ALBUM_ARTIST)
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
            val albumArtistIdx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ARTIST)
            } else -1
            val relPathIdx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
            } else -1

            while (cursor.moveToNext()) {
                if (idIdx < 0) continue
                val id = cursor.getLong(idIdx)
                val contentUri = ContentUris.withAppendedId(collectionUri, id)
                val displayName = if (displayNameIdx >= 0) cursor.getString(displayNameIdx).orEmpty() else ""
                val rawTitle = if (titleIdx >= 0) cursor.getString(titleIdx).orEmpty() else ""
                val title = rawTitle.ifBlank { displayName.substringBeforeLast('.').ifBlank { "Untitled Track" } }
                val rawArtist = if (artistIdx >= 0) cursor.getString(artistIdx).orEmpty() else ""
                val artist = normalizeTag(rawArtist, "Unknown Artist")
                val rawAlbum = if (albumIdx >= 0) cursor.getString(albumIdx).orEmpty() else ""
                val album = normalizeTag(rawAlbum, "Unknown Album")
                val albumId = if (albumIdIdx >= 0) cursor.getLong(albumIdIdx) else 0L
                val rawAlbumArtist = if (albumArtistIdx >= 0) cursor.getString(albumArtistIdx).orEmpty() else ""
                val albumArtist = normalizeTag(rawAlbumArtist, "")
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

                val verifiedArtUri = albumArtCache.getOrPut(albumId) {
                    probeAlbumArt(albumId, contentUri)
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
            val artBytes = retriever.embeddedPicture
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
            artFile.writeBytes(bytes)
            Uri.fromFile(artFile).toString()
        } catch (_: Exception) {
            null
        }
    }

    private fun probeAlbumArt(albumId: Long, songUri: Uri): String? {
        val cacheDir = File(context.filesDir, "album_art_cache").apply { mkdirs() }
        val cachedFile = File(cacheDir, "album_${albumId}.jpg")
        if (albumId > 0L && cachedFile.exists() && cachedFile.length() > 0L) {
            return Uri.fromFile(cachedFile).toString()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val bitmap = context.contentResolver.loadThumbnail(songUri, Size(512, 512), null)
                FileOutputStream(cachedFile).use { out ->
                    bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, out)
                }
                bitmap.recycle()
                if (cachedFile.exists() && cachedFile.length() > 0L) {
                    return Uri.fromFile(cachedFile).toString()
                }
            } catch (_: Throwable) {
                // Fall back to albumart URI or embedded metadata probe below
            }
        }

        if (albumId > 0L) {
            val albumArtUri = ContentUris.withAppendedId(
                "content://media/external/audio/albumart".toUri(),
                albumId
            )
            val hasMediaStoreArt = try {
                context.contentResolver.openAssetFileDescriptor(albumArtUri, "r")?.use { fd ->
                    fd.length != 0L
                } ?: false
            } catch (_: Throwable) {
                false
            }
            if (hasMediaStoreArt) {
                return albumArtUri.toString()
            }
        }

        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, songUri)
            val embedded = retriever.embeddedPicture
            if (embedded != null && embedded.isNotEmpty()) {
                cachedFile.writeBytes(embedded)
                Uri.fromFile(cachedFile).toString()
            } else {
                null
            }
        } catch (_: Throwable) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Throwable) {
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

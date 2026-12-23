package com.example.data.lyrics

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.example.data.local.LyricsEntity
import com.example.data.local.SongEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets
import java.util.Locale

data class LocalLyricsResult(
    val plainLyrics: String,
    val syncedLrc: String?,
    val sourceName: String
)

data class LrcExportSummary(
    val exported: Int,
    val failed: Int,
    val skippedNoSynced: Int
)

/**
 * Handles reading embedded audio lyrics tags (ID3v2 USLT, FLAC Vorbis LYRICS, MP4 ©lyr),
 * reading matching `.lrc` sidecar files from a user-selected SAF folder, and exporting
 * `.lrc` files back into that remembered SAF folder using zero broad storage permissions.
 */
object LocalLyricsReader {

    private val INVALID_FILENAME_CHARS = Regex("""[\\/:*?"<>|]+""")
    private val AUDIO_EXT = Regex("""\.[^.]+$""")

    fun sanitizeFileName(raw: String): String {
        return raw.replace(INVALID_FILENAME_CHARS, "_")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .trimEnd('.')
            .take(120)
            .ifBlank { "track" }
    }

    fun buildLrcFileName(title: String, artist: String): String {
        val cleanArtist = artist.trim().takeUnless {
            it.isBlank() || it.equals("<unknown>", ignoreCase = true) || it.equals("unknown artist", ignoreCase = true)
        }
        val base = if (cleanArtist != null) "$cleanArtist - ${title.trim()}" else title.trim()
        return "${sanitizeFileName(base)}.lrc"
    }

    fun formatSyncedLrc(content: LyricsContent): String? {
        if (content.syncedLines.isEmpty()) return null
        return buildString {
            appendLine("[ti:${content.title}]")
            if (content.artist.isNotBlank()) appendLine("[ar:${content.artist}]")
            content.syncedLines.sortedBy { it.timeMs }.forEach { line ->
                val ms = line.timeMs.coerceAtLeast(0L)
                val minutes = ms / 60_000L
                val seconds = (ms % 60_000L) / 1000L
                val centis = (ms % 1000L) / 10L
                appendLine(String.format(Locale.US, "[%02d:%02d.%02d]%s", minutes, seconds, centis, line.text))
            }
        }.trimEnd()
    }

    fun formatEntityAsLrc(entity: LyricsEntity): String? {
        val synced = entity.syncedLrc?.trim()
        if (!synced.isNullOrEmpty() && parseLrc(synced).isNotEmpty()) {
            return synced
        }
        return null
    }

    suspend fun findLocalLyricsForSong(
        context: Context,
        song: SongEntity,
        lrcFolderUri: String?
    ): LocalLyricsResult? = withContext(Dispatchers.IO) {
        // 1. Check matching .lrc file inside the user's selected SAF folder
        if (!lrcFolderUri.isNullOrBlank()) {
            readSidecarLrcFromFolder(context, song, lrcFolderUri)?.let { return@withContext it }
        }
        // 2. Check embedded lyrics metadata directly inside the audio file
        readEmbeddedLyricsFromAudio(context, song.uri)?.let { return@withContext it }
        null
    }

    suspend fun readSidecarLrcFromFolder(
        context: Context,
        song: SongEntity,
        lrcFolderUri: String
    ): LocalLyricsResult? = withContext(Dispatchers.IO) {
        runCatching {
            val treeUri = Uri.parse(lrcFolderUri)
            val root = DocumentFile.fromTreeUri(context, treeUri) ?: return@withContext null
            if (!root.exists() || !root.canRead()) return@withContext null

            val candidateNames = linkedSetOf<String>().apply {
                val baseDisplay = song.displayName.replace(AUDIO_EXT, "").trim()
                if (baseDisplay.isNotEmpty()) add("${sanitizeFileName(baseDisplay)}.lrc")
                add(buildLrcFileName(song.title, song.artist))
                add("${sanitizeFileName(song.title)}.lrc")
            }.map { it.lowercase(Locale.ROOT) }.toSet()

            val match = root.listFiles().firstOrNull { doc ->
                val name = doc.name?.lowercase(Locale.ROOT) ?: return@firstOrNull false
                doc.isFile && name in candidateNames
            } ?: return@withContext null

            val rawText = context.contentResolver.openInputStream(match.uri)?.bufferedReader(StandardCharsets.UTF_8)?.use {
                it.readText()
            }?.trim().orEmpty()
            if (rawText.isEmpty()) return@withContext null

            val parsed = parseLrc(rawText)
            if (parsed.isNotEmpty()) {
                LocalLyricsResult(
                    plainLyrics = parsed.joinToString("\n") { it.text },
                    syncedLrc = rawText,
                    sourceName = "Local .lrc"
                )
            } else {
                LocalLyricsResult(
                    plainLyrics = rawText,
                    syncedLrc = null,
                    sourceName = "Local .lrc"
                )
            }
        }.getOrNull()
    }

    suspend fun exportLyricsToFolder(
        context: Context,
        treeUriString: String,
        entities: List<LyricsEntity>,
        overwriteExisting: Boolean = true
    ): LrcExportSummary = withContext(Dispatchers.IO) {
        val treeUri = Uri.parse(treeUriString)
        val root = DocumentFile.fromTreeUri(context, treeUri)
            ?: return@withContext LrcExportSummary(exported = 0, failed = entities.size, skippedNoSynced = 0)
        if (!root.exists() || !root.canWrite()) {
            return@withContext LrcExportSummary(exported = 0, failed = entities.size, skippedNoSynced = 0)
        }

        val existingByName = root.listFiles()
            .filter { it.isFile && !it.name.isNullOrBlank() }
            .associateBy { it.name!!.lowercase(Locale.ROOT) }
            .toMutableMap()

        var exported = 0
        var failed = 0
        var skippedNoSynced = 0

        for (entity in entities) {
            val lrcBody = formatEntityAsLrc(entity)
            if (lrcBody == null) {
                skippedNoSynced++
                continue
            }
            val fileName = buildLrcFileName(entity.title, entity.artist)
            val key = fileName.lowercase(Locale.ROOT)
            val ok = runCatching {
                val existing = existingByName[key]
                val targetDoc = if (existing != null) {
                    if (!overwriteExisting) return@runCatching true
                    existing
                } else {
                    root.createFile("application/octet-stream", fileName)
                        ?.also { existingByName[key] = it }
                        ?: return@runCatching false
                }
                context.contentResolver.openOutputStream(targetDoc.uri, "wt")?.use { out ->
                    out.write(lrcBody.toByteArray(StandardCharsets.UTF_8))
                } != null
            }.getOrDefault(false)

            if (ok) exported++ else failed++
        }
        LrcExportSummary(exported = exported, failed = failed, skippedNoSynced = skippedNoSynced)
    }

    suspend fun readEmbeddedLyricsFromAudio(
        context: Context,
        uriString: String
    ): LocalLyricsResult? = withContext(Dispatchers.IO) {
        runCatching {
            val uri = Uri.parse(uriString)
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val buffered = BufferedInputStream(stream, 16 * 1024)
                buffered.mark(16)
                val magic = ByteArray(12)
                val read = readFully(buffered, magic)
                buffered.reset()
                if (read < 4) return@use null

                val rawText = when {
                    magic[0] == 'I'.code.toByte() && magic[1] == 'D'.code.toByte() && magic[2] == '3'.code.toByte() ->
                        parseId3v2Lyrics(buffered)
                    magic[0] == 'f'.code.toByte() && magic[1] == 'L'.code.toByte() &&
                        magic[2] == 'a'.code.toByte() && magic[3] == 'C'.code.toByte() ->
                        parseFlacVorbisLyrics(buffered)
                    read >= 8 && magic[4] == 'f'.code.toByte() && magic[5] == 't'.code.toByte() &&
                        magic[6] == 'y'.code.toByte() && magic[7] == 'p'.code.toByte() ->
                        parseMp4Lyrics(buffered)
                    else -> null
                }?.trim().orEmpty()

                if (rawText.isEmpty()) return@use null
                val parsed = parseLrc(rawText)
                if (parsed.isNotEmpty()) {
                    LocalLyricsResult(
                        plainLyrics = parsed.joinToString("\n") { it.text },
                        syncedLrc = rawText,
                        sourceName = "Embedded Lyrics"
                    )
                } else {
                    LocalLyricsResult(
                        plainLyrics = rawText,
                        syncedLrc = null,
                        sourceName = "Embedded Lyrics"
                    )
                }
            }
        }.getOrNull()
    }

    private fun parseId3v2Lyrics(input: InputStream): String? {
        val header = ByteArray(10)
        if (readFully(input, header) < 10) return null
        val versionMajor = header[3].toInt() and 0xFF
        val flags = header[5].toInt() and 0xFF
        val tagSize = readSyncSafeInt(header, 6)
        if (tagSize <= 0 || tagSize > 2 * 1024 * 1024) return null

        val tagData = ByteArray(tagSize)
        val actualRead = readFully(input, tagData)
        if (actualRead < 10) return null

        var offset = 0
        if ((flags and 0x40) != 0 && actualRead >= 4) {
            val extSize = if (versionMajor == 4) readSyncSafeInt(tagData, 0) else readBigEndianInt(tagData, 0)
            offset += extSize.coerceAtLeast(0)
        }

        while (offset + 10 <= actualRead) {
            val frameId = String(tagData, offset, 4, StandardCharsets.ISO_8859_1)
            if (frameId.all { it == '\u0000' }) break
            val frameSize = if (versionMajor == 4) {
                readSyncSafeInt(tagData, offset + 4)
            } else {
                readBigEndianInt(tagData, offset + 4)
            }
            if (frameSize <= 0 || offset + 10 + frameSize > actualRead) break
            val payloadStart = offset + 10
            if (frameId == "USLT") {
                val text = decodeUsltPayload(tagData, payloadStart, frameSize)
                if (!text.isNullOrBlank()) return text
            }
            offset += 10 + frameSize
        }
        return null
    }

    private fun decodeUsltPayload(data: ByteArray, start: Int, size: Int): String? {
        if (size <= 4) return null
        val encoding = data[start].toInt() and 0xFF
        val charset: Charset = when (encoding) {
            1 -> StandardCharsets.UTF_16
            2 -> StandardCharsets.UTF_16BE
            3 -> StandardCharsets.UTF_8
            else -> StandardCharsets.ISO_8859_1
        }
        val bodyStart = start + 4 // encoding byte + 3-byte language code
        val bodyEnd = start + size
        var descEnd = bodyStart
        if (encoding == 1 || encoding == 2) {
            while (descEnd + 1 < bodyEnd) {
                if (data[descEnd] == 0.toByte() && data[descEnd + 1] == 0.toByte()) {
                    descEnd += 2
                    break
                }
                descEnd += 2
            }
        } else {
            while (descEnd < bodyEnd) {
                if (data[descEnd] == 0.toByte()) {
                    descEnd += 1
                    break
                }
                descEnd += 1
            }
        }
        if (descEnd >= bodyEnd) return null
        return String(data, descEnd, bodyEnd - descEnd, charset)
            .replace("\u0000", "")
            .trim()
            .takeIf { it.isNotEmpty() }
    }

    private fun parseFlacVorbisLyrics(input: InputStream): String? {
        val sig = ByteArray(4)
        if (readFully(input, sig) < 4) return null
        var isLast = false
        var guard = 0
        while (!isLast && guard < 32) {
            guard++
            val hdr = ByteArray(4)
            if (readFully(input, hdr) < 4) return null
            isLast = (hdr[0].toInt() and 0x80) != 0
            val blockType = hdr[0].toInt() and 0x7F
            val length = ((hdr[1].toInt() and 0xFF) shl 16) or
                ((hdr[2].toInt() and 0xFF) shl 8) or
                (hdr[3].toInt() and 0xFF)
            if (length < 0 || length > 2 * 1024 * 1024) return null
            if (blockType == 4) { // VORBIS_COMMENT
                val block = ByteArray(length)
                if (readFully(input, block) < length) return null
                var pos = 0
                if (pos + 4 > block.size) return null
                val vendorLen = readLittleEndianInt(block, pos)
                pos += 4 + vendorLen.coerceAtLeast(0)
                if (pos + 4 > block.size) return null
                val count = readLittleEndianInt(block, pos)
                pos += 4
                for (i in 0 until count.coerceIn(0, 512)) {
                    if (pos + 4 > block.size) break
                    val len = readLittleEndianInt(block, pos)
                    pos += 4
                    if (len <= 0 || pos + len > block.size) break
                    val entry = String(block, pos, len, StandardCharsets.UTF_8)
                    pos += len
                    val eqIdx = entry.indexOf('=')
                    if (eqIdx > 0) {
                        val key = entry.substring(0, eqIdx).uppercase(Locale.ROOT)
                        if (key == "LYRICS" || key == "UNSYNCEDLYRICS" || key == "SYNCEDLYRICS") {
                            val value = entry.substring(eqIdx + 1).trim()
                            if (value.isNotEmpty()) return value
                        }
                    }
                }
                return null
            } else {
                skipBytes(input, length.toLong())
            }
        }
        return null
    }

    private fun parseMp4Lyrics(input: InputStream): String? {
        val data = readUpTo(input, 512 * 1024)
        val needle = byteArrayOf(0xA9.toByte(), 'l'.code.toByte(), 'y'.code.toByte(), 'r'.code.toByte())
        val idx = indexOfBytes(data, needle)
        if (idx < 0) return null
        val searchEnd = (idx + 64).coerceAtMost(data.size - 8)
        var dataAtomIdx = -1
        for (i in idx + 4 until searchEnd) {
            if (data[i] == 'd'.code.toByte() && data[i + 1] == 'a'.code.toByte() &&
                data[i + 2] == 't'.code.toByte() && data[i + 3] == 'a'.code.toByte()
            ) {
                dataAtomIdx = i - 4
                break
            }
        }
        if (dataAtomIdx < 0 || dataAtomIdx + 16 > data.size) return null
        val atomSize = readBigEndianInt(data, dataAtomIdx)
        val textStart = dataAtomIdx + 16
        val textEnd = (dataAtomIdx + atomSize).coerceAtMost(data.size)
        if (atomSize <= 16 || textEnd <= textStart) return null
        return String(data, textStart, textEnd - textStart, StandardCharsets.UTF_8)
            .trim()
            .takeIf { it.isNotEmpty() }
    }

    private fun readSyncSafeInt(data: ByteArray, offset: Int): Int {
        return ((data[offset].toInt() and 0x7F) shl 21) or
            ((data[offset + 1].toInt() and 0x7F) shl 14) or
            ((data[offset + 2].toInt() and 0x7F) shl 7) or
            (data[offset + 3].toInt() and 0x7F)
    }

    private fun readBigEndianInt(data: ByteArray, offset: Int): Int {
        return ((data[offset].toInt() and 0xFF) shl 24) or
            ((data[offset + 1].toInt() and 0xFF) shl 16) or
            ((data[offset + 2].toInt() and 0xFF) shl 8) or
            (data[offset + 3].toInt() and 0xFF)
    }

    private fun readLittleEndianInt(data: ByteArray, offset: Int): Int {
        return (data[offset].toInt() and 0xFF) or
            ((data[offset + 1].toInt() and 0xFF) shl 8) or
            ((data[offset + 2].toInt() and 0xFF) shl 16) or
            ((data[offset + 3].toInt() and 0xFF) shl 24)
    }

    private fun indexOfBytes(haystack: ByteArray, needle: ByteArray): Int {
        if (needle.isEmpty() || haystack.size < needle.size) return -1
        outer@ for (i in 0..haystack.size - needle.size) {
            for (j in needle.indices) {
                if (haystack[i + j] != needle[j]) continue@outer
            }
            return i
        }
        return -1
    }

    private fun readFully(input: InputStream, target: ByteArray): Int {
        var total = 0
        while (total < target.size) {
            val n = input.read(target, total, target.size - total)
            if (n <= 0) break
            total += n
        }
        return total
    }

    private fun skipBytes(input: InputStream, count: Long) {
        var remaining = count
        while (remaining > 0L) {
            val skipped = input.skip(remaining)
            if (skipped <= 0L) {
                if (input.read() < 0) break
                remaining -= 1L
            } else {
                remaining -= skipped
            }
        }
    }

    private fun readUpTo(input: InputStream, maxBytes: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0
        while (total < maxBytes) {
            val read = input.read(buf, 0, minOf(buf.size, maxBytes - total))
            if (read <= 0) break
            out.write(buf, 0, read)
            total += read
        }
        return out.toByteArray()
    }
}

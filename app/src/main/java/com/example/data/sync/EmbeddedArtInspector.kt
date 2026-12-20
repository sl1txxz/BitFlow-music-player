package com.example.data.sync

import android.content.Context
import android.net.Uri
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.InputStream

internal enum class EmbeddedArtPresence {
    PRESENT,
    ABSENT,
    UNKNOWN
}

/**
 * Lightweight header-only inspector that checks whether common audio containers
 * (MP3/ID3v2, FLAC, M4A/MP4) contain an embedded artwork tag before invoking
 * [android.media.MediaMetadataRetriever.getEmbeddedPicture], which logs native
 * errors on artless files.
 */
internal object EmbeddedArtInspector {

    private const val MAX_ID3_FRAMES = 512
    private const val MAX_FLAC_BLOCKS = 64
    private const val MAX_MP4_BOXES = 256

    fun detect(context: Context, uri: Uri, filePath: String?): EmbeddedArtPresence {
        val stream = openBestStream(context, uri, filePath) ?: return EmbeddedArtPresence.UNKNOWN
        return try {
            BufferedInputStream(stream, 8192).use { input ->
                detectFromStream(input)
            }
        } catch (_: Throwable) {
            EmbeddedArtPresence.UNKNOWN
        }
    }

    internal fun detectFromBytes(bytes: ByteArray): EmbeddedArtPresence {
        return try {
            detectFromStream(bytes.inputStream())
        } catch (_: Throwable) {
            EmbeddedArtPresence.UNKNOWN
        }
    }

    internal fun detectFromStream(input: InputStream): EmbeddedArtPresence {
        if (!input.markSupported()) {
            return detectFromStream(BufferedInputStream(input, 8192))
        }
        input.mark(16)
        val header = ByteArray(12)
        val read = readUpTo(input, header, 0, header.size)
        if (read < 4) return EmbeddedArtPresence.UNKNOWN
        input.reset()

        // ID3v2 header (MP3, some AAC/WAV/AIFF files)
        if (header[0] == 'I'.code.toByte() &&
            header[1] == 'D'.code.toByte() &&
            header[2] == '3'.code.toByte()
        ) {
            return inspectId3v2(input)
        }

        // FLAC stream header
        if (header[0] == 'f'.code.toByte() &&
            header[1] == 'L'.code.toByte() &&
            header[2] == 'a'.code.toByte() &&
            header[3] == 'C'.code.toByte()
        ) {
            return inspectFlac(input)
        }

        // ISO BMFF / MP4 / M4A container
        if (read >= 8 &&
            header[4] == 'f'.code.toByte() &&
            header[5] == 't'.code.toByte() &&
            header[6] == 'y'.code.toByte() &&
            header[7] == 'p'.code.toByte()
        ) {
            return inspectMp4ForCovr(input)
        }

        // Raw MPEG audio sync word without an ID3v2 header cannot contain APIC/PIC cover art
        if ((header[0].toInt() and 0xFF) == 0xFF &&
            (header[1].toInt() and 0xE0) == 0xE0
        ) {
            return EmbeddedArtPresence.ABSENT
        }

        return EmbeddedArtPresence.UNKNOWN
    }

    private fun inspectId3v2(input: InputStream): EmbeddedArtPresence {
        val header = ByteArray(10)
        if (!readFully(input, header, 0, 10)) return EmbeddedArtPresence.UNKNOWN

        val majorVersion = header[3].toInt() and 0xFF
        if (majorVersion !in 2..4) return EmbeddedArtPresence.UNKNOWN

        val flags = header[5].toInt() and 0xFF
        val tagSize = readSynchsafeInt(header, 6)
        if (tagSize <= 0) return EmbeddedArtPresence.ABSENT

        var remaining = tagSize.toLong()

        // Skip optional extended header for v2.3 / v2.4
        if (majorVersion >= 3 && (flags and 0x40) != 0) {
            val extBuf = ByteArray(4)
            if (remaining < 4 || !readFully(input, extBuf, 0, 4)) return EmbeddedArtPresence.UNKNOWN
            remaining -= 4
            val extSize = if (majorVersion == 4) {
                (readSynchsafeInt(extBuf, 0) - 4).coerceAtLeast(0)
            } else {
                readBigEndianInt(extBuf, 0)
            }
            if (extSize < 0 || extSize > remaining) return EmbeddedArtPresence.UNKNOWN
            if (!skipFully(input, extSize.toLong())) return EmbeddedArtPresence.UNKNOWN
            remaining -= extSize
        }

        var framesSeen = 0
        val frameHeaderSize = if (majorVersion == 2) 6 else 10
        val frameHeader = ByteArray(frameHeaderSize)

        while (remaining >= frameHeaderSize && framesSeen < MAX_ID3_FRAMES) {
            if (!readFully(input, frameHeader, 0, frameHeaderSize)) {
                return EmbeddedArtPresence.UNKNOWN
            }
            remaining -= frameHeaderSize
            framesSeen++

            // Padding bytes mark the end of active ID3 frames
            if (frameHeader[0] == 0.toByte()) {
                return EmbeddedArtPresence.ABSENT
            }

            if (majorVersion == 2) {
                val frameId = String(frameHeader, 0, 3, Charsets.ISO_8859_1)
                if (frameId == "PIC") return EmbeddedArtPresence.PRESENT
                val frameSize = readBigEndianUInt24(frameHeader, 3).toLong()
                if (frameSize < 0 || frameSize > remaining) return EmbeddedArtPresence.UNKNOWN
                if (!skipFully(input, frameSize)) return EmbeddedArtPresence.UNKNOWN
                remaining -= frameSize
            } else {
                val frameId = String(frameHeader, 0, 4, Charsets.ISO_8859_1)
                if (frameId == "APIC") return EmbeddedArtPresence.PRESENT
                val frameSize = if (majorVersion == 4) {
                    readSynchsafeInt(frameHeader, 4).toLong()
                } else {
                    readBigEndianUInt32(frameHeader, 4)
                }
                if (frameSize < 0 || frameSize > remaining) return EmbeddedArtPresence.UNKNOWN
                if (!skipFully(input, frameSize)) return EmbeddedArtPresence.UNKNOWN
                remaining -= frameSize
            }
        }

        return if (framesSeen >= MAX_ID3_FRAMES) {
            EmbeddedArtPresence.UNKNOWN
        } else {
            EmbeddedArtPresence.ABSENT
        }
    }

    private fun inspectFlac(input: InputStream): EmbeddedArtPresence {
        val marker = ByteArray(4)
        if (!readFully(input, marker, 0, 4)) return EmbeddedArtPresence.UNKNOWN

        val blockHeader = ByteArray(4)
        var blocksSeen = 0
        while (blocksSeen < MAX_FLAC_BLOCKS) {
            if (!readFully(input, blockHeader, 0, 4)) return EmbeddedArtPresence.UNKNOWN
            blocksSeen++

            val firstByte = blockHeader[0].toInt() and 0xFF
            val isLast = (firstByte and 0x80) != 0
            val blockType = firstByte and 0x7F
            val length = readBigEndianUInt24(blockHeader, 1).toLong()

            if (blockType == 6) {
                return EmbeddedArtPresence.PRESENT
            }
            if (isLast) {
                return EmbeddedArtPresence.ABSENT
            }
            if (length < 0 || !skipFully(input, length)) {
                return EmbeddedArtPresence.UNKNOWN
            }
        }
        return EmbeddedArtPresence.UNKNOWN
    }

    private fun inspectMp4ForCovr(input: InputStream): EmbeddedArtPresence {
        var seenMoov = false
        var boxesSeen = 0
        val header = ByteArray(8)
        while (boxesSeen < MAX_MP4_BOXES) {
            val read = readUpTo(input, header, 0, 8)
            if (read == 0) {
                return if (seenMoov) EmbeddedArtPresence.ABSENT else EmbeddedArtPresence.UNKNOWN
            }
            if (read < 8) return EmbeddedArtPresence.UNKNOWN
            boxesSeen++

            val boxType = String(header, 4, 4, Charsets.ISO_8859_1)
            val payloadSize = readMp4PayloadSize(input, header) ?: return EmbeddedArtPresence.UNKNOWN
            if (payloadSize < 0L) return EmbeddedArtPresence.UNKNOWN

            if (boxType == "moov") {
                seenMoov = true
                return searchMp4Container(input, payloadSize, listOf("udta", "meta", "ilst", "covr"))
            }
            if (!skipFully(input, payloadSize)) {
                return EmbeddedArtPresence.UNKNOWN
            }
        }
        return EmbeddedArtPresence.UNKNOWN
    }

    private fun searchMp4Container(
        input: InputStream,
        containerBytes: Long,
        targetPath: List<String>
    ): EmbeddedArtPresence {
        if (targetPath.isEmpty()) return EmbeddedArtPresence.PRESENT
        val wanted = targetPath.first()
        val remainingPath = targetPath.drop(1)
        var remaining = containerBytes
        val header = ByteArray(8)
        var boxesSeen = 0

        while (remaining >= 8 && boxesSeen < MAX_MP4_BOXES) {
            if (!readFully(input, header, 0, 8)) return EmbeddedArtPresence.UNKNOWN
            boxesSeen++

            val size32 = readBigEndianUInt32(header, 0)
            val boxType = String(header, 4, 4, Charsets.ISO_8859_1)
            val headerSize: Long
            val payloadSize: Long
            when (size32) {
                0L -> {
                    headerSize = 8L
                    payloadSize = remaining - 8L
                }
                1L -> {
                    if (remaining < 16L) return EmbeddedArtPresence.UNKNOWN
                    val ext = ByteArray(8)
                    if (!readFully(input, ext, 0, 8)) return EmbeddedArtPresence.UNKNOWN
                    val size64 = readBigEndianLong(ext, 0)
                    if (size64 < 16L) return EmbeddedArtPresence.UNKNOWN
                    headerSize = 16L
                    payloadSize = size64 - 16L
                }
                else -> {
                    if (size32 < 8L) return EmbeddedArtPresence.UNKNOWN
                    headerSize = 8L
                    payloadSize = size32 - 8L
                }
            }
            remaining -= headerSize
            if (payloadSize < 0L || payloadSize > remaining) return EmbeddedArtPresence.UNKNOWN

            if (boxType == wanted) {
                if (remainingPath.isEmpty()) {
                    return EmbeddedArtPresence.PRESENT
                }
                // ISO BMFF 'meta' is a FullBox with a 4-byte version+flags prefix
                val childPayload = if (boxType == "meta") {
                    if (payloadSize < 4L) return EmbeddedArtPresence.UNKNOWN
                    val vf = ByteArray(4)
                    if (!readFully(input, vf, 0, 4)) return EmbeddedArtPresence.UNKNOWN
                    payloadSize - 4L
                } else {
                    payloadSize
                }
                return searchMp4Container(input, childPayload, remainingPath)
            }

            if (!skipFully(input, payloadSize)) return EmbeddedArtPresence.UNKNOWN
            remaining -= payloadSize
        }

        return if (boxesSeen >= MAX_MP4_BOXES) {
            EmbeddedArtPresence.UNKNOWN
        } else {
            EmbeddedArtPresence.ABSENT
        }
    }

    private fun readMp4PayloadSize(input: InputStream, header: ByteArray): Long? {
        return when (val size32 = readBigEndianUInt32(header, 0)) {
            0L -> -1L // Extends to EOF; caller cannot skip safely
            1L -> {
                val ext = ByteArray(8)
                if (!readFully(input, ext, 0, 8)) return null
                val size64 = readBigEndianLong(ext, 0)
                if (size64 < 16L) null else size64 - 16L
            }
            else -> if (size32 < 8L) null else size32 - 8L
        }
    }

    private fun openBestStream(context: Context, uri: Uri, filePath: String?): InputStream? {
        if (!filePath.isNullOrBlank()) {
            val file = File(filePath)
            if (file.exists() && file.canRead()) {
                return runCatching { FileInputStream(file) }.getOrNull()
            }
        }
        return runCatching { context.contentResolver.openInputStream(uri) }.getOrNull()
    }

    private fun readUpTo(input: InputStream, buffer: ByteArray, offset: Int, length: Int): Int {
        var total = 0
        while (total < length) {
            val n = input.read(buffer, offset + total, length - total)
            if (n <= 0) break
            total += n
        }
        return total
    }

    private fun readFully(input: InputStream, buffer: ByteArray, offset: Int, length: Int): Boolean {
        return readUpTo(input, buffer, offset, length) == length
    }

    private fun skipFully(input: InputStream, count: Long): Boolean {
        var remaining = count
        var zeroSkips = 0
        while (remaining > 0L) {
            val skipped = input.skip(remaining)
            if (skipped > 0L) {
                remaining -= skipped
                zeroSkips = 0
            } else {
                // InputStream.skip may return 0 even when bytes remain; verify with single read
                if (input.read() < 0) return false
                remaining -= 1L
                zeroSkips++
                if (zeroSkips > 8192) return false
            }
        }
        return true
    }

    private fun readSynchsafeInt(b: ByteArray, offset: Int): Int {
        return ((b[offset].toInt() and 0x7F) shl 21) or
            ((b[offset + 1].toInt() and 0x7F) shl 14) or
            ((b[offset + 2].toInt() and 0x7F) shl 7) or
            (b[offset + 3].toInt() and 0x7F)
    }

    private fun readBigEndianUInt24(b: ByteArray, offset: Int): Int {
        return ((b[offset].toInt() and 0xFF) shl 16) or
            ((b[offset + 1].toInt() and 0xFF) shl 8) or
            (b[offset + 2].toInt() and 0xFF)
    }

    private fun readBigEndianInt(b: ByteArray, offset: Int): Int {
        return ((b[offset].toInt() and 0xFF) shl 24) or
            ((b[offset + 1].toInt() and 0xFF) shl 16) or
            ((b[offset + 2].toInt() and 0xFF) shl 8) or
            (b[offset + 3].toInt() and 0xFF)
    }

    private fun readBigEndianUInt32(b: ByteArray, offset: Int): Long {
        return readBigEndianInt(b, offset).toLong() and 0xFFFFFFFFL
    }

    private fun readBigEndianLong(b: ByteArray, offset: Int): Long {
        return ((b[offset].toLong() and 0xFFL) shl 56) or
            ((b[offset + 1].toLong() and 0xFFL) shl 48) or
            ((b[offset + 2].toLong() and 0xFFL) shl 40) or
            ((b[offset + 3].toLong() and 0xFFL) shl 32) or
            ((b[offset + 4].toLong() and 0xFFL) shl 24) or
            ((b[offset + 5].toLong() and 0xFFL) shl 16) or
            ((b[offset + 6].toLong() and 0xFFL) shl 8) or
            (b[offset + 7].toLong() and 0xFFL)
    }
}

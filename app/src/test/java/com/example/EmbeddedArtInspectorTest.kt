package com.example

import com.example.data.sync.EmbeddedArtInspector
import com.example.data.sync.EmbeddedArtPresence
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayOutputStream

class EmbeddedArtInspectorTest {

    @Test
    fun `detects ID3v2_3 APIC as PRESENT`() {
        val bytes = buildId3v2(version = 3, frames = listOf("TIT2" to "Song".toByteArray(), "APIC" to byteArrayOf(1, 2, 3)))
        assertEquals(EmbeddedArtPresence.PRESENT, EmbeddedArtInspector.detectFromBytes(bytes))
    }

    @Test
    fun `detects ID3v2_3 without APIC as ABSENT`() {
        val bytes = buildId3v2(version = 3, frames = listOf("TIT2" to "Song".toByteArray(), "TPE1" to "Artist".toByteArray()))
        assertEquals(EmbeddedArtPresence.ABSENT, EmbeddedArtInspector.detectFromBytes(bytes))
    }

    @Test
    fun `detects ID3v2_4 APIC as PRESENT and skips extended header`() {
        val bytes = buildId3v2(
            version = 4,
            extendedHeader = true,
            frames = listOf("TIT2" to "Track".toByteArray(), "APIC" to ByteArray(200))
        )
        assertEquals(EmbeddedArtPresence.PRESENT, EmbeddedArtInspector.detectFromBytes(bytes))
    }

    @Test
    fun `detects ID3v2_2 PIC as PRESENT and without PIC as ABSENT`() {
        val withPic = buildId3v22(frames = listOf("TT2" to "Track".toByteArray(), "PIC" to ByteArray(10)))
        val withoutPic = buildId3v22(frames = listOf("TT2" to "Track".toByteArray(), "TP1" to "Artist".toByteArray()))
        assertEquals(EmbeddedArtPresence.PRESENT, EmbeddedArtInspector.detectFromBytes(withPic))
        assertEquals(EmbeddedArtPresence.ABSENT, EmbeddedArtInspector.detectFromBytes(withoutPic))
    }

    @Test
    fun `detects FLAC PICTURE block as PRESENT and missing as ABSENT`() {
        val withPicture = buildFlac(blocks = listOf(0 to ByteArray(34), 6 to ByteArray(16)))
        val withoutPicture = buildFlac(blocks = listOf(0 to ByteArray(34), 4 to ByteArray(12)))
        assertEquals(EmbeddedArtPresence.PRESENT, EmbeddedArtInspector.detectFromBytes(withPicture))
        assertEquals(EmbeddedArtPresence.ABSENT, EmbeddedArtInspector.detectFromBytes(withoutPicture))
    }

    @Test
    fun `detects raw MPEG sync header without ID3 as ABSENT`() {
        val rawMp3 = byteArrayOf(0xFF.toByte(), 0xFB.toByte(), 0x90.toByte(), 0x64.toByte(), 0, 0, 0, 0)
        assertEquals(EmbeddedArtPresence.ABSENT, EmbeddedArtInspector.detectFromBytes(rawMp3))
    }

    @Test
    fun `detects MP4 covr atom inside moov udta meta ilst`() {
        val covr = mp4Box("covr", ByteArray(8))
        val name = mp4Box("©nam", ByteArray(6))
        val ilstWithCovr = mp4Box("ilst", name + covr)
        val ilstWithoutCovr = mp4Box("ilst", name)

        val m4aWithCovr = mp4Box("ftyp", ByteArray(8)) +
            mp4Box("moov", mp4Box("udta", mp4FullBox("meta", ilstWithCovr)))
        val m4aWithoutCovr = mp4Box("ftyp", ByteArray(8)) +
            mp4Box("moov", mp4Box("udta", mp4FullBox("meta", ilstWithoutCovr)))

        assertEquals(EmbeddedArtPresence.PRESENT, EmbeddedArtInspector.detectFromBytes(m4aWithCovr))
        assertEquals(EmbeddedArtPresence.ABSENT, EmbeddedArtInspector.detectFromBytes(m4aWithoutCovr))
    }

    private fun buildId3v2(
        version: Int,
        extendedHeader: Boolean = false,
        frames: List<Pair<String, ByteArray>>
    ): ByteArray {
        val body = ByteArrayOutputStream()
        if (extendedHeader) {
            // v2.4 synchsafe extended header size = 6 (4-byte size + 2 extra bytes)
            body.write(synchsafe(6))
            body.write(byteArrayOf(1, 0))
        }
        for ((id, payload) in frames) {
            body.write(id.toByteArray(Charsets.ISO_8859_1))
            body.write(if (version == 4) synchsafe(payload.size) else bigEndianInt(payload.size))
            body.write(byteArrayOf(0, 0))
            body.write(payload)
        }
        // Padding
        body.write(ByteArray(8))

        val bodyBytes = body.toByteArray()
        val out = ByteArrayOutputStream()
        out.write("ID3".toByteArray(Charsets.ISO_8859_1))
        out.write(version)
        out.write(0)
        out.write(if (extendedHeader) 0x40 else 0)
        out.write(synchsafe(bodyBytes.size))
        out.write(bodyBytes)
        return out.toByteArray()
    }

    private fun buildId3v22(frames: List<Pair<String, ByteArray>>): ByteArray {
        val body = ByteArrayOutputStream()
        for ((id, payload) in frames) {
            body.write(id.toByteArray(Charsets.ISO_8859_1))
            body.write(byteArrayOf((payload.size shr 16).toByte(), (payload.size shr 8).toByte(), payload.size.toByte()))
            body.write(payload)
        }
        val bodyBytes = body.toByteArray()
        val out = ByteArrayOutputStream()
        out.write("ID3".toByteArray(Charsets.ISO_8859_1))
        out.write(2)
        out.write(0)
        out.write(0)
        out.write(synchsafe(bodyBytes.size))
        out.write(bodyBytes)
        return out.toByteArray()
    }

    private fun buildFlac(blocks: List<Pair<Int, ByteArray>>): ByteArray {
        val out = ByteArrayOutputStream()
        out.write("fLaC".toByteArray(Charsets.ISO_8859_1))
        blocks.forEachIndexed { index, (type, payload) ->
            val isLast = index == blocks.lastIndex
            val first = (if (isLast) 0x80 else 0) or (type and 0x7F)
            out.write(first)
            out.write((payload.size shr 16) and 0xFF)
            out.write((payload.size shr 8) and 0xFF)
            out.write(payload.size and 0xFF)
            out.write(payload)
        }
        return out.toByteArray()
    }

    private fun mp4Box(type: String, payload: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(bigEndianInt(8 + payload.size))
        out.write(type.toByteArray(Charsets.ISO_8859_1))
        out.write(payload)
        return out.toByteArray()
    }

    private fun mp4FullBox(type: String, payload: ByteArray): ByteArray {
        return mp4Box(type, ByteArray(4) + payload)
    }

    private fun synchsafe(value: Int): ByteArray {
        return byteArrayOf(
            ((value shr 21) and 0x7F).toByte(),
            ((value shr 14) and 0x7F).toByte(),
            ((value shr 7) and 0x7F).toByte(),
            (value and 0x7F).toByte()
        )
    }

    private fun bigEndianInt(value: Int): ByteArray {
        return byteArrayOf(
            ((value shr 24) and 0xFF).toByte(),
            ((value shr 16) and 0xFF).toByte(),
            ((value shr 8) and 0xFF).toByte(),
            (value and 0xFF).toByte()
        )
    }
}

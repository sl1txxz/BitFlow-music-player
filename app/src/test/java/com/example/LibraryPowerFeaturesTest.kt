package com.example

import com.example.data.audio.WaveformRepository
import com.example.data.local.SongEntity
import com.example.data.lyrics.LocalLyricsReader
import com.example.data.lyrics.LyricsContent
import com.example.data.lyrics.SyncedLyricLine
import com.example.data.preferences.NowPlayingLookSettings
import com.example.data.preferences.NowPlayingSeekBarStyle
import com.example.data.preferences.SettingsBackupCodec
import com.example.data.preferences.UserPreferences
import com.example.data.smart.M3uPlaylistParser
import com.example.data.smart.SmartPlaylistCodec
import com.example.data.smart.SmartPlaylistDefinition
import com.example.data.smart.SmartPlaylistEvaluator
import com.example.data.smart.SmartPlaylistOperator
import com.example.data.smart.SmartPlaylistRule
import com.example.data.smart.SmartPlaylistRuleField
import com.example.data.smart.SmartPlaylistSortField
import com.example.ui.theme.NowPlayingLook
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LibraryPowerFeaturesTest {

    private fun sampleSongs(): List<SongEntity> {
        val nowSec = System.currentTimeMillis() / 1000L
        return listOf(
            SongEntity(
                id = 1L,
                uri = "content://media/audio/1",
                title = "Midnight City",
                artist = "M83",
                album = "Hurry Up",
                genre = "Electronic",
                folderName = "Synthwave",
                displayName = "01 - Midnight City.flac",
                durationMs = 243_000L,
                dateAddedSec = nowSec - 86_400L,
                playCount = 12,
                isFavorite = true,
                lastPlayedAt = System.currentTimeMillis() - 86_400_000L
            ),
            SongEntity(
                id = 2L,
                uri = "content://media/audio/2",
                title = "Echoes",
                artist = "Pink Floyd",
                album = "Meddle",
                genre = "Rock",
                folderName = "Classics",
                displayName = "Echoes.mp3",
                durationMs = 1_400_000L,
                dateAddedSec = nowSec - 30L * 86_400L,
                playCount = 0,
                isFavorite = false
            ),
            SongEntity(
                id = 3L,
                uri = "content://media/audio/3",
                title = "Voice Note",
                artist = "Me",
                album = "Notes",
                genre = "Speech",
                folderName = "WhatsApp Audio",
                displayName = "PTT-001.ogg",
                durationMs = 18_000L,
                dateAddedSec = nowSec - 2L * 86_400L,
                playCount = 1,
                isFavorite = false
            )
        )
    }

    @Test
    fun `seek bar enum has exactly 4 styles including WAVEFORM and round trips in backup v6`() {
        assertEquals(4, NowPlayingSeekBarStyle.entries.size)
        assertTrue(NowPlayingSeekBarStyle.entries.contains(NowPlayingSeekBarStyle.WAVEFORM))

        val waveformProfile = NowPlayingLookSettings(seekBarStyle = NowPlayingSeekBarStyle.WAVEFORM)
        val profiles = NowPlayingLook.entries.associateWith { NowPlayingLookSettings.defaults() } +
            mapOf(NowPlayingLook.POSTER to waveformProfile)
        val original = UserPreferences(
            nowPlayingLook = NowPlayingLook.POSTER,
            perPlayerSettings = profiles,
            blacklistedFolders = setOf("WhatsApp Audio", "Ringtones"),
            preferLocalLyrics = true
        ).withActiveLookSettingsMirrored(waveformProfile, profiles)

        val json = SettingsBackupCodec.exportToJson(original)
        val restored = SettingsBackupCodec.importFromJson(json).getOrThrow()

        assertEquals(NowPlayingSeekBarStyle.WAVEFORM, restored.seekBarStyle)
        assertEquals(NowPlayingSeekBarStyle.WAVEFORM, restored.settingsFor(NowPlayingLook.POSTER).seekBarStyle)
        assertEquals(setOf("WhatsApp Audio", "Ringtones"), restored.blacklistedFolders)
        assertTrue(restored.preferLocalLyrics)
    }

    @Test
    fun `smart playlists evaluate built in presets and custom rules accurately`() {
        val songs = sampleSongs()
        val neverPlayed = SmartPlaylistDefinition.BUILT_IN_PRESETS.first { it.name == "Never Played" }
        assertEquals(listOf(2L), SmartPlaylistEvaluator.evaluate(neverPlayed, songs).map { it.id })

        val longTracks = SmartPlaylistDefinition.BUILT_IN_PRESETS.first { it.name == "Long Tracks" }
        assertEquals(listOf(2L), SmartPlaylistEvaluator.evaluate(longTracks, songs).map { it.id })

        val favorites = SmartPlaylistDefinition.BUILT_IN_PRESETS.first { it.name == "Favorites" }
        assertEquals(listOf(1L), SmartPlaylistEvaluator.evaluate(favorites, songs).map { it.id })

        val custom = SmartPlaylistDefinition(
            id = 5L,
            name = "Electronic OR Classic Long",
            matchAll = false,
            rules = listOf(
                SmartPlaylistRule(SmartPlaylistRuleField.GENRE, SmartPlaylistOperator.CONTAINS, "electro"),
                SmartPlaylistRule(SmartPlaylistRuleField.DURATION_SEC, SmartPlaylistOperator.GREATER_THAN, "600")
            ),
            sortField = SmartPlaylistSortField.TITLE,
            sortDescending = false
        )
        val encoded = SmartPlaylistCodec.encodeRules(custom.rules)
        val decoded = SmartPlaylistCodec.decodeRules(encoded)
        assertEquals(custom.rules, decoded)
        assertEquals(listOf(2L, 1L), SmartPlaylistEvaluator.evaluate(custom, songs).map { it.id })
    }

    @Test
    fun `m3u parser handles EXTINF, PLAYLIST, Windows paths, and matches library`() {
        val raw = """
            #EXTM3U
            #PLAYLIST:Late Night Drive
            #EXTINF:243,M83 - Midnight City
            C:\Music\Synthwave\01%20-%20Midnight%20City.flac
            #EXTINF:1400,Pink Floyd - Echoes
            /storage/emulated/0/Music/Classics/Echoes.mp3
            #EXTINF:200,Unknown - Missing Track
            /storage/emulated/0/Music/Missing.mp3
        """.trimIndent()

        val parsed = M3uPlaylistParser.parse(raw, fallbackFileName = "fallback.m3u8")
        assertEquals("Late Night Drive", parsed.suggestedName)
        assertEquals(3, parsed.entries.size)

        val matched = M3uPlaylistParser.matchAgainstLibrary(parsed, sampleSongs())
        assertEquals("Late Night Drive", matched.playlistName)
        assertEquals(listOf(1L, 2L), matched.matchedSongs.map { it.id })
        assertEquals(1, matched.unmatchedCount)
        assertEquals(3, matched.totalEntries)
    }

    @Test
    fun `waveform encoder round trips peaks and placeholder has expected bar count`() {
        val placeholder = WaveformRepository.placeholderWaveform(42L)
        assertEquals(WaveformRepository.BAR_COUNT, placeholder.size)
        val encoded = WaveformRepository.encodePeaks(placeholder)
        val decoded = WaveformRepository.decodePeaks(encoded)
        assertEquals(placeholder.size, decoded.size)
        placeholder.indices.forEach { i ->
            assertEquals(placeholder[i], decoded[i], 0.01f)
        }
    }

    @Test
    fun `local lyrics reader builds safe filenames and formats synced LRC`() {
        assertEquals("M83 - Midnight City.lrc", LocalLyricsReader.buildLrcFileName("Midnight City", "M83"))
        assertEquals("Track_Name.lrc", LocalLyricsReader.buildLrcFileName("Track/Name", "<unknown>"))
        val content = LyricsContent(
            trackKey = "midnight city::m83",
            title = "Midnight City",
            artist = "M83",
            plainLyrics = "Waiting in a car",
            syncedLines = listOf(
                SyncedLyricLine(timeMs = 12_340L, text = "Waiting in a car"),
                SyncedLyricLine(timeMs = 65_050L, text = "Waiting for a ride in the dark")
            ),
            sourceName = "LRCLIB"
        )
        val lrc = LocalLyricsReader.formatSyncedLrc(content)!!
        assertTrue(lrc.contains("[ti:Midnight City]"))
        assertTrue(lrc.contains("[00:12.34]Waiting in a car"))
        assertTrue(lrc.contains("[01:05.05]Waiting for a ride in the dark"))
    }

    @Test
    fun `waveform repository prefers software audio decoders and detects transient codec errors`() {
        val candidates = listOf(
            WaveformRepository.Companion.CodecCandidate(
                name = "c2.vendor.mp3.decoder",
                isEncoder = false,
                isSoftwareOnly = false,
                supportedTypes = listOf("audio/mpeg")
            ),
            WaveformRepository.Companion.CodecCandidate(
                name = "c2.android.mp3.encoder",
                isEncoder = true,
                isSoftwareOnly = true,
                supportedTypes = listOf("audio/mpeg")
            ),
            WaveformRepository.Companion.CodecCandidate(
                name = "c2.android.mp3.decoder",
                isEncoder = false,
                isSoftwareOnly = true,
                supportedTypes = listOf("audio/mpeg")
            )
        )

        assertEquals(
            "c2.android.mp3.decoder",
            WaveformRepository.findPreferredSoftwareDecoderName("audio/mpeg", candidates)
        )
        assertEquals(
            null,
            WaveformRepository.findPreferredSoftwareDecoderName("audio/flac", candidates)
        )
        assertTrue(WaveformRepository.isTransientCodecThrowable(IllegalStateException("codec busy")))
        assertTrue(WaveformRepository.isTransientCodecThrowable(RuntimeException("Released by resource manager")))
        assertFalse(WaveformRepository.isTransientCodecThrowable(java.io.FileNotFoundException("missing")))
    }

    @Test
    fun `playback service codec recovery backoff increases across retries`() {
        assertEquals(2, com.example.player.PlaybackService.MAX_CODEC_RECOVERY_ATTEMPTS)
        val first = com.example.player.PlaybackService.codecRecoveryBackoffMs(1)
        val second = com.example.player.PlaybackService.codecRecoveryBackoffMs(2)
        assertTrue(first > 0L)
        assertTrue(second > first)
    }
}

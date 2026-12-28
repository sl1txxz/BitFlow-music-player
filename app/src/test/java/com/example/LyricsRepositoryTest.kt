package com.example

import com.example.data.local.LyricsEntity
import com.example.data.local.MusicDao
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistSongCrossRef
import com.example.data.local.PlaylistSummary
import com.example.data.local.SongEntity
import com.example.data.lyrics.HttpFetchResult
import com.example.data.lyrics.LyricsRepository
import com.example.data.lyrics.LyricsSource
import com.example.data.lyrics.cleanArtistName
import com.example.data.lyrics.cleanFetchedLyricsText
import com.example.data.lyrics.cleanTrackTitle
import com.example.data.lyrics.extractPrimaryArtist
import com.example.data.lyrics.normalizeTrackQuery
import com.example.data.lyrics.parseLrc
import com.example.data.lyrics.pickBestLrcLibCandidate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LyricsRepositoryTest {

    private class FakeLyricsDao : MusicDao {
        private val store = mutableMapOf<String, LyricsEntity>()

        override fun observeAllSongs(): Flow<List<SongEntity>> = emptyFlow()
        override suspend fun getAllSongsSnapshot(): List<SongEntity> = emptyList()
        override fun observeFavoriteSongs(): Flow<List<SongEntity>> = emptyFlow()
        override suspend fun getSongsBySourceType(sourceType: String): List<SongEntity> = emptyList()
        override suspend fun getSongById(songId: Long): SongEntity? = null
        override suspend fun upsertSongs(songs: List<SongEntity>) {}
        override suspend fun upsertSong(song: SongEntity) {}
        override suspend fun deleteSongsByIds(ids: List<Long>) {}
        override suspend fun deleteSongById(songId: Long) {}
        override suspend fun setFavorite(songId: Long, favorite: Boolean) {}
        override suspend fun recordPlay(songId: Long, playedAtMs: Long) {}
        override suspend fun updateTrackMetadata(
            songId: Long,
            title: String,
            artist: String,
            album: String,
            albumArtist: String,
            genre: String,
            customArtUri: String?
        ) {}
        override suspend fun updateFullTrackTags(
            songId: Long,
            title: String,
            artist: String,
            album: String,
            albumArtist: String,
            composer: String,
            genre: String,
            year: Int,
            trackNumber: Int,
            customArtUri: String?
        ) {}
        override fun observePlaylistSummaries(): Flow<List<PlaylistSummary>> = emptyFlow()
        override fun observeSongsInPlaylist(playlistId: Long): Flow<List<SongEntity>> = emptyFlow()
        override suspend fun insertPlaylist(playlist: PlaylistEntity): Long = 0L
        override suspend fun renamePlaylist(playlistId: Long, newName: String) {}
        override suspend fun deletePlaylist(playlistId: Long) {}
        override suspend fun addSongToPlaylist(crossRef: PlaylistSongCrossRef) {}
        override suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) {}

        override suspend fun getLyrics(trackKey: String): LyricsEntity? = store[trackKey]
        override fun observeLyricsCount(): Flow<Int> = emptyFlow()
        override fun observeAllLyrics(): Flow<List<LyricsEntity>> = emptyFlow()
        override suspend fun getAllLyricsSnapshot(): List<LyricsEntity> = store.values.toList()
        override suspend fun upsertLyrics(lyrics: LyricsEntity) {
            store[lyrics.trackKey] = lyrics
        }
        override suspend fun deleteLyrics(trackKey: String) {
            store.remove(trackKey)
        }
        override suspend fun clearAllLyrics() {
            store.clear()
        }
        override fun observeSmartPlaylists(): Flow<List<com.example.data.local.SmartPlaylistEntity>> = emptyFlow()
        override suspend fun upsertSmartPlaylist(playlist: com.example.data.local.SmartPlaylistEntity): Long = 1L
        override suspend fun deleteSmartPlaylist(id: Long) {}
        override suspend fun getWaveform(songId: Long): com.example.data.local.WaveformEntity? = null
        override suspend fun upsertWaveform(waveform: com.example.data.local.WaveformEntity) {}
        override suspend fun deleteWaveform(songId: Long) {}
        override suspend fun clearAllWaveforms() {}
    }

    @Test
    fun `normalizeTrackQuery strips extensions track numbers collaborations and remaster tags`() {
        val q1 = normalizeTrackQuery("01 - The Emptiness Machine (Official Video) [FLAC].mp3", "Linkin Park feat. Guest")
        assertEquals("The Emptiness Machine", q1.cleanTitle)
        assertEquals("Linkin Park", q1.cleanArtist)
        assertEquals("Linkin Park", q1.primaryArtist)

        val q2 = normalizeTrackQuery("Linkin Park - Numb - 2011 Remastered", "<unknown>")
        assertEquals("Numb", q2.cleanTitle)
        assertEquals("Linkin Park", q2.cleanArtist)

        val q3 = normalizeTrackQuery("1-03. Breaking the Habit (Live at Milton Keynes)", "Artist A, Artist B")
        assertEquals("Breaking the Habit", q3.cleanTitle)
        assertEquals("Artist A, Artist B", q3.cleanArtist)
        assertEquals("Artist A", q3.primaryArtist)
    }

    @Test
    fun `cleanFetchedLyricsText strips lyrics ovh header and decodes html entities`() {
        val raw = "Paroles de la chanson Numb par Linkin Park\r\nI&apos;m tired of being what you want me &amp; feel"
        val cleaned = cleanFetchedLyricsText(raw)
        assertEquals("I'm tired of being what you want me & feel", cleaned)
        assertEquals("Linkin Park", cleanArtistName("Linkin Park [2024]"))
        assertEquals("Linkin Park", extractPrimaryArtist("Linkin Park & Jay-Z"))
        assertEquals("Song Title", cleanTrackTitle("04 - Song Title (Radio Edit)"))
    }

    @Test
    fun `pickBestLrcLibCandidate skips instrumental and prefers synced matching artist`() {
        val array = JSONArray(
            """
            [
              {
                "trackName": "The Emptiness Machine",
                "artistName": "Instrumental Backing Band",
                "instrumental": true,
                "plainLyrics": ""
              },
              {
                "trackName": "The Emptiness Machine",
                "artistName": "Acoustic Cover Artist",
                "duration": 190,
                "plainLyrics": "Wrong cover version",
                "syncedLyrics": ""
              },
              {
                "trackName": "The Emptiness Machine",
                "artistName": "Linkin Park",
                "duration": 191,
                "plainLyrics": "Your blades are sharpened with precision",
                "syncedLyrics": "[00:10.00] Your blades are sharpened with precision"
              }
            ]
            """.trimIndent()
        )

        val picked = pickBestLrcLibCandidate(
            arr = array,
            targetTitle = "The Emptiness Machine",
            targetArtist = "Linkin Park",
            primaryArtist = "Linkin Park",
            targetDurationSec = 190L
        )

        assertNotNull(picked)
        assertTrue(picked!!.rawSyncedLrc!!.contains("[00:10.00]"))
        assertEquals("Your blades are sharpened with precision", picked.plainLyrics)
    }

    @Test
    fun `fetchLyrics retries across sources and reports network error honestly`() = runBlocking {
        val dao = FakeLyricsDao()
        val requestedUrls = mutableListOf<String>()

        val repo = LyricsRepository(dao) { url ->
            requestedUrls += url
            when {
                url.contains("lrclib.net") -> HttpFetchResult.HttpError(404)
                url.contains("api.lyrics.ovh/v1/Linkin%20Park/Numb") -> HttpFetchResult.Success(
                    """{"lyrics":"Paroles de la chanson Numb par Linkin Park\nI've become so numb"}"""
                )
                else -> HttpFetchResult.HttpError(404)
            }
        }

        val result = repo.fetchLyrics(
            title = "02 - Numb (20th Anniversary)",
            artist = "Linkin Park feat. Jay-Z",
            source = LyricsSource.AUTO
        )

        assertTrue(result.isSuccess)
        val content = result.getOrNull()!!
        assertEquals("Lyrics.ovh", content.sourceName)
        assertEquals("I've become so numb", content.plainLyrics)
        assertTrue(requestedUrls.any { it.contains("track_name=Numb") })

        // Verify cache hit also works for normalized query
        val cached = repo.getCachedLyrics("Numb", "Linkin Park")
        assertNotNull(cached)

        // Verify network failure reports useful message instead of null/generic fallback
        val offlineRepo = LyricsRepository(FakeLyricsDao()) {
            HttpFetchResult.NetworkError("timeout")
        }
        val offlineResult = offlineRepo.fetchLyrics(title = "Numb", artist = "Linkin Park")
        assertTrue(offlineResult.isFailure)
        assertTrue(offlineResult.exceptionOrNull()!!.message!!.contains("internet", ignoreCase = true))

        // Verify parseLrc parses multi-timestamp and centisecond tags
        val parsed = parseLrc("[00:05.50][01:05.50] Chorus line")
        assertEquals(2, parsed.size)
        assertEquals(5_500L, parsed[0].timeMs)
        assertEquals(65_500L, parsed[1].timeMs)
        assertNull(repo.getCachedLyrics("Nonexistent Song", "Unknown"))
    }

    @Test
    fun `fetchLyrics supports Genius and AZLyrics web fallbacks`() = runBlocking {
        val geniusRepo = LyricsRepository(FakeLyricsDao()) { url ->
            when {
                url.contains("genius.com/api/search/multi") -> HttpFetchResult.Success(
                    """
                    {
                      "response": {
                        "sections": [
                          {
                            "type": "song",
                            "hits": [
                              {
                                "result": {
                                  "title": "Faint",
                                  "url": "https://genius.com/Linkin-park-faint-lyrics",
                                  "primary_artist": { "name": "Linkin Park" }
                                }
                              }
                            ]
                          }
                        ]
                      }
                    }
                    """.trimIndent()
                )
                url == "https://genius.com/Linkin-park-faint-lyrics" -> HttpFetchResult.Success(
                    """<div data-lyrics-container="true">I am a little bit of loneliness<br/>A little bit of disregard</div><div></div>"""
                )
                else -> HttpFetchResult.HttpError(404)
            }
        }
        val geniusResult = geniusRepo.fetchLyrics(
            title = "Faint",
            artist = "Linkin Park",
            source = LyricsSource.GENIUS
        )
        assertTrue(geniusResult.isSuccess)
        assertEquals("Genius", geniusResult.getOrNull()!!.sourceName)
        assertTrue(geniusResult.getOrNull()!!.plainLyrics.contains("loneliness"))

        val azRepo = LyricsRepository(FakeLyricsDao()) { url ->
            if (url == "https://www.azlyrics.com/lyrics/linkinpark/faint.html") {
                HttpFetchResult.Success(
                    """
                    <div>
                    <!-- Usage of azlyrics.com content by any third-party lyrics provider is prohibited by our licensing agreement. Sorry about that. -->
                    I can't feel the way I did before<br>Don't turn your back on me, I won't be ignored
                    </div>
                    """.trimIndent()
                )
            } else {
                HttpFetchResult.HttpError(404)
            }
        }
        val azResult = azRepo.fetchLyrics(
            title = "Faint",
            artist = "Linkin Park",
            source = LyricsSource.AZLYRICS
        )
        assertTrue(azResult.isSuccess)
        assertEquals("AZLyrics", azResult.getOrNull()!!.sourceName)
        assertTrue(azResult.getOrNull()!!.plainLyrics.contains("I can't feel the way I did before"))
    }

    @Test
    fun `fetchLyrics supports NetEase synced lyrics and rejects instrumental placeholder`() = runBlocking {
        val repo = LyricsRepository(FakeLyricsDao()) { url ->
            when {
                url.contains("music.163.com/api/search/get/web") -> HttpFetchResult.Success(
                    """
                    {
                      "result": {
                        "songs": [
                          {
                            "id": 1001,
                            "name": "New Jeans (Acoustic Cover)",
                            "duration": 160000,
                            "artists": [{ "name": "Random Cover Band" }]
                          },
                          {
                            "id": 2002,
                            "name": "New Jeans",
                            "duration": 109000,
                            "artists": [{ "name": "NewJeans" }]
                          }
                        ]
                      }
                    }
                    """.trimIndent()
                )
                url.contains("music.163.com/api/song/lyric") && url.contains("id=2002") -> HttpFetchResult.Success(
                    """
                    {
                      "lrc": {
                        "lyric": "[00:05.10]Look, it's a new me\n[00:08.50]Look at us, we go on and on again"
                      }
                    }
                    """.trimIndent()
                )
                else -> HttpFetchResult.HttpError(404)
            }
        }

        val result = repo.fetchLyrics(
            title = "New Jeans",
            artist = "NewJeans",
            durationSec = 109L,
            source = LyricsSource.NETEASE
        )
        assertTrue(result.isSuccess)
        val content = result.getOrNull()!!
        assertEquals("NetEase", content.sourceName)
        assertTrue(content.isSynced)
        assertEquals(2, content.syncedLines.size)
        assertEquals("Look, it's a new me", content.syncedLines[0].text)

        val instrumentalRepo = LyricsRepository(FakeLyricsDao()) { url ->
            when {
                url.contains("music.163.com/api/search/get/web") -> HttpFetchResult.Success(
                    """
                    {"result":{"songs":[{"id":3003,"name":"Ambient Loop","duration":90000,"artists":[{"name":"LoFi"}]}]}}
                    """.trimIndent()
                )
                url.contains("music.163.com/api/song/lyric") -> HttpFetchResult.Success(
                    """{"lrc":{"lyric":"[00:00.00]纯音乐，请欣赏"}}"""
                )
                else -> HttpFetchResult.HttpError(404)
            }
        }
        assertTrue(
            instrumentalRepo.fetchLyrics(
                title = "Ambient Loop",
                artist = "LoFi",
                source = LyricsSource.NETEASE
            ).isFailure
        )
    }
}

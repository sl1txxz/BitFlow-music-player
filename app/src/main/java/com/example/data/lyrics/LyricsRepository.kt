package com.example.data.lyrics

import com.example.data.local.LyricsEntity
import com.example.data.local.MusicDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

enum class LyricsSource(val label: String) {
    AUTO("Auto (All Sites)"),
    LRCLIB("LRCLIB"),
    LYRICS_OVH("Lyrics.ovh"),
    LYRIST("Lyrist")
}

data class SyncedLyricLine(
    val timeMs: Long,
    val text: String
)

data class LyricsContent(
    val trackKey: String,
    val title: String,
    val artist: String,
    val plainLyrics: String,
    val syncedLines: List<SyncedLyricLine>,
    val sourceName: String,
    val fromCache: Boolean = false
) {
    val isSynced: Boolean get() = syncedLines.isNotEmpty()
}

private val LRC_LINE_REGEX = Regex("""\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?](.*)""")

fun parseLrc(rawLrc: String?): List<SyncedLyricLine> {
    if (rawLrc.isNullOrBlank()) return emptyList()
    val result = mutableListOf<SyncedLyricLine>()
    rawLrc.lineSequence().forEach { line ->
        val matches = LRC_LINE_REGEX.findAll(line).toList()
        if (matches.isNotEmpty()) {
            val text = matches.last().groupValues[4].trim()
            matches.forEach { m ->
                val min = m.groupValues[1].toLongOrNull() ?: 0L
                val sec = m.groupValues[2].toLongOrNull() ?: 0L
                val fracRaw = m.groupValues[3]
                val msPart = when (fracRaw.length) {
                    0 -> 0L
                    1 -> (fracRaw.toLongOrNull() ?: 0L) * 100L
                    2 -> (fracRaw.toLongOrNull() ?: 0L) * 10L
                    else -> fracRaw.take(3).toLongOrNull() ?: 0L
                }
                val timeMs = min * 60_000L + sec * 1_000L + msPart
                if (text.isNotEmpty()) {
                    result.add(SyncedLyricLine(timeMs = timeMs, text = text))
                }
            }
        }
    }
    return result.sortedBy { it.timeMs }
}

fun buildLyricsTrackKey(title: String, artist: String): String {
    return "${title.trim().lowercase()}::${artist.trim().lowercase()}"
}

class LyricsRepository(private val dao: MusicDao) {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun getCachedLyrics(title: String, artist: String): LyricsContent? = withContext(Dispatchers.IO) {
        val key = buildLyricsTrackKey(title, artist)
        val cached = dao.getLyrics(key) ?: return@withContext null
        LyricsContent(
            trackKey = cached.trackKey,
            title = cached.title,
            artist = cached.artist,
            plainLyrics = cached.plainLyrics,
            syncedLines = parseLrc(cached.syncedLrc),
            sourceName = cached.sourceName,
            fromCache = true
        )
    }

    suspend fun saveCustomLyrics(
        title: String,
        artist: String,
        rawText: String,
        sourceName: String = "Manual"
    ): LyricsContent = withContext(Dispatchers.IO) {
        val key = buildLyricsTrackKey(title, artist)
        val parsedLrc = parseLrc(rawText)
        val syncedLrc = if (parsedLrc.isNotEmpty()) rawText else null
        val plain = if (parsedLrc.isNotEmpty()) {
            parsedLrc.joinToString("\n") { it.text }
        } else {
            rawText.trim()
        }
        val entity = LyricsEntity(
            trackKey = key,
            title = title.trim(),
            artist = artist.trim(),
            plainLyrics = plain,
            syncedLrc = syncedLrc,
            sourceName = sourceName
        )
        dao.upsertLyrics(entity)
        LyricsContent(
            trackKey = key,
            title = entity.title,
            artist = entity.artist,
            plainLyrics = plain,
            syncedLines = parsedLrc,
            sourceName = sourceName,
            fromCache = false
        )
    }

    suspend fun clearCachedLyrics(title: String, artist: String) = withContext(Dispatchers.IO) {
        dao.deleteLyrics(buildLyricsTrackKey(title, artist))
    }

    suspend fun fetchLyrics(
        title: String,
        artist: String,
        album: String = "",
        durationSec: Long = 0L,
        source: LyricsSource = LyricsSource.AUTO
    ): Result<LyricsContent> = withContext(Dispatchers.IO) {
        val cleanTitle = cleanTrackMetadata(title)
        val cleanArtist = cleanTrackMetadata(artist)
        if (cleanTitle.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Enter a song title to fetch lyrics."))
        }

        val sourcesToTry = when (source) {
            LyricsSource.AUTO -> listOf(LyricsSource.LRCLIB, LyricsSource.LYRICS_OVH, LyricsSource.LYRIST)
            else -> listOf(source)
        }

        var lastError: Throwable? = null
        for (candidate in sourcesToTry) {
            val fetched = when (candidate) {
                LyricsSource.LRCLIB -> fetchFromLrcLib(cleanTitle, cleanArtist, album, durationSec)
                LyricsSource.LYRICS_OVH -> fetchFromLyricsOvh(cleanTitle, cleanArtist)
                LyricsSource.LYRIST -> fetchFromLyrist(cleanTitle, cleanArtist)
                LyricsSource.AUTO -> null
            }
            if (fetched != null) {
                val trackKey = buildLyricsTrackKey(title, artist)
                dao.upsertLyrics(
                    LyricsEntity(
                        trackKey = trackKey,
                        title = title.trim(),
                        artist = artist.trim(),
                        plainLyrics = fetched.plainLyrics,
                        syncedLrc = fetched.rawSyncedLrc,
                        sourceName = fetched.sourceName
                    )
                )
                return@withContext Result.success(
                    LyricsContent(
                        trackKey = trackKey,
                        title = title.trim(),
                        artist = artist.trim(),
                        plainLyrics = fetched.plainLyrics,
                        syncedLines = parseLrc(fetched.rawSyncedLrc),
                        sourceName = fetched.sourceName,
                        fromCache = false
                    )
                )
            }
        }

        Result.failure(
            lastError ?: NoSuchElementException("No lyrics found across selected sources for \"$cleanTitle\".")
        )
    }

    private fun fetchFromLrcLib(
        title: String,
        artist: String,
        album: String,
        durationSec: Long
    ): RemoteLyricsPayload? {
        val encodedTitle = encode(title)
        val encodedArtist = encode(artist)
        val encodedAlbum = encode(album)
        val directUrl = buildString {
            append("https://lrclib.net/api/get?track_name=").append(encodedTitle)
            if (artist.isNotBlank() && !artist.equals("Unknown Artist", ignoreCase = true)) {
                append("&artist_name=").append(encodedArtist)
            }
            if (album.isNotBlank() && !album.equals("Unknown Album", ignoreCase = true)) {
                append("&album_name=").append(encodedAlbum)
            }
            if (durationSec > 0L) {
                append("&duration=").append(durationSec)
            }
        }

        executeGet(directUrl)?.let { body ->
            runCatching { parseLrcLibObject(JSONObject(body)) }.getOrNull()?.let { return it }
        }

        val query = listOf(artist, title)
            .filter { it.isNotBlank() && !it.equals("Unknown Artist", ignoreCase = true) }
            .joinToString(" ")
        val searchUrl = "https://lrclib.net/api/search?q=${encode(query)}"
        executeGet(searchUrl)?.let { body ->
            val arr = runCatching { JSONArray(body) }.getOrNull() ?: return@let
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                parseLrcLibObject(item)?.let { return it }
            }
        }
        return null
    }

    private fun parseLrcLibObject(json: JSONObject): RemoteLyricsPayload? {
        val synced = json.optString("syncedLyrics", "").trim().ifBlank { null }
        val plainRaw = json.optString("plainLyrics", "").trim()
        val plain = plainRaw.ifBlank {
            parseLrc(synced).joinToString("\n") { it.text }
        }
        if (plain.isBlank() && synced.isNullOrBlank()) return null
        return RemoteLyricsPayload(
            plainLyrics = plain,
            rawSyncedLrc = synced,
            sourceName = "LRCLIB"
        )
    }

    private fun fetchFromLyricsOvh(title: String, artist: String): RemoteLyricsPayload? {
        if (artist.isBlank() || artist.equals("Unknown Artist", ignoreCase = true)) return null
        val artistPath = encodePathSegment(artist)
        val titlePath = encodePathSegment(title)
        val url = "https://api.lyrics.ovh/v1/$artistPath/$titlePath"
        val body = executeGet(url) ?: return null
        val lyrics = runCatching { JSONObject(body).optString("lyrics", "").trim() }
            .getOrNull()
            .orEmpty()
        if (lyrics.isBlank()) return null
        return RemoteLyricsPayload(
            plainLyrics = lyrics,
            rawSyncedLrc = null,
            sourceName = "Lyrics.ovh"
        )
    }

    private fun fetchFromLyrist(title: String, artist: String): RemoteLyricsPayload? {
        val titlePath = encodePathSegment(title)
        val artistPath = if (artist.isNotBlank() && !artist.equals("Unknown Artist", ignoreCase = true)) {
            "/${encodePathSegment(artist)}"
        } else ""
        val url = "https://lyrist.vercel.app/api/$titlePath$artistPath"
        val body = executeGet(url) ?: return null
        val lyrics = runCatching { JSONObject(body).optString("lyrics", "").trim() }
            .getOrNull()
            .orEmpty()
        if (lyrics.isBlank()) return null
        return RemoteLyricsPayload(
            plainLyrics = lyrics,
            rawSyncedLrc = null,
            sourceName = "Lyrist"
        )
    }

    private fun executeGet(url: String): String? {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "EchoXMusicPlayer/1.0 (Android)")
            .build()
        return try {
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) null else resp.body?.string()
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun cleanTrackMetadata(raw: String): String {
        return raw
            .replace(Regex("""\s*\([^)]*(feat\.|ft\.|official|video|audio|remaster|lyrics)[^)]*\)""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s*\[[^]]*]"""), "")
            .trim()
    }

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

    private fun encodePathSegment(value: String): String =
        URLEncoder.encode(value, "UTF-8").replace("+", "%20")

    private data class RemoteLyricsPayload(
        val plainLyrics: String,
        val rawSyncedLrc: String?,
        val sourceName: String
    )
}

package com.example.data.lyrics

import com.example.data.local.LyricsEntity
import com.example.data.local.MusicDao
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.math.abs

enum class LyricsSource(val label: String) {
    AUTO("Auto (LRCLIB + Web)"),
    LRCLIB("LRCLIB (Synced)"),
    NETEASE("NetEase (Synced)"),
    GENIUS("Genius"),
    AZLYRICS("AZLyrics"),
    LYRICS_OVH("Lyrics.ovh"),
    LYRIST("Lyrist")
}

data class SyncedLyricWord(
    val timeMs: Long,
    val endTimeMs: Long? = null,
    val text: String
)

data class SyncedLyricLine(
    val timeMs: Long,
    val text: String,
    val words: List<SyncedLyricWord> = emptyList(),
    val isInterlude: Boolean = false,
    val isBackground: Boolean = false,
    val isSecondVoice: Boolean = false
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
    val hasWordByWordSync: Boolean get() = syncedLines.any { it.words.isNotEmpty() }
}

internal data class NormalizedTrackQuery(
    val cleanTitle: String,
    val rawCleanTitle: String,
    val cleanArtist: String,
    val primaryArtist: String
)

internal sealed interface HttpFetchResult {
    data class Success(val body: String) : HttpFetchResult
    data class HttpError(val code: Int) : HttpFetchResult
    data class NetworkError(val message: String) : HttpFetchResult
}

private val LRC_TIMESTAMP_REGEX = Regex("""\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?]""")
private val INLINE_WORD_TIMESTAMP_REGEX = Regex("""<(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?>""")
private val AUDIO_EXT_REGEX = Regex("""\.(mp3|flac|m4a|wav|ogg|opus|aac|wma|alac)$""", RegexOption.IGNORE_CASE)
private val LEADING_TRACK_NUM_REGEX = Regex("""^\d{1,2}(?:-\d{1,2})?\s*(?:[.)]\s*|-\s+)""")
private val BRACKET_TAG_REGEX = Regex("""\s*\[[^]]*]""")
private val PAREN_NOISE_REGEX = Regex(
    """\s*\([^)]*(?:\bfeat\.?|\bft\.?|\bfeaturing|\bwith\b|\bofficial|\blyric|\baudio|\bvideo|\bremaster|\blive\b|\bacoustic|\bradio\s+edit|\bexplicit|\bclean\b|\bdeluxe|\banniversary|\bbonus|\bmono\b|\bstereo\b|\bsingle\s+version|\balbum\s+version)[^)]*\)""",
    RegexOption.IGNORE_CASE
)
private val TRAILING_DASH_TAG_REGEX = Regex(
    """\s+[-–—]\s+(?:feat\.?|ft\.?|featuring|remaster(?:ed)?(?:\s+\d{4})?|live(?:\s+at.*)?|radio\s+edit|acoustic(?:\s+version)?|explicit|clean|deluxe.*|single\s+version|album\s+version|\d{4}\s+remaster).*$""",
    RegexOption.IGNORE_CASE
)
private val INLINE_FEAT_REGEX = Regex("""\s+(?:feat\.?|ft\.?|featuring)\s+.*$""", RegexOption.IGNORE_CASE)
private val ARTIST_SPLIT_REGEX = Regex("""\s*(?:,|;|/|&|\+|\bx\b|\bvs\.?\b|\bwith\b)\s*""", RegexOption.IGNORE_CASE)
private val WHITESPACE_REGEX = Regex("""\s+""")
private val PAROLES_HEADER_REGEX = Regex("""^Paroles de la chanson .+ par .+\n+""", RegexOption.IGNORE_CASE)
private val NON_ALNUM_REGEX = Regex("""[^\p{L}\p{N}\s]""")

private val UNKNOWN_ARTIST_VALUES = setOf(
    "", "<unknown>", "unknown", "unknown artist", "various artists", "v.a.", "va"
)
private val UNKNOWN_ALBUM_VALUES = setOf(
    "", "<unknown>", "unknown", "unknown album", "music", "downloads"
)

private fun parseTimestampMs(minRaw: String, secRaw: String, fracRaw: String): Long {
    val min = minRaw.toLongOrNull() ?: 0L
    val sec = secRaw.toLongOrNull() ?: 0L
    val msPart = when (fracRaw.length) {
        0 -> 0L
        1 -> (fracRaw.toLongOrNull() ?: 0L) * 100L
        2 -> (fracRaw.toLongOrNull() ?: 0L) * 10L
        else -> fracRaw.take(3).toLongOrNull() ?: 0L
    }
    return min * 60_000L + sec * 1_000L + msPart
}

private fun parseEnhancedWordSegments(lineBody: String, lineTimeMs: Long): Pair<String, List<SyncedLyricWord>> {
    val wordMatches = INLINE_WORD_TIMESTAMP_REGEX.findAll(lineBody).toList()
    if (wordMatches.isEmpty()) {
        return lineBody.trim() to emptyList()
    }

    val rawSegments = mutableListOf<Pair<Long, String>>()
    val firstStart = wordMatches.first().range.first
    if (firstStart > 0) {
        val leading = lineBody.substring(0, firstStart)
        if (leading.isNotBlank()) {
            rawSegments += lineTimeMs to leading.trimStart()
        }
    }

    wordMatches.forEachIndexed { idx, match ->
        val startMs = parseTimestampMs(
            match.groupValues[1],
            match.groupValues[2],
            match.groupValues[3]
        )
        val contentStart = match.range.last + 1
        val contentEnd = if (idx + 1 < wordMatches.size) wordMatches[idx + 1].range.first else lineBody.length
        val chunk = lineBody.substring(contentStart, contentEnd)
        rawSegments += startMs to chunk
    }

    val words = mutableListOf<SyncedLyricWord>()
    for (i in rawSegments.indices) {
        val (startMs, chunk) = rawSegments[i]
        if (chunk.isEmpty()) {
            // Trailing end-timestamp tag (e.g. `<00:14.10>` after the final word)
            if (words.isNotEmpty() && words.last().endTimeMs == null) {
                words[words.lastIndex] = words.last().copy(endTimeMs = startMs)
            }
            continue
        }
        val nextTime = rawSegments.getOrNull(i + 1)?.first
        words += SyncedLyricWord(
            timeMs = startMs,
            endTimeMs = nextTime,
            text = chunk
        )
    }

    // Trim trailing whitespace on final word so line centering/measurement remains crisp
    if (words.isNotEmpty()) {
        val trimmedLast = words.last().text.trimEnd()
        if (trimmedLast.isEmpty()) {
            words.removeAt(words.lastIndex)
        } else {
            words[words.lastIndex] = words.last().copy(text = trimmedLast)
        }
    }
    if (words.isNotEmpty()) {
        words[0] = words[0].copy(text = words[0].text.trimStart())
    }

    val cleanText = words.joinToString("") { it.text }.trim()
    return cleanText to words
}

fun parseLrc(rawLrc: String?): List<SyncedLyricLine> {
    if (rawLrc.isNullOrBlank()) return emptyList()
    val result = mutableListOf<SyncedLyricLine>()
    rawLrc.lineSequence().forEach { line ->
        val matches = LRC_TIMESTAMP_REGEX.findAll(line).toList()
        if (matches.isNotEmpty()) {
            val rawBody = line.substring(matches.last().range.last + 1)
            val firstLineMs = parseTimestampMs(
                matches.first().groupValues[1],
                matches.first().groupValues[2],
                matches.first().groupValues[3]
            )
            val (text, words) = parseEnhancedWordSegments(rawBody, firstLineMs)
            if (text.isNotEmpty()) {
                matches.forEach { m ->
                    val timeMs = parseTimestampMs(
                        m.groupValues[1],
                        m.groupValues[2],
                        m.groupValues[3]
                    )
                    result.add(
                        SyncedLyricLine(
                            timeMs = timeMs,
                            text = text,
                            words = if (matches.size == 1) words else emptyList()
                        )
                    )
                }
            }
        }
    }
    return result.sortedBy { it.timeMs }
}

fun buildLyricsTrackKey(title: String, artist: String): String {
    return "${title.trim().lowercase()}::${artist.trim().lowercase()}"
}

internal fun cleanTrackTitle(raw: String, aggressive: Boolean = true): String {
    var s = raw.trim()
        .replace('_', ' ')
        .replace(AUDIO_EXT_REGEX, "")
        .replace(LEADING_TRACK_NUM_REGEX, "")
        .replace(BRACKET_TAG_REGEX, "")
        .replace(PAREN_NOISE_REGEX, "")
        .replace(INLINE_FEAT_REGEX, "")
        .trim()

    if (aggressive) {
        s = s.replace(TRAILING_DASH_TAG_REGEX, "").trim()
    }
    return s.replace(WHITESPACE_REGEX, " ").trim()
}

internal fun cleanArtistName(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.lowercase() in UNKNOWN_ARTIST_VALUES) return ""
    return trimmed
        .replace(BRACKET_TAG_REGEX, "")
        .replace(PAREN_NOISE_REGEX, "")
        .replace(INLINE_FEAT_REGEX, "")
        .replace(WHITESPACE_REGEX, " ")
        .trim()
}

internal fun extractPrimaryArtist(cleanArtist: String): String {
    if (cleanArtist.isBlank()) return ""
    return ARTIST_SPLIT_REGEX.split(cleanArtist)
        .firstOrNull { it.isNotBlank() }
        ?.trim()
        .orEmpty()
}

internal fun normalizeTrackQuery(rawTitle: String, rawArtist: String): NormalizedTrackQuery {
    var artist = cleanArtistName(rawArtist)
    var titleStep = rawTitle.trim()
        .replace(AUDIO_EXT_REGEX, "")
        .replace(LEADING_TRACK_NUM_REGEX, "")
        .trim()

    // Handle filename/tag format "Artist - Title" when artist is missing
    if (artist.isBlank() && titleStep.contains(" - ")) {
        val parts = titleStep.split(" - ", limit = 2)
        val possibleArtist = cleanArtistName(parts[0])
        val possibleTitle = parts[1].trim()
        if (possibleArtist.isNotBlank() && possibleTitle.isNotBlank() &&
            !possibleArtist.startsWith("disc ", ignoreCase = true)
        ) {
            artist = possibleArtist
            titleStep = possibleTitle
        }
    }

    val rawCleanTitle = cleanTrackTitle(titleStep, aggressive = false)
    val cleanTitle = cleanTrackTitle(titleStep, aggressive = true).ifBlank { rawCleanTitle }
    val primaryArtist = extractPrimaryArtist(artist).ifBlank { artist }

    return NormalizedTrackQuery(
        cleanTitle = cleanTitle,
        rawCleanTitle = rawCleanTitle,
        cleanArtist = artist,
        primaryArtist = primaryArtist
    )
}

internal fun cleanFetchedLyricsText(raw: String): String {
    return raw
        .replace("\r\n", "\n")
        .replace("\r", "\n")
        .replace(PAROLES_HEADER_REGEX, "")
        .replace("&amp;", "&")
        .replace("&#39;", "'")
        .replace("&apos;", "'")
        .replace("&quot;", "\"")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace(Regex("""\n{3,}"""), "\n\n")
        .trim()
}

private fun normalizeForComparison(text: String): String {
    return text.lowercase()
        .replace(NON_ALNUM_REGEX, " ")
        .replace(WHITESPACE_REGEX, " ")
        .trim()
}

private fun tokenOverlapRatio(a: String, b: String): Double {
    val tokensA = normalizeForComparison(a).split(' ').filter { it.isNotBlank() }.toSet()
    val tokensB = normalizeForComparison(b).split(' ').filter { it.isNotBlank() }.toSet()
    if (tokensA.isEmpty() || tokensB.isEmpty()) return 0.0
    val common = tokensA.intersect(tokensB).size
    return common.toDouble() / maxOf(tokensA.size, tokensB.size).toDouble()
}

internal data class RankedLyricsCandidate(
    val score: Int,
    val plainLyrics: String,
    val rawSyncedLrc: String?,
    val sourceName: String
)

internal fun pickBestLrcLibCandidate(
    arr: JSONArray,
    targetTitle: String,
    targetArtist: String,
    primaryArtist: String,
    targetDurationSec: Long
): RankedLyricsCandidate? {
    val normTargetTitle = normalizeForComparison(targetTitle)
    val normTargetArtist = normalizeForComparison(targetArtist)
    val normPrimaryArtist = normalizeForComparison(primaryArtist)

    var best: RankedLyricsCandidate? = null

    for (i in 0 until arr.length()) {
        val item = arr.optJSONObject(i) ?: continue
        if (item.optBoolean("instrumental", false)) continue

        val synced = item.optString("syncedLyrics", "").trim().ifBlank { null }
        val parsedSynced = parseLrc(synced)
        val plainRaw = cleanFetchedLyricsText(item.optString("plainLyrics", ""))
        val plain = plainRaw.ifBlank { parsedSynced.joinToString("\n") { it.text } }
        if (plain.isBlank() && parsedSynced.isEmpty()) continue

        val candidateTitle = item.optString("trackName", "").ifBlank { item.optString("name", "") }
        val candidateArtist = item.optString("artistName", "")
        val normCandTitle = normalizeForComparison(cleanTrackTitle(candidateTitle))
        val normCandArtist = normalizeForComparison(cleanArtistName(candidateArtist))

        var score = 0

        // Title match scoring
        score += when {
            normCandTitle == normTargetTitle && normTargetTitle.isNotBlank() -> 100
            normCandTitle.contains(normTargetTitle) || normTargetTitle.contains(normCandTitle) -> 65
            else -> (tokenOverlapRatio(normCandTitle, normTargetTitle) * 60.0).toInt()
        }

        // Reject completely unrelated titles
        if (score < 30) continue

        // Artist match scoring when target artist is known
        if (normTargetArtist.isNotBlank()) {
            val artistScore = when {
                normCandArtist == normTargetArtist ||
                    (normPrimaryArtist.isNotBlank() && normCandArtist == normPrimaryArtist) -> 80
                normCandArtist.contains(normTargetArtist) ||
                    normTargetArtist.contains(normCandArtist) ||
                    (normPrimaryArtist.isNotBlank() &&
                        (normCandArtist.contains(normPrimaryArtist) || normPrimaryArtist.contains(normCandArtist))) -> 55
                else -> {
                    val overlap = maxOf(
                        tokenOverlapRatio(normCandArtist, normTargetArtist),
                        if (normPrimaryArtist.isNotBlank()) tokenOverlapRatio(normCandArtist, normPrimaryArtist) else 0.0
                    )
                    if (overlap > 0.0) (overlap * 50.0).toInt() else -70
                }
            }
            score += artistScore
            if (artistScore < 0 && score < 55) continue
        }

        // Prefer entries that actually carry synced timestamps (and bonus for word-by-word Enhanced LRC)
        if (parsedSynced.isNotEmpty()) {
            score += 40
            if (parsedSynced.any { it.words.isNotEmpty() }) {
                score += 15
            }
        }

        // Duration closeness bonus/penalty when track duration is known
        val candDuration = item.optDouble("duration", -1.0).toLong()
        if (targetDurationSec > 0L && candDuration > 0L) {
            val diff = abs(candDuration - targetDurationSec)
            score += when {
                diff <= 3L -> 25
                diff <= 10L -> 15
                diff <= 25L -> 5
                diff > 60L -> -25
                else -> 0
            }
        }

        if (best == null || score > best.score) {
            best = RankedLyricsCandidate(
                score = score,
                plainLyrics = plain,
                rawSyncedLrc = if (parsedSynced.isNotEmpty()) synced else null,
                sourceName = "LRCLIB"
            )
        }
    }

    return best
}

internal fun pickBestNeteaseSongId(
    jsonBody: String,
    targetTitle: String,
    targetArtist: String,
    primaryArtist: String,
    targetDurationSec: Long
): Long? {
    val songs = runCatching {
        JSONObject(jsonBody).optJSONObject("result")?.optJSONArray("songs")
    }.getOrNull() ?: return null

    val normTargetTitle = normalizeForComparison(targetTitle)
    val normTargetArtist = normalizeForComparison(targetArtist)
    val normPrimaryArtist = normalizeForComparison(primaryArtist)

    var bestId: Long? = null
    var bestScore = Int.MIN_VALUE

    for (i in 0 until songs.length()) {
        val song = songs.optJSONObject(i) ?: continue
        val songId = song.optLong("id", 0L)
        if (songId <= 0L) continue

        val candTitle = song.optString("name", "")
        val normCandTitle = normalizeForComparison(cleanTrackTitle(candTitle))
        var score = when {
            normCandTitle == normTargetTitle && normTargetTitle.isNotBlank() -> 100
            normCandTitle.contains(normTargetTitle) || normTargetTitle.contains(normCandTitle) -> 65
            else -> (tokenOverlapRatio(normCandTitle, normTargetTitle) * 60.0).toInt()
        }
        if (score < 30) continue

        val artistsArr = song.optJSONArray("artists")
        val candArtist = buildString {
            if (artistsArr != null) {
                for (a in 0 until artistsArr.length()) {
                    val name = artistsArr.optJSONObject(a)?.optString("name", "").orEmpty().trim()
                    if (name.isNotBlank()) {
                        if (isNotEmpty()) append(' ')
                        append(name)
                    }
                }
            }
        }
        val normCandArtist = normalizeForComparison(cleanArtistName(candArtist))
        if (normTargetArtist.isNotBlank()) {
            val artistScore = when {
                normCandArtist == normTargetArtist ||
                    (normPrimaryArtist.isNotBlank() && normCandArtist == normPrimaryArtist) -> 80
                normCandArtist.contains(normTargetArtist) ||
                    normTargetArtist.contains(normCandArtist) ||
                    (normPrimaryArtist.isNotBlank() &&
                        (normCandArtist.contains(normPrimaryArtist) || normPrimaryArtist.contains(normCandArtist))) -> 55
                else -> {
                    val overlap = maxOf(
                        tokenOverlapRatio(normCandArtist, normTargetArtist),
                        if (normPrimaryArtist.isNotBlank()) tokenOverlapRatio(normCandArtist, normPrimaryArtist) else 0.0
                    )
                    if (overlap > 0.0) (overlap * 50.0).toInt() else -60
                }
            }
            score += artistScore
            if (artistScore < 0 && score < 55) continue
        }

        val candDurationSec = song.optLong("duration", 0L) / 1000L
        if (targetDurationSec > 0L && candDurationSec > 0L) {
            val diff = abs(candDurationSec - targetDurationSec)
            score += when {
                diff <= 3L -> 25
                diff <= 10L -> 15
                diff <= 25L -> 5
                diff > 60L -> -25
                else -> 0
            }
        }

        if (score > bestScore) {
            bestScore = score
            bestId = songId
        }
    }

    return bestId
}

internal fun parseNeteaseLyricsResponse(jsonBody: String): RemoteLyricsPayload? {
    val root = runCatching { JSONObject(jsonBody) }.getOrNull() ?: return null
    val rawLrc = root.optJSONObject("lrc")?.optString("lyric", "")?.trim().orEmpty()
    if (rawLrc.isBlank()) return null
    if (rawLrc.contains("纯音乐") && rawLrc.lines().count { it.isNotBlank() } <= 3) return null

    val parsedSynced = parseLrc(rawLrc)
    return if (parsedSynced.isNotEmpty()) {
        RemoteLyricsPayload(
            plainLyrics = parsedSynced.joinToString("\n") { it.text },
            rawSyncedLrc = rawLrc,
            sourceName = "NetEase"
        )
    } else {
        val cleaned = cleanFetchedLyricsText(rawLrc)
        if (cleaned.isBlank()) return null
        RemoteLyricsPayload(
            plainLyrics = cleaned,
            rawSyncedLrc = null,
            sourceName = "NetEase"
        )
    }
}

internal data class RemoteLyricsPayload(
    val plainLyrics: String,
    val rawSyncedLrc: String?,
    val sourceName: String
)

class LyricsRepository internal constructor(
    private val dao: MusicDao,
    private val httpFetcher: ((String) -> HttpFetchResult)? = null
) {

    constructor(dao: MusicDao) : this(dao, null)

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun getCachedLyrics(title: String, artist: String): LyricsContent? = withContext(Dispatchers.IO) {
        val normalized = normalizeTrackQuery(title, artist)
        val keysToCheck = linkedSetOf(
            buildLyricsTrackKey(title, artist),
            buildLyricsTrackKey(normalized.cleanTitle, normalized.cleanArtist),
            buildLyricsTrackKey(normalized.cleanTitle, normalized.primaryArtist)
        ).filter { it.isNotBlank() && !it.startsWith("::") }

        val cached = keysToCheck.firstNotNullOfOrNull { key -> dao.getLyrics(key) }
            ?: return@withContext null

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
        val cleanedRaw = cleanFetchedLyricsText(rawText)
        val parsedLrc = parseLrc(cleanedRaw)
        val syncedLrc = if (parsedLrc.isNotEmpty()) cleanedRaw else null
        val plain = if (parsedLrc.isNotEmpty()) {
            parsedLrc.joinToString("\n") { it.text }
        } else {
            cleanedRaw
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
        val normalized = normalizeTrackQuery(title, artist)
        dao.deleteLyrics(buildLyricsTrackKey(title, artist))
        if (normalized.cleanTitle.isNotBlank()) {
            dao.deleteLyrics(buildLyricsTrackKey(normalized.cleanTitle, normalized.cleanArtist))
            dao.deleteLyrics(buildLyricsTrackKey(normalized.cleanTitle, normalized.primaryArtist))
        }
    }

    fun observeAllCachedLyrics(): kotlinx.coroutines.flow.Flow<List<LyricsEntity>> =
        dao.observeAllLyrics()

    suspend fun getAllCachedLyricsSnapshot(): List<LyricsEntity> = withContext(Dispatchers.IO) {
        dao.getAllLyricsSnapshot()
    }

    suspend fun deleteCachedLyricsByKey(trackKey: String) = withContext(Dispatchers.IO) {
        dao.deleteLyrics(trackKey)
    }

    suspend fun clearAllCachedLyrics() = withContext(Dispatchers.IO) {
        dao.clearAllLyrics()
    }

    suspend fun saveLocalLyricsResult(
        title: String,
        artist: String,
        local: LocalLyricsResult
    ): LyricsContent = withContext(Dispatchers.IO) {
        val trackKey = buildLyricsTrackKey(title, artist)
        val entity = LyricsEntity(
            trackKey = trackKey,
            title = title.trim(),
            artist = artist.trim(),
            plainLyrics = local.plainLyrics,
            syncedLrc = local.syncedLrc,
            sourceName = local.sourceName
        )
        dao.upsertLyrics(entity)
        LyricsContent(
            trackKey = trackKey,
            title = entity.title,
            artist = entity.artist,
            plainLyrics = local.plainLyrics,
            syncedLines = parseLrc(local.syncedLrc),
            sourceName = local.sourceName,
            fromCache = false
        )
    }


    suspend fun fetchLyrics(
        title: String,
        artist: String,
        album: String = "",
        durationSec: Long = 0L,
        source: LyricsSource = LyricsSource.AUTO
    ): Result<LyricsContent> = withContext(Dispatchers.IO) {
        val normalized = normalizeTrackQuery(title, artist)
        if (normalized.cleanTitle.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Enter a song title to fetch lyrics."))
        }

        val cleanAlbum = if (album.trim().lowercase() in UNKNOWN_ALBUM_VALUES) "" else album.trim()
        val sourcesToTry = when (source) {
            LyricsSource.AUTO -> listOf(
                LyricsSource.LRCLIB,
                LyricsSource.NETEASE,
                LyricsSource.LYRICS_OVH,
                LyricsSource.LYRIST,
                LyricsSource.GENIUS,
                LyricsSource.AZLYRICS
            )
            else -> listOf(source)
        }

        val errorTracker = ErrorTracker()
        for (candidate in sourcesToTry) {
            currentCoroutineContext().ensureActive()
            val fetched = when (candidate) {
                LyricsSource.LRCLIB -> fetchFromLrcLib(normalized, cleanAlbum, durationSec, errorTracker)
                LyricsSource.NETEASE -> fetchFromNetease(normalized, durationSec, errorTracker)
                LyricsSource.GENIUS -> fetchFromGenius(normalized, errorTracker)
                LyricsSource.AZLYRICS -> fetchFromAzLyrics(normalized, errorTracker)
                LyricsSource.LYRICS_OVH -> fetchFromLyricsOvh(normalized, errorTracker)
                LyricsSource.LYRIST -> fetchFromLyrist(normalized, errorTracker)
                LyricsSource.AUTO -> null
            }
            currentCoroutineContext().ensureActive()
            if (fetched != null) {
                val trackKey = buildLyricsTrackKey(title, artist)
                val primaryEntity = LyricsEntity(
                    trackKey = trackKey,
                    title = title.trim(),
                    artist = artist.trim(),
                    plainLyrics = fetched.plainLyrics,
                    syncedLrc = fetched.rawSyncedLrc,
                    sourceName = fetched.sourceName
                )
                dao.upsertLyrics(primaryEntity)

                val normalizedKey = buildLyricsTrackKey(normalized.cleanTitle, normalized.primaryArtist)
                if (normalizedKey != trackKey) {
                    dao.upsertLyrics(primaryEntity.copy(trackKey = normalizedKey))
                }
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

        val errorMessage = when {
            errorTracker.sawNetworkError && !errorTracker.sawAnySuccessfulHttpResponse ->
                "Unable to reach lyrics services. Check your internet connection and try again."
            normalized.cleanArtist.isNotBlank() ->
                "No lyrics found for \"${normalized.cleanTitle}\" by ${normalized.cleanArtist}."
            else ->
                "No lyrics found for \"${normalized.cleanTitle}\"."
        }
        Result.failure(NoSuchElementException(errorMessage))
    }

    private suspend fun fetchFromLrcLib(
        query: NormalizedTrackQuery,
        album: String,
        durationSec: Long,
        errorTracker: ErrorTracker
    ): RemoteLyricsPayload? {
        // 1. Exact /api/get when full track signature is available
        if (query.cleanArtist.isNotBlank() && album.isNotBlank() && durationSec > 0L) {
            val directUrl = buildString {
                append("https://lrclib.net/api/get?track_name=").append(encode(query.cleanTitle))
                append("&artist_name=").append(encode(query.cleanArtist))
                append("&album_name=").append(encode(album))
                append("&duration=").append(durationSec)
            }
            executeGet(directUrl, errorTracker)?.let { body ->
                runCatching { parseLrcLibObject(JSONObject(body)) }.getOrNull()?.let { return it }
            }
        }

        // 2. Build progressive /api/search URLs from most specific to broadest
        val searchUrls = linkedSetOf<String>()
        if (query.cleanArtist.isNotBlank()) {
            searchUrls += "https://lrclib.net/api/search?track_name=${encode(query.cleanTitle)}&artist_name=${encode(query.cleanArtist)}"
            if (query.primaryArtist != query.cleanArtist) {
                searchUrls += "https://lrclib.net/api/search?track_name=${encode(query.cleanTitle)}&artist_name=${encode(query.primaryArtist)}"
            }
            searchUrls += "https://lrclib.net/api/search?q=${encode("${query.primaryArtist} ${query.cleanTitle}")}"
        } else {
            searchUrls += "https://lrclib.net/api/search?track_name=${encode(query.cleanTitle)}"
            searchUrls += "https://lrclib.net/api/search?q=${encode(query.cleanTitle)}"
        }

        if (query.rawCleanTitle != query.cleanTitle) {
            val prefix = if (query.primaryArtist.isNotBlank()) "${query.primaryArtist} " else ""
            searchUrls += "https://lrclib.net/api/search?q=${encode("$prefix${query.rawCleanTitle}")}"
        }

        if (query.cleanArtist.isNotBlank()) {
            // Final LRCLIB fallback: search by title only, relying on pickBestLrcLibCandidate scoring
            searchUrls += "https://lrclib.net/api/search?track_name=${encode(query.cleanTitle)}"
        }

        var bestPlainFallback: RemoteLyricsPayload? = null

        for (url in searchUrls) {
            val body = executeGet(url, errorTracker) ?: continue
            val arr = runCatching { JSONArray(body) }.getOrNull() ?: continue
            val ranked = pickBestLrcLibCandidate(
                arr = arr,
                targetTitle = query.cleanTitle,
                targetArtist = query.cleanArtist,
                primaryArtist = query.primaryArtist,
                targetDurationSec = durationSec
            ) ?: continue

            val payload = RemoteLyricsPayload(
                plainLyrics = ranked.plainLyrics,
                rawSyncedLrc = ranked.rawSyncedLrc,
                sourceName = ranked.sourceName
            )
            if (ranked.rawSyncedLrc != null) {
                return payload
            }
            if (bestPlainFallback == null) {
                bestPlainFallback = payload
            }
        }

        return bestPlainFallback
    }

    private fun parseLrcLibObject(json: JSONObject): RemoteLyricsPayload? {
        if (json.optBoolean("instrumental", false)) return null
        val synced = json.optString("syncedLyrics", "").trim().ifBlank { null }
        val parsedSynced = parseLrc(synced)
        val plainRaw = cleanFetchedLyricsText(json.optString("plainLyrics", ""))
        val plain = plainRaw.ifBlank { parsedSynced.joinToString("\n") { it.text } }
        if (plain.isBlank() && parsedSynced.isEmpty()) return null
        return RemoteLyricsPayload(
            plainLyrics = plain,
            rawSyncedLrc = if (parsedSynced.isNotEmpty()) synced else null,
            sourceName = "LRCLIB"
        )
    }

    private suspend fun fetchFromNetease(
        query: NormalizedTrackQuery,
        durationSec: Long,
        errorTracker: ErrorTracker
    ): RemoteLyricsPayload? {
        val searchTerm = listOf(query.primaryArtist, query.cleanTitle)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { query.cleanTitle }
        if (searchTerm.isBlank()) return null

        val headers = mapOf(
            "Referer" to "https://music.163.com/",
            "Origin" to "https://music.163.com"
        )
        val searchUrl = "https://music.163.com/api/search/get/web?csrf_token=&type=1&offset=0&total=true&limit=6&s=${encode(searchTerm)}"
        val searchBody = executeGet(searchUrl, errorTracker, headers) ?: return null
        val songId = pickBestNeteaseSongId(
            jsonBody = searchBody,
            targetTitle = query.cleanTitle,
            targetArtist = query.cleanArtist,
            primaryArtist = query.primaryArtist,
            targetDurationSec = durationSec
        ) ?: return null

        val lyricUrl = "https://music.163.com/api/song/lyric?os=pc&id=$songId&lv=-1&kv=-1&tv=-1"
        val lyricBody = executeGet(lyricUrl, errorTracker, headers) ?: return null
        return parseNeteaseLyricsResponse(lyricBody)
    }

    private suspend fun fetchFromLyricsOvh(
        query: NormalizedTrackQuery,
        errorTracker: ErrorTracker
    ): RemoteLyricsPayload? {
        val artistsToTry = listOf(query.primaryArtist, query.cleanArtist)
            .filter { it.isNotBlank() }
            .distinct()
        if (artistsToTry.isEmpty()) return null

        val titlesToTry = listOf(query.cleanTitle, query.rawCleanTitle)
            .filter { it.isNotBlank() }
            .distinct()

        for (artistCandidate in artistsToTry) {
            for (titleCandidate in titlesToTry) {
                val url = "https://api.lyrics.ovh/v1/${encodePathSegment(artistCandidate)}/${encodePathSegment(titleCandidate)}"
                val body = executeGet(url, errorTracker) ?: continue
                val lyricsRaw = runCatching { JSONObject(body).optString("lyrics", "") }
                    .getOrNull()
                    .orEmpty()
                val lyrics = cleanFetchedLyricsText(lyricsRaw)
                if (lyrics.isNotBlank()) {
                    val parsedLrc = parseLrc(lyrics)
                    return if (parsedLrc.isNotEmpty()) {
                        RemoteLyricsPayload(
                            plainLyrics = parsedLrc.joinToString("\n") { it.text },
                            rawSyncedLrc = lyrics,
                            sourceName = "Lyrics.ovh"
                        )
                    } else {
                        RemoteLyricsPayload(
                            plainLyrics = lyrics,
                            rawSyncedLrc = null,
                            sourceName = "Lyrics.ovh"
                        )
                    }
                }
            }
        }
        return null
    }

    private suspend fun fetchFromLyrist(
        query: NormalizedTrackQuery,
        errorTracker: ErrorTracker
    ): RemoteLyricsPayload? {
        val artistsToTry = listOf(query.primaryArtist, query.cleanArtist, "")
            .distinct()
            .filter { it.isNotBlank() || query.cleanArtist.isBlank() }

        val titlePath = encodePathSegment(query.cleanTitle)
        for (artistCandidate in artistsToTry) {
            val artistPath = if (artistCandidate.isNotBlank()) "/${encodePathSegment(artistCandidate)}" else ""
            val url = "https://lyrist.vercel.app/api/$titlePath$artistPath"
            val body = executeGet(url, errorTracker) ?: continue
            val lyricsRaw = runCatching { JSONObject(body).optString("lyrics", "") }
                .getOrNull()
                .orEmpty()
            val lyrics = cleanFetchedLyricsText(lyricsRaw)
            if (lyrics.isNotBlank()) {
                val parsedLrc = parseLrc(lyrics)
                return if (parsedLrc.isNotEmpty()) {
                    RemoteLyricsPayload(
                        plainLyrics = parsedLrc.joinToString("\n") { it.text },
                        rawSyncedLrc = lyrics,
                        sourceName = "Lyrist"
                    )
                } else {
                    RemoteLyricsPayload(
                        plainLyrics = lyrics,
                        rawSyncedLrc = null,
                        sourceName = "Lyrist"
                    )
                }
            }
        }
        return null
    }

    private suspend fun fetchFromGenius(
        query: NormalizedTrackQuery,
        errorTracker: ErrorTracker
    ): RemoteLyricsPayload? {
        val searchTerm = listOf(query.primaryArtist, query.cleanTitle)
            .filter { it.isNotBlank() }
            .joinToString(" ")
        if (searchTerm.isBlank()) return null

        val searchUrl = "https://genius.com/api/search/multi?per_page=5&q=${encode(searchTerm)}"
        val searchBody = executeGet(searchUrl, errorTracker) ?: return null
        val songPath = extractGeniusBestSongUrl(searchBody, query) ?: return null

        val pageHtml = executeGet(songPath, errorTracker) ?: return null
        val extracted = parseGeniusLyricsFromHtml(pageHtml)
        if (extracted.isBlank()) return null
        return RemoteLyricsPayload(
            plainLyrics = extracted,
            rawSyncedLrc = null,
            sourceName = "Genius"
        )
    }

    private fun extractGeniusBestSongUrl(jsonBody: String, query: NormalizedTrackQuery): String? {
        return runCatching {
            val root = JSONObject(jsonBody)
            val sections = root.optJSONObject("response")?.optJSONArray("sections") ?: return null
            val normTitle = normalizeForComparison(query.cleanTitle)
            val normArtist = normalizeForComparison(query.primaryArtist)

            for (s in 0 until sections.length()) {
                val section = sections.optJSONObject(s) ?: continue
                if (section.optString("type") != "song") continue
                val hits = section.optJSONArray("hits") ?: continue
                var fallbackUrl: String? = null
                for (h in 0 until hits.length()) {
                    val result = hits.optJSONObject(h)?.optJSONObject("result") ?: continue
                    val url = result.optString("url", "").trim()
                    if (!url.startsWith("https://genius.com/")) continue
                    if (fallbackUrl == null) fallbackUrl = url

                    val hitTitle = normalizeForComparison(cleanTrackTitle(result.optString("title", "")))
                    val hitArtist = normalizeForComparison(result.optJSONObject("primary_artist")?.optString("name", "").orEmpty())
                    val titleOk = hitTitle.contains(normTitle) || normTitle.contains(hitTitle) ||
                        tokenOverlapRatio(hitTitle, normTitle) >= 0.5
                    val artistOk = normArtist.isBlank() || hitArtist.contains(normArtist) ||
                        normArtist.contains(hitArtist) || tokenOverlapRatio(hitArtist, normArtist) >= 0.5
                    if (titleOk && artistOk) return url
                }
                if (fallbackUrl != null) return fallbackUrl
            }
            null
        }.getOrNull()
    }

    private fun parseGeniusLyricsFromHtml(html: String): String {
        val containerRegex = Regex(
            """<div[^>]*data-lyrics-container="true"[^>]*>(.*?)</div>(?=\s*<div|\s*</div|\s*<script)""",
            setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
        )
        val matches = containerRegex.findAll(html).toList()
        if (matches.isEmpty()) return ""
        val joined = matches.joinToString("\n") { m ->
            htmlFragmentToText(m.groupValues[1])
        }
        return cleanFetchedLyricsText(joined)
    }

    private suspend fun fetchFromAzLyrics(
        query: NormalizedTrackQuery,
        errorTracker: ErrorTracker
    ): RemoteLyricsPayload? {
        if (query.primaryArtist.isBlank() || query.cleanTitle.isBlank()) return null
        val artistSlug = toAzLyricsSlug(query.primaryArtist.removePrefix("The ").removePrefix("the "))
        val titleSlug = toAzLyricsSlug(query.cleanTitle)
        if (artistSlug.isBlank() || titleSlug.isBlank()) return null

        val url = "https://www.azlyrics.com/lyrics/$artistSlug/$titleSlug.html"
        val html = executeGet(url, errorTracker) ?: return null
        val markerRegex = Regex(
            """<!-- Usage of azlyrics\.com content by any third-party lyrics provider is prohibited by our licensing agreement\. Sorry about that\. -->\s*(.*?)</div>""",
            setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
        )
        val rawBlock = markerRegex.find(html)?.groupValues?.getOrNull(1) ?: return null
        val cleaned = cleanFetchedLyricsText(htmlFragmentToText(rawBlock))
        if (cleaned.length < 25) return null
        return RemoteLyricsPayload(
            plainLyrics = cleaned,
            rawSyncedLrc = null,
            sourceName = "AZLyrics"
        )
    }

    private fun toAzLyricsSlug(value: String): String {
        return value.lowercase()
            .replace(Regex("""[^a-z0-9]"""), "")
    }

    private fun htmlFragmentToText(fragment: String): String {
        return fragment
            .replace(Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("""</p>""", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("""<[^>]+>"""), "")
            .replace("&nbsp;", " ")
            .trim()
    }

    private suspend fun executeGet(
        url: String,
        errorTracker: ErrorTracker,
        headers: Map<String, String> = emptyMap()
    ): String? {
        currentCoroutineContext().ensureActive()
        val result = httpFetcher?.invoke(url) ?: executeOkHttpGet(url, headers)
        return when (result) {
            is HttpFetchResult.Success -> {
                errorTracker.sawAnySuccessfulHttpResponse = true
                result.body
            }
            is HttpFetchResult.HttpError -> {
                // 404 means the server was reached and responded cleanly with no match
                if (result.code in 400..499 && result.code != 429) {
                    errorTracker.sawAnySuccessfulHttpResponse = true
                }
                null
            }
            is HttpFetchResult.NetworkError -> {
                errorTracker.sawNetworkError = true
                null
            }
        }
    }

    private suspend fun executeOkHttpGet(
        url: String,
        headers: Map<String, String> = emptyMap()
    ): HttpFetchResult {
        val reqBuilder = Request.Builder()
            .url(url)
            .header("User-Agent", "BitFlowMusicPlayer/1.0 (Android)")
        headers.forEach { (name, value) -> reqBuilder.header(name, value) }
        val call = client.newCall(reqBuilder.build())
        val cancelHandle = currentCoroutineContext()[Job]?.invokeOnCompletion { cause ->
            if (cause != null) {
                call.cancel()
            }
        }
        return try {
            call.execute().use { resp ->
                if (!resp.isSuccessful) {
                    HttpFetchResult.HttpError(resp.code)
                } else {
                    HttpFetchResult.Success(resp.body?.string().orEmpty())
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            currentCoroutineContext().ensureActive()
            HttpFetchResult.NetworkError(e.message ?: "Network error")
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            HttpFetchResult.NetworkError(e.message ?: "Request failed")
        } finally {
            cancelHandle?.dispose()
        }
    }

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

    private fun encodePathSegment(value: String): String =
        URLEncoder.encode(value.replace("/", " "), "UTF-8").replace("+", "%20")

    private class ErrorTracker {
        var sawAnySuccessfulHttpResponse: Boolean = false
        var sawNetworkError: Boolean = false
    }
}

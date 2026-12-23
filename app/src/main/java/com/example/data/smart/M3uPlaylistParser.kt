package com.example.data.smart

import com.example.data.local.SongEntity
import java.net.URLDecoder
import java.util.Locale

data class M3uEntry(
    val path: String,
    val extInfTitle: String? = null,
    val extInfArtist: String? = null
)

data class M3uParseResult(
    val suggestedName: String?,
    val entries: List<M3uEntry>
)

data class M3uMatchResult(
    val playlistName: String,
    val matchedSongs: List<SongEntity>,
    val unmatchedCount: Int,
    val totalEntries: Int
)

/**
 * Pure Kotlin parser & library matcher for `.m3u` / `.m3u8` playlist files.
 * Handles UTF-8 BOM, `#PLAYLIST:`, `#EXTINF:`, Windows/Unix separators, and URL-encoded paths.
 */
object M3uPlaylistParser {
    private val AUDIO_EXT_REGEX = Regex("""\.(mp3|flac|m4a|wav|ogg|opus|aac|wma|alac)$""", RegexOption.IGNORE_CASE)
    private val WHITESPACE_REGEX = Regex("""\s+""")

    fun parse(rawContent: String, fallbackFileName: String? = null): M3uParseResult {
        val cleaned = rawContent.removePrefix("\uFEFF")
        var playlistName: String? = null
        var pendingArtist: String? = null
        var pendingTitle: String? = null
        val entries = mutableListOf<M3uEntry>()

        cleaned.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEach

            when {
                line.startsWith("#PLAYLIST:", ignoreCase = true) -> {
                    playlistName = line.substringAfter(':').trim().takeIf { it.isNotEmpty() }
                }
                line.startsWith("#EXTINF:", ignoreCase = true) -> {
                    val info = line.substringAfter(',').trim()
                    if (info.isNotEmpty()) {
                        val dashIdx = info.indexOf(" - ")
                        if (dashIdx > 0) {
                            pendingArtist = info.substring(0, dashIdx).trim().takeIf { it.isNotEmpty() }
                            pendingTitle = info.substring(dashIdx + 3).trim().takeIf { it.isNotEmpty() }
                        } else {
                            pendingArtist = null
                            pendingTitle = info
                        }
                    }
                }
                line.startsWith("#") -> {
                    // Ignore other comments / directives (#EXTM3U, #EXTGRP, etc.)
                }
                else -> {
                    entries += M3uEntry(
                        path = line,
                        extInfTitle = pendingTitle,
                        extInfArtist = pendingArtist
                    )
                    pendingArtist = null
                    pendingTitle = null
                }
            }
        }

        val derivedFallback = fallbackFileName
            ?.substringAfterLast('/')
            ?.substringAfterLast('\\')
            ?.replace(Regex("""\.m3u8?$""", RegexOption.IGNORE_CASE), "")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        return M3uParseResult(
            suggestedName = playlistName ?: derivedFallback,
            entries = entries
        )
    }

    fun matchAgainstLibrary(
        parsed: M3uParseResult,
        librarySongs: List<SongEntity>,
        defaultName: String = "Imported Playlist"
    ): M3uMatchResult {
        val byFileName = librarySongs.groupBy { normalizeFileName(it.displayName) }
        val byUriTail = librarySongs.groupBy { normalizeFileName(decodeSafe(it.uri.substringAfterLast('/'))) }
        val byFolderAndFile = librarySongs.groupBy {
            "${it.folderName.trim().lowercase(Locale.ROOT)}/${normalizeFileName(it.displayName)}"
        }
        val byTitleAndArtist = librarySongs.groupBy {
            "${normalizeText(it.title)}::${normalizeText(it.artist)}"
        }
        val byTitle = librarySongs.groupBy { normalizeText(it.title) }

        val matched = mutableListOf<SongEntity>()
        val seenIds = mutableSetOf<Long>()
        var unmatched = 0

        for (entry in parsed.entries) {
            val normalizedPath = decodeSafe(entry.path).replace('\\', '/').trim()
            val fileName = normalizeFileName(normalizedPath.substringAfterLast('/'))
            val parentFolder = normalizedPath.substringBeforeLast('/', "")
                .substringAfterLast('/')
                .trim()
                .lowercase(Locale.ROOT)
            val fileStem = normalizeText(fileName.replace(AUDIO_EXT_REGEX, ""))

            val candidate: SongEntity? =
                (if (parentFolder.isNotEmpty() && fileName.isNotEmpty()) {
                    byFolderAndFile["$parentFolder/$fileName"]?.firstOrNull()
                } else null)
                    ?: byFileName[fileName]?.firstOrNull()
                    ?: byUriTail[fileName]?.firstOrNull()
                    ?: run {
                        val t = entry.extInfTitle?.let(::normalizeText).orEmpty()
                        val a = entry.extInfArtist?.let(::normalizeText).orEmpty()
                        when {
                            t.isNotEmpty() && a.isNotEmpty() -> byTitleAndArtist["$t::$a"]?.firstOrNull()
                                ?: byTitle[t]?.firstOrNull()
                            t.isNotEmpty() -> byTitle[t]?.firstOrNull()
                            fileStem.isNotEmpty() -> byTitle[fileStem]?.firstOrNull()
                            else -> null
                        }
                    }

            if (candidate != null) {
                if (seenIds.add(candidate.id)) {
                    matched += candidate
                }
            } else {
                unmatched++
            }
        }

        return M3uMatchResult(
            playlistName = parsed.suggestedName?.takeIf { it.isNotBlank() } ?: defaultName,
            matchedSongs = matched,
            unmatchedCount = unmatched,
            totalEntries = parsed.entries.size
        )
    }

    private fun decodeSafe(raw: String): String {
        return runCatching { URLDecoder.decode(raw, "UTF-8") }.getOrDefault(raw)
    }

    private fun normalizeFileName(raw: String): String {
        return raw.substringAfterLast('/').substringAfterLast('\\')
            .trim()
            .lowercase(Locale.ROOT)
    }

    private fun normalizeText(raw: String): String {
        return raw.trim()
            .lowercase(Locale.ROOT)
            .replace('_', ' ')
            .replace(WHITESPACE_REGEX, " ")
            .trim()
    }
}

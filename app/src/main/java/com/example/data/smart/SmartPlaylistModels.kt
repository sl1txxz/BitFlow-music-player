package com.example.data.smart

import com.example.data.local.SmartPlaylistEntity
import com.example.data.local.SongEntity
import org.json.JSONArray
import org.json.JSONObject

enum class SmartPlaylistRuleField(
    val label: String,
    val isNumeric: Boolean = false,
    val isBoolean: Boolean = false
) {
    TITLE("Title"),
    ARTIST("Artist"),
    ALBUM("Album"),
    GENRE("Genre"),
    FOLDER("Folder"),
    YEAR("Year", isNumeric = true),
    DURATION_SEC("Duration (sec)", isNumeric = true),
    PLAY_COUNT("Play count", isNumeric = true),
    ADDED_DAYS_AGO("Added within (days)", isNumeric = true),
    PLAYED_DAYS_AGO("Played within (days)", isNumeric = true),
    FAVORITE("Favorite", isBoolean = true)
}

enum class SmartPlaylistOperator(val label: String) {
    CONTAINS("contains"),
    NOT_CONTAINS("does not contain"),
    EQUALS("equals"),
    GREATER_THAN("greater than"),
    LESS_THAN("less than"),
    IS_TRUE("is yes"),
    IS_FALSE("is no")
}

enum class SmartPlaylistSortField(val label: String) {
    DATE_ADDED("Date added"),
    LAST_PLAYED("Last played"),
    PLAY_COUNT("Play count"),
    TITLE("Title"),
    ARTIST("Artist"),
    DURATION("Duration"),
    YEAR("Year")
}

data class SmartPlaylistRule(
    val field: SmartPlaylistRuleField = SmartPlaylistRuleField.ARTIST,
    val operator: SmartPlaylistOperator = SmartPlaylistOperator.CONTAINS,
    val value: String = ""
) {
    fun validOperators(): List<SmartPlaylistOperator> = Companion.operatorsFor(field)

    companion object {
        fun operatorsFor(field: SmartPlaylistRuleField): List<SmartPlaylistOperator> = when {
            field.isBoolean -> listOf(SmartPlaylistOperator.IS_TRUE, SmartPlaylistOperator.IS_FALSE)
            field == SmartPlaylistRuleField.ADDED_DAYS_AGO ||
                field == SmartPlaylistRuleField.PLAYED_DAYS_AGO -> listOf(SmartPlaylistOperator.LESS_THAN)
            field.isNumeric -> listOf(
                SmartPlaylistOperator.GREATER_THAN,
                SmartPlaylistOperator.LESS_THAN,
                SmartPlaylistOperator.EQUALS
            )
            else -> listOf(
                SmartPlaylistOperator.CONTAINS,
                SmartPlaylistOperator.NOT_CONTAINS,
                SmartPlaylistOperator.EQUALS
            )
        }
    }
}

data class SmartPlaylistDefinition(
    val id: Long,
    val name: String,
    val subtitle: String = "",
    val matchAll: Boolean = true,
    val rules: List<SmartPlaylistRule> = emptyList(),
    val sortField: SmartPlaylistSortField = SmartPlaylistSortField.DATE_ADDED,
    val sortDescending: Boolean = true,
    val limitCount: Int = 0,
    val isBuiltIn: Boolean = false,
    val createdAtMs: Long = 0L
) {
    fun toEntity(): SmartPlaylistEntity = SmartPlaylistEntity(
        id = if (isBuiltIn || id < 0L) 0L else id,
        name = name.trim().ifBlank { "Smart Playlist" },
        matchAll = matchAll,
        rulesJson = SmartPlaylistCodec.encodeRules(rules),
        sortField = sortField.name,
        sortDescending = sortDescending,
        limitCount = limitCount.coerceAtLeast(0),
        createdAtMs = if (createdAtMs > 0L) createdAtMs else System.currentTimeMillis()
    )

    companion object {
        fun fromEntity(entity: SmartPlaylistEntity): SmartPlaylistDefinition {
            val rules = SmartPlaylistCodec.decodeRules(entity.rulesJson)
            val sort = SmartPlaylistSortField.entries.firstOrNull {
                it.name.equals(entity.sortField, ignoreCase = true)
            } ?: SmartPlaylistSortField.DATE_ADDED
            val ruleSummary = "${rules.size} rule${if (rules.size == 1) "" else "s"} • " +
                if (entity.matchAll) "Match all" else "Match any"
            return SmartPlaylistDefinition(
                id = entity.id,
                name = entity.name,
                subtitle = ruleSummary,
                matchAll = entity.matchAll,
                rules = rules,
                sortField = sort,
                sortDescending = entity.sortDescending,
                limitCount = entity.limitCount.coerceAtLeast(0),
                isBuiltIn = false,
                createdAtMs = entity.createdAtMs
            )
        }

        val BUILT_IN_PRESETS: List<SmartPlaylistDefinition> = listOf(
            SmartPlaylistDefinition(
                id = -101L,
                name = "Never Played",
                subtitle = "Zero plays so far",
                matchAll = true,
                rules = listOf(
                    SmartPlaylistRule(
                        field = SmartPlaylistRuleField.PLAY_COUNT,
                        operator = SmartPlaylistOperator.EQUALS,
                        value = "0"
                    )
                ),
                sortField = SmartPlaylistSortField.DATE_ADDED,
                sortDescending = true,
                isBuiltIn = true
            ),
            SmartPlaylistDefinition(
                id = -102L,
                name = "Most Played",
                subtitle = "Heavy rotation tracks",
                matchAll = true,
                rules = listOf(
                    SmartPlaylistRule(
                        field = SmartPlaylistRuleField.PLAY_COUNT,
                        operator = SmartPlaylistOperator.GREATER_THAN,
                        value = "0"
                    )
                ),
                sortField = SmartPlaylistSortField.PLAY_COUNT,
                sortDescending = true,
                limitCount = 50,
                isBuiltIn = true
            ),
            SmartPlaylistDefinition(
                id = -103L,
                name = "Added This Week",
                subtitle = "New in the last 7 days",
                matchAll = true,
                rules = listOf(
                    SmartPlaylistRule(
                        field = SmartPlaylistRuleField.ADDED_DAYS_AGO,
                        operator = SmartPlaylistOperator.LESS_THAN,
                        value = "7"
                    )
                ),
                sortField = SmartPlaylistSortField.DATE_ADDED,
                sortDescending = true,
                isBuiltIn = true
            ),
            SmartPlaylistDefinition(
                id = -104L,
                name = "Long Tracks",
                subtitle = "Over 6 minutes",
                matchAll = true,
                rules = listOf(
                    SmartPlaylistRule(
                        field = SmartPlaylistRuleField.DURATION_SEC,
                        operator = SmartPlaylistOperator.GREATER_THAN,
                        value = "360"
                    )
                ),
                sortField = SmartPlaylistSortField.DURATION,
                sortDescending = true,
                isBuiltIn = true
            ),
            SmartPlaylistDefinition(
                id = -105L,
                name = "Favorites",
                subtitle = "All hearted songs",
                matchAll = true,
                rules = listOf(
                    SmartPlaylistRule(
                        field = SmartPlaylistRuleField.FAVORITE,
                        operator = SmartPlaylistOperator.IS_TRUE,
                        value = ""
                    )
                ),
                sortField = SmartPlaylistSortField.TITLE,
                sortDescending = false,
                isBuiltIn = true
            ),
            SmartPlaylistDefinition(
                id = -106L,
                name = "Recent Gems",
                subtitle = "Played in last 14 days",
                matchAll = true,
                rules = listOf(
                    SmartPlaylistRule(
                        field = SmartPlaylistRuleField.PLAYED_DAYS_AGO,
                        operator = SmartPlaylistOperator.LESS_THAN,
                        value = "14"
                    )
                ),
                sortField = SmartPlaylistSortField.LAST_PLAYED,
                sortDescending = true,
                limitCount = 40,
                isBuiltIn = true
            )
        )
    }
}

object SmartPlaylistCodec {
    fun encodeRules(rules: List<SmartPlaylistRule>): String {
        val arr = JSONArray()
        rules.forEach { rule ->
            arr.put(
                JSONObject().apply {
                    put("field", rule.field.name)
                    put("operator", rule.operator.name)
                    put("value", rule.value)
                }
            )
        }
        return arr.toString()
    }

    fun decodeRules(raw: String?): List<SmartPlaylistRule> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val field = SmartPlaylistRuleField.entries.firstOrNull {
                        it.name.equals(obj.optString("field"), ignoreCase = true)
                    } ?: continue
                    val op = SmartPlaylistOperator.entries.firstOrNull {
                        it.name.equals(obj.optString("operator"), ignoreCase = true)
                    } ?: SmartPlaylistRule.operatorsFor(field).first()
                    add(
                        SmartPlaylistRule(
                            field = field,
                            operator = op,
                            value = obj.optString("value", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}

object SmartPlaylistEvaluator {
    private const val DAY_MS = 86_400_000L

    fun evaluate(
        definition: SmartPlaylistDefinition,
        songs: List<SongEntity>,
        nowMs: Long = System.currentTimeMillis()
    ): List<SongEntity> {
        val activeRules = definition.rules.filter { isRuleUsable(it) }
        val filtered = if (activeRules.isEmpty()) {
            songs
        } else {
            songs.filter { song ->
                if (definition.matchAll) {
                    activeRules.all { matchesRule(song, it, nowMs) }
                } else {
                    activeRules.any { matchesRule(song, it, nowMs) }
                }
            }
        }

        val comparator = when (definition.sortField) {
            SmartPlaylistSortField.DATE_ADDED -> compareBy<SongEntity> { it.dateAddedSec }
            SmartPlaylistSortField.LAST_PLAYED -> compareBy<SongEntity> { it.lastPlayedAt }
            SmartPlaylistSortField.PLAY_COUNT -> compareBy<SongEntity> { it.playCount }
            SmartPlaylistSortField.TITLE -> compareBy<SongEntity> { it.title.lowercase() }
            SmartPlaylistSortField.ARTIST -> compareBy<SongEntity> { it.artist.lowercase() }
            SmartPlaylistSortField.DURATION -> compareBy<SongEntity> { it.durationMs }
            SmartPlaylistSortField.YEAR -> compareBy<SongEntity> { it.year }
        }
        val orderedComparator = (if (definition.sortDescending) comparator.reversed() else comparator)
            .thenBy { it.title.lowercase() }
            .thenBy { it.id }
        val ordered = filtered.sortedWith(orderedComparator)
        return if (definition.limitCount > 0) ordered.take(definition.limitCount) else ordered
    }

    private fun isRuleUsable(rule: SmartPlaylistRule): Boolean {
        if (rule.field.isBoolean) return true
        return rule.value.trim().isNotEmpty()
    }

    private fun matchesRule(song: SongEntity, rule: SmartPlaylistRule, nowMs: Long): Boolean {
        val query = rule.value.trim()
        return when (rule.field) {
            SmartPlaylistRuleField.TITLE -> matchesText(song.title, rule.operator, query)
            SmartPlaylistRuleField.ARTIST -> matchesText(song.artist, rule.operator, query)
            SmartPlaylistRuleField.ALBUM -> matchesText(song.album, rule.operator, query)
            SmartPlaylistRuleField.GENRE -> matchesText(song.genre, rule.operator, query)
            SmartPlaylistRuleField.FOLDER -> matchesText(song.folderName, rule.operator, query)
            SmartPlaylistRuleField.YEAR -> matchesNumber(song.year.toDouble(), rule.operator, query)
            SmartPlaylistRuleField.DURATION_SEC -> matchesNumber(song.durationMs / 1000.0, rule.operator, query)
            SmartPlaylistRuleField.PLAY_COUNT -> matchesNumber(song.playCount.toDouble(), rule.operator, query)
            SmartPlaylistRuleField.ADDED_DAYS_AGO -> {
                val days = query.toDoubleOrNull() ?: return false
                if (song.dateAddedSec <= 0L) return false
                val cutoffMs = nowMs - (days * DAY_MS).toLong()
                song.dateAddedSec * 1000L >= cutoffMs
            }
            SmartPlaylistRuleField.PLAYED_DAYS_AGO -> {
                val days = query.toDoubleOrNull() ?: return false
                if (song.lastPlayedAt <= 0L) return false
                val cutoffMs = nowMs - (days * DAY_MS).toLong()
                song.lastPlayedAt >= cutoffMs
            }
            SmartPlaylistRuleField.FAVORITE -> {
                if (rule.operator == SmartPlaylistOperator.IS_FALSE) !song.isFavorite else song.isFavorite
            }
        }
    }

    private fun matchesText(actual: String, op: SmartPlaylistOperator, query: String): Boolean {
        return when (op) {
            SmartPlaylistOperator.CONTAINS -> actual.contains(query, ignoreCase = true)
            SmartPlaylistOperator.NOT_CONTAINS -> !actual.contains(query, ignoreCase = true)
            SmartPlaylistOperator.EQUALS -> actual.equals(query, ignoreCase = true)
            else -> actual.contains(query, ignoreCase = true)
        }
    }

    private fun matchesNumber(actual: Double, op: SmartPlaylistOperator, query: String): Boolean {
        val target = query.toDoubleOrNull() ?: return false
        return when (op) {
            SmartPlaylistOperator.GREATER_THAN -> actual > target
            SmartPlaylistOperator.LESS_THAN -> actual < target
            SmartPlaylistOperator.EQUALS -> actual == target
            else -> actual >= target
        }
    }
}

package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.lyrics.LyricsSource
import com.example.data.model.RepeatMode
import com.example.data.model.SortOrder
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.NowPlayingLook
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sonora_prefs")

enum class NowPlayingControlsPlacement(val label: String) {
    BELOW_SEEK_BAR("Below Seek"),
    ABOVE_SEEK_BAR("Above Seek")
}

enum class NowPlayingLyricsPlacement(val label: String) {
    ABOVE_SEEK_BAR("Above Seek"),
    BELOW_SEEK_BAR("Below Seek"),
    BELOW_CONTROLS("Below Buttons")
}

enum class NowPlayingControlsAlignment(val label: String) {
    LEFT("Left"),
    CENTER("Center"),
    RIGHT("Right")
}

enum class NowPlayingButtonOrder(val label: String) {
    PREV_PLAY_NEXT("Prev • Play • Next"),
    PLAY_PREV_NEXT("Play • Prev • Next"),
    NEXT_PLAY_PREV("Next • Play • Prev")
}

data class UserPreferences(
    val sortOrder: SortOrder = SortOrder.DATE_MODIFIED,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val dynamicColor: Boolean = false,
    val albumArtTheme: Boolean = false,
    val nowPlayingLook: NowPlayingLook = NowPlayingLook.DEFAULT,
    val lastSyncMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val playbackPitch: Float = 1.0f,
    val preferredLyricsSource: LyricsSource = LyricsSource.AUTO,
    val autoFetchLyrics: Boolean = true,
    val albumArtScale: Float = 1.0f,
    val controlsPlacement: NowPlayingControlsPlacement = NowPlayingControlsPlacement.BELOW_SEEK_BAR,
    val controlsAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.CENTER,
    val buttonOrder: NowPlayingButtonOrder = NowPlayingButtonOrder.PREV_PLAY_NEXT,
    val controlsAlpha: Float = 1.0f,
    val lyricsPlacement: NowPlayingLyricsPlacement = NowPlayingLyricsPlacement.BELOW_SEEK_BAR,
    val lyricsAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.LEFT
)

object SettingsBackupCodec {
    private const val SCHEMA_VERSION = 1

    fun exportToJson(prefs: UserPreferences, exportedAtMs: Long = System.currentTimeMillis()): String {
        val settingsObj = JSONObject().apply {
            put("sortOrder", prefs.sortOrder.name)
            put("shuffleEnabled", prefs.shuffleEnabled)
            put("repeatMode", prefs.repeatMode.name)
            put("themeMode", prefs.themeMode.name)
            put("dynamicColor", prefs.dynamicColor)
            put("albumArtTheme", prefs.albumArtTheme)
            put("nowPlayingLook", prefs.nowPlayingLook.name)
            put("playbackSpeed", prefs.playbackSpeed.toDouble())
            put("playbackPitch", prefs.playbackPitch.toDouble())
            put("preferredLyricsSource", prefs.preferredLyricsSource.name)
            put("autoFetchLyrics", prefs.autoFetchLyrics)
            put("albumArtScale", prefs.albumArtScale.toDouble())
            put("controlsPlacement", prefs.controlsPlacement.name)
            put("controlsAlignment", prefs.controlsAlignment.name)
            put("buttonOrder", prefs.buttonOrder.name)
            put("controlsAlpha", prefs.controlsAlpha.toDouble())
            put("lyricsPlacement", prefs.lyricsPlacement.name)
            put("lyricsAlignment", prefs.lyricsAlignment.name)
        }
        return JSONObject().apply {
            put("app", "EchoX")
            put("schemaVersion", SCHEMA_VERSION)
            put("exportedAtMs", exportedAtMs)
            put("settings", settingsObj)
        }.toString(2)
    }

    fun importFromJson(rawJson: String): Result<UserPreferences> = runCatching {
        val trimmed = rawJson.trim()
        require(trimmed.isNotEmpty()) { "Backup file is empty." }
        val root = JSONObject(trimmed)
        val settings = root.optJSONObject("settings") ?: root
        require(
            settings.has("themeMode") ||
                settings.has("nowPlayingLook") ||
                settings.has("albumArtScale") ||
                settings.has("controlsAlpha") ||
                settings.has("sortOrder")
        ) {
            "File does not contain valid EchoX settings."
        }

        val defaults = UserPreferences()
        UserPreferences(
            sortOrder = settings.optString("sortOrder", defaults.sortOrder.name)
                .let { SortOrder.fromName(it) },
            shuffleEnabled = settings.optBoolean("shuffleEnabled", defaults.shuffleEnabled),
            repeatMode = settings.optString("repeatMode", defaults.repeatMode.name)
                .let { name -> RepeatMode.entries.firstOrNull { it.name == name } ?: defaults.repeatMode },
            themeMode = settings.optString("themeMode", defaults.themeMode.name)
                .let { name -> AppThemeMode.entries.firstOrNull { it.name == name } ?: defaults.themeMode },
            dynamicColor = settings.optBoolean("dynamicColor", defaults.dynamicColor),
            albumArtTheme = settings.optBoolean("albumArtTheme", defaults.albumArtTheme),
            nowPlayingLook = settings.optString("nowPlayingLook", defaults.nowPlayingLook.name)
                .let { name -> NowPlayingLook.entries.firstOrNull { it.name == name } ?: defaults.nowPlayingLook },
            lastSyncMs = defaults.lastSyncMs,
            playbackSpeed = settings.optDouble("playbackSpeed", defaults.playbackSpeed.toDouble())
                .toFloat().coerceIn(0.5f, 2.0f),
            playbackPitch = settings.optDouble("playbackPitch", defaults.playbackPitch.toDouble())
                .toFloat().coerceIn(0.5f, 2.0f),
            preferredLyricsSource = settings.optString("preferredLyricsSource", defaults.preferredLyricsSource.name)
                .let { name -> LyricsSource.entries.firstOrNull { it.name == name } ?: defaults.preferredLyricsSource },
            autoFetchLyrics = settings.optBoolean("autoFetchLyrics", defaults.autoFetchLyrics),
            albumArtScale = settings.optDouble("albumArtScale", defaults.albumArtScale.toDouble())
                .toFloat().coerceIn(0.55f, 1.15f),
            controlsPlacement = settings.optString("controlsPlacement", defaults.controlsPlacement.name)
                .let { name ->
                    NowPlayingControlsPlacement.entries.firstOrNull { it.name == name } ?: defaults.controlsPlacement
                },
            controlsAlignment = settings.optString("controlsAlignment", defaults.controlsAlignment.name)
                .let { name ->
                    NowPlayingControlsAlignment.entries.firstOrNull { it.name == name } ?: defaults.controlsAlignment
                },
            buttonOrder = settings.optString("buttonOrder", defaults.buttonOrder.name)
                .let { name ->
                    NowPlayingButtonOrder.entries.firstOrNull { it.name == name } ?: defaults.buttonOrder
                },
            controlsAlpha = settings.optDouble("controlsAlpha", defaults.controlsAlpha.toDouble())
                .toFloat().coerceIn(0.15f, 1.0f),
            lyricsPlacement = settings.optString("lyricsPlacement", defaults.lyricsPlacement.name)
                .let { name ->
                    NowPlayingLyricsPlacement.entries.firstOrNull { it.name == name } ?: defaults.lyricsPlacement
                },
            lyricsAlignment = settings.optString("lyricsAlignment", defaults.lyricsAlignment.name)
                .let { name ->
                    NowPlayingControlsAlignment.entries.firstOrNull { it.name == name } ?: defaults.lyricsAlignment
                }
        )
    }
}

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val SHUFFLE_ENABLED = booleanPreferencesKey("shuffle_enabled")
        val REPEAT_MODE = stringPreferencesKey("repeat_mode")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val ALBUM_ART_THEME = booleanPreferencesKey("album_art_theme")
        val NOW_PLAYING_LOOK = stringPreferencesKey("now_playing_look")
        val LAST_SYNC_MS = longPreferencesKey("last_sync_ms")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val PLAYBACK_PITCH = floatPreferencesKey("playback_pitch")
        val LYRICS_SOURCE = stringPreferencesKey("preferred_lyrics_source")
        val AUTO_FETCH_LYRICS = booleanPreferencesKey("auto_fetch_lyrics")
        val ALBUM_ART_SCALE = floatPreferencesKey("now_playing_art_scale")
        val CONTROLS_PLACEMENT = stringPreferencesKey("now_playing_controls_placement")
        val CONTROLS_ALIGNMENT = stringPreferencesKey("now_playing_controls_alignment")
        val BUTTON_ORDER = stringPreferencesKey("now_playing_button_order")
        val CONTROLS_ALPHA = floatPreferencesKey("now_playing_controls_alpha")
        val LYRICS_PLACEMENT = stringPreferencesKey("now_playing_lyrics_placement")
        val LYRICS_ALIGNMENT = stringPreferencesKey("now_playing_lyrics_alignment")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            sortOrder = SortOrder.fromName(prefs[Keys.SORT_ORDER]),
            shuffleEnabled = prefs[Keys.SHUFFLE_ENABLED] ?: false,
            repeatMode = prefs[Keys.REPEAT_MODE]?.let { name ->
                RepeatMode.entries.firstOrNull { it.name == name }
            } ?: RepeatMode.OFF,
            themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                AppThemeMode.entries.firstOrNull { it.name == name }
            } ?: AppThemeMode.DARK,
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            albumArtTheme = prefs[Keys.ALBUM_ART_THEME] ?: false,
            nowPlayingLook = prefs[Keys.NOW_PLAYING_LOOK]?.let { name ->
                NowPlayingLook.entries.firstOrNull { it.name == name }
            } ?: NowPlayingLook.DEFAULT,
            lastSyncMs = prefs[Keys.LAST_SYNC_MS] ?: 0L,
            playbackSpeed = (prefs[Keys.PLAYBACK_SPEED] ?: 1.0f).coerceIn(0.5f, 2.0f),
            playbackPitch = (prefs[Keys.PLAYBACK_PITCH] ?: 1.0f).coerceIn(0.5f, 2.0f),
            preferredLyricsSource = prefs[Keys.LYRICS_SOURCE]?.let { name ->
                LyricsSource.entries.firstOrNull { it.name == name }
            } ?: LyricsSource.AUTO,
            autoFetchLyrics = prefs[Keys.AUTO_FETCH_LYRICS] ?: true,
            albumArtScale = (prefs[Keys.ALBUM_ART_SCALE] ?: 1.0f).coerceIn(0.55f, 1.15f),
            controlsPlacement = prefs[Keys.CONTROLS_PLACEMENT]?.let { name ->
                NowPlayingControlsPlacement.entries.firstOrNull { it.name == name }
            } ?: NowPlayingControlsPlacement.BELOW_SEEK_BAR,
            controlsAlignment = prefs[Keys.CONTROLS_ALIGNMENT]?.let { name ->
                NowPlayingControlsAlignment.entries.firstOrNull { it.name == name }
            } ?: NowPlayingControlsAlignment.CENTER,
            buttonOrder = prefs[Keys.BUTTON_ORDER]?.let { name ->
                NowPlayingButtonOrder.entries.firstOrNull { it.name == name }
            } ?: NowPlayingButtonOrder.PREV_PLAY_NEXT,
            controlsAlpha = (prefs[Keys.CONTROLS_ALPHA] ?: 1.0f).coerceIn(0.15f, 1.0f),
            lyricsPlacement = prefs[Keys.LYRICS_PLACEMENT]?.let { name ->
                NowPlayingLyricsPlacement.entries.firstOrNull { it.name == name }
            } ?: NowPlayingLyricsPlacement.BELOW_SEEK_BAR,
            lyricsAlignment = prefs[Keys.LYRICS_ALIGNMENT]?.let { name ->
                NowPlayingControlsAlignment.entries.firstOrNull { it.name == name }
            } ?: NowPlayingControlsAlignment.LEFT
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun restorePreferences(prefs: UserPreferences) {
        context.dataStore.edit { store ->
            store[Keys.SORT_ORDER] = prefs.sortOrder.name
            store[Keys.SHUFFLE_ENABLED] = prefs.shuffleEnabled
            store[Keys.REPEAT_MODE] = prefs.repeatMode.name
            store[Keys.THEME_MODE] = prefs.themeMode.name
            store[Keys.DYNAMIC_COLOR] = prefs.dynamicColor
            store[Keys.ALBUM_ART_THEME] = prefs.albumArtTheme
            store[Keys.NOW_PLAYING_LOOK] = prefs.nowPlayingLook.name
            store[Keys.PLAYBACK_SPEED] = prefs.playbackSpeed.coerceIn(0.5f, 2.0f)
            store[Keys.PLAYBACK_PITCH] = prefs.playbackPitch.coerceIn(0.5f, 2.0f)
            store[Keys.LYRICS_SOURCE] = prefs.preferredLyricsSource.name
            store[Keys.AUTO_FETCH_LYRICS] = prefs.autoFetchLyrics
            store[Keys.ALBUM_ART_SCALE] = prefs.albumArtScale.coerceIn(0.55f, 1.15f)
            store[Keys.CONTROLS_PLACEMENT] = prefs.controlsPlacement.name
            store[Keys.CONTROLS_ALIGNMENT] = prefs.controlsAlignment.name
            store[Keys.BUTTON_ORDER] = prefs.buttonOrder.name
            store[Keys.CONTROLS_ALPHA] = prefs.controlsAlpha.coerceIn(0.15f, 1.0f)
            store[Keys.LYRICS_PLACEMENT] = prefs.lyricsPlacement.name
            store[Keys.LYRICS_ALIGNMENT] = prefs.lyricsAlignment.name
        }
    }

    suspend fun setSortOrder(sortOrder: SortOrder) {
        context.dataStore.edit { it[Keys.SORT_ORDER] = sortOrder.name }
    }

    suspend fun setShuffleEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHUFFLE_ENABLED] = enabled }
    }

    suspend fun setRepeatMode(repeatMode: RepeatMode) {
        context.dataStore.edit { it[Keys.REPEAT_MODE] = repeatMode.name }
    }

    suspend fun setThemeMode(themeMode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = themeMode.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setAlbumArtTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ALBUM_ART_THEME] = enabled }
    }

    suspend fun setNowPlayingLook(look: NowPlayingLook) {
        context.dataStore.edit { it[Keys.NOW_PLAYING_LOOK] = look.name }
    }

    suspend fun setLastSyncMs(timestampMs: Long) {
        context.dataStore.edit { it[Keys.LAST_SYNC_MS] = timestampMs }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.PLAYBACK_SPEED] = speed.coerceIn(0.5f, 2.0f) }
    }

    suspend fun setPlaybackPitch(pitch: Float) {
        context.dataStore.edit { it[Keys.PLAYBACK_PITCH] = pitch.coerceIn(0.5f, 2.0f) }
    }

    suspend fun setPreferredLyricsSource(source: LyricsSource) {
        context.dataStore.edit { it[Keys.LYRICS_SOURCE] = source.name }
    }

    suspend fun setAutoFetchLyrics(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_FETCH_LYRICS] = enabled }
    }

    suspend fun setAlbumArtScale(scale: Float) {
        context.dataStore.edit { it[Keys.ALBUM_ART_SCALE] = scale.coerceIn(0.55f, 1.15f) }
    }

    suspend fun setControlsPlacement(placement: NowPlayingControlsPlacement) {
        context.dataStore.edit { it[Keys.CONTROLS_PLACEMENT] = placement.name }
    }

    suspend fun setControlsAlignment(alignment: NowPlayingControlsAlignment) {
        context.dataStore.edit { it[Keys.CONTROLS_ALIGNMENT] = alignment.name }
    }

    suspend fun setButtonOrder(order: NowPlayingButtonOrder) {
        context.dataStore.edit { it[Keys.BUTTON_ORDER] = order.name }
    }

    suspend fun setControlsAlpha(alpha: Float) {
        context.dataStore.edit { it[Keys.CONTROLS_ALPHA] = alpha.coerceIn(0.15f, 1.0f) }
    }

    suspend fun setLyricsPlacement(placement: NowPlayingLyricsPlacement) {
        context.dataStore.edit { it[Keys.LYRICS_PLACEMENT] = placement.name }
    }

    suspend fun setLyricsAlignment(alignment: NowPlayingControlsAlignment) {
        context.dataStore.edit { it[Keys.LYRICS_ALIGNMENT] = alignment.name }
    }
}

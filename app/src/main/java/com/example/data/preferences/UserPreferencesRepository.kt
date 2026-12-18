package com.example.data.preferences

import android.content.Context
import androidx.compose.ui.Alignment
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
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
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.io.IOException

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "echox_preferences"
)

enum class NowPlayingControlsPlacement(val label: String) {
    ABOVE_SEEK_BAR("Above Seek"),
    BELOW_SEEK_BAR("Below Seek")
}

enum class NowPlayingControlsAlignment(val label: String) {
    LEFT("Left"),
    CENTER("Center"),
    RIGHT("Right");

    fun toHorizontalAlignment(): Alignment.Horizontal = when (this) {
        LEFT -> Alignment.Start
        CENTER -> Alignment.CenterHorizontally
        RIGHT -> Alignment.End
    }
}

enum class NowPlayingButtonOrder(val label: String) {
    PREV_PLAY_NEXT("Prev • Play • Next"),
    PLAY_PREV_NEXT("Play • Prev • Next"),
    NEXT_PLAY_PREV("Next • Play • Prev")
}

enum class NowPlayingLyricsPlacement(val label: String) {
    ABOVE_SEEK_BAR("Above Seek"),
    BELOW_SEEK_BAR("Below Seek"),
    BELOW_CONTROLS("Below Buttons")
}

data class UserPreferences(
    val sortOrder: SortOrder = SortOrder.DATE_MODIFIED,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val playbackSpeed: Float = 1.0f,
    val playbackPitch: Float = 1.0f,
    val lastSyncMs: Long = 0L,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val dynamicColor: Boolean = false,
    val albumArtTheme: Boolean = false,
    val nowPlayingLook: NowPlayingLook = NowPlayingLook.DEFAULT,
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
    private const val BACKUP_FORMAT_VERSION = 1

    fun exportToJson(prefs: UserPreferences): String {
        return JSONObject().apply {
            put("version", BACKUP_FORMAT_VERSION)
            put("app", "EchoX")
            put("sortOrder", prefs.sortOrder.name)
            put("shuffleEnabled", prefs.shuffleEnabled)
            put("repeatMode", prefs.repeatMode.name)
            put("playbackSpeed", prefs.playbackSpeed.toDouble())
            put("playbackPitch", prefs.playbackPitch.toDouble())
            put("themeMode", prefs.themeMode.name)
            put("dynamicColor", prefs.dynamicColor)
            put("albumArtTheme", prefs.albumArtTheme)
            put("nowPlayingLook", prefs.nowPlayingLook.name)
            put("preferredLyricsSource", prefs.preferredLyricsSource.name)
            put("autoFetchLyrics", prefs.autoFetchLyrics)
            put("albumArtScale", prefs.albumArtScale.toDouble())
            put("controlsPlacement", prefs.controlsPlacement.name)
            put("controlsAlignment", prefs.controlsAlignment.name)
            put("buttonOrder", prefs.buttonOrder.name)
            put("controlsAlpha", prefs.controlsAlpha.toDouble())
            put("lyricsPlacement", prefs.lyricsPlacement.name)
            put("lyricsAlignment", prefs.lyricsAlignment.name)
        }.toString(2)
    }

    fun importFromJson(rawJson: String): Result<UserPreferences> = runCatching {
        val obj = JSONObject(rawJson)
        require(obj.has("version") || obj.has("sortOrder") || obj.has("themeMode")) {
            "Unrecognized backup schema"
        }
        UserPreferences(
            sortOrder = parseEnum(obj.optString("sortOrder"), SortOrder.DATE_MODIFIED),
            shuffleEnabled = obj.optBoolean("shuffleEnabled", false),
            repeatMode = parseEnum(obj.optString("repeatMode"), RepeatMode.OFF),
            playbackSpeed = obj.optDouble("playbackSpeed", 1.0).toFloat().coerceIn(0.5f, 2.0f),
            playbackPitch = obj.optDouble("playbackPitch", 1.0).toFloat().coerceIn(0.5f, 2.0f),
            themeMode = parseEnum(obj.optString("themeMode"), AppThemeMode.DARK),
            dynamicColor = obj.optBoolean("dynamicColor", false),
            albumArtTheme = obj.optBoolean("albumArtTheme", false),
            nowPlayingLook = parseEnum(obj.optString("nowPlayingLook"), NowPlayingLook.DEFAULT),
            preferredLyricsSource = parseEnum(obj.optString("preferredLyricsSource"), LyricsSource.AUTO),
            autoFetchLyrics = obj.optBoolean("autoFetchLyrics", true),
            albumArtScale = obj.optDouble("albumArtScale", 1.0).toFloat().coerceIn(0.55f, 1.25f),
            controlsPlacement = parseEnum(
                obj.optString("controlsPlacement"),
                NowPlayingControlsPlacement.BELOW_SEEK_BAR
            ),
            controlsAlignment = parseEnum(
                obj.optString("controlsAlignment"),
                NowPlayingControlsAlignment.CENTER
            ),
            buttonOrder = parseEnum(
                obj.optString("buttonOrder"),
                NowPlayingButtonOrder.PREV_PLAY_NEXT
            ),
            controlsAlpha = obj.optDouble("controlsAlpha", 1.0).toFloat().coerceIn(0.25f, 1.0f),
            lyricsPlacement = parseEnum(
                obj.optString("lyricsPlacement"),
                NowPlayingLyricsPlacement.BELOW_SEEK_BAR
            ),
            lyricsAlignment = parseEnum(
                obj.optString("lyricsAlignment"),
                NowPlayingControlsAlignment.LEFT
            )
        )
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String?, default: T): T {
        if (raw.isNullOrBlank()) return default
        return enumValues<T>().firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: default
    }
}

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val SHUFFLE_ENABLED = booleanPreferencesKey("shuffle_enabled")
        val REPEAT_MODE = stringPreferencesKey("repeat_mode")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val PLAYBACK_PITCH = floatPreferencesKey("playback_pitch")
        val LAST_SYNC_MS = longPreferencesKey("last_sync_ms")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val ALBUM_ART_THEME = booleanPreferencesKey("album_art_theme")
        val NOW_PLAYING_LOOK = stringPreferencesKey("now_playing_look")
        val PREFERRED_LYRICS_SOURCE = stringPreferencesKey("preferred_lyrics_source")
        val AUTO_FETCH_LYRICS = booleanPreferencesKey("auto_fetch_lyrics")
        val ALBUM_ART_SCALE = floatPreferencesKey("album_art_scale")
        val CONTROLS_PLACEMENT = stringPreferencesKey("controls_placement")
        val CONTROLS_ALIGNMENT = stringPreferencesKey("controls_alignment")
        val BUTTON_ORDER = stringPreferencesKey("button_order")
        val CONTROLS_ALPHA = floatPreferencesKey("controls_alpha")
        val LYRICS_PLACEMENT = stringPreferencesKey("lyrics_placement")
        val LYRICS_ALIGNMENT = stringPreferencesKey("lyrics_alignment")
    }

    val preferencesFlow: Flow<UserPreferences> = context.userPreferencesDataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs -> mapPreferences(prefs) }

    suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun setSortOrder(value: SortOrder) = edit { it[Keys.SORT_ORDER] = value.name }
    suspend fun setShuffleEnabled(value: Boolean) = edit { it[Keys.SHUFFLE_ENABLED] = value }
    suspend fun setRepeatMode(value: RepeatMode) = edit { it[Keys.REPEAT_MODE] = value.name }
    suspend fun setPlaybackSpeed(value: Float) = edit { it[Keys.PLAYBACK_SPEED] = value.coerceIn(0.5f, 2.0f) }
    suspend fun setPlaybackPitch(value: Float) = edit { it[Keys.PLAYBACK_PITCH] = value.coerceIn(0.5f, 2.0f) }
    suspend fun setLastSyncMs(value: Long) = edit { it[Keys.LAST_SYNC_MS] = value }
    suspend fun setThemeMode(value: AppThemeMode) = edit { it[Keys.THEME_MODE] = value.name }
    suspend fun setDynamicColor(value: Boolean) = edit { it[Keys.DYNAMIC_COLOR] = value }
    suspend fun setAlbumArtTheme(value: Boolean) = edit { it[Keys.ALBUM_ART_THEME] = value }
    suspend fun setNowPlayingLook(value: NowPlayingLook) = edit { it[Keys.NOW_PLAYING_LOOK] = value.name }
    suspend fun setPreferredLyricsSource(value: LyricsSource) = edit { it[Keys.PREFERRED_LYRICS_SOURCE] = value.name }
    suspend fun setAutoFetchLyrics(value: Boolean) = edit { it[Keys.AUTO_FETCH_LYRICS] = value }
    suspend fun setAlbumArtScale(value: Float) = edit { it[Keys.ALBUM_ART_SCALE] = value.coerceIn(0.55f, 1.25f) }
    suspend fun setControlsPlacement(value: NowPlayingControlsPlacement) = edit { it[Keys.CONTROLS_PLACEMENT] = value.name }
    suspend fun setControlsAlignment(value: NowPlayingControlsAlignment) = edit { it[Keys.CONTROLS_ALIGNMENT] = value.name }
    suspend fun setButtonOrder(value: NowPlayingButtonOrder) = edit { it[Keys.BUTTON_ORDER] = value.name }
    suspend fun setControlsAlpha(value: Float) = edit { it[Keys.CONTROLS_ALPHA] = value.coerceIn(0.25f, 1.0f) }
    suspend fun setLyricsPlacement(value: NowPlayingLyricsPlacement) = edit { it[Keys.LYRICS_PLACEMENT] = value.name }
    suspend fun setLyricsAlignment(value: NowPlayingControlsAlignment) = edit { it[Keys.LYRICS_ALIGNMENT] = value.name }

    suspend fun restorePreferences(snapshot: UserPreferences) {
        edit { prefs ->
            prefs[Keys.SORT_ORDER] = snapshot.sortOrder.name
            prefs[Keys.SHUFFLE_ENABLED] = snapshot.shuffleEnabled
            prefs[Keys.REPEAT_MODE] = snapshot.repeatMode.name
            prefs[Keys.PLAYBACK_SPEED] = snapshot.playbackSpeed.coerceIn(0.5f, 2.0f)
            prefs[Keys.PLAYBACK_PITCH] = snapshot.playbackPitch.coerceIn(0.5f, 2.0f)
            prefs[Keys.THEME_MODE] = snapshot.themeMode.name
            prefs[Keys.DYNAMIC_COLOR] = snapshot.dynamicColor
            prefs[Keys.ALBUM_ART_THEME] = snapshot.albumArtTheme
            prefs[Keys.NOW_PLAYING_LOOK] = snapshot.nowPlayingLook.name
            prefs[Keys.PREFERRED_LYRICS_SOURCE] = snapshot.preferredLyricsSource.name
            prefs[Keys.AUTO_FETCH_LYRICS] = snapshot.autoFetchLyrics
            prefs[Keys.ALBUM_ART_SCALE] = snapshot.albumArtScale.coerceIn(0.55f, 1.25f)
            prefs[Keys.CONTROLS_PLACEMENT] = snapshot.controlsPlacement.name
            prefs[Keys.CONTROLS_ALIGNMENT] = snapshot.controlsAlignment.name
            prefs[Keys.BUTTON_ORDER] = snapshot.buttonOrder.name
            prefs[Keys.CONTROLS_ALPHA] = snapshot.controlsAlpha.coerceIn(0.25f, 1.0f)
            prefs[Keys.LYRICS_PLACEMENT] = snapshot.lyricsPlacement.name
            prefs[Keys.LYRICS_ALIGNMENT] = snapshot.lyricsAlignment.name
        }
    }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.userPreferencesDataStore.edit(block)
    }

    private fun mapPreferences(prefs: Preferences): UserPreferences {
        return UserPreferences(
            sortOrder = parseEnum(prefs[Keys.SORT_ORDER], SortOrder.DATE_MODIFIED),
            shuffleEnabled = prefs[Keys.SHUFFLE_ENABLED] ?: false,
            repeatMode = parseEnum(prefs[Keys.REPEAT_MODE], RepeatMode.OFF),
            playbackSpeed = prefs[Keys.PLAYBACK_SPEED] ?: 1.0f,
            playbackPitch = prefs[Keys.PLAYBACK_PITCH] ?: 1.0f,
            lastSyncMs = prefs[Keys.LAST_SYNC_MS] ?: 0L,
            themeMode = parseEnum(prefs[Keys.THEME_MODE], AppThemeMode.DARK),
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            albumArtTheme = prefs[Keys.ALBUM_ART_THEME] ?: false,
            nowPlayingLook = parseEnum(prefs[Keys.NOW_PLAYING_LOOK], NowPlayingLook.DEFAULT),
            preferredLyricsSource = parseEnum(prefs[Keys.PREFERRED_LYRICS_SOURCE], LyricsSource.AUTO),
            autoFetchLyrics = prefs[Keys.AUTO_FETCH_LYRICS] ?: true,
            albumArtScale = prefs[Keys.ALBUM_ART_SCALE] ?: 1.0f,
            controlsPlacement = parseEnum(
                prefs[Keys.CONTROLS_PLACEMENT],
                NowPlayingControlsPlacement.BELOW_SEEK_BAR
            ),
            controlsAlignment = parseEnum(
                prefs[Keys.CONTROLS_ALIGNMENT],
                NowPlayingControlsAlignment.CENTER
            ),
            buttonOrder = parseEnum(
                prefs[Keys.BUTTON_ORDER],
                NowPlayingButtonOrder.PREV_PLAY_NEXT
            ),
            controlsAlpha = prefs[Keys.CONTROLS_ALPHA] ?: 1.0f,
            lyricsPlacement = parseEnum(
                prefs[Keys.LYRICS_PLACEMENT],
                NowPlayingLyricsPlacement.BELOW_SEEK_BAR
            ),
            lyricsAlignment = parseEnum(
                prefs[Keys.LYRICS_ALIGNMENT],
                NowPlayingControlsAlignment.LEFT
            )
        )
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String?, default: T): T {
        if (raw.isNullOrBlank()) return default
        return enumValues<T>().firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: default
    }
}

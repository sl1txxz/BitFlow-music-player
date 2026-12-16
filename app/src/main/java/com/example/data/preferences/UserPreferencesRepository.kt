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
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sonora_prefs")

data class UserPreferences(
    val sortOrder: SortOrder = SortOrder.DATE_MODIFIED,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val dynamicColor: Boolean = true,
    val albumArtTheme: Boolean = false,
    val nowPlayingLook: NowPlayingLook = NowPlayingLook.DEFAULT,
    val lastSyncMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val playbackPitch: Float = 1.0f,
    val preferredLyricsSource: LyricsSource = LyricsSource.AUTO,
    val autoFetchLyrics: Boolean = true
)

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
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: true,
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
            autoFetchLyrics = prefs[Keys.AUTO_FETCH_LYRICS] ?: true
        )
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
}

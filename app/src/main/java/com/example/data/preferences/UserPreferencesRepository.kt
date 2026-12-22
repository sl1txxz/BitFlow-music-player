package com.example.data.preferences

import android.content.Context
import androidx.compose.ui.Alignment
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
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
import com.example.player.EqualizerSpec
import com.example.ui.theme.AnimationIntensity
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.HapticStrength
import com.example.ui.theme.HomeStyle
import com.example.ui.theme.MiniPlayerStyle
import com.example.ui.theme.NavigationStyle
import com.example.ui.theme.NowPlayingAccentMode
import com.example.ui.theme.NowPlayingLook
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.io.IOException

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "echox_preferences",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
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

enum class NowPlayingSeekBarStyle(val label: String) {
    WAVY("Wavy"),
    FLAT("Flat"),
    THICK("Bold")
}

enum class NowPlayingPlayButtonShape(val label: String) {
    CIRCLE("Circle"),
    ROUNDED("Rounded"),
    PILL("Pill")
}

enum class NowPlayingBackdropStyle(val label: String) {
    GRADIENT("Gradient"),
    ART_BLUR("Art Blur"),
    PURE_BLACK("AMOLED")
}

enum class HomeSectionId(val label: String, val description: String) {
    WELCOME_BANNER("Welcome Banner", "Profile banner, greeting, and avatar"),
    ACTION_BAR("Action Bar & Search", "Sync, import, and home search bar"),
    QUICK_PILLS("Quick Pills", "History, Most Played, Shuffle All, Favorites"),
    SUGGESTIONS("Suggestions Collage", "Smart mix 3×2 artwork grid"),
    RECENTLY_PLAYED("Recently Played", "Horizontal row of recent listening history"),
    TOP_ALBUMS("Top Albums", "Album cards carousel"),
    TOP_ARTISTS("Top Artists", "Circular artist avatars carousel"),
    ALL_SONGS("All Songs", "Playable home library tracks list")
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
    val miniPlayerStyle: MiniPlayerStyle = MiniPlayerStyle.EXPRESSIVE,
    val navigationStyle: NavigationStyle = NavigationStyle.DEFAULT,
    val homeStyle: HomeStyle = HomeStyle.DEFAULT,
    val homeUserName: String = "",
    val homeUserAvatarUri: String? = null,
    val homeCustomBannerUri: String? = null,
    val homeBannerBlur: Boolean = false,
    val homeBannerBlurRadius: Float = 18f,
    val homeBannerDim: Float = 0.0f,
    val preferredLyricsSource: LyricsSource = LyricsSource.AUTO,
    val autoFetchLyrics: Boolean = true,
    val albumArtScale: Float = 1.0f,
    val controlsPlacement: NowPlayingControlsPlacement = NowPlayingControlsPlacement.BELOW_SEEK_BAR,
    val controlsAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.CENTER,
    val buttonOrder: NowPlayingButtonOrder = NowPlayingButtonOrder.PREV_PLAY_NEXT,
    val controlsAlpha: Float = 1.0f,
    val lyricsPlacement: NowPlayingLyricsPlacement = NowPlayingLyricsPlacement.BELOW_SEEK_BAR,
    val lyricsAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.LEFT,
    val artCornerRadiusDp: Float = 28f,
    val showArtShadow: Boolean = true,
    val titleAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.CENTER,
    val showLyricsPreview: Boolean = true,
    val showBottomDock: Boolean = true,
    val showSeekTimes: Boolean = true,
    val showAmbientGlow: Boolean = true,
    val seekBarStyle: NowPlayingSeekBarStyle = NowPlayingSeekBarStyle.WAVY,
    val controlScale: Float = 1.0f,
    val customBackgroundUri: String? = null,
    val customBackgroundBlur: Boolean = false,
    val customBackgroundBlurRadius: Float = 18f,
    val customBackgroundDim: Float = 0.42f,
    val customBackgroundCardOpacity: Float = 0.56f,
    val customBackgroundApplyToNowPlaying: Boolean = false,
    val animationIntensity: AnimationIntensity = AnimationIntensity.BALANCED,
    val hapticsEnabled: Boolean = true,
    val hapticStrength: HapticStrength = HapticStrength.MEDIUM,
    val cardCornerRadiusDp: Float = 22f,
    val elementSpacingDp: Float = 10f,
    val titleScale: Float = 1.0f,
    val showAlbumName: Boolean = false,
    val showTrackBadge: Boolean = false,
    val showHeaderThemeToggle: Boolean = true,
    val nowPlayingAccentMode: NowPlayingAccentMode = NowPlayingAccentMode.ALBUM_ART,
    val cardStyleFullWidthSeekBar: Boolean = true,
    val miuixUiEnabled: Boolean = false,
    val backgroundUsagePromptDismissed: Boolean = false,
    val showRemainingTime: Boolean = false,
    val playButtonShape: NowPlayingPlayButtonShape = NowPlayingPlayButtonShape.ROUNDED,
    val backdropStyle: NowPlayingBackdropStyle = NowPlayingBackdropStyle.GRADIENT,
    val showArtistName: Boolean = true,
    val showFavoriteButton: Boolean = true,
    val showSecondaryControls: Boolean = true,
    val showVolumeSlider: Boolean = true,
    val lyricsTextScale: Float = 1.0f,
    val playPauseArtZoom: Boolean = true,
    val albumArtHorizontalAlign: Float = 0f,
    val albumArtVerticalAlign: Float = 0f,
    val customHeaderGifUri: String? = null,
    val eqEnabled: Boolean = false,
    val eqBandsDb: List<Float> = EqualizerSpec.FLAT_BANDS,
    val eqPreset: String = "Flat",
    val eqPreampDb: Float = 0f,
    val lyricsOffsetsMs: Map<Long, Long> = emptyMap(),
    val lyricsRomanizationEnabled: Boolean = false,
    val homeSectionOrder: List<HomeSectionId> = HomeSectionId.entries,
    val hiddenHomeSections: Set<HomeSectionId> = emptySet(),
    val shakeToShuffleEnabled: Boolean = false,
    val shakeToShuffleSensitivity: Float = 0.5f
)

object SettingsBackupCodec {
    private const val BACKUP_FORMAT_VERSION = 4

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
            put("miniPlayerStyle", prefs.miniPlayerStyle.name)
            put("navigationStyle", prefs.navigationStyle.name)
            put("homeStyle", prefs.homeStyle.name)
            if (prefs.homeUserName.isNotBlank()) {
                put("homeUserName", prefs.homeUserName)
            }
            put("homeBannerBlur", prefs.homeBannerBlur)
            put("homeBannerBlurRadius", prefs.homeBannerBlurRadius.toDouble())
            put("homeBannerDim", prefs.homeBannerDim.toDouble())
            put("preferredLyricsSource", prefs.preferredLyricsSource.name)
            put("autoFetchLyrics", prefs.autoFetchLyrics)
            put("albumArtScale", prefs.albumArtScale.toDouble())
            put("controlsPlacement", prefs.controlsPlacement.name)
            put("controlsAlignment", prefs.controlsAlignment.name)
            put("buttonOrder", prefs.buttonOrder.name)
            put("controlsAlpha", prefs.controlsAlpha.toDouble())
            put("lyricsPlacement", prefs.lyricsPlacement.name)
            put("lyricsAlignment", prefs.lyricsAlignment.name)
            put("artCornerRadiusDp", prefs.artCornerRadiusDp.toDouble())
            put("showArtShadow", prefs.showArtShadow)
            put("titleAlignment", prefs.titleAlignment.name)
            put("showLyricsPreview", prefs.showLyricsPreview)
            put("showBottomDock", prefs.showBottomDock)
            put("showSeekTimes", prefs.showSeekTimes)
            put("showAmbientGlow", prefs.showAmbientGlow)
            put("seekBarStyle", prefs.seekBarStyle.name)
            put("controlScale", prefs.controlScale.toDouble())
            put("customBackgroundBlur", prefs.customBackgroundBlur)
            put("customBackgroundBlurRadius", prefs.customBackgroundBlurRadius.toDouble())
            put("customBackgroundDim", prefs.customBackgroundDim.toDouble())
            put("customBackgroundCardOpacity", prefs.customBackgroundCardOpacity.toDouble())
            put("customBackgroundApplyToNowPlaying", prefs.customBackgroundApplyToNowPlaying)
            put("animationIntensity", prefs.animationIntensity.name)
            put("hapticsEnabled", prefs.hapticsEnabled)
            put("hapticStrength", prefs.hapticStrength.name)
            put("cardCornerRadiusDp", prefs.cardCornerRadiusDp.toDouble())
            put("elementSpacingDp", prefs.elementSpacingDp.toDouble())
            put("titleScale", prefs.titleScale.toDouble())
            put("showAlbumName", prefs.showAlbumName)
            put("showTrackBadge", prefs.showTrackBadge)
            put("showHeaderThemeToggle", prefs.showHeaderThemeToggle)
            put("nowPlayingAccentMode", prefs.nowPlayingAccentMode.name)
            put("cardStyleFullWidthSeekBar", prefs.cardStyleFullWidthSeekBar)
            put("miuixUiEnabled", prefs.miuixUiEnabled)
            put("backgroundUsagePromptDismissed", prefs.backgroundUsagePromptDismissed)
            put("showRemainingTime", prefs.showRemainingTime)
            put("playButtonShape", prefs.playButtonShape.name)
            put("backdropStyle", prefs.backdropStyle.name)
            put("showArtistName", prefs.showArtistName)
            put("showFavoriteButton", prefs.showFavoriteButton)
            put("showSecondaryControls", prefs.showSecondaryControls)
            put("showVolumeSlider", prefs.showVolumeSlider)
            put("lyricsTextScale", prefs.lyricsTextScale.toDouble())
            put("playPauseArtZoom", prefs.playPauseArtZoom)
            put("albumArtHorizontalAlign", prefs.albumArtHorizontalAlign.toDouble())
            put("albumArtVerticalAlign", prefs.albumArtVerticalAlign.toDouble())
            if (!prefs.customHeaderGifUri.isNullOrBlank()) {
                put("customHeaderGifUri", prefs.customHeaderGifUri)
            }
            put("eqEnabled", prefs.eqEnabled)
            put("eqBands", EqualizerSpec.encodeBands(prefs.eqBandsDb))
            put("eqPreset", prefs.eqPreset)
            put("eqPreampDb", prefs.eqPreampDb.toDouble())
            put("lyricsRomanizationEnabled", prefs.lyricsRomanizationEnabled)
            if (prefs.lyricsOffsetsMs.isNotEmpty()) {
                put("lyricsOffsets", encodeLyricsOffsets(prefs.lyricsOffsetsMs))
            }
            put("homeSectionOrder", encodeHomeSectionOrder(prefs.homeSectionOrder))
            put("hiddenHomeSections", encodeHiddenHomeSections(prefs.hiddenHomeSections))
            put("shakeToShuffleEnabled", prefs.shakeToShuffleEnabled)
            put("shakeToShuffleSensitivity", prefs.shakeToShuffleSensitivity.toDouble())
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
            miniPlayerStyle = parseEnum(obj.optString("miniPlayerStyle"), MiniPlayerStyle.EXPRESSIVE),
            navigationStyle = parseEnum(obj.optString("navigationStyle"), NavigationStyle.DEFAULT),
            homeStyle = parseEnum(obj.optString("homeStyle"), HomeStyle.DEFAULT),
            homeUserName = obj.optString("homeUserName", "").take(40),
            homeBannerBlur = obj.optBoolean("homeBannerBlur", false),
            homeBannerBlurRadius = obj.optDouble("homeBannerBlurRadius", 18.0).toFloat().coerceIn(4f, 32f),
            homeBannerDim = obj.optDouble("homeBannerDim", 0.0).toFloat().coerceIn(0f, 0.85f),
            preferredLyricsSource = parseEnum(obj.optString("preferredLyricsSource"), LyricsSource.AUTO),
            autoFetchLyrics = obj.optBoolean("autoFetchLyrics", true),
            albumArtScale = obj.optDouble("albumArtScale", 1.0).toFloat().coerceIn(0.55f, 1.50f),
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
            controlsAlpha = obj.optDouble("controlsAlpha", 1.0).toFloat().coerceIn(0.15f, 1.0f),
            lyricsPlacement = parseEnum(
                obj.optString("lyricsPlacement"),
                NowPlayingLyricsPlacement.BELOW_SEEK_BAR
            ),
            lyricsAlignment = parseEnum(
                obj.optString("lyricsAlignment"),
                NowPlayingControlsAlignment.LEFT
            ),
            artCornerRadiusDp = obj.optDouble("artCornerRadiusDp", 28.0).toFloat().coerceIn(0f, 48f),
            showArtShadow = obj.optBoolean("showArtShadow", true),
            titleAlignment = parseEnum(
                obj.optString("titleAlignment"),
                NowPlayingControlsAlignment.CENTER
            ),
            showLyricsPreview = obj.optBoolean("showLyricsPreview", true),
            showBottomDock = obj.optBoolean("showBottomDock", true),
            showSeekTimes = obj.optBoolean("showSeekTimes", true),
            showAmbientGlow = obj.optBoolean("showAmbientGlow", true),
            seekBarStyle = parseEnum(
                obj.optString("seekBarStyle"),
                NowPlayingSeekBarStyle.WAVY
            ),
            controlScale = obj.optDouble("controlScale", 1.0).toFloat().coerceIn(0.85f, 1.15f),
            customBackgroundBlur = obj.optBoolean("customBackgroundBlur", false),
            customBackgroundBlurRadius = obj.optDouble("customBackgroundBlurRadius", 18.0).toFloat().coerceIn(4f, 32f),
            customBackgroundDim = obj.optDouble("customBackgroundDim", 0.42).toFloat().coerceIn(0f, 0.85f),
            customBackgroundCardOpacity = obj.optDouble("customBackgroundCardOpacity", 0.56).toFloat().coerceIn(0.15f, 0.95f),
            customBackgroundApplyToNowPlaying = obj.optBoolean("customBackgroundApplyToNowPlaying", false),
            animationIntensity = parseEnum(obj.optString("animationIntensity"), AnimationIntensity.BALANCED),
            hapticsEnabled = obj.optBoolean("hapticsEnabled", true),
            hapticStrength = parseEnum(obj.optString("hapticStrength"), HapticStrength.MEDIUM),
            cardCornerRadiusDp = obj.optDouble("cardCornerRadiusDp", 22.0).toFloat().coerceIn(8f, 32f),
            elementSpacingDp = obj.optDouble("elementSpacingDp", 10.0).toFloat().coerceIn(4f, 22f),
            titleScale = obj.optDouble("titleScale", 1.0).toFloat().coerceIn(0.85f, 1.25f),
            showAlbumName = obj.optBoolean("showAlbumName", false),
            showTrackBadge = obj.optBoolean("showTrackBadge", false),
            showHeaderThemeToggle = obj.optBoolean("showHeaderThemeToggle", true),
            nowPlayingAccentMode = parseEnum(obj.optString("nowPlayingAccentMode"), NowPlayingAccentMode.ALBUM_ART),
            cardStyleFullWidthSeekBar = obj.optBoolean("cardStyleFullWidthSeekBar", true),
            miuixUiEnabled = obj.optBoolean("miuixUiEnabled", false),
            backgroundUsagePromptDismissed = obj.optBoolean("backgroundUsagePromptDismissed", false),
            showRemainingTime = obj.optBoolean("showRemainingTime", false),
            playButtonShape = parseEnum(obj.optString("playButtonShape"), NowPlayingPlayButtonShape.ROUNDED),
            backdropStyle = parseEnum(obj.optString("backdropStyle"), NowPlayingBackdropStyle.GRADIENT),
            showArtistName = obj.optBoolean("showArtistName", true),
            showFavoriteButton = obj.optBoolean("showFavoriteButton", true),
            showSecondaryControls = obj.optBoolean("showSecondaryControls", true),
            showVolumeSlider = obj.optBoolean("showVolumeSlider", true),
            lyricsTextScale = obj.optDouble("lyricsTextScale", 1.0).toFloat().coerceIn(0.85f, 1.35f),
            playPauseArtZoom = obj.optBoolean("playPauseArtZoom", true),
            albumArtHorizontalAlign = obj.optDouble("albumArtHorizontalAlign", 0.0).toFloat().coerceIn(-1f, 1f),
            albumArtVerticalAlign = obj.optDouble("albumArtVerticalAlign", 0.0).toFloat().coerceIn(-1f, 1f),
            customHeaderGifUri = obj.optString("customHeaderGifUri").takeIf { it.isNotBlank() },
            eqEnabled = obj.optBoolean("eqEnabled", false),
            eqBandsDb = EqualizerSpec.decodeBands(obj.optString("eqBands")),
            eqPreset = obj.optString("eqPreset", "Flat").ifBlank { "Flat" },
            eqPreampDb = obj.optDouble("eqPreampDb", 0.0).toFloat().coerceIn(EqualizerSpec.MIN_DB, EqualizerSpec.MAX_DB),
            lyricsOffsetsMs = decodeLyricsOffsets(obj.optString("lyricsOffsets")),
            lyricsRomanizationEnabled = obj.optBoolean("lyricsRomanizationEnabled", false),
            homeSectionOrder = decodeHomeSectionOrder(obj.optString("homeSectionOrder")),
            hiddenHomeSections = decodeHiddenHomeSections(obj.optString("hiddenHomeSections")),
            shakeToShuffleEnabled = obj.optBoolean("shakeToShuffleEnabled", false),
            shakeToShuffleSensitivity = obj.optDouble("shakeToShuffleSensitivity", 0.5).toFloat().coerceIn(0f, 1f)
        )
    }

    internal fun encodeHomeSectionOrder(order: List<HomeSectionId>): String {
        return normalizeHomeSectionOrder(order).joinToString(",") { it.name }
    }

    internal fun decodeHomeSectionOrder(raw: String?): List<HomeSectionId> {
        if (raw.isNullOrBlank()) return HomeSectionId.entries
        val parsed = raw.split(',').mapNotNull { token ->
            HomeSectionId.entries.firstOrNull { it.name.equals(token.trim(), ignoreCase = true) }
        }
        return normalizeHomeSectionOrder(parsed)
    }

    internal fun normalizeHomeSectionOrder(order: List<HomeSectionId>): List<HomeSectionId> {
        val seen = LinkedHashSet<HomeSectionId>()
        order.forEach { seen.add(it) }
        HomeSectionId.entries.forEach { seen.add(it) }
        return seen.toList()
    }

    internal fun encodeHiddenHomeSections(hidden: Set<HomeSectionId>): String {
        return HomeSectionId.entries.filter { it in hidden }.joinToString(",") { it.name }
    }

    internal fun decodeHiddenHomeSections(raw: String?): Set<HomeSectionId> {
        if (raw.isNullOrBlank()) return emptySet()
        return raw.split(',').mapNotNull { token ->
            HomeSectionId.entries.firstOrNull { it.name.equals(token.trim(), ignoreCase = true) }
        }.toSet()
    }

    internal fun encodeLyricsOffsets(offsets: Map<Long, Long>): String {
        val obj = JSONObject()
        offsets.forEach { (id, ms) ->
            if (ms != 0L) obj.put(id.toString(), ms.coerceIn(-15_000L, 15_000L))
        }
        return obj.toString()
    }

    internal fun decodeLyricsOffsets(raw: String?): Map<Long, Long> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = mutableMapOf<Long, Long>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val songId = key.toLongOrNull() ?: continue
                val offset = obj.optLong(key, 0L).coerceIn(-15_000L, 15_000L)
                if (offset != 0L) result[songId] = offset
            }
            result.toMap()
        }.getOrDefault(emptyMap())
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
        val MINI_PLAYER_STYLE = stringPreferencesKey("mini_player_style")
        val NAVIGATION_STYLE = stringPreferencesKey("navigation_style")
        val HOME_STYLE = stringPreferencesKey("home_style")
        val HOME_USER_NAME = stringPreferencesKey("home_user_name")
        val HOME_USER_AVATAR_URI = stringPreferencesKey("home_user_avatar_uri")
        val HOME_CUSTOM_BANNER_URI = stringPreferencesKey("home_custom_banner_uri")
        val HOME_BANNER_BLUR = booleanPreferencesKey("home_banner_blur")
        val HOME_BANNER_BLUR_RADIUS = floatPreferencesKey("home_banner_blur_radius")
        val HOME_BANNER_DIM = floatPreferencesKey("home_banner_dim")
        val PREFERRED_LYRICS_SOURCE = stringPreferencesKey("preferred_lyrics_source")
        val AUTO_FETCH_LYRICS = booleanPreferencesKey("auto_fetch_lyrics")
        val ALBUM_ART_SCALE = floatPreferencesKey("album_art_scale")
        val CONTROLS_PLACEMENT = stringPreferencesKey("controls_placement")
        val CONTROLS_ALIGNMENT = stringPreferencesKey("controls_alignment")
        val BUTTON_ORDER = stringPreferencesKey("button_order")
        val CONTROLS_ALPHA = floatPreferencesKey("controls_alpha")
        val LYRICS_PLACEMENT = stringPreferencesKey("lyrics_placement")
        val LYRICS_ALIGNMENT = stringPreferencesKey("lyrics_alignment")
        val ART_CORNER_RADIUS_DP = floatPreferencesKey("art_corner_radius_dp")
        val SHOW_ART_SHADOW = booleanPreferencesKey("show_art_shadow")
        val TITLE_ALIGNMENT = stringPreferencesKey("title_alignment")
        val SHOW_LYRICS_PREVIEW = booleanPreferencesKey("show_lyrics_preview")
        val SHOW_BOTTOM_DOCK = booleanPreferencesKey("show_bottom_dock")
        val SHOW_SEEK_TIMES = booleanPreferencesKey("show_seek_times")
        val SHOW_AMBIENT_GLOW = booleanPreferencesKey("show_ambient_glow")
        val SEEK_BAR_STYLE = stringPreferencesKey("seek_bar_style")
        val CONTROL_SCALE = floatPreferencesKey("control_scale")
        val CUSTOM_BG_URI = stringPreferencesKey("custom_bg_uri")
        val CUSTOM_BG_BLUR = booleanPreferencesKey("custom_bg_blur")
        val CUSTOM_BG_BLUR_RADIUS = floatPreferencesKey("custom_bg_blur_radius")
        val CUSTOM_BG_DIM = floatPreferencesKey("custom_bg_dim")
        val CUSTOM_BG_CARD_OPACITY = floatPreferencesKey("custom_bg_card_opacity")
        val CUSTOM_BG_APPLY_NP = booleanPreferencesKey("custom_bg_apply_np")
        val ANIMATION_INTENSITY = stringPreferencesKey("animation_intensity")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val HAPTIC_STRENGTH = stringPreferencesKey("haptic_strength")
        val CARD_CORNER_RADIUS_DP = floatPreferencesKey("card_corner_radius_dp")
        val ELEMENT_SPACING_DP = floatPreferencesKey("element_spacing_dp")
        val TITLE_SCALE = floatPreferencesKey("title_scale")
        val SHOW_ALBUM_NAME = booleanPreferencesKey("show_album_name")
        val SHOW_TRACK_BADGE = booleanPreferencesKey("show_track_badge")
        val SHOW_HEADER_THEME_TOGGLE = booleanPreferencesKey("show_header_theme_toggle")
        val NOW_PLAYING_ACCENT_MODE = stringPreferencesKey("now_playing_accent_mode")
        val CARD_STYLE_FULL_WIDTH_SEEK_BAR = booleanPreferencesKey("card_style_full_width_seek_bar")
        val MIUIX_UI_ENABLED = booleanPreferencesKey("miuix_ui_enabled")
        val BACKGROUND_USAGE_PROMPT_DISMISSED = booleanPreferencesKey("background_usage_prompt_dismissed")
        val SHOW_REMAINING_TIME = booleanPreferencesKey("show_remaining_time")
        val PLAY_BUTTON_SHAPE = stringPreferencesKey("play_button_shape")
        val BACKDROP_STYLE = stringPreferencesKey("backdrop_style")
        val SHOW_ARTIST_NAME = booleanPreferencesKey("show_artist_name")
        val SHOW_FAVORITE_BUTTON = booleanPreferencesKey("show_favorite_button")
        val SHOW_SECONDARY_CONTROLS = booleanPreferencesKey("show_secondary_controls")
        val SHOW_VOLUME_SLIDER = booleanPreferencesKey("show_volume_slider")
        val LYRICS_TEXT_SCALE = floatPreferencesKey("lyrics_text_scale")
        val PLAY_PAUSE_ART_ZOOM = booleanPreferencesKey("play_pause_art_zoom")
        val ALBUM_ART_HORIZONTAL_ALIGN = floatPreferencesKey("album_art_horizontal_align")
        val ALBUM_ART_VERTICAL_ALIGN = floatPreferencesKey("album_art_vertical_align")
        val CUSTOM_HEADER_GIF_URI = stringPreferencesKey("custom_header_gif_uri")
        val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
        val EQ_BANDS = stringPreferencesKey("eq_bands")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val EQ_PREAMP_DB = floatPreferencesKey("eq_preamp_db")
        val LYRICS_OFFSETS_JSON = stringPreferencesKey("lyrics_offsets_json")
        val LYRICS_ROMANIZATION_ENABLED = booleanPreferencesKey("lyrics_romanization_enabled")
        val HOME_SECTION_ORDER = stringPreferencesKey("home_section_order")
        val HIDDEN_HOME_SECTIONS = stringPreferencesKey("hidden_home_sections")
        val SHAKE_TO_SHUFFLE_ENABLED = booleanPreferencesKey("shake_to_shuffle_enabled")
        val SHAKE_TO_SHUFFLE_SENSITIVITY = floatPreferencesKey("shake_to_shuffle_sensitivity")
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
    suspend fun setMiniPlayerStyle(value: MiniPlayerStyle) = edit { it[Keys.MINI_PLAYER_STYLE] = value.name }
    suspend fun setNavigationStyle(value: NavigationStyle) = edit { it[Keys.NAVIGATION_STYLE] = value.name }
    suspend fun setHomeStyle(value: HomeStyle) = edit { it[Keys.HOME_STYLE] = value.name }
    suspend fun setHomeUserName(value: String) = edit {
        val cleaned = value.trim().take(40)
        if (cleaned.isEmpty()) it.remove(Keys.HOME_USER_NAME) else it[Keys.HOME_USER_NAME] = cleaned
    }
    suspend fun setHomeUserAvatarUri(uri: String?) = edit {
        if (uri.isNullOrBlank()) it.remove(Keys.HOME_USER_AVATAR_URI) else it[Keys.HOME_USER_AVATAR_URI] = uri
    }
    suspend fun setHomeCustomBannerUri(uri: String?) = edit {
        if (uri.isNullOrBlank()) it.remove(Keys.HOME_CUSTOM_BANNER_URI) else it[Keys.HOME_CUSTOM_BANNER_URI] = uri
    }
    suspend fun setHomeBannerBlur(value: Boolean) = edit { it[Keys.HOME_BANNER_BLUR] = value }
    suspend fun setHomeBannerBlurRadius(value: Float) = edit { it[Keys.HOME_BANNER_BLUR_RADIUS] = value.coerceIn(4f, 32f) }
    suspend fun setHomeBannerDim(value: Float) = edit { it[Keys.HOME_BANNER_DIM] = value.coerceIn(0f, 0.85f) }
    suspend fun setPreferredLyricsSource(value: LyricsSource) = edit { it[Keys.PREFERRED_LYRICS_SOURCE] = value.name }
    suspend fun setAutoFetchLyrics(value: Boolean) = edit { it[Keys.AUTO_FETCH_LYRICS] = value }
    suspend fun setAlbumArtScale(value: Float) = edit { it[Keys.ALBUM_ART_SCALE] = value.coerceIn(0.55f, 1.50f) }
    suspend fun setControlsPlacement(value: NowPlayingControlsPlacement) = edit { it[Keys.CONTROLS_PLACEMENT] = value.name }
    suspend fun setControlsAlignment(value: NowPlayingControlsAlignment) = edit { it[Keys.CONTROLS_ALIGNMENT] = value.name }
    suspend fun setButtonOrder(value: NowPlayingButtonOrder) = edit { it[Keys.BUTTON_ORDER] = value.name }
    suspend fun setControlsAlpha(value: Float) = edit { it[Keys.CONTROLS_ALPHA] = value.coerceIn(0.15f, 1.0f) }
    suspend fun setLyricsPlacement(value: NowPlayingLyricsPlacement) = edit { it[Keys.LYRICS_PLACEMENT] = value.name }
    suspend fun setLyricsAlignment(value: NowPlayingControlsAlignment) = edit { it[Keys.LYRICS_ALIGNMENT] = value.name }
    suspend fun setArtCornerRadiusDp(value: Float) = edit { it[Keys.ART_CORNER_RADIUS_DP] = value.coerceIn(0f, 48f) }
    suspend fun setShowArtShadow(value: Boolean) = edit { it[Keys.SHOW_ART_SHADOW] = value }
    suspend fun setTitleAlignment(value: NowPlayingControlsAlignment) = edit { it[Keys.TITLE_ALIGNMENT] = value.name }
    suspend fun setShowLyricsPreview(value: Boolean) = edit { it[Keys.SHOW_LYRICS_PREVIEW] = value }
    suspend fun setShowBottomDock(value: Boolean) = edit { it[Keys.SHOW_BOTTOM_DOCK] = value }
    suspend fun setShowSeekTimes(value: Boolean) = edit { it[Keys.SHOW_SEEK_TIMES] = value }
    suspend fun setShowAmbientGlow(value: Boolean) = edit { it[Keys.SHOW_AMBIENT_GLOW] = value }
    suspend fun setSeekBarStyle(value: NowPlayingSeekBarStyle) = edit { it[Keys.SEEK_BAR_STYLE] = value.name }
    suspend fun setControlScale(value: Float) = edit { it[Keys.CONTROL_SCALE] = value.coerceIn(0.85f, 1.15f) }
    suspend fun setCustomBackgroundUri(uri: String?) = edit {
        if (uri.isNullOrBlank()) it.remove(Keys.CUSTOM_BG_URI) else it[Keys.CUSTOM_BG_URI] = uri
    }
    suspend fun setCustomBackgroundBlur(value: Boolean) = edit { it[Keys.CUSTOM_BG_BLUR] = value }
    suspend fun setCustomBackgroundBlurRadius(value: Float) = edit { it[Keys.CUSTOM_BG_BLUR_RADIUS] = value.coerceIn(4f, 32f) }
    suspend fun setCustomBackgroundDim(value: Float) = edit { it[Keys.CUSTOM_BG_DIM] = value.coerceIn(0f, 0.85f) }
    suspend fun setCustomBackgroundCardOpacity(value: Float) = edit { it[Keys.CUSTOM_BG_CARD_OPACITY] = value.coerceIn(0.15f, 0.95f) }
    suspend fun setCustomBackgroundApplyToNowPlaying(value: Boolean) = edit { it[Keys.CUSTOM_BG_APPLY_NP] = value }
    suspend fun setAnimationIntensity(value: AnimationIntensity) = edit { it[Keys.ANIMATION_INTENSITY] = value.name }
    suspend fun setHapticsEnabled(value: Boolean) = edit { it[Keys.HAPTICS_ENABLED] = value }
    suspend fun setHapticStrength(value: HapticStrength) = edit { it[Keys.HAPTIC_STRENGTH] = value.name }
    suspend fun setCardCornerRadiusDp(value: Float) = edit { it[Keys.CARD_CORNER_RADIUS_DP] = value.coerceIn(8f, 32f) }
    suspend fun setElementSpacingDp(value: Float) = edit { it[Keys.ELEMENT_SPACING_DP] = value.coerceIn(4f, 22f) }
    suspend fun setTitleScale(value: Float) = edit { it[Keys.TITLE_SCALE] = value.coerceIn(0.85f, 1.25f) }
    suspend fun setShowAlbumName(value: Boolean) = edit { it[Keys.SHOW_ALBUM_NAME] = value }
    suspend fun setShowTrackBadge(value: Boolean) = edit { it[Keys.SHOW_TRACK_BADGE] = value }
    suspend fun setShowHeaderThemeToggle(value: Boolean) = edit { it[Keys.SHOW_HEADER_THEME_TOGGLE] = value }
    suspend fun setNowPlayingAccentMode(value: NowPlayingAccentMode) = edit { it[Keys.NOW_PLAYING_ACCENT_MODE] = value.name }
    suspend fun setCardStyleFullWidthSeekBar(value: Boolean) = edit { it[Keys.CARD_STYLE_FULL_WIDTH_SEEK_BAR] = value }
    suspend fun setMiuixUiEnabled(value: Boolean) = edit { it[Keys.MIUIX_UI_ENABLED] = value }
    suspend fun setBackgroundUsagePromptDismissed(value: Boolean) = edit {
        it[Keys.BACKGROUND_USAGE_PROMPT_DISMISSED] = value
    }
    suspend fun setShowRemainingTime(value: Boolean) = edit { it[Keys.SHOW_REMAINING_TIME] = value }
    suspend fun setPlayButtonShape(value: NowPlayingPlayButtonShape) = edit { it[Keys.PLAY_BUTTON_SHAPE] = value.name }
    suspend fun setBackdropStyle(value: NowPlayingBackdropStyle) = edit { it[Keys.BACKDROP_STYLE] = value.name }
    suspend fun setShowArtistName(value: Boolean) = edit { it[Keys.SHOW_ARTIST_NAME] = value }
    suspend fun setShowFavoriteButton(value: Boolean) = edit { it[Keys.SHOW_FAVORITE_BUTTON] = value }
    suspend fun setShowSecondaryControls(value: Boolean) = edit { it[Keys.SHOW_SECONDARY_CONTROLS] = value }
    suspend fun setShowVolumeSlider(value: Boolean) = edit { it[Keys.SHOW_VOLUME_SLIDER] = value }
    suspend fun setLyricsTextScale(value: Float) = edit { it[Keys.LYRICS_TEXT_SCALE] = value.coerceIn(0.85f, 1.35f) }
    suspend fun setPlayPauseArtZoom(value: Boolean) = edit { it[Keys.PLAY_PAUSE_ART_ZOOM] = value }
    suspend fun setAlbumArtHorizontalAlign(value: Float) = edit {
        it[Keys.ALBUM_ART_HORIZONTAL_ALIGN] = value.coerceIn(-1f, 1f)
    }
    suspend fun setAlbumArtVerticalAlign(value: Float) = edit {
        it[Keys.ALBUM_ART_VERTICAL_ALIGN] = value.coerceIn(-1f, 1f)
    }
    suspend fun setCustomHeaderGifUri(uri: String?) = edit {
        if (uri.isNullOrBlank()) it.remove(Keys.CUSTOM_HEADER_GIF_URI) else it[Keys.CUSTOM_HEADER_GIF_URI] = uri
    }
    suspend fun setEqEnabled(value: Boolean) = edit { it[Keys.EQ_ENABLED] = value }
    suspend fun setEqBands(bands: List<Float>, presetName: String = "Custom") = edit {
        it[Keys.EQ_BANDS] = EqualizerSpec.encodeBands(bands)
        it[Keys.EQ_PRESET] = presetName
    }
    suspend fun setEqPreset(preset: EqualizerSpec.Preset) = edit {
        it[Keys.EQ_BANDS] = EqualizerSpec.encodeBands(preset.bandsDb)
        it[Keys.EQ_PRESET] = preset.name
        it[Keys.EQ_PREAMP_DB] = preset.preampDb.coerceIn(EqualizerSpec.MIN_DB, EqualizerSpec.MAX_DB)
    }
    suspend fun setEqPreampDb(value: Float) = edit {
        it[Keys.EQ_PREAMP_DB] = value.coerceIn(EqualizerSpec.MIN_DB, EqualizerSpec.MAX_DB)
    }
    suspend fun setLyricsOffsetForSong(songId: Long, offsetMs: Long) = edit { prefs ->
        val current = SettingsBackupCodec.decodeLyricsOffsets(prefs[Keys.LYRICS_OFFSETS_JSON]).toMutableMap()
        val clamped = offsetMs.coerceIn(-15_000L, 15_000L)
        if (clamped == 0L) current.remove(songId) else current[songId] = clamped
        prefs[Keys.LYRICS_OFFSETS_JSON] = SettingsBackupCodec.encodeLyricsOffsets(current)
    }
    suspend fun setLyricsRomanizationEnabled(value: Boolean) = edit {
        it[Keys.LYRICS_ROMANIZATION_ENABLED] = value
    }
    suspend fun setHomeSectionOrder(order: List<HomeSectionId>) = edit {
        it[Keys.HOME_SECTION_ORDER] = SettingsBackupCodec.encodeHomeSectionOrder(order)
    }
    suspend fun setHiddenHomeSections(hidden: Set<HomeSectionId>) = edit {
        it[Keys.HIDDEN_HOME_SECTIONS] = SettingsBackupCodec.encodeHiddenHomeSections(hidden)
    }
    suspend fun setShakeToShuffleEnabled(enabled: Boolean) = edit {
        it[Keys.SHAKE_TO_SHUFFLE_ENABLED] = enabled
    }
    suspend fun setShakeToShuffleSensitivity(sensitivity: Float) = edit {
        it[Keys.SHAKE_TO_SHUFFLE_SENSITIVITY] = sensitivity.coerceIn(0f, 1f)
    }

    suspend fun applyNowPlayingCustomization(draft: com.example.ui.screens.NowPlayingCustomizationDraft) {
        edit { prefs ->
            prefs[Keys.NOW_PLAYING_LOOK] = draft.nowPlayingLook.name
            prefs[Keys.ALBUM_ART_SCALE] = draft.albumArtScale.coerceIn(0.55f, 1.50f)
            prefs[Keys.ALBUM_ART_HORIZONTAL_ALIGN] = draft.albumArtHorizontalAlign.coerceIn(-1f, 1f)
            prefs[Keys.ALBUM_ART_VERTICAL_ALIGN] = draft.albumArtVerticalAlign.coerceIn(-1f, 1f)
            prefs[Keys.CONTROLS_PLACEMENT] = draft.controlsPlacement.name
            prefs[Keys.CONTROLS_ALIGNMENT] = draft.controlsAlignment.name
            prefs[Keys.BUTTON_ORDER] = draft.buttonOrder.name
            prefs[Keys.CONTROLS_ALPHA] = draft.controlsAlpha.coerceIn(0.15f, 1.0f)
            prefs[Keys.LYRICS_PLACEMENT] = draft.lyricsPlacement.name
            prefs[Keys.LYRICS_ALIGNMENT] = draft.lyricsAlignment.name
            prefs[Keys.ART_CORNER_RADIUS_DP] = draft.artCornerRadiusDp.coerceIn(0f, 48f)
            prefs[Keys.SHOW_ART_SHADOW] = draft.showArtShadow
            prefs[Keys.TITLE_ALIGNMENT] = draft.titleAlignment.name
            prefs[Keys.SHOW_LYRICS_PREVIEW] = draft.showLyricsPreview
            prefs[Keys.SHOW_BOTTOM_DOCK] = draft.showBottomDock
            prefs[Keys.SHOW_SEEK_TIMES] = draft.showSeekTimes
            prefs[Keys.SHOW_AMBIENT_GLOW] = draft.showAmbientGlow
            prefs[Keys.SEEK_BAR_STYLE] = draft.seekBarStyle.name
            prefs[Keys.CONTROL_SCALE] = draft.controlScale.coerceIn(0.85f, 1.15f)
            prefs[Keys.CARD_CORNER_RADIUS_DP] = draft.cardCornerRadiusDp.coerceIn(8f, 32f)
            prefs[Keys.ELEMENT_SPACING_DP] = draft.elementSpacingDp.coerceIn(4f, 22f)
            prefs[Keys.TITLE_SCALE] = draft.titleScale.coerceIn(0.85f, 1.25f)
            prefs[Keys.SHOW_ALBUM_NAME] = draft.showAlbumName
            prefs[Keys.SHOW_TRACK_BADGE] = draft.showTrackBadge
            prefs[Keys.SHOW_HEADER_THEME_TOGGLE] = draft.showHeaderThemeToggle
            prefs[Keys.NOW_PLAYING_ACCENT_MODE] = draft.nowPlayingAccentMode.name
            prefs[Keys.CARD_STYLE_FULL_WIDTH_SEEK_BAR] = draft.cardStyleFullWidthSeekBar
            prefs[Keys.SHOW_REMAINING_TIME] = draft.showRemainingTime
            prefs[Keys.PLAY_BUTTON_SHAPE] = draft.playButtonShape.name
            prefs[Keys.BACKDROP_STYLE] = draft.backdropStyle.name
            prefs[Keys.SHOW_ARTIST_NAME] = draft.showArtistName
            prefs[Keys.SHOW_FAVORITE_BUTTON] = draft.showFavoriteButton
            prefs[Keys.SHOW_SECONDARY_CONTROLS] = draft.showSecondaryControls
            prefs[Keys.SHOW_VOLUME_SLIDER] = draft.showVolumeSlider
            prefs[Keys.LYRICS_TEXT_SCALE] = draft.lyricsTextScale.coerceIn(0.85f, 1.35f)
            prefs[Keys.PLAY_PAUSE_ART_ZOOM] = draft.playPauseArtZoom
        }
    }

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
            prefs[Keys.MINI_PLAYER_STYLE] = snapshot.miniPlayerStyle.name
            prefs[Keys.NAVIGATION_STYLE] = snapshot.navigationStyle.name
            prefs[Keys.HOME_STYLE] = snapshot.homeStyle.name
            val cleanedName = snapshot.homeUserName.trim().take(40)
            if (cleanedName.isEmpty()) {
                prefs.remove(Keys.HOME_USER_NAME)
            } else {
                prefs[Keys.HOME_USER_NAME] = cleanedName
            }
            prefs[Keys.HOME_BANNER_BLUR] = snapshot.homeBannerBlur
            prefs[Keys.HOME_BANNER_BLUR_RADIUS] = snapshot.homeBannerBlurRadius.coerceIn(4f, 32f)
            prefs[Keys.HOME_BANNER_DIM] = snapshot.homeBannerDim.coerceIn(0f, 0.85f)
            prefs[Keys.PREFERRED_LYRICS_SOURCE] = snapshot.preferredLyricsSource.name
            prefs[Keys.AUTO_FETCH_LYRICS] = snapshot.autoFetchLyrics
            prefs[Keys.ALBUM_ART_SCALE] = snapshot.albumArtScale.coerceIn(0.55f, 1.50f)
            prefs[Keys.CONTROLS_PLACEMENT] = snapshot.controlsPlacement.name
            prefs[Keys.CONTROLS_ALIGNMENT] = snapshot.controlsAlignment.name
            prefs[Keys.BUTTON_ORDER] = snapshot.buttonOrder.name
            prefs[Keys.CONTROLS_ALPHA] = snapshot.controlsAlpha.coerceIn(0.15f, 1.0f)
            prefs[Keys.LYRICS_PLACEMENT] = snapshot.lyricsPlacement.name
            prefs[Keys.LYRICS_ALIGNMENT] = snapshot.lyricsAlignment.name
            prefs[Keys.ART_CORNER_RADIUS_DP] = snapshot.artCornerRadiusDp.coerceIn(0f, 48f)
            prefs[Keys.SHOW_ART_SHADOW] = snapshot.showArtShadow
            prefs[Keys.TITLE_ALIGNMENT] = snapshot.titleAlignment.name
            prefs[Keys.SHOW_LYRICS_PREVIEW] = snapshot.showLyricsPreview
            prefs[Keys.SHOW_BOTTOM_DOCK] = snapshot.showBottomDock
            prefs[Keys.SHOW_SEEK_TIMES] = snapshot.showSeekTimes
            prefs[Keys.SHOW_AMBIENT_GLOW] = snapshot.showAmbientGlow
            prefs[Keys.SEEK_BAR_STYLE] = snapshot.seekBarStyle.name
            prefs[Keys.CONTROL_SCALE] = snapshot.controlScale.coerceIn(0.85f, 1.15f)
            prefs[Keys.CUSTOM_BG_BLUR] = snapshot.customBackgroundBlur
            prefs[Keys.CUSTOM_BG_BLUR_RADIUS] = snapshot.customBackgroundBlurRadius.coerceIn(4f, 32f)
            prefs[Keys.CUSTOM_BG_DIM] = snapshot.customBackgroundDim.coerceIn(0f, 0.85f)
            prefs[Keys.CUSTOM_BG_CARD_OPACITY] = snapshot.customBackgroundCardOpacity.coerceIn(0.15f, 0.95f)
            prefs[Keys.CUSTOM_BG_APPLY_NP] = snapshot.customBackgroundApplyToNowPlaying
            prefs[Keys.ANIMATION_INTENSITY] = snapshot.animationIntensity.name
            prefs[Keys.HAPTICS_ENABLED] = snapshot.hapticsEnabled
            prefs[Keys.HAPTIC_STRENGTH] = snapshot.hapticStrength.name
            prefs[Keys.CARD_CORNER_RADIUS_DP] = snapshot.cardCornerRadiusDp.coerceIn(8f, 32f)
            prefs[Keys.ELEMENT_SPACING_DP] = snapshot.elementSpacingDp.coerceIn(4f, 22f)
            prefs[Keys.TITLE_SCALE] = snapshot.titleScale.coerceIn(0.85f, 1.25f)
            prefs[Keys.SHOW_ALBUM_NAME] = snapshot.showAlbumName
            prefs[Keys.SHOW_TRACK_BADGE] = snapshot.showTrackBadge
            prefs[Keys.SHOW_HEADER_THEME_TOGGLE] = snapshot.showHeaderThemeToggle
            prefs[Keys.NOW_PLAYING_ACCENT_MODE] = snapshot.nowPlayingAccentMode.name
            prefs[Keys.CARD_STYLE_FULL_WIDTH_SEEK_BAR] = snapshot.cardStyleFullWidthSeekBar
            prefs[Keys.MIUIX_UI_ENABLED] = snapshot.miuixUiEnabled
            prefs[Keys.BACKGROUND_USAGE_PROMPT_DISMISSED] = snapshot.backgroundUsagePromptDismissed
            prefs[Keys.SHOW_REMAINING_TIME] = snapshot.showRemainingTime
            prefs[Keys.PLAY_BUTTON_SHAPE] = snapshot.playButtonShape.name
            prefs[Keys.BACKDROP_STYLE] = snapshot.backdropStyle.name
            prefs[Keys.SHOW_ARTIST_NAME] = snapshot.showArtistName
            prefs[Keys.SHOW_FAVORITE_BUTTON] = snapshot.showFavoriteButton
            prefs[Keys.SHOW_SECONDARY_CONTROLS] = snapshot.showSecondaryControls
            prefs[Keys.SHOW_VOLUME_SLIDER] = snapshot.showVolumeSlider
            prefs[Keys.LYRICS_TEXT_SCALE] = snapshot.lyricsTextScale.coerceIn(0.85f, 1.35f)
            prefs[Keys.PLAY_PAUSE_ART_ZOOM] = snapshot.playPauseArtZoom
            prefs[Keys.ALBUM_ART_HORIZONTAL_ALIGN] = snapshot.albumArtHorizontalAlign.coerceIn(-1f, 1f)
            prefs[Keys.ALBUM_ART_VERTICAL_ALIGN] = snapshot.albumArtVerticalAlign.coerceIn(-1f, 1f)
            if (snapshot.customHeaderGifUri.isNullOrBlank()) {
                prefs.remove(Keys.CUSTOM_HEADER_GIF_URI)
            } else {
                prefs[Keys.CUSTOM_HEADER_GIF_URI] = snapshot.customHeaderGifUri
            }
            prefs[Keys.EQ_ENABLED] = snapshot.eqEnabled
            prefs[Keys.EQ_BANDS] = EqualizerSpec.encodeBands(snapshot.eqBandsDb)
            prefs[Keys.EQ_PRESET] = snapshot.eqPreset
            prefs[Keys.EQ_PREAMP_DB] = snapshot.eqPreampDb.coerceIn(EqualizerSpec.MIN_DB, EqualizerSpec.MAX_DB)
            prefs[Keys.LYRICS_OFFSETS_JSON] = SettingsBackupCodec.encodeLyricsOffsets(snapshot.lyricsOffsetsMs)
            prefs[Keys.LYRICS_ROMANIZATION_ENABLED] = snapshot.lyricsRomanizationEnabled
            prefs[Keys.HOME_SECTION_ORDER] = SettingsBackupCodec.encodeHomeSectionOrder(snapshot.homeSectionOrder)
            prefs[Keys.HIDDEN_HOME_SECTIONS] = SettingsBackupCodec.encodeHiddenHomeSections(snapshot.hiddenHomeSections)
            prefs[Keys.SHAKE_TO_SHUFFLE_ENABLED] = snapshot.shakeToShuffleEnabled
            prefs[Keys.SHAKE_TO_SHUFFLE_SENSITIVITY] = snapshot.shakeToShuffleSensitivity.coerceIn(0f, 1f)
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
            miniPlayerStyle = parseEnum(prefs[Keys.MINI_PLAYER_STYLE], MiniPlayerStyle.EXPRESSIVE),
            navigationStyle = parseEnum(prefs[Keys.NAVIGATION_STYLE], NavigationStyle.DEFAULT),
            homeStyle = parseEnum(prefs[Keys.HOME_STYLE], HomeStyle.DEFAULT),
            homeUserName = prefs[Keys.HOME_USER_NAME].orEmpty(),
            homeUserAvatarUri = prefs[Keys.HOME_USER_AVATAR_URI],
            homeCustomBannerUri = prefs[Keys.HOME_CUSTOM_BANNER_URI],
            homeBannerBlur = prefs[Keys.HOME_BANNER_BLUR] ?: false,
            homeBannerBlurRadius = (prefs[Keys.HOME_BANNER_BLUR_RADIUS] ?: 18f).coerceIn(4f, 32f),
            homeBannerDim = (prefs[Keys.HOME_BANNER_DIM] ?: 0.0f).coerceIn(0f, 0.85f),
            preferredLyricsSource = parseEnum(prefs[Keys.PREFERRED_LYRICS_SOURCE], LyricsSource.AUTO),
            autoFetchLyrics = prefs[Keys.AUTO_FETCH_LYRICS] ?: true,
            albumArtScale = (prefs[Keys.ALBUM_ART_SCALE] ?: 1.0f).coerceIn(0.55f, 1.50f),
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
            ),
            artCornerRadiusDp = (prefs[Keys.ART_CORNER_RADIUS_DP] ?: 28f).coerceIn(0f, 48f),
            showArtShadow = prefs[Keys.SHOW_ART_SHADOW] ?: true,
            titleAlignment = parseEnum(
                prefs[Keys.TITLE_ALIGNMENT],
                NowPlayingControlsAlignment.CENTER
            ),
            showLyricsPreview = prefs[Keys.SHOW_LYRICS_PREVIEW] ?: true,
            showBottomDock = prefs[Keys.SHOW_BOTTOM_DOCK] ?: true,
            showSeekTimes = prefs[Keys.SHOW_SEEK_TIMES] ?: true,
            showAmbientGlow = prefs[Keys.SHOW_AMBIENT_GLOW] ?: true,
            seekBarStyle = parseEnum(
                prefs[Keys.SEEK_BAR_STYLE],
                NowPlayingSeekBarStyle.WAVY
            ),
            controlScale = (prefs[Keys.CONTROL_SCALE] ?: 1.0f).coerceIn(0.85f, 1.15f),
            customBackgroundUri = prefs[Keys.CUSTOM_BG_URI],
            customBackgroundBlur = prefs[Keys.CUSTOM_BG_BLUR] ?: false,
            customBackgroundBlurRadius = (prefs[Keys.CUSTOM_BG_BLUR_RADIUS] ?: 18f).coerceIn(4f, 32f),
            customBackgroundDim = (prefs[Keys.CUSTOM_BG_DIM] ?: 0.42f).coerceIn(0f, 0.85f),
            customBackgroundCardOpacity = (prefs[Keys.CUSTOM_BG_CARD_OPACITY] ?: 0.56f).coerceIn(0.15f, 0.95f),
            customBackgroundApplyToNowPlaying = prefs[Keys.CUSTOM_BG_APPLY_NP] ?: false,
            animationIntensity = parseEnum(prefs[Keys.ANIMATION_INTENSITY], AnimationIntensity.BALANCED),
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            hapticStrength = parseEnum(prefs[Keys.HAPTIC_STRENGTH], HapticStrength.MEDIUM),
            cardCornerRadiusDp = (prefs[Keys.CARD_CORNER_RADIUS_DP] ?: 22f).coerceIn(8f, 32f),
            elementSpacingDp = (prefs[Keys.ELEMENT_SPACING_DP] ?: 10f).coerceIn(4f, 22f),
            titleScale = (prefs[Keys.TITLE_SCALE] ?: 1.0f).coerceIn(0.85f, 1.25f),
            showAlbumName = prefs[Keys.SHOW_ALBUM_NAME] ?: false,
            showTrackBadge = prefs[Keys.SHOW_TRACK_BADGE] ?: false,
            showHeaderThemeToggle = prefs[Keys.SHOW_HEADER_THEME_TOGGLE] ?: true,
            nowPlayingAccentMode = parseEnum(prefs[Keys.NOW_PLAYING_ACCENT_MODE], NowPlayingAccentMode.ALBUM_ART),
            cardStyleFullWidthSeekBar = prefs[Keys.CARD_STYLE_FULL_WIDTH_SEEK_BAR] ?: true,
            miuixUiEnabled = prefs[Keys.MIUIX_UI_ENABLED] ?: false,
            backgroundUsagePromptDismissed = prefs[Keys.BACKGROUND_USAGE_PROMPT_DISMISSED] ?: false,
            showRemainingTime = prefs[Keys.SHOW_REMAINING_TIME] ?: false,
            playButtonShape = parseEnum(prefs[Keys.PLAY_BUTTON_SHAPE], NowPlayingPlayButtonShape.ROUNDED),
            backdropStyle = parseEnum(prefs[Keys.BACKDROP_STYLE], NowPlayingBackdropStyle.GRADIENT),
            showArtistName = prefs[Keys.SHOW_ARTIST_NAME] ?: true,
            showFavoriteButton = prefs[Keys.SHOW_FAVORITE_BUTTON] ?: true,
            showSecondaryControls = prefs[Keys.SHOW_SECONDARY_CONTROLS] ?: true,
            showVolumeSlider = prefs[Keys.SHOW_VOLUME_SLIDER] ?: true,
            lyricsTextScale = (prefs[Keys.LYRICS_TEXT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.35f),
            playPauseArtZoom = prefs[Keys.PLAY_PAUSE_ART_ZOOM] ?: true,
            albumArtHorizontalAlign = (prefs[Keys.ALBUM_ART_HORIZONTAL_ALIGN] ?: 0f).coerceIn(-1f, 1f),
            albumArtVerticalAlign = (prefs[Keys.ALBUM_ART_VERTICAL_ALIGN] ?: 0f).coerceIn(-1f, 1f),
            customHeaderGifUri = prefs[Keys.CUSTOM_HEADER_GIF_URI],
            eqEnabled = prefs[Keys.EQ_ENABLED] ?: false,
            eqBandsDb = EqualizerSpec.decodeBands(prefs[Keys.EQ_BANDS]),
            eqPreset = prefs[Keys.EQ_PRESET]?.ifBlank { "Flat" } ?: "Flat",
            eqPreampDb = (prefs[Keys.EQ_PREAMP_DB] ?: 0f).coerceIn(EqualizerSpec.MIN_DB, EqualizerSpec.MAX_DB),
            lyricsOffsetsMs = SettingsBackupCodec.decodeLyricsOffsets(prefs[Keys.LYRICS_OFFSETS_JSON]),
            lyricsRomanizationEnabled = prefs[Keys.LYRICS_ROMANIZATION_ENABLED] ?: false,
            homeSectionOrder = SettingsBackupCodec.decodeHomeSectionOrder(prefs[Keys.HOME_SECTION_ORDER]),
            hiddenHomeSections = SettingsBackupCodec.decodeHiddenHomeSections(prefs[Keys.HIDDEN_HOME_SECTIONS]),
            shakeToShuffleEnabled = prefs[Keys.SHAKE_TO_SHUFFLE_ENABLED] ?: false,
            shakeToShuffleSensitivity = (prefs[Keys.SHAKE_TO_SHUFFLE_SENSITIVITY] ?: 0.5f).coerceIn(0f, 1f)
        )
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String?, default: T): T {
        if (raw.isNullOrBlank()) return default
        return enumValues<T>().firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: default
    }
}

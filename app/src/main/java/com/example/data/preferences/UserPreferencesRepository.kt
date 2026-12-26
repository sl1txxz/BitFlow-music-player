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
import com.example.player.DEFAULT_SHAKE_SENSITIVITY
import com.example.player.EqualizerSpec
import com.example.ui.screens.HomeSectionId
import com.example.ui.theme.AnimationIntensity
import com.example.ui.theme.AppFontPreset
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.HapticStrength
import com.example.ui.theme.HomeHeaderFontOption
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
    THICK("Bold"),
    WAVEFORM("Waveform")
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
    val springPhysicsEnabled: Boolean = true,
    val customFontPath: String? = null,
    val customFontName: String? = null,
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
    val homeSectionOrder: List<HomeSectionId> = HomeSectionId.defaultOrder,
    val hiddenHomeSections: Set<HomeSectionId> = emptySet(),
    val shakeToShuffleEnabled: Boolean = false,
    val shakeToShuffleSensitivity: Float = DEFAULT_SHAKE_SENSITIVITY,
    val perPlayerSettings: Map<NowPlayingLook, NowPlayingLookSettings> = emptyMap(),
    val blacklistedFolders: Set<String> = emptySet(),
    val lrcFolderUri: String? = null,
    val preferLocalLyrics: Boolean = false,
    val firstTimeSetupCompleted: Boolean = false,
    val hasPersistedPreferences: Boolean = false,
    val appFontPreset: AppFontPreset = AppFontPreset.GOOGLE_SANS_ROUNDED,
    val fontFlexWidth: Float = 100f,
    val fontFlexRoundness: Float = 100f,
    val homeHeaderFont: HomeHeaderFontOption = HomeHeaderFontOption.MATCH_APP
) {
    /**
     * Returns the saved settings profile for [look], falling back to the flat
     * active fields so pre-migration instances always behave consistently.
     */
    fun settingsFor(look: NowPlayingLook): NowPlayingLookSettings =
        perPlayerSettings[look] ?: NowPlayingLookSettings.fromUserPreferences(this)

    fun withActiveLookSettingsMirrored(
        active: NowPlayingLookSettings,
        map: Map<NowPlayingLook, NowPlayingLookSettings>
    ): UserPreferences {
        val c = active.clamped()
        return copy(
            albumArtScale = c.albumArtScale,
            albumArtHorizontalAlign = c.albumArtHorizontalAlign,
            albumArtVerticalAlign = c.albumArtVerticalAlign,
            controlsPlacement = c.controlsPlacement,
            controlsAlignment = c.controlsAlignment,
            buttonOrder = c.buttonOrder,
            controlsAlpha = c.controlsAlpha,
            lyricsPlacement = c.lyricsPlacement,
            lyricsAlignment = c.lyricsAlignment,
            artCornerRadiusDp = c.artCornerRadiusDp,
            showArtShadow = c.showArtShadow,
            titleAlignment = c.titleAlignment,
            showLyricsPreview = c.showLyricsPreview,
            showBottomDock = c.showBottomDock,
            showSeekTimes = c.showSeekTimes,
            showAmbientGlow = c.showAmbientGlow,
            seekBarStyle = c.seekBarStyle,
            controlScale = c.controlScale,
            cardCornerRadiusDp = c.cardCornerRadiusDp,
            elementSpacingDp = c.elementSpacingDp,
            titleScale = c.titleScale,
            showAlbumName = c.showAlbumName,
            showTrackBadge = c.showTrackBadge,
            showHeaderThemeToggle = c.showHeaderThemeToggle,
            nowPlayingAccentMode = c.nowPlayingAccentMode,
            cardStyleFullWidthSeekBar = c.cardStyleFullWidthSeekBar,
            showRemainingTime = c.showRemainingTime,
            playButtonShape = c.playButtonShape,
            backdropStyle = c.backdropStyle,
            showArtistName = c.showArtistName,
            showFavoriteButton = c.showFavoriteButton,
            showSecondaryControls = c.showSecondaryControls,
            showVolumeSlider = c.showVolumeSlider,
            lyricsTextScale = c.lyricsTextScale,
            playPauseArtZoom = c.playPauseArtZoom,
            perPlayerSettings = map
        )
    }
}

object SettingsBackupCodec {
    private const val BACKUP_FORMAT_VERSION = 6

    fun exportToJson(prefs: UserPreferences): String {
        return JSONObject().apply {
            put("version", BACKUP_FORMAT_VERSION)
            put("app", "BitFlow")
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
            put("springPhysicsEnabled", prefs.springPhysicsEnabled)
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
            val offsets = encodeLyricsOffsets(prefs.lyricsOffsetsMs)
            if (prefs.lyricsOffsetsMs.isNotEmpty()) {
                put("lyricsOffsets", offsets)
            }
            put("homeSectionOrder", HomeSectionId.encodeOrder(prefs.homeSectionOrder))
            put("hiddenHomeSections", HomeSectionId.encodeHidden(prefs.hiddenHomeSections))
            put("shakeToShuffleEnabled", prefs.shakeToShuffleEnabled)
            put("shakeToShuffleSensitivity", prefs.shakeToShuffleSensitivity.toDouble())
            val effectiveMap = if (prefs.perPlayerSettings.isNotEmpty()) {
                val activeFallback = NowPlayingLookSettings.fromUserPreferences(prefs)
                NowPlayingLook.entries.associateWith { look ->
                    prefs.perPlayerSettings[look] ?: activeFallback
                }
            } else {
                NowPlayingLookSettings.seedAll(NowPlayingLookSettings.fromUserPreferences(prefs))
            }
            put("perPlayerSettings", NowPlayingLookSettings.encodeMapToJson(effectiveMap))
            put("blacklistedFolders", encodeStringSet(prefs.blacklistedFolders))
            put("preferLocalLyrics", prefs.preferLocalLyrics)
            put("appFontPreset", prefs.appFontPreset.name)
            put("fontFlexWidth", prefs.fontFlexWidth.toDouble())
            put("fontFlexRoundness", prefs.fontFlexRoundness.toDouble())
            put("homeHeaderFont", prefs.homeHeaderFont.name)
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
            nowPlayingLook = parseNowPlayingLookMigrated(obj.optString("nowPlayingLook")),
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
            springPhysicsEnabled = obj.optBoolean("springPhysicsEnabled", true),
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
            homeSectionOrder = HomeSectionId.decodeOrder(obj.optString("homeSectionOrder")),
            hiddenHomeSections = HomeSectionId.decodeHidden(obj.optString("hiddenHomeSections")),
            shakeToShuffleEnabled = obj.optBoolean("shakeToShuffleEnabled", false),
            shakeToShuffleSensitivity = obj.optDouble(
                "shakeToShuffleSensitivity",
                DEFAULT_SHAKE_SENSITIVITY.toDouble()
            ).toFloat().coerceIn(0f, 1f)
        ).let { imported ->
            val fallback = NowPlayingLookSettings.fromUserPreferences(imported)
            val perPlayer = NowPlayingLookSettings.decodeMapFromJson(
                obj.optJSONObject("perPlayerSettings"),
                fallback = fallback
            )
            val activeProfile = perPlayer[imported.nowPlayingLook] ?: fallback
            imported.copy(
                blacklistedFolders = decodeStringSet(obj.optString("blacklistedFolders")),
                preferLocalLyrics = obj.optBoolean("preferLocalLyrics", false),
                appFontPreset = parseEnum(obj.optString("appFontPreset"), AppFontPreset.GOOGLE_SANS_ROUNDED),
                fontFlexWidth = obj.optDouble("fontFlexWidth", 100.0).toFloat().coerceIn(75f, 150f),
                fontFlexRoundness = obj.optDouble("fontFlexRoundness", 100.0).toFloat().coerceIn(0f, 100f),
                homeHeaderFont = parseEnum(obj.optString("homeHeaderFont"), HomeHeaderFontOption.MATCH_APP)
            ).withActiveLookSettingsMirrored(activeProfile, perPlayer)
        }
    }

    internal fun encodeStringSet(values: Set<String>): String {
        val arr = org.json.JSONArray()
        values.map { it.trim() }.filter { it.isNotEmpty() }.sorted().forEach { arr.put(it) }
        return arr.toString()
    }

    internal fun decodeStringSet(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        return runCatching {
            val arr = org.json.JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i).trim()
                    if (v.isNotEmpty()) add(v)
                }
            }
        }.getOrDefault(emptySet())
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

    internal fun parseNowPlayingLookMigrated(raw: String?): NowPlayingLook {
        if (raw.equals("LIQUID_GLASS", ignoreCase = true)) {
            return NowPlayingLook.DEFAULT
        }
        return parseEnum(raw, NowPlayingLook.DEFAULT)
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String?, default: T): T {
        if (raw.isNullOrBlank()) return default
        return enumValues<T>().firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: default
    }
}

class UserPreferencesRepository @JvmOverloads constructor(
    private val context: Context,
    private val customDataStore: DataStore<Preferences>? = null
) {

    private val dataStore: DataStore<Preferences>
        get() = customDataStore ?: context.userPreferencesDataStore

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
        val SPRING_PHYSICS_ENABLED = booleanPreferencesKey("spring_physics_enabled")
        val CUSTOM_FONT_PATH = stringPreferencesKey("custom_font_path")
        val CUSTOM_FONT_NAME = stringPreferencesKey("custom_font_name")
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
        val PER_PLAYER_SETTINGS_JSON = stringPreferencesKey("per_player_settings_json")
        val BLACKLISTED_FOLDERS_JSON = stringPreferencesKey("blacklisted_folders_json")
        val LRC_FOLDER_URI = stringPreferencesKey("lrc_folder_uri")
        val PREFER_LOCAL_LYRICS = booleanPreferencesKey("prefer_local_lyrics")
        val FIRST_TIME_SETUP_COMPLETED = booleanPreferencesKey("first_time_setup_completed")
        val APP_FONT_PRESET = stringPreferencesKey("app_font_preset")
        val FONT_FLEX_WIDTH = floatPreferencesKey("font_flex_width")
        val FONT_FLEX_ROUNDNESS = floatPreferencesKey("font_flex_roundness")
        val HOME_HEADER_FONT = stringPreferencesKey("home_header_font")
    }

    val preferencesFlow: Flow<UserPreferences> = dataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs -> mapPreferences(prefs) }

    suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun setSortOrder(value: SortOrder) = edit { it[Keys.SORT_ORDER] = value.name }
    suspend fun setShuffleEnabled(value: Boolean) = edit { it[Keys.SHUFFLE_ENABLED] = value }
    suspend fun setBlacklistedFolders(folders: Set<String>) = edit {
        it[Keys.BLACKLISTED_FOLDERS_JSON] = SettingsBackupCodec.encodeStringSet(folders)
    }
    suspend fun setFolderBlacklisted(folderKey: String, blacklisted: Boolean) = edit { prefs ->
        val normalized = folderKey.trim()
        if (normalized.isEmpty()) return@edit
        val current = SettingsBackupCodec.decodeStringSet(prefs[Keys.BLACKLISTED_FOLDERS_JSON]).toMutableSet()
        if (blacklisted) current.add(normalized) else current.removeAll { it.equals(normalized, ignoreCase = true) }
        prefs[Keys.BLACKLISTED_FOLDERS_JSON] = SettingsBackupCodec.encodeStringSet(current)
    }
    suspend fun setLrcFolderUri(uri: String?) = edit { prefs ->
        val cleaned = uri?.trim().orEmpty()
        if (cleaned.isEmpty()) prefs.remove(Keys.LRC_FOLDER_URI) else prefs[Keys.LRC_FOLDER_URI] = cleaned
    }
    suspend fun setPreferLocalLyrics(enabled: Boolean) = edit {
        it[Keys.PREFER_LOCAL_LYRICS] = enabled
    }
    suspend fun setFirstTimeSetupCompleted(completed: Boolean) = edit {
        it[Keys.FIRST_TIME_SETUP_COMPLETED] = completed
    }
    suspend fun setAppFontPreset(preset: AppFontPreset) = edit { prefs ->
        prefs[Keys.APP_FONT_PRESET] = preset.name
        if (preset.supportsFlexAxes) {
            prefs[Keys.FONT_FLEX_WIDTH] = preset.defaultFlexWidth
            prefs[Keys.FONT_FLEX_ROUNDNESS] = preset.defaultFlexRoundness
        }
    }
    suspend fun setFontFlexWidth(width: Float) = edit { prefs ->
        val clamped = width.coerceIn(75f, 150f)
        prefs[Keys.FONT_FLEX_WIDTH] = clamped
        val current = parseEnum(prefs[Keys.APP_FONT_PRESET], AppFontPreset.GOOGLE_SANS_ROUNDED)
        if (!current.supportsFlexAxes) {
            prefs[Keys.APP_FONT_PRESET] = if (clamped >= 115f) {
                AppFontPreset.GOOGLE_SANS_FLEX_WIDE_ROUNDED.name
            } else {
                AppFontPreset.GOOGLE_SANS_ROUNDED.name
            }
        }
    }
    suspend fun setFontFlexRoundness(roundness: Float) = edit { prefs ->
        val clamped = roundness.coerceIn(0f, 100f)
        prefs[Keys.FONT_FLEX_ROUNDNESS] = clamped
        val current = parseEnum(prefs[Keys.APP_FONT_PRESET], AppFontPreset.GOOGLE_SANS_ROUNDED)
        if (!current.supportsFlexAxes) {
            prefs[Keys.APP_FONT_PRESET] = if (clamped < 35f) {
                AppFontPreset.GOOGLE_SANS_FLEX.name
            } else {
                AppFontPreset.GOOGLE_SANS_ROUNDED.name
            }
        }
    }
    suspend fun setHomeHeaderFont(option: HomeHeaderFontOption) = edit {
        it[Keys.HOME_HEADER_FONT] = option.name
    }
    suspend fun resetFontStudio() = edit {
        it[Keys.APP_FONT_PRESET] = AppFontPreset.GOOGLE_SANS_ROUNDED.name
        it[Keys.FONT_FLEX_WIDTH] = 100f
        it[Keys.FONT_FLEX_ROUNDNESS] = 100f
        it[Keys.HOME_HEADER_FONT] = HomeHeaderFontOption.MATCH_APP.name
    }
    suspend fun setRepeatMode(value: RepeatMode) = edit { it[Keys.REPEAT_MODE] = value.name }
    suspend fun setPlaybackSpeed(value: Float) = edit { it[Keys.PLAYBACK_SPEED] = value.coerceIn(0.5f, 2.0f) }
    suspend fun setPlaybackPitch(value: Float) = edit { it[Keys.PLAYBACK_PITCH] = value.coerceIn(0.5f, 2.0f) }
    suspend fun setLastSyncMs(value: Long) = edit { it[Keys.LAST_SYNC_MS] = value }
    suspend fun setThemeMode(value: AppThemeMode) = edit { it[Keys.THEME_MODE] = value.name }
    suspend fun setDynamicColor(value: Boolean) = edit { it[Keys.DYNAMIC_COLOR] = value }
    suspend fun setAlbumArtTheme(value: Boolean) = edit { it[Keys.ALBUM_ART_THEME] = value }
    suspend fun setNowPlayingLook(value: NowPlayingLook) = edit { prefs ->
        val map = readPerPlayerMap(prefs)
        val targetSettings = map[value] ?: NowPlayingLookSettings.defaults()
        prefs[Keys.NOW_PLAYING_LOOK] = value.name
        writePerPlayerMap(prefs, map)
        mirrorLookSettingsToFlatKeys(prefs, targetSettings)
    }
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
    suspend fun setAlbumArtScale(value: Float) = updateActivePlayerSettings {
        it.copy(albumArtScale = value.coerceIn(0.55f, 1.50f))
    }
    suspend fun setControlsPlacement(value: NowPlayingControlsPlacement) = updateActivePlayerSettings {
        it.copy(controlsPlacement = value)
    }
    suspend fun setControlsAlignment(value: NowPlayingControlsAlignment) = updateActivePlayerSettings {
        it.copy(controlsAlignment = value)
    }
    suspend fun setButtonOrder(value: NowPlayingButtonOrder) = updateActivePlayerSettings {
        it.copy(buttonOrder = value)
    }
    suspend fun setControlsAlpha(value: Float) = updateActivePlayerSettings {
        it.copy(controlsAlpha = value.coerceIn(0.15f, 1.0f))
    }
    suspend fun setLyricsPlacement(value: NowPlayingLyricsPlacement) = updateActivePlayerSettings {
        it.copy(lyricsPlacement = value)
    }
    suspend fun setLyricsAlignment(value: NowPlayingControlsAlignment) = updateActivePlayerSettings {
        it.copy(lyricsAlignment = value)
    }
    suspend fun setArtCornerRadiusDp(value: Float) = updateActivePlayerSettings {
        it.copy(artCornerRadiusDp = value.coerceIn(0f, 48f))
    }
    suspend fun setShowArtShadow(value: Boolean) = updateActivePlayerSettings {
        it.copy(showArtShadow = value)
    }
    suspend fun setTitleAlignment(value: NowPlayingControlsAlignment) = updateActivePlayerSettings {
        it.copy(titleAlignment = value)
    }
    suspend fun setShowLyricsPreview(value: Boolean) = updateActivePlayerSettings {
        it.copy(showLyricsPreview = value)
    }
    suspend fun setShowBottomDock(value: Boolean) = updateActivePlayerSettings {
        it.copy(showBottomDock = value)
    }
    suspend fun setShowSeekTimes(value: Boolean) = updateActivePlayerSettings {
        it.copy(showSeekTimes = value)
    }
    suspend fun setShowAmbientGlow(value: Boolean) = updateActivePlayerSettings {
        it.copy(showAmbientGlow = value)
    }
    suspend fun setSeekBarStyle(value: NowPlayingSeekBarStyle) = updateActivePlayerSettings {
        it.copy(seekBarStyle = value)
    }
    suspend fun setControlScale(value: Float) = updateActivePlayerSettings {
        it.copy(controlScale = value.coerceIn(0.85f, 1.15f))
    }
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
    suspend fun setCardCornerRadiusDp(value: Float) = updateActivePlayerSettings {
        it.copy(cardCornerRadiusDp = value.coerceIn(8f, 32f))
    }
    suspend fun setElementSpacingDp(value: Float) = updateActivePlayerSettings {
        it.copy(elementSpacingDp = value.coerceIn(4f, 22f))
    }
    suspend fun setTitleScale(value: Float) = updateActivePlayerSettings {
        it.copy(titleScale = value.coerceIn(0.85f, 1.25f))
    }
    suspend fun setShowAlbumName(value: Boolean) = updateActivePlayerSettings {
        it.copy(showAlbumName = value)
    }
    suspend fun setShowTrackBadge(value: Boolean) = updateActivePlayerSettings {
        it.copy(showTrackBadge = value)
    }
    suspend fun setShowHeaderThemeToggle(value: Boolean) = updateActivePlayerSettings {
        it.copy(showHeaderThemeToggle = value)
    }
    suspend fun setNowPlayingAccentMode(value: NowPlayingAccentMode) = updateActivePlayerSettings {
        it.copy(nowPlayingAccentMode = value)
    }
    suspend fun setCardStyleFullWidthSeekBar(value: Boolean) = updateActivePlayerSettings {
        it.copy(cardStyleFullWidthSeekBar = value)
    }
    suspend fun setSpringPhysicsEnabled(value: Boolean) = edit {
        it[Keys.SPRING_PHYSICS_ENABLED] = value
    }
    suspend fun setCustomFont(path: String?, name: String?) = edit {
        if (path.isNullOrBlank()) {
            it.remove(Keys.CUSTOM_FONT_PATH)
            it.remove(Keys.CUSTOM_FONT_NAME)
            if (it[Keys.APP_FONT_PRESET] == AppFontPreset.CUSTOM.name) {
                it[Keys.APP_FONT_PRESET] = AppFontPreset.GOOGLE_SANS_ROUNDED.name
                it[Keys.FONT_FLEX_WIDTH] = 100f
                it[Keys.FONT_FLEX_ROUNDNESS] = 100f
            }
        } else {
            it[Keys.CUSTOM_FONT_PATH] = path
            it[Keys.APP_FONT_PRESET] = AppFontPreset.CUSTOM.name
            if (name.isNullOrBlank()) it.remove(Keys.CUSTOM_FONT_NAME) else it[Keys.CUSTOM_FONT_NAME] = name
        }
    }
    suspend fun setBackgroundUsagePromptDismissed(value: Boolean) = edit {
        it[Keys.BACKGROUND_USAGE_PROMPT_DISMISSED] = value
    }
    suspend fun setShowRemainingTime(value: Boolean) = updateActivePlayerSettings {
        it.copy(showRemainingTime = value)
    }
    suspend fun setPlayButtonShape(value: NowPlayingPlayButtonShape) = updateActivePlayerSettings {
        it.copy(playButtonShape = value)
    }
    suspend fun setBackdropStyle(value: NowPlayingBackdropStyle) = updateActivePlayerSettings {
        it.copy(backdropStyle = value)
    }
    suspend fun setShowArtistName(value: Boolean) = updateActivePlayerSettings {
        it.copy(showArtistName = value)
    }
    suspend fun setShowFavoriteButton(value: Boolean) = updateActivePlayerSettings {
        it.copy(showFavoriteButton = value)
    }
    suspend fun setShowSecondaryControls(value: Boolean) = updateActivePlayerSettings {
        it.copy(showSecondaryControls = value)
    }
    suspend fun setShowVolumeSlider(value: Boolean) = updateActivePlayerSettings {
        it.copy(showVolumeSlider = value)
    }
    suspend fun setLyricsTextScale(value: Float) = updateActivePlayerSettings {
        it.copy(lyricsTextScale = value.coerceIn(0.85f, 1.35f))
    }
    suspend fun setPlayPauseArtZoom(value: Boolean) = updateActivePlayerSettings {
        it.copy(playPauseArtZoom = value)
    }
    suspend fun setAlbumArtHorizontalAlign(value: Float) = updateActivePlayerSettings {
        it.copy(albumArtHorizontalAlign = value.coerceIn(-1f, 1f))
    }
    suspend fun setAlbumArtVerticalAlign(value: Float) = updateActivePlayerSettings {
        it.copy(albumArtVerticalAlign = value.coerceIn(-1f, 1f))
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
        it[Keys.HOME_SECTION_ORDER] = HomeSectionId.encodeOrder(order)
    }
    suspend fun setHiddenHomeSections(hidden: Set<HomeSectionId>) = edit {
        it[Keys.HIDDEN_HOME_SECTIONS] = HomeSectionId.encodeHidden(hidden)
    }
    suspend fun resetHomeLayout() = edit {
        it[Keys.HOME_SECTION_ORDER] = HomeSectionId.encodeOrder(HomeSectionId.defaultOrder)
        it[Keys.HIDDEN_HOME_SECTIONS] = ""
    }
    suspend fun setShakeToShuffleEnabled(value: Boolean) = edit {
        it[Keys.SHAKE_TO_SHUFFLE_ENABLED] = value
    }
    suspend fun setShakeToShuffleSensitivity(value: Float) = edit {
        it[Keys.SHAKE_TO_SHUFFLE_SENSITIVITY] = value.coerceIn(0f, 1f)
    }

    suspend fun updateActivePlayerSettings(
        transform: (NowPlayingLookSettings) -> NowPlayingLookSettings
    ) = edit { prefs ->
        val activeLook = parseEnum(prefs[Keys.NOW_PLAYING_LOOK], NowPlayingLook.DEFAULT)
        val map = readPerPlayerMap(prefs).toMutableMap()
        val updated = transform(map[activeLook] ?: NowPlayingLookSettings.defaults()).clamped()
        map[activeLook] = updated
        writePerPlayerMap(prefs, map)
        mirrorLookSettingsToFlatKeys(prefs, updated)
    }

    suspend fun updatePlayerSettings(
        targetLook: NowPlayingLook,
        transform: (NowPlayingLookSettings) -> NowPlayingLookSettings
    ) = edit { prefs ->
        val activeLook = parseEnum(prefs[Keys.NOW_PLAYING_LOOK], NowPlayingLook.DEFAULT)
        val map = readPerPlayerMap(prefs).toMutableMap()
        val updated = transform(map[targetLook] ?: NowPlayingLookSettings.defaults()).clamped()
        map[targetLook] = updated
        writePerPlayerMap(prefs, map)
        if (targetLook == activeLook) {
            mirrorLookSettingsToFlatKeys(prefs, updated)
        }
    }

    suspend fun applyMultiplePlayerSettings(
        updates: Map<NowPlayingLook, NowPlayingLookSettings>
    ) = edit { prefs ->
        if (updates.isEmpty()) return@edit
        val activeLook = parseEnum(prefs[Keys.NOW_PLAYING_LOOK], NowPlayingLook.DEFAULT)
        val map = readPerPlayerMap(prefs).toMutableMap()
        updates.forEach { (look, settings) ->
            map[look] = settings.clamped()
        }
        writePerPlayerMap(prefs, map)
        val activeUpdated = map[activeLook]
        if (activeUpdated != null) {
            mirrorLookSettingsToFlatKeys(prefs, activeUpdated)
        }
    }

    suspend fun resetPlayerSettings(targetLook: NowPlayingLook) =
        updatePlayerSettings(targetLook) { NowPlayingLookSettings.defaults() }

    suspend fun copyPlayerSettings(
        fromLook: NowPlayingLook,
        toLook: NowPlayingLook,
        overrideSource: NowPlayingLookSettings? = null
    ) = edit { prefs ->
        val activeLook = parseEnum(prefs[Keys.NOW_PLAYING_LOOK], NowPlayingLook.DEFAULT)
        val map = readPerPlayerMap(prefs).toMutableMap()
        val source = (overrideSource ?: map[fromLook] ?: NowPlayingLookSettings.defaults()).clamped()
        map[toLook] = source
        writePerPlayerMap(prefs, map)
        if (toLook == activeLook) {
            mirrorLookSettingsToFlatKeys(prefs, source)
        }
    }

    suspend fun applyNowPlayingCustomization(draft: com.example.ui.screens.NowPlayingCustomizationDraft) {
        edit { prefs ->
            val map = readPerPlayerMap(prefs).toMutableMap()
            val updated = NowPlayingLookSettings.fromDraft(draft)
            map[draft.nowPlayingLook] = updated
            prefs[Keys.NOW_PLAYING_LOOK] = draft.nowPlayingLook.name
            writePerPlayerMap(prefs, map)
            mirrorLookSettingsToFlatKeys(prefs, updated)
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

            prefs[Keys.SPRING_PHYSICS_ENABLED] = snapshot.springPhysicsEnabled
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
            prefs[Keys.HOME_SECTION_ORDER] = HomeSectionId.encodeOrder(snapshot.homeSectionOrder)
            prefs[Keys.HIDDEN_HOME_SECTIONS] = HomeSectionId.encodeHidden(snapshot.hiddenHomeSections)
            prefs[Keys.SHAKE_TO_SHUFFLE_ENABLED] = snapshot.shakeToShuffleEnabled
            prefs[Keys.SHAKE_TO_SHUFFLE_SENSITIVITY] = snapshot.shakeToShuffleSensitivity.coerceIn(0f, 1f)
            val fallback = NowPlayingLookSettings.fromUserPreferences(snapshot)
            val perPlayer = if (snapshot.perPlayerSettings.isNotEmpty()) {
                NowPlayingLook.entries.associateWith { look ->
                    (snapshot.perPlayerSettings[look] ?: fallback).clamped()
                }
            } else {
                NowPlayingLookSettings.seedAll(fallback)
            }
            writePerPlayerMap(prefs, perPlayer)
            mirrorLookSettingsToFlatKeys(prefs, perPlayer[snapshot.nowPlayingLook] ?: fallback)
            prefs[Keys.BLACKLISTED_FOLDERS_JSON] = SettingsBackupCodec.encodeStringSet(snapshot.blacklistedFolders)
            prefs[Keys.PREFER_LOCAL_LYRICS] = snapshot.preferLocalLyrics
            if (snapshot.lrcFolderUri != null) {
                if (snapshot.lrcFolderUri.isBlank()) prefs.remove(Keys.LRC_FOLDER_URI)
                else prefs[Keys.LRC_FOLDER_URI] = snapshot.lrcFolderUri
            }
            prefs[Keys.APP_FONT_PRESET] = snapshot.appFontPreset.name
            prefs[Keys.FONT_FLEX_WIDTH] = snapshot.fontFlexWidth.coerceIn(75f, 150f)
            prefs[Keys.FONT_FLEX_ROUNDNESS] = snapshot.fontFlexRoundness.coerceIn(0f, 100f)
            prefs[Keys.HOME_HEADER_FONT] = snapshot.homeHeaderFont.name
            prefs[Keys.FIRST_TIME_SETUP_COMPLETED] = true
        }
    }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        dataStore.edit(block)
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
            nowPlayingLook = SettingsBackupCodec.parseNowPlayingLookMigrated(prefs[Keys.NOW_PLAYING_LOOK]),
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

            springPhysicsEnabled = prefs[Keys.SPRING_PHYSICS_ENABLED] ?: true,
            customFontPath = prefs[Keys.CUSTOM_FONT_PATH],
            customFontName = prefs[Keys.CUSTOM_FONT_NAME],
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
            homeSectionOrder = HomeSectionId.decodeOrder(prefs[Keys.HOME_SECTION_ORDER]),
            hiddenHomeSections = HomeSectionId.decodeHidden(prefs[Keys.HIDDEN_HOME_SECTIONS]),
            shakeToShuffleEnabled = prefs[Keys.SHAKE_TO_SHUFFLE_ENABLED] ?: false,
            shakeToShuffleSensitivity = (prefs[Keys.SHAKE_TO_SHUFFLE_SENSITIVITY] ?: DEFAULT_SHAKE_SENSITIVITY)
                .coerceIn(0f, 1f)
        ).let { mapped ->
            val fallback = NowPlayingLookSettings.fromUserPreferences(mapped)
            val perPlayer = NowPlayingLookSettings.decodeMap(
                raw = prefs[Keys.PER_PLAYER_SETTINGS_JSON],
                fallback = fallback
            )
            val activeProfile = perPlayer[mapped.nowPlayingLook] ?: fallback
            mapped.copy(
                blacklistedFolders = SettingsBackupCodec.decodeStringSet(prefs[Keys.BLACKLISTED_FOLDERS_JSON]),
                lrcFolderUri = prefs[Keys.LRC_FOLDER_URI],
                preferLocalLyrics = prefs[Keys.PREFER_LOCAL_LYRICS] ?: false,
                firstTimeSetupCompleted = prefs[Keys.FIRST_TIME_SETUP_COMPLETED] ?: false,
                hasPersistedPreferences = prefs.asMap().isNotEmpty(),
                appFontPreset = parseEnum(
                    prefs[Keys.APP_FONT_PRESET],
                    if (!mapped.customFontPath.isNullOrBlank()) AppFontPreset.CUSTOM else AppFontPreset.GOOGLE_SANS_ROUNDED
                ),
                fontFlexWidth = (prefs[Keys.FONT_FLEX_WIDTH] ?: 100f).coerceIn(75f, 150f),
                fontFlexRoundness = (prefs[Keys.FONT_FLEX_ROUNDNESS] ?: 100f).coerceIn(0f, 100f),
                homeHeaderFont = parseEnum(prefs[Keys.HOME_HEADER_FONT], HomeHeaderFontOption.MATCH_APP)
            ).withActiveLookSettingsMirrored(activeProfile, perPlayer)
        }
    }

    private fun readPerPlayerMap(prefs: Preferences): Map<NowPlayingLook, NowPlayingLookSettings> {
        val fallback = NowPlayingLookSettings(
            albumArtScale = (prefs[Keys.ALBUM_ART_SCALE] ?: 1.0f).coerceIn(0.55f, 1.50f),
            albumArtHorizontalAlign = (prefs[Keys.ALBUM_ART_HORIZONTAL_ALIGN] ?: 0f).coerceIn(-1f, 1f),
            albumArtVerticalAlign = (prefs[Keys.ALBUM_ART_VERTICAL_ALIGN] ?: 0f).coerceIn(-1f, 1f),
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
            controlsAlpha = (prefs[Keys.CONTROLS_ALPHA] ?: 1.0f).coerceIn(0.15f, 1.0f),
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
            seekBarStyle = parseEnum(prefs[Keys.SEEK_BAR_STYLE], NowPlayingSeekBarStyle.WAVY),
            controlScale = (prefs[Keys.CONTROL_SCALE] ?: 1.0f).coerceIn(0.85f, 1.15f),
            cardCornerRadiusDp = (prefs[Keys.CARD_CORNER_RADIUS_DP] ?: 22f).coerceIn(8f, 32f),
            elementSpacingDp = (prefs[Keys.ELEMENT_SPACING_DP] ?: 10f).coerceIn(4f, 22f),
            titleScale = (prefs[Keys.TITLE_SCALE] ?: 1.0f).coerceIn(0.85f, 1.25f),
            showAlbumName = prefs[Keys.SHOW_ALBUM_NAME] ?: false,
            showTrackBadge = prefs[Keys.SHOW_TRACK_BADGE] ?: false,
            showHeaderThemeToggle = prefs[Keys.SHOW_HEADER_THEME_TOGGLE] ?: true,
            nowPlayingAccentMode = parseEnum(
                prefs[Keys.NOW_PLAYING_ACCENT_MODE],
                NowPlayingAccentMode.ALBUM_ART
            ),
            cardStyleFullWidthSeekBar = prefs[Keys.CARD_STYLE_FULL_WIDTH_SEEK_BAR] ?: true,
            showRemainingTime = prefs[Keys.SHOW_REMAINING_TIME] ?: false,
            playButtonShape = parseEnum(
                prefs[Keys.PLAY_BUTTON_SHAPE],
                NowPlayingPlayButtonShape.ROUNDED
            ),
            backdropStyle = parseEnum(
                prefs[Keys.BACKDROP_STYLE],
                NowPlayingBackdropStyle.GRADIENT
            ),
            showArtistName = prefs[Keys.SHOW_ARTIST_NAME] ?: true,
            showFavoriteButton = prefs[Keys.SHOW_FAVORITE_BUTTON] ?: true,
            showSecondaryControls = prefs[Keys.SHOW_SECONDARY_CONTROLS] ?: true,
            showVolumeSlider = prefs[Keys.SHOW_VOLUME_SLIDER] ?: true,
            lyricsTextScale = (prefs[Keys.LYRICS_TEXT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.35f),
            playPauseArtZoom = prefs[Keys.PLAY_PAUSE_ART_ZOOM] ?: true
        )
        return NowPlayingLookSettings.decodeMap(
            raw = prefs[Keys.PER_PLAYER_SETTINGS_JSON],
            fallback = fallback
        )
    }

    private fun writePerPlayerMap(
        mutablePrefs: androidx.datastore.preferences.core.MutablePreferences,
        map: Map<NowPlayingLook, NowPlayingLookSettings>
    ) {
        mutablePrefs[Keys.PER_PLAYER_SETTINGS_JSON] = NowPlayingLookSettings.encodeMap(map)
    }

    private fun mirrorLookSettingsToFlatKeys(
        prefs: androidx.datastore.preferences.core.MutablePreferences,
        settings: NowPlayingLookSettings
    ) {
        val c = settings.clamped()
        prefs[Keys.ALBUM_ART_SCALE] = c.albumArtScale
        prefs[Keys.ALBUM_ART_HORIZONTAL_ALIGN] = c.albumArtHorizontalAlign
        prefs[Keys.ALBUM_ART_VERTICAL_ALIGN] = c.albumArtVerticalAlign
        prefs[Keys.CONTROLS_PLACEMENT] = c.controlsPlacement.name
        prefs[Keys.CONTROLS_ALIGNMENT] = c.controlsAlignment.name
        prefs[Keys.BUTTON_ORDER] = c.buttonOrder.name
        prefs[Keys.CONTROLS_ALPHA] = c.controlsAlpha
        prefs[Keys.LYRICS_PLACEMENT] = c.lyricsPlacement.name
        prefs[Keys.LYRICS_ALIGNMENT] = c.lyricsAlignment.name
        prefs[Keys.ART_CORNER_RADIUS_DP] = c.artCornerRadiusDp
        prefs[Keys.SHOW_ART_SHADOW] = c.showArtShadow
        prefs[Keys.TITLE_ALIGNMENT] = c.titleAlignment.name
        prefs[Keys.SHOW_LYRICS_PREVIEW] = c.showLyricsPreview
        prefs[Keys.SHOW_BOTTOM_DOCK] = c.showBottomDock
        prefs[Keys.SHOW_SEEK_TIMES] = c.showSeekTimes
        prefs[Keys.SHOW_AMBIENT_GLOW] = c.showAmbientGlow
        prefs[Keys.SEEK_BAR_STYLE] = c.seekBarStyle.name
        prefs[Keys.CONTROL_SCALE] = c.controlScale
        prefs[Keys.CARD_CORNER_RADIUS_DP] = c.cardCornerRadiusDp
        prefs[Keys.ELEMENT_SPACING_DP] = c.elementSpacingDp
        prefs[Keys.TITLE_SCALE] = c.titleScale
        prefs[Keys.SHOW_ALBUM_NAME] = c.showAlbumName
        prefs[Keys.SHOW_TRACK_BADGE] = c.showTrackBadge
        prefs[Keys.SHOW_HEADER_THEME_TOGGLE] = c.showHeaderThemeToggle
        prefs[Keys.NOW_PLAYING_ACCENT_MODE] = c.nowPlayingAccentMode.name
        prefs[Keys.CARD_STYLE_FULL_WIDTH_SEEK_BAR] = c.cardStyleFullWidthSeekBar
        prefs[Keys.SHOW_REMAINING_TIME] = c.showRemainingTime
        prefs[Keys.PLAY_BUTTON_SHAPE] = c.playButtonShape.name
        prefs[Keys.BACKDROP_STYLE] = c.backdropStyle.name
        prefs[Keys.SHOW_ARTIST_NAME] = c.showArtistName
        prefs[Keys.SHOW_FAVORITE_BUTTON] = c.showFavoriteButton
        prefs[Keys.SHOW_SECONDARY_CONTROLS] = c.showSecondaryControls
        prefs[Keys.SHOW_VOLUME_SLIDER] = c.showVolumeSlider
        prefs[Keys.LYRICS_TEXT_SCALE] = c.lyricsTextScale
        prefs[Keys.PLAY_PAUSE_ART_ZOOM] = c.playPauseArtZoom
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String?, default: T): T {
        if (raw.isNullOrBlank()) return default
        return enumValues<T>().firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: default
    }
}

package com.example.data.preferences

import androidx.compose.runtime.Immutable
import com.example.ui.screens.NowPlayingCustomizationDraft
import com.example.ui.theme.NowPlayingAccentMode
import com.example.ui.theme.NowPlayingLook
import org.json.JSONObject
import kotlin.math.abs

/**
 * Independent customization profile stored per [NowPlayingLook].
 *
 * Global custom photo background preferences (image URI, blur, dim, card opacity,
 * and apply-to-Now-Playing toggle) intentionally live outside this class on
 * [UserPreferences].
 */
@Immutable
data class NowPlayingLookSettings(
    val albumArtScale: Float = 1.0f,
    val albumArtHorizontalAlign: Float = 0f,
    val albumArtVerticalAlign: Float = 0f,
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
    val cardCornerRadiusDp: Float = 22f,
    val elementSpacingDp: Float = 10f,
    val titleScale: Float = 1.0f,
    val showAlbumName: Boolean = false,
    val showTrackBadge: Boolean = false,
    val showHeaderThemeToggle: Boolean = true,
    val nowPlayingAccentMode: NowPlayingAccentMode = NowPlayingAccentMode.ALBUM_ART,
    val cardStyleFullWidthSeekBar: Boolean = true,
    val showRemainingTime: Boolean = false,
    val playButtonShape: NowPlayingPlayButtonShape = NowPlayingPlayButtonShape.ROUNDED,
    val backdropStyle: NowPlayingBackdropStyle = NowPlayingBackdropStyle.GRADIENT,
    val showArtistName: Boolean = true,
    val showFavoriteButton: Boolean = true,
    val showSecondaryControls: Boolean = true,
    val showVolumeSlider: Boolean = true,
    val lyricsTextScale: Float = 1.0f,
    val playPauseArtZoom: Boolean = true
) {
    fun clamped(): NowPlayingLookSettings = copy(
        albumArtScale = albumArtScale.coerceIn(0.55f, 1.50f),
        albumArtHorizontalAlign = albumArtHorizontalAlign.coerceIn(-1f, 1f),
        albumArtVerticalAlign = albumArtVerticalAlign.coerceIn(-1f, 1f),
        controlsAlpha = controlsAlpha.coerceIn(0.15f, 1.0f),
        artCornerRadiusDp = artCornerRadiusDp.coerceIn(0f, 48f),
        controlScale = controlScale.coerceIn(0.85f, 1.15f),
        cardCornerRadiusDp = cardCornerRadiusDp.coerceIn(8f, 32f),
        elementSpacingDp = elementSpacingDp.coerceIn(4f, 22f),
        titleScale = titleScale.coerceIn(0.85f, 1.25f),
        lyricsTextScale = lyricsTextScale.coerceIn(0.85f, 1.35f)
    )

    fun toDraft(look: NowPlayingLook): NowPlayingCustomizationDraft = NowPlayingCustomizationDraft(
        nowPlayingLook = look,
        albumArtScale = albumArtScale,
        albumArtHorizontalAlign = albumArtHorizontalAlign,
        albumArtVerticalAlign = albumArtVerticalAlign,
        controlsPlacement = controlsPlacement,
        controlsAlignment = controlsAlignment,
        buttonOrder = buttonOrder,
        controlsAlpha = controlsAlpha,
        lyricsPlacement = lyricsPlacement,
        lyricsAlignment = lyricsAlignment,
        artCornerRadiusDp = artCornerRadiusDp,
        showArtShadow = showArtShadow,
        titleAlignment = titleAlignment,
        showLyricsPreview = showLyricsPreview,
        showBottomDock = showBottomDock,
        showSeekTimes = showSeekTimes,
        showAmbientGlow = showAmbientGlow,
        seekBarStyle = seekBarStyle,
        controlScale = controlScale,
        cardCornerRadiusDp = cardCornerRadiusDp,
        elementSpacingDp = elementSpacingDp,
        titleScale = titleScale,
        showAlbumName = showAlbumName,
        showTrackBadge = showTrackBadge,
        showHeaderThemeToggle = showHeaderThemeToggle,
        nowPlayingAccentMode = nowPlayingAccentMode,
        cardStyleFullWidthSeekBar = cardStyleFullWidthSeekBar,
        showRemainingTime = showRemainingTime,
        playButtonShape = playButtonShape,
        backdropStyle = backdropStyle,
        showArtistName = showArtistName,
        showFavoriteButton = showFavoriteButton,
        showSecondaryControls = showSecondaryControls,
        showVolumeSlider = showVolumeSlider,
        lyricsTextScale = lyricsTextScale,
        playPauseArtZoom = playPauseArtZoom
    )

    fun hasChangesComparedTo(other: NowPlayingLookSettings): Boolean {
        return abs(albumArtScale - other.albumArtScale) > 0.001f ||
            abs(albumArtHorizontalAlign - other.albumArtHorizontalAlign) > 0.001f ||
            abs(albumArtVerticalAlign - other.albumArtVerticalAlign) > 0.001f ||
            controlsPlacement != other.controlsPlacement ||
            controlsAlignment != other.controlsAlignment ||
            buttonOrder != other.buttonOrder ||
            abs(controlsAlpha - other.controlsAlpha) > 0.001f ||
            lyricsPlacement != other.lyricsPlacement ||
            lyricsAlignment != other.lyricsAlignment ||
            abs(artCornerRadiusDp - other.artCornerRadiusDp) > 0.01f ||
            showArtShadow != other.showArtShadow ||
            titleAlignment != other.titleAlignment ||
            showLyricsPreview != other.showLyricsPreview ||
            showBottomDock != other.showBottomDock ||
            showSeekTimes != other.showSeekTimes ||
            showAmbientGlow != other.showAmbientGlow ||
            seekBarStyle != other.seekBarStyle ||
            abs(controlScale - other.controlScale) > 0.001f ||
            abs(cardCornerRadiusDp - other.cardCornerRadiusDp) > 0.01f ||
            abs(elementSpacingDp - other.elementSpacingDp) > 0.01f ||
            abs(titleScale - other.titleScale) > 0.001f ||
            showAlbumName != other.showAlbumName ||
            showTrackBadge != other.showTrackBadge ||
            showHeaderThemeToggle != other.showHeaderThemeToggle ||
            nowPlayingAccentMode != other.nowPlayingAccentMode ||
            cardStyleFullWidthSeekBar != other.cardStyleFullWidthSeekBar ||
            showRemainingTime != other.showRemainingTime ||
            playButtonShape != other.playButtonShape ||
            backdropStyle != other.backdropStyle ||
            showArtistName != other.showArtistName ||
            showFavoriteButton != other.showFavoriteButton ||
            showSecondaryControls != other.showSecondaryControls ||
            showVolumeSlider != other.showVolumeSlider ||
            abs(lyricsTextScale - other.lyricsTextScale) > 0.001f ||
            playPauseArtZoom != other.playPauseArtZoom
    }

    fun toJson(): JSONObject = JSONObject().apply {
        val c = clamped()
        put("albumArtScale", c.albumArtScale.toDouble())
        put("albumArtHorizontalAlign", c.albumArtHorizontalAlign.toDouble())
        put("albumArtVerticalAlign", c.albumArtVerticalAlign.toDouble())
        put("controlsPlacement", c.controlsPlacement.name)
        put("controlsAlignment", c.controlsAlignment.name)
        put("buttonOrder", c.buttonOrder.name)
        put("controlsAlpha", c.controlsAlpha.toDouble())
        put("lyricsPlacement", c.lyricsPlacement.name)
        put("lyricsAlignment", c.lyricsAlignment.name)
        put("artCornerRadiusDp", c.artCornerRadiusDp.toDouble())
        put("showArtShadow", c.showArtShadow)
        put("titleAlignment", c.titleAlignment.name)
        put("showLyricsPreview", c.showLyricsPreview)
        put("showBottomDock", c.showBottomDock)
        put("showSeekTimes", c.showSeekTimes)
        put("showAmbientGlow", c.showAmbientGlow)
        put("seekBarStyle", c.seekBarStyle.name)
        put("controlScale", c.controlScale.toDouble())
        put("cardCornerRadiusDp", c.cardCornerRadiusDp.toDouble())
        put("elementSpacingDp", c.elementSpacingDp.toDouble())
        put("titleScale", c.titleScale.toDouble())
        put("showAlbumName", c.showAlbumName)
        put("showTrackBadge", c.showTrackBadge)
        put("showHeaderThemeToggle", c.showHeaderThemeToggle)
        put("nowPlayingAccentMode", c.nowPlayingAccentMode.name)
        put("cardStyleFullWidthSeekBar", c.cardStyleFullWidthSeekBar)
        put("showRemainingTime", c.showRemainingTime)
        put("playButtonShape", c.playButtonShape.name)
        put("backdropStyle", c.backdropStyle.name)
        put("showArtistName", c.showArtistName)
        put("showFavoriteButton", c.showFavoriteButton)
        put("showSecondaryControls", c.showSecondaryControls)
        put("showVolumeSlider", c.showVolumeSlider)
        put("lyricsTextScale", c.lyricsTextScale.toDouble())
        put("playPauseArtZoom", c.playPauseArtZoom)
    }

    companion object {
        fun defaults(): NowPlayingLookSettings = NowPlayingLookSettings()

        fun seedAll(settings: NowPlayingLookSettings): Map<NowPlayingLook, NowPlayingLookSettings> {
            val normalized = settings.clamped()
            return NowPlayingLook.entries.associateWith { normalized }
        }

        fun fromDraft(draft: NowPlayingCustomizationDraft): NowPlayingLookSettings =
            NowPlayingLookSettings(
                albumArtScale = draft.albumArtScale,
                albumArtHorizontalAlign = draft.albumArtHorizontalAlign,
                albumArtVerticalAlign = draft.albumArtVerticalAlign,
                controlsPlacement = draft.controlsPlacement,
                controlsAlignment = draft.controlsAlignment,
                buttonOrder = draft.buttonOrder,
                controlsAlpha = draft.controlsAlpha,
                lyricsPlacement = draft.lyricsPlacement,
                lyricsAlignment = draft.lyricsAlignment,
                artCornerRadiusDp = draft.artCornerRadiusDp,
                showArtShadow = draft.showArtShadow,
                titleAlignment = draft.titleAlignment,
                showLyricsPreview = draft.showLyricsPreview,
                showBottomDock = draft.showBottomDock,
                showSeekTimes = draft.showSeekTimes,
                showAmbientGlow = draft.showAmbientGlow,
                seekBarStyle = draft.seekBarStyle,
                controlScale = draft.controlScale,
                cardCornerRadiusDp = draft.cardCornerRadiusDp,
                elementSpacingDp = draft.elementSpacingDp,
                titleScale = draft.titleScale,
                showAlbumName = draft.showAlbumName,
                showTrackBadge = draft.showTrackBadge,
                showHeaderThemeToggle = draft.showHeaderThemeToggle,
                nowPlayingAccentMode = draft.nowPlayingAccentMode,
                cardStyleFullWidthSeekBar = draft.cardStyleFullWidthSeekBar,
                showRemainingTime = draft.showRemainingTime,
                playButtonShape = draft.playButtonShape,
                backdropStyle = draft.backdropStyle,
                showArtistName = draft.showArtistName,
                showFavoriteButton = draft.showFavoriteButton,
                showSecondaryControls = draft.showSecondaryControls,
                showVolumeSlider = draft.showVolumeSlider,
                lyricsTextScale = draft.lyricsTextScale,
                playPauseArtZoom = draft.playPauseArtZoom
            ).clamped()

        fun fromUserPreferences(prefs: UserPreferences): NowPlayingLookSettings =
            NowPlayingLookSettings(
                albumArtScale = prefs.albumArtScale,
                albumArtHorizontalAlign = prefs.albumArtHorizontalAlign,
                albumArtVerticalAlign = prefs.albumArtVerticalAlign,
                controlsPlacement = prefs.controlsPlacement,
                controlsAlignment = prefs.controlsAlignment,
                buttonOrder = prefs.buttonOrder,
                controlsAlpha = prefs.controlsAlpha,
                lyricsPlacement = prefs.lyricsPlacement,
                lyricsAlignment = prefs.lyricsAlignment,
                artCornerRadiusDp = prefs.artCornerRadiusDp,
                showArtShadow = prefs.showArtShadow,
                titleAlignment = prefs.titleAlignment,
                showLyricsPreview = prefs.showLyricsPreview,
                showBottomDock = prefs.showBottomDock,
                showSeekTimes = prefs.showSeekTimes,
                showAmbientGlow = prefs.showAmbientGlow,
                seekBarStyle = prefs.seekBarStyle,
                controlScale = prefs.controlScale,
                cardCornerRadiusDp = prefs.cardCornerRadiusDp,
                elementSpacingDp = prefs.elementSpacingDp,
                titleScale = prefs.titleScale,
                showAlbumName = prefs.showAlbumName,
                showTrackBadge = prefs.showTrackBadge,
                showHeaderThemeToggle = prefs.showHeaderThemeToggle,
                nowPlayingAccentMode = prefs.nowPlayingAccentMode,
                cardStyleFullWidthSeekBar = prefs.cardStyleFullWidthSeekBar,
                showRemainingTime = prefs.showRemainingTime,
                playButtonShape = prefs.playButtonShape,
                backdropStyle = prefs.backdropStyle,
                showArtistName = prefs.showArtistName,
                showFavoriteButton = prefs.showFavoriteButton,
                showSecondaryControls = prefs.showSecondaryControls,
                showVolumeSlider = prefs.showVolumeSlider,
                lyricsTextScale = prefs.lyricsTextScale,
                playPauseArtZoom = prefs.playPauseArtZoom
            ).clamped()

        fun fromJson(obj: JSONObject, fallback: NowPlayingLookSettings): NowPlayingLookSettings =
            NowPlayingLookSettings(
                albumArtScale = obj.optDouble("albumArtScale", fallback.albumArtScale.toDouble()).toFloat(),
                albumArtHorizontalAlign = obj.optDouble(
                    "albumArtHorizontalAlign",
                    fallback.albumArtHorizontalAlign.toDouble()
                ).toFloat(),
                albumArtVerticalAlign = obj.optDouble(
                    "albumArtVerticalAlign",
                    fallback.albumArtVerticalAlign.toDouble()
                ).toFloat(),
                controlsPlacement = parseEnum(obj.optString("controlsPlacement"), fallback.controlsPlacement),
                controlsAlignment = parseEnum(obj.optString("controlsAlignment"), fallback.controlsAlignment),
                buttonOrder = parseEnum(obj.optString("buttonOrder"), fallback.buttonOrder),
                controlsAlpha = obj.optDouble("controlsAlpha", fallback.controlsAlpha.toDouble()).toFloat(),
                lyricsPlacement = parseEnum(obj.optString("lyricsPlacement"), fallback.lyricsPlacement),
                lyricsAlignment = parseEnum(obj.optString("lyricsAlignment"), fallback.lyricsAlignment),
                artCornerRadiusDp = obj.optDouble("artCornerRadiusDp", fallback.artCornerRadiusDp.toDouble()).toFloat(),
                showArtShadow = obj.optBoolean("showArtShadow", fallback.showArtShadow),
                titleAlignment = parseEnum(obj.optString("titleAlignment"), fallback.titleAlignment),
                showLyricsPreview = obj.optBoolean("showLyricsPreview", fallback.showLyricsPreview),
                showBottomDock = obj.optBoolean("showBottomDock", fallback.showBottomDock),
                showSeekTimes = obj.optBoolean("showSeekTimes", fallback.showSeekTimes),
                showAmbientGlow = obj.optBoolean("showAmbientGlow", fallback.showAmbientGlow),
                seekBarStyle = parseEnum(obj.optString("seekBarStyle"), fallback.seekBarStyle),
                controlScale = obj.optDouble("controlScale", fallback.controlScale.toDouble()).toFloat(),
                cardCornerRadiusDp = obj.optDouble(
                    "cardCornerRadiusDp",
                    fallback.cardCornerRadiusDp.toDouble()
                ).toFloat(),
                elementSpacingDp = obj.optDouble("elementSpacingDp", fallback.elementSpacingDp.toDouble()).toFloat(),
                titleScale = obj.optDouble("titleScale", fallback.titleScale.toDouble()).toFloat(),
                showAlbumName = obj.optBoolean("showAlbumName", fallback.showAlbumName),
                showTrackBadge = obj.optBoolean("showTrackBadge", fallback.showTrackBadge),
                showHeaderThemeToggle = obj.optBoolean("showHeaderThemeToggle", fallback.showHeaderThemeToggle),
                nowPlayingAccentMode = parseEnum(obj.optString("nowPlayingAccentMode"), fallback.nowPlayingAccentMode),
                cardStyleFullWidthSeekBar = obj.optBoolean(
                    "cardStyleFullWidthSeekBar",
                    fallback.cardStyleFullWidthSeekBar
                ),
                showRemainingTime = obj.optBoolean("showRemainingTime", fallback.showRemainingTime),
                playButtonShape = parseEnum(obj.optString("playButtonShape"), fallback.playButtonShape),
                backdropStyle = parseEnum(obj.optString("backdropStyle"), fallback.backdropStyle),
                showArtistName = obj.optBoolean("showArtistName", fallback.showArtistName),
                showFavoriteButton = obj.optBoolean("showFavoriteButton", fallback.showFavoriteButton),
                showSecondaryControls = obj.optBoolean("showSecondaryControls", fallback.showSecondaryControls),
                showVolumeSlider = obj.optBoolean("showVolumeSlider", fallback.showVolumeSlider),
                lyricsTextScale = obj.optDouble("lyricsTextScale", fallback.lyricsTextScale.toDouble()).toFloat(),
                playPauseArtZoom = obj.optBoolean("playPauseArtZoom", fallback.playPauseArtZoom)
            ).clamped()

        fun encodeMapToJson(map: Map<NowPlayingLook, NowPlayingLookSettings>): JSONObject =
            JSONObject().apply {
                NowPlayingLook.entries.forEach { look ->
                    val entry = map[look] ?: defaults()
                    put(look.name, entry.toJson())
                }
            }

        fun encodeMap(map: Map<NowPlayingLook, NowPlayingLookSettings>): String =
            encodeMapToJson(map).toString()

        fun decodeMapFromJson(
            obj: JSONObject?,
            fallback: NowPlayingLookSettings
        ): Map<NowPlayingLook, NowPlayingLookSettings> {
            val safeFallback = fallback.clamped()
            if (obj == null) return seedAll(safeFallback)
            return NowPlayingLook.entries.associateWith { look ->
                val rawEntry = obj.optJSONObject(look.name)
                if (rawEntry != null) fromJson(rawEntry, safeFallback) else safeFallback
            }
        }

        fun decodeMap(
            raw: String?,
            fallback: NowPlayingLookSettings
        ): Map<NowPlayingLook, NowPlayingLookSettings> {
            val safeFallback = fallback.clamped()
            if (raw.isNullOrBlank()) return seedAll(safeFallback)
            return runCatching {
                decodeMapFromJson(JSONObject(raw), safeFallback)
            }.getOrDefault(seedAll(safeFallback))
        }

        private inline fun <reified T : Enum<T>> parseEnum(raw: String?, default: T): T {
            if (raw.isNullOrBlank()) return default
            return enumValues<T>().firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: default
        }
    }
}

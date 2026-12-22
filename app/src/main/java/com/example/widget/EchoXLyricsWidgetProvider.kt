package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import com.example.MainActivity
import com.example.R
import com.example.SonoraApplication
import com.example.data.local.SongEntity
import com.example.data.lyrics.LyricsContent
import com.example.ui.screens.findActiveSyncedLineIndex
import com.example.ui.theme.AlbumArtPalette
import com.example.ui.theme.extractAlbumArtPalette
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class EchoXLyricsWidgetColors(
    val barBg: Int,
    val foregroundColor: Int
)

sealed interface EchoXLyricsDisplayState {
    data class Text(val line: String) : EchoXLyricsDisplayState
    data object Notes : EchoXLyricsDisplayState
}

object EchoXLyricsWidgetRenderer {
    const val NOT_PLAYING_LABEL = "not playing"

    fun resolveColors(
        palette: AlbumArtPalette?,
        context: Context? = null
    ): EchoXLyricsWidgetColors {
        return if (palette != null) {
            val baseDark = palette.darkSurface.toArgb()
            val barBg = blendColor(baseDark, 0xFF0E070A.toInt(), 0.28f)
            val foreground = liftAccentForDarkSurface(
                primary = palette.vibrant.toArgb(),
                fallback = palette.seed.toArgb(),
                accent = palette.accent.toArgb()
            )
            EchoXLyricsWidgetColors(
                barBg = barBg,
                foregroundColor = foreground
            )
        } else {
            resolveMonetColors(context)
        }
    }

    private fun resolveMonetColors(context: Context?): EchoXLyricsWidgetColors {
        if (context != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val monet = runCatching {
                val accent1Dark = context.getColor(android.R.color.system_accent1_800)
                val accent1MidDark = context.getColor(android.R.color.system_accent1_700)
                val accent1Light = context.getColor(android.R.color.system_accent1_100)
                val accent1Soft = context.getColor(android.R.color.system_accent1_200)

                val barBg = blendColor(accent1MidDark, accent1Dark, 0.25f)
                val foreground = blendColor(accent1Light, accent1Soft, 0.45f)
                EchoXLyricsWidgetColors(
                    barBg = barBg,
                    foregroundColor = foreground
                )
            }.getOrNull()
            if (monet != null) return monet
        }

        return EchoXLyricsWidgetColors(
            barBg = 0xFF6B021C.toInt(),
            foregroundColor = 0xFFFF9CA3.toInt()
        )
    }

    fun resolveDisplayState(
        song: SongEntity?,
        isPlaying: Boolean,
        lyricsContent: LyricsContent?,
        positionMs: Long
    ): EchoXLyricsDisplayState {
        if (song == null || !isPlaying) {
            return EchoXLyricsDisplayState.Text(NOT_PLAYING_LABEL)
        }

        if (lyricsContent != null && lyricsContent.syncedLines.isNotEmpty()) {
            val idx = findActiveSyncedLineIndex(
                lines = lyricsContent.syncedLines,
                positionMs = positionMs,
                lookaheadMs = 180L
            )
            if (idx < 0) {
                return EchoXLyricsDisplayState.Notes
            }
            val lineText = lyricsContent.syncedLines[idx].text.trim()
            return if (lineText.isBlank() || isPureMusicSymbolLine(lineText)) {
                EchoXLyricsDisplayState.Notes
            } else {
                EchoXLyricsDisplayState.Text(lineText)
            }
        }

        if (lyricsContent != null && lyricsContent.plainLyrics.isNotBlank()) {
            val firstLine = lyricsContent.plainLyrics
                .lineSequence()
                .map { it.trim() }
                .firstOrNull { it.isNotBlank() && !isPureMusicSymbolLine(it) }
            return if (firstLine != null) {
                EchoXLyricsDisplayState.Text(firstLine)
            } else {
                EchoXLyricsDisplayState.Notes
            }
        }

        return EchoXLyricsDisplayState.Notes
    }

    fun renderThreeNotesBitmap(
        context: Context,
        tint: Int,
        widthDp: Float = 116f,
        heightDp: Float = 32f
    ): Bitmap {
        val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
        val widthPx = (widthDp * density).roundToInt().coerceIn(140, 420)
        val heightPx = (heightDp * density).roundToInt().coerceIn(40, 120)
        val out = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)

        val cy = heightPx / 2f
        val noteSize = heightPx * 0.72f
        val xs = floatArrayOf(widthPx * 0.20f, widthPx * 0.50f, widthPx * 0.80f)
        xs.forEach { cx ->
            drawEighthNote(canvas = canvas, cx = cx, cy = cy, noteSize = noteSize, tint = tint)
        }
        return out
    }

    private fun drawEighthNote(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        noteSize: Float,
        tint: Int
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tint
            style = Paint.Style.FILL
        }
        val headRadius = noteSize * 0.20f
        val headCx = cx - noteSize * 0.13f
        val headCy = cy + noteSize * 0.22f
        canvas.drawCircle(headCx, headCy, headRadius, paint)

        val stemW = noteSize * 0.13f
        val stemLeft = headCx + headRadius - stemW
        val stemTop = cy - noteSize * 0.36f
        canvas.drawRoundRect(
            RectF(stemLeft, stemTop, stemLeft + stemW, headCy),
            stemW * 0.35f,
            stemW * 0.35f,
            paint
        )

        val flagPath = Path().apply {
            moveTo(stemLeft + stemW * 0.5f, stemTop)
            lineTo(stemLeft + noteSize * 0.40f, stemTop + noteSize * 0.13f)
            lineTo(stemLeft + noteSize * 0.40f, stemTop + noteSize * 0.28f)
            lineTo(stemLeft + stemW * 0.5f, stemTop + noteSize * 0.15f)
            close()
        }
        canvas.drawPath(flagPath, paint)
    }

    private fun isPureMusicSymbolLine(text: String): Boolean {
        if (text.isBlank()) return true
        val stripped = text.replace("♪", "")
            .replace("♫", "")
            .replace("♬", "")
            .replace("•", "")
            .replace(".", "")
            .replace("…", "")
            .trim()
        return stripped.isEmpty()
    }

    private fun liftAccentForDarkSurface(primary: Int, fallback: Int, accent: Int): Int {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(primary, hsv)
        if (hsv[1] < 0.12f) {
            android.graphics.Color.colorToHSV(fallback, hsv)
        }
        if (hsv[1] < 0.12f) {
            android.graphics.Color.colorToHSV(accent, hsv)
        }
        hsv[1] = hsv[1].coerceIn(0.24f, 0.58f)
        hsv[2] = hsv[2].coerceAtLeast(0.90f)
        return android.graphics.Color.HSVToColor(hsv)
    }

    private fun blendColor(a: Int, b: Int, ratio: Float): Int {
        val t = ratio.coerceIn(0f, 1f)
        val inv = 1f - t
        val alpha = (android.graphics.Color.alpha(a) * inv + android.graphics.Color.alpha(b) * t).toInt()
        val r = (android.graphics.Color.red(a) * inv + android.graphics.Color.red(b) * t).toInt()
        val g = (android.graphics.Color.green(a) * inv + android.graphics.Color.green(b) * t).toInt()
        val bl = (android.graphics.Color.blue(a) * inv + android.graphics.Color.blue(b) * t).toInt()
        return android.graphics.Color.argb(alpha, r, g, bl)
    }
}

class EchoXLyricsWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val app = context.applicationContext as? SonoraApplication
        val state = app?.playbackController?.state?.value
        val pos = app?.playbackController?.progressState?.value?.positionMs ?: state?.positionMs ?: 0L
        updateAllWidgets(context, state?.currentSong, state?.isPlaying ?: false, pos)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        val app = context.applicationContext as? SonoraApplication
        val state = app?.playbackController?.state?.value
        val pos = app?.playbackController?.progressState?.value?.positionMs ?: state?.positionMs ?: 0L
        updateWidgetIds(
            context = context,
            manager = appWidgetManager,
            ids = intArrayOf(appWidgetId),
            song = state?.currentSong,
            isPlaying = state?.isPlaying ?: false,
            positionMs = pos,
            overrideLyrics = null,
            useOverrideLyrics = false
        )
    }

    companion object {
        private val renderScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        private val cacheLock = Any()

        @Volatile
        private var cachedSongId: Long? = null

        @Volatile
        private var cachedArtUri: String? = null

        @Volatile
        private var cachedLyrics: LyricsContent? = null

        @Volatile
        private var cachedColors: EchoXLyricsWidgetColors? = null

        @Volatile
        private var lastRenderedSignature: String? = null

        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            return runCatching {
                val manager = AppWidgetManager.getInstance(context)
                if (!manager.isRequestPinAppWidgetSupported) return false
                val provider = ComponentName(context, EchoXLyricsWidgetProvider::class.java)
                manager.requestPinAppWidget(provider, null, null)
            }.getOrDefault(false)
        }

        fun updateAllWidgets(
            context: Context,
            song: SongEntity?,
            isPlaying: Boolean,
            positionMs: Long = 0L
        ) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, EchoXLyricsWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            updateWidgetIds(
                context = context,
                manager = manager,
                ids = ids,
                song = song,
                isPlaying = isPlaying,
                positionMs = positionMs,
                overrideLyrics = null,
                useOverrideLyrics = false
            )
        }

        fun onLyricsUpdated(
            context: Context,
            song: SongEntity?,
            lyricsContent: LyricsContent?,
            isPlaying: Boolean,
            positionMs: Long
        ) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, EchoXLyricsWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            synchronized(cacheLock) {
                if (song != null && song.id == cachedSongId) {
                    cachedLyrics = lyricsContent
                }
                lastRenderedSignature = null
            }
            updateWidgetIds(
                context = context,
                manager = manager,
                ids = ids,
                song = song,
                isPlaying = isPlaying,
                positionMs = positionMs,
                overrideLyrics = lyricsContent,
                useOverrideLyrics = true
            )
        }

        fun onPlaybackPositionTick(
            context: Context,
            song: SongEntity?,
            isPlaying: Boolean,
            positionMs: Long
        ) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, EchoXLyricsWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return

            val currentCachedId: Long?
            val currentCachedLyrics: LyricsContent?
            val currentCachedColors: EchoXLyricsWidgetColors?
            val previousSignature: String?
            synchronized(cacheLock) {
                currentCachedId = cachedSongId
                currentCachedLyrics = cachedLyrics
                currentCachedColors = cachedColors
                previousSignature = lastRenderedSignature
            }

            if (song?.id != currentCachedId || currentCachedColors == null) {
                updateWidgetIds(
                    context = context,
                    manager = manager,
                    ids = ids,
                    song = song,
                    isPlaying = isPlaying,
                    positionMs = positionMs,
                    overrideLyrics = null,
                    useOverrideLyrics = false
                )
                return
            }

            val nextDisplay = EchoXLyricsWidgetRenderer.resolveDisplayState(
                song = song,
                isPlaying = isPlaying,
                lyricsContent = currentCachedLyrics,
                positionMs = positionMs
            )
            val signature = buildSignature(song?.id, isPlaying, nextDisplay, currentCachedColors)
            if (signature == previousSignature) return

            synchronized(cacheLock) {
                if (signature == lastRenderedSignature) return
                lastRenderedSignature = signature
            }

            renderScope.launch {
                pushDisplayUpdate(
                    context = context,
                    manager = manager,
                    ids = ids,
                    colors = currentCachedColors,
                    displayState = nextDisplay
                )
            }
        }

        private fun updateWidgetIds(
            context: Context,
            manager: AppWidgetManager,
            ids: IntArray,
            song: SongEntity?,
            isPlaying: Boolean,
            positionMs: Long,
            overrideLyrics: LyricsContent?,
            useOverrideLyrics: Boolean
        ) {
            renderScope.launch {
                val app = context.applicationContext as? SonoraApplication
                val lyrics = when {
                    song == null -> null
                    useOverrideLyrics -> overrideLyrics
                    else -> runCatching {
                        app?.lyricsRepository?.getCachedLyrics(song.title, song.artist)
                    }.getOrNull()
                }

                val colors = resolveSongColors(context, song)
                val displayState = EchoXLyricsWidgetRenderer.resolveDisplayState(
                    song = song,
                    isPlaying = isPlaying,
                    lyricsContent = lyrics,
                    positionMs = positionMs
                )
                val signature = buildSignature(song?.id, isPlaying, displayState, colors)
                synchronized(cacheLock) {
                    cachedSongId = song?.id
                    cachedArtUri = song?.effectiveArtUri
                    cachedLyrics = lyrics
                    cachedColors = colors
                    lastRenderedSignature = signature
                }

                pushDisplayUpdate(
                    context = context,
                    manager = manager,
                    ids = ids,
                    colors = colors,
                    displayState = displayState
                )
            }
        }

        private suspend fun resolveSongColors(
            context: Context,
            song: SongEntity?
        ): EchoXLyricsWidgetColors {
            if (song == null || song.effectiveArtUri.isNullOrBlank()) {
                return EchoXLyricsWidgetRenderer.resolveColors(palette = null, context = context)
            }
            val rawArt = EchoXWidgetRenderer.decodeSampledAlbumArt(
                context = context,
                artUri = song.effectiveArtUri,
                targetSizePx = 128
            )
            val effectivePalette = if (rawArt != null) {
                rawArt.recycle()
                extractAlbumArtPalette(context, song.effectiveArtUri)
            } else {
                null
            }
            return EchoXLyricsWidgetRenderer.resolveColors(effectivePalette, context)
        }

        private fun pushDisplayUpdate(
            context: Context,
            manager: AppWidgetManager,
            ids: IntArray,
            colors: EchoXLyricsWidgetColors,
            displayState: EchoXLyricsDisplayState
        ) {
            val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
            val isLandscape =
                context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

            val openAppIntent = PendingIntent.getActivity(
                context,
                20,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val notesBitmap = if (displayState is EchoXLyricsDisplayState.Notes) {
                EchoXLyricsWidgetRenderer.renderThreeNotesBitmap(
                    context = context,
                    tint = colors.foregroundColor
                )
            } else {
                null
            }

            ids.forEach { appWidgetId ->
                val opts = runCatching { manager.getAppWidgetOptions(appWidgetId) }.getOrNull()
                val metrics = EchoXBarWidgetSizer.computeBarMetrics(opts, density, isLandscape)

                val views = RemoteViews(context.packageName, R.layout.widget_echox_lyrics).apply {
                    setViewPadding(R.id.widget_lyrics_root, 0, metrics.padYPx, 0, metrics.padYPx)
                    setInt(R.id.widget_lyrics_bg, "setColorFilter", colors.barBg)

                    when (displayState) {
                        is EchoXLyricsDisplayState.Text -> {
                            setViewVisibility(R.id.widget_lyrics_text, View.VISIBLE)
                            setViewVisibility(R.id.widget_lyrics_notes, View.GONE)
                            setTextViewText(R.id.widget_lyrics_text, displayState.line)
                            setTextColor(R.id.widget_lyrics_text, colors.foregroundColor)
                            val fontSp = if (displayState.line.length > 52) 14f else 15.5f
                            setTextViewTextSize(
                                R.id.widget_lyrics_text,
                                TypedValue.COMPLEX_UNIT_SP,
                                fontSp
                            )
                        }
                        EchoXLyricsDisplayState.Notes -> {
                            setViewVisibility(R.id.widget_lyrics_text, View.GONE)
                            setViewVisibility(R.id.widget_lyrics_notes, View.VISIBLE)
                            if (notesBitmap != null) {
                                setImageViewBitmap(R.id.widget_lyrics_notes, notesBitmap)
                            }
                        }
                    }

                    setOnClickPendingIntent(R.id.widget_lyrics_card, openAppIntent)
                }
                manager.updateAppWidget(appWidgetId, views)
            }
        }

        private fun buildSignature(
            songId: Long?,
            isPlaying: Boolean,
            displayState: EchoXLyricsDisplayState,
            colors: EchoXLyricsWidgetColors
        ): String {
            return "$songId|$isPlaying|$displayState|${colors.barBg}|${colors.foregroundColor}"
        }
    }
}

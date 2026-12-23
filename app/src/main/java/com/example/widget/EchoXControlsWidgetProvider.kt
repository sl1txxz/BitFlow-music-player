package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.CornerPathEffect
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import com.example.MainActivity
import com.example.R
import com.example.SonoraApplication
import com.example.data.local.SongEntity
import com.example.ui.theme.AlbumArtPalette
import com.example.ui.theme.extractAlbumArtPalette
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

data class EchoXBarWidgetColors(
    val barBg: Int,
    val thumbBg: Int,
    val emptyNoteColor: Int,
    val badgeBg: Int,
    val badgeIconColor: Int,
    val badgeActiveColor: Int,
    val titleColor: Int,
    val artistColor: Int,
    val playButtonBg: Int,
    val playIconColor: Int,
    val nextButtonBg: Int,
    val nextIconColor: Int
)

data class EchoXBarWidgetBitmaps(
    val thumbnail: Bitmap,
    val badge: Bitmap,
    val playPauseButton: Bitmap,
    val nextButton: Bitmap
)

data class BarWidgetMetrics(
    val barHeightDp: Float,
    val padYPx: Int,
    val thumbSizeDp: Float,
    val badgeSizeDp: Float,
    val thumbFrameWidthDp: Float,
    val thumbFrameHeightDp: Float,
    val playSizeDp: Float,
    val nextWidthDp: Float,
    val nextHeightDp: Float
)

object EchoXBarWidgetSizer {
    fun computeBarMetrics(
        options: Bundle?,
        density: Float,
        isLandscape: Boolean
    ): BarWidgetMetrics {
        val safeDensity = density.coerceAtLeast(1f)
        val minH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0) ?: 0
        val maxH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0) ?: 0
        val heightDp = if (isLandscape) {
            minH.takeIf { it > 0 } ?: maxH
        } else {
            maxH.takeIf { it > 0 } ?: minH
        }

        val rawHeightDp = if (heightDp > 0) heightDp.toFloat().coerceAtLeast(56f) else 78f
        val barHeightDp = rawHeightDp.coerceAtMost(94f)
        val padYPx = if (heightDp > 0 && rawHeightDp > barHeightDp) {
            (((rawHeightDp - barHeightDp) / 2f) * safeDensity).roundToInt().coerceAtLeast(0)
        } else {
            0
        }

        val thumbSizeDp = (barHeightDp * 0.72f).coerceIn(42f, 64f)
        val badgeSizeDp = (thumbSizeDp * 0.38f).coerceIn(18f, 25f)
        val thumbFrameWidthDp = thumbSizeDp + badgeSizeDp * 0.30f
        val thumbFrameHeightDp = thumbSizeDp + badgeSizeDp * 0.16f
        val playSizeDp = (barHeightDp * 0.70f).coerceIn(44f, 62f)
        val nextWidthDp = (playSizeDp * 0.70f).coerceIn(32f, 44f)

        return BarWidgetMetrics(
            barHeightDp = barHeightDp,
            padYPx = padYPx,
            thumbSizeDp = thumbSizeDp,
            badgeSizeDp = badgeSizeDp,
            thumbFrameWidthDp = thumbFrameWidthDp,
            thumbFrameHeightDp = thumbFrameHeightDp,
            playSizeDp = playSizeDp,
            nextWidthDp = nextWidthDp,
            nextHeightDp = playSizeDp
        )
    }
}

object EchoXControlsWidgetRenderer {
    fun resolveColors(
        palette: AlbumArtPalette?,
        context: Context? = null
    ): EchoXBarWidgetColors {
        return if (palette != null) {
            val baseDark = palette.darkSurface.toArgb()
            val barBg = blendColor(baseDark, 0xFF0E070A.toInt(), 0.30f)
            val playBg = blendColor(palette.accent.toArgb(), baseDark, 0.38f)
            val nextBg = blendColor(palette.vibrant.toArgb(), baseDark, 0.48f)
            val badgeBg = blendColor(0xFF14060A.toInt(), baseDark, 0.35f)
            val thumbBg = blendColor(baseDark, palette.vibrant.toArgb(), 0.25f)
            val badgeIcon = contrastIconFor(badgeBg)
            EchoXBarWidgetColors(
                barBg = barBg,
                thumbBg = thumbBg,
                emptyNoteColor = resolveGrayedNoteColor(thumbBg),
                badgeBg = badgeBg,
                badgeIconColor = badgeIcon,
                badgeActiveColor = 0xFFFF5E7E.toInt(),
                titleColor = 0xFFFFFFFF.toInt(),
                artistColor = 0xD4FFFFFF.toInt(),
                playButtonBg = playBg,
                playIconColor = contrastIconFor(playBg),
                nextButtonBg = nextBg,
                nextIconColor = contrastIconFor(nextBg)
            )
        } else {
            resolveMonetColors(context)
        }
    }

    private fun resolveMonetColors(context: Context?): EchoXBarWidgetColors {
        if (context != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val monet = runCatching {
                val accent1Dark = context.getColor(android.R.color.system_accent1_800)
                val accent1MidDark = context.getColor(android.R.color.system_accent1_700)
                val accent1Rich = context.getColor(android.R.color.system_accent1_600)
                val accent1Light = context.getColor(android.R.color.system_accent1_100)
                val accent1Text = context.getColor(android.R.color.system_accent1_50)
                val accent3Rich = context.getColor(android.R.color.system_accent3_600)
                val accent3Light = context.getColor(android.R.color.system_accent3_100)

                val barBg = blendColor(accent1MidDark, accent1Dark, 0.25f)
                val thumbBg = blendColor(accent1Rich, accent1MidDark, 0.42f)
                EchoXBarWidgetColors(
                    barBg = barBg,
                    thumbBg = thumbBg,
                    emptyNoteColor = resolveGrayedNoteColor(thumbBg),
                    badgeBg = accent1Rich,
                    badgeIconColor = accent1Light,
                    badgeActiveColor = blendColor(0xFFFF5E7E.toInt(), accent1Light, 0.25f),
                    titleColor = accent1Text,
                    artistColor = blendColor(accent1Light, barBg, 0.18f),
                    playButtonBg = accent3Rich,
                    playIconColor = accent3Light,
                    nextButtonBg = accent1Rich,
                    nextIconColor = accent1Light
                )
            }.getOrNull()
            if (monet != null) return monet
        }

        val fallbackBarBg = 0xFF6B021C.toInt()
        val fallbackThumbBg = 0xFF881231.toInt()
        return EchoXBarWidgetColors(
            barBg = fallbackBarBg,
            thumbBg = fallbackThumbBg,
            emptyNoteColor = resolveGrayedNoteColor(fallbackThumbBg),
            badgeBg = 0xFFA40007.toInt(),
            badgeIconColor = 0xFFFFDAD8.toInt(),
            badgeActiveColor = 0xFFFF6B88.toInt(),
            titleColor = 0xFFFCECEE.toInt(),
            artistColor = 0xD4FFDAD8.toInt(),
            playButtonBg = 0xFF6A238C.toInt(),
            playIconColor = 0xFFF3DAFF.toInt(),
            nextButtonBg = 0xFFA40007.toInt(),
            nextIconColor = 0xFFFFDAD8.toInt()
        )
    }

    fun render(
        context: Context,
        albumArt: Bitmap?,
        isPlaying: Boolean,
        isFavorite: Boolean,
        palette: AlbumArtPalette?,
        metrics: BarWidgetMetrics = EchoXBarWidgetSizer.computeBarMetrics(null, 1f, false)
    ): EchoXBarWidgetBitmaps {
        val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
        val hasAlbumArt = albumArt != null && !albumArt.isRecycled && albumArt.width > 0 && albumArt.height > 0
        val colors = resolveColors(if (hasAlbumArt) palette else null, context)

        val thumbPx = (metrics.thumbSizeDp * density).roundToInt().coerceIn(84, 180)
        val badgePx = (metrics.badgeSizeDp * density).roundToInt().coerceIn(36, 72)
        val playPx = (metrics.playSizeDp * density).roundToInt().coerceIn(84, 172)
        val nextW = (metrics.nextWidthDp * density).roundToInt().coerceIn(58, 120)
        val nextH = (metrics.nextHeightDp * density).roundToInt().coerceIn(84, 172)

        return EchoXBarWidgetBitmaps(
            thumbnail = renderRoundedThumbnail(
                size = thumbPx,
                albumArt = if (hasAlbumArt) albumArt else null,
                colors = colors
            ),
            badge = renderCornerFavoriteBadge(
                size = badgePx,
                isFavorite = isFavorite,
                colors = colors
            ),
            playPauseButton = renderPlayPauseSquircle(
                size = playPx,
                isPlaying = isPlaying,
                colors = colors
            ),
            nextButton = renderNextCapsule(
                width = nextW,
                height = nextH,
                colors = colors
            )
        )
    }

    private fun renderRoundedThumbnail(
        size: Int,
        albumArt: Bitmap?,
        colors: EchoXBarWidgetColors
    ): Bitmap {
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val inset = 1.5f
        val rect = RectF(inset, inset, size - inset, size - inset)
        val cornerRadius = size * 0.27f

        if (albumArt != null && !albumArt.isRecycled && albumArt.width > 0 && albumArt.height > 0) {
            val shader = BitmapShader(albumArt, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            val srcW = albumArt.width.toFloat()
            val srcH = albumArt.height.toFloat()
            val scale = maxOf(size / srcW, size / srcH)
            val dx = (size - srcW * scale) / 2f
            val dy = (size - srcH * scale) / 2f
            val matrix = Matrix().apply {
                setScale(scale, scale)
                postTranslate(dx, dy)
            }
            shader.setLocalMatrix(matrix)

            val artPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                this.shader = shader
            }
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, artPaint)
        } else {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.thumbBg
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, bgPaint)

            drawCenteredMusicNote(
                canvas = canvas,
                cx = size / 2f,
                cy = size / 2f,
                noteSize = size * 0.42f,
                tint = colors.emptyNoteColor
            )
        }

        return out
    }

    private fun renderCornerFavoriteBadge(
        size: Int,
        isFavorite: Boolean,
        colors: EchoXBarWidgetColors
    ): Bitmap {
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val cx = size / 2f
        val cy = size / 2f
        val radius = size / 2f - 1.5f

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.badgeBg
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, radius, bgPaint)

        val heartScale = size * 0.44f
        val heartPath = buildHeartPath(cx, cy + heartScale * 0.06f, heartScale)
        val heartPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            if (isFavorite) {
                color = colors.badgeActiveColor
                style = Paint.Style.FILL
            } else {
                color = colors.badgeIconColor
                style = Paint.Style.STROKE
                strokeWidth = (size * 0.085f).coerceAtLeast(1.8f)
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
        }
        canvas.drawPath(heartPath, heartPaint)

        return out
    }

    private fun renderPlayPauseSquircle(
        size: Int,
        isPlaying: Boolean,
        colors: EchoXBarWidgetColors
    ): Bitmap {
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val inset = 1.5f
        val rect = RectF(inset, inset, size - inset, size - inset)
        val cornerRadius = size * 0.30f

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.playButtonBg
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, bgPaint)

        val cx = size / 2f
        val cy = size / 2f
        val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.playIconColor
            style = Paint.Style.FILL
        }
        if (isPlaying) {
            val barW = size * 0.105f
            val barH = size * 0.31f
            val gap = size * 0.068f
            val barRadius = barW / 2f
            canvas.drawRoundRect(
                RectF(cx - gap - barW, cy - barH / 2f, cx - gap, cy + barH / 2f),
                barRadius,
                barRadius,
                iconPaint
            )
            canvas.drawRoundRect(
                RectF(cx + gap, cy - barH / 2f, cx + gap + barW, cy + barH / 2f),
                barRadius,
                barRadius,
                iconPaint
            )
        } else {
            val r = size * 0.16f
            val offsetX = size * 0.025f
            val path = Path().apply {
                moveTo(cx - r * 0.72f + offsetX, cy - r)
                lineTo(cx + r * 1.05f + offsetX, cy)
                lineTo(cx - r * 0.72f + offsetX, cy + r)
                close()
            }
            iconPaint.pathEffect = CornerPathEffect((size * 0.045f).coerceAtLeast(2f))
            canvas.drawPath(path, iconPaint)
        }

        return out
    }

    private fun renderNextCapsule(
        width: Int,
        height: Int,
        colors: EchoXBarWidgetColors
    ): Bitmap {
        val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val inset = 1.5f
        val rect = RectF(inset, inset, width - inset, height - inset)
        val cornerRadius = (width - inset * 2f) / 2f

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.nextButtonBg
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, bgPaint)

        val cx = width / 2f
        val cy = height / 2f
        val s = width * 0.18f
        val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.nextIconColor
            style = Paint.Style.FILL
        }
        val path = Path().apply {
            moveTo(cx - s * 0.90f, cy - s)
            lineTo(cx + s * 0.40f, cy)
            lineTo(cx - s * 0.90f, cy + s)
            close()
        }
        canvas.drawPath(path, iconPaint)
        canvas.drawRoundRect(
            RectF(cx + s * 0.52f, cy - s, cx + s * 0.94f, cy + s),
            s * 0.18f,
            s * 0.18f,
            iconPaint
        )

        return out
    }

    private fun buildHeartPath(cx: Float, cy: Float, boxSize: Float): Path {
        val w = boxSize
        val h = boxSize * 0.90f
        val top = cy - h * 0.48f
        val bottom = cy + h * 0.48f
        return Path().apply {
            moveTo(cx, bottom)
            cubicTo(
                cx - w * 0.56f, cy + h * 0.12f,
                cx - w * 0.54f, top - h * 0.04f,
                cx - w * 0.25f, top
            )
            cubicTo(
                cx - w * 0.09f, top + h * 0.02f,
                cx - w * 0.02f, cy - h * 0.16f,
                cx, cy - h * 0.20f
            )
            cubicTo(
                cx + w * 0.02f, cy - h * 0.16f,
                cx + w * 0.09f, top + h * 0.02f,
                cx + w * 0.25f, top
            )
            cubicTo(
                cx + w * 0.54f, top - h * 0.04f,
                cx + w * 0.56f, cy + h * 0.12f,
                cx, bottom
            )
            close()
        }
    }

    private fun drawCenteredMusicNote(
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
        val headRadius = noteSize * 0.22f
        val headCx = cx - noteSize * 0.14f
        val headCy = cy + noteSize * 0.24f
        canvas.drawCircle(headCx, headCy, headRadius, paint)

        val stemW = noteSize * 0.135f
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
            lineTo(stemLeft + noteSize * 0.42f, stemTop + noteSize * 0.14f)
            lineTo(stemLeft + noteSize * 0.42f, stemTop + noteSize * 0.30f)
            lineTo(stemLeft + stemW * 0.5f, stemTop + noteSize * 0.16f)
            close()
        }
        canvas.drawPath(flagPath, paint)
    }

    private fun resolveGrayedNoteColor(bg: Int): Int {
        return if (relativeLuminance(bg) < 0.45f) {
            0xCC9FA4AE.toInt()
        } else {
            0xCC5E636D.toInt()
        }
    }

    private fun contrastIconFor(bg: Int): Int {
        return if (relativeLuminance(bg) < 0.45f) {
            0xFFF7F2FA.toInt()
        } else {
            0xFF1A0D12.toInt()
        }
    }

    private fun relativeLuminance(color: Int): Float {
        val r = android.graphics.Color.red(color) / 255f
        val g = android.graphics.Color.green(color) / 255f
        val b = android.graphics.Color.blue(color) / 255f
        return 0.2126f * r + 0.7152f * g + 0.0722f * b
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

class EchoXControlsWidgetProvider : AppWidgetProvider() {

    private val widgetScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val app = context.applicationContext as? SonoraApplication
        val state = app?.playbackController?.state?.value
        updateAllWidgets(context, state?.currentSong, state?.isPlaying ?: false)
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
        updateWidgetIds(
            context = context,
            manager = appWidgetManager,
            ids = intArrayOf(appWidgetId),
            song = state?.currentSong,
            isPlaying = state?.isPlaying ?: false
        )
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val app = context.applicationContext as? SonoraApplication ?: return
        when (intent.action) {
            EchoXWidgetProvider.ACTION_TOGGLE_PLAY_PAUSE -> {
                val pending = goAsync()
                widgetScope.launch {
                    try {
                        val fallback = app.musicRepository.getAllSongsSnapshot()
                        withContext(Dispatchers.Main) {
                            app.playbackController.toggleOrStartFromWidget(fallback)
                        }
                    } finally {
                        pending.finish()
                    }
                }
            }
            EchoXWidgetProvider.ACTION_TOGGLE_FAVORITE -> {
                val pending = goAsync()
                widgetScope.launch {
                    try {
                        val song = app.playbackController.state.value.currentSong
                        if (song != null) {
                            val nextFavorite = app.musicRepository.toggleFavorite(song.id) ?: run {
                                val fallbackNext = !song.isFavorite
                                app.musicRepository.setFavorite(song.id, fallbackNext)
                                fallbackNext
                            }
                            withContext(Dispatchers.Main) {
                                app.playbackController.updateSongFavorite(song.id, nextFavorite)
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                val launch = Intent(context, MainActivity::class.java).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                                        Intent.FLAG_ACTIVITY_CLEAR_TOP
                                }
                                context.startActivity(launch)
                            }
                        }
                    } finally {
                        pending.finish()
                    }
                }
            }
            EchoXWidgetProvider.ACTION_SKIP_NEXT -> {
                val pending = goAsync()
                widgetScope.launch {
                    try {
                        val fallback = app.musicRepository.getAllSongsSnapshot()
                        withContext(Dispatchers.Main) {
                            app.playbackController.skipNextOrStartFromWidget(fallback)
                        }
                    } finally {
                        pending.finish()
                    }
                }
            }
        }
    }

    companion object {
        private val renderScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            return runCatching {
                val manager = AppWidgetManager.getInstance(context)
                if (!manager.isRequestPinAppWidgetSupported) return false
                val provider = ComponentName(context, EchoXControlsWidgetProvider::class.java)
                manager.requestPinAppWidget(provider, null, null)
            }.getOrDefault(false)
        }

        fun updateAllWidgets(context: Context, song: SongEntity?, isPlaying: Boolean) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, EchoXControlsWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            updateWidgetIds(context, manager, ids, song, isPlaying)
        }

        private fun updateWidgetIds(
            context: Context,
            manager: AppWidgetManager,
            ids: IntArray,
            song: SongEntity?,
            isPlaying: Boolean
        ) {
            renderScope.launch {
                val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
                val isLandscape =
                    context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

                val perIdMetrics = ids.associateWith { id ->
                    val opts = runCatching { manager.getAppWidgetOptions(id) }.getOrNull()
                    EchoXBarWidgetSizer.computeBarMetrics(opts, density, isLandscape)
                }
                val primaryMetrics = perIdMetrics.values.maxByOrNull { it.barHeightDp }
                    ?: EchoXBarWidgetSizer.computeBarMetrics(null, density, isLandscape)
                val targetDecodePx = (primaryMetrics.thumbSizeDp * density).roundToInt().coerceIn(96, 220)

                val rawArt = EchoXWidgetRenderer.decodeSampledAlbumArt(
                    context = context,
                    artUri = song?.effectiveArtUri,
                    targetSizePx = targetDecodePx
                )
                val palette = if (rawArt != null) {
                    extractAlbumArtPalette(context, song?.effectiveArtUri)
                } else {
                    null
                }
                val effectivePalette = if (rawArt != null) palette else null
                val colors = EchoXControlsWidgetRenderer.resolveColors(effectivePalette, context)
                val bitmaps = try {
                    EchoXControlsWidgetRenderer.render(
                        context = context,
                        albumArt = rawArt,
                        isPlaying = isPlaying,
                        isFavorite = song?.isFavorite == true,
                        palette = effectivePalette,
                        metrics = primaryMetrics
                    )
                } finally {
                    rawArt?.recycle()
                }

                val openAppIntent = PendingIntent.getActivity(
                    context,
                    10,
                    Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    },
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                val togglePlayIntent = PendingIntent.getBroadcast(
                    context,
                    11,
                    Intent(context, EchoXControlsWidgetProvider::class.java).apply {
                        action = EchoXWidgetProvider.ACTION_TOGGLE_PLAY_PAUSE
                    },
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                val skipNextIntent = PendingIntent.getBroadcast(
                    context,
                    12,
                    Intent(context, EchoXControlsWidgetProvider::class.java).apply {
                        action = EchoXWidgetProvider.ACTION_SKIP_NEXT
                    },
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                val toggleFavoriteIntent = PendingIntent.getBroadcast(
                    context,
                    13,
                    Intent(context, EchoXControlsWidgetProvider::class.java).apply {
                        action = EchoXWidgetProvider.ACTION_TOGGLE_FAVORITE
                    },
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )

                val displayTitle = song?.title?.takeIf { it.isNotBlank() } ?: "BitFlow Player"
                val displayArtist = song?.artist?.takeIf { it.isNotBlank() } ?: "Tap to open library"

                ids.forEach { appWidgetId ->
                    val metrics = perIdMetrics[appWidgetId] ?: primaryMetrics
                    val views = RemoteViews(context.packageName, R.layout.widget_echox_bar).apply {
                        setViewPadding(R.id.widget_bar_root, 0, metrics.padYPx, 0, metrics.padYPx)
                        setInt(R.id.widget_bar_bg, "setColorFilter", colors.barBg)

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            setViewLayoutWidth(
                                R.id.widget_bar_thumb_frame,
                                metrics.thumbFrameWidthDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )
                            setViewLayoutHeight(
                                R.id.widget_bar_thumb_frame,
                                metrics.thumbFrameHeightDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )
                            setViewLayoutWidth(
                                R.id.widget_bar_thumb,
                                metrics.thumbSizeDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )
                            setViewLayoutHeight(
                                R.id.widget_bar_thumb,
                                metrics.thumbSizeDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )
                            setViewLayoutWidth(
                                R.id.widget_bar_badge,
                                metrics.badgeSizeDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )
                            setViewLayoutHeight(
                                R.id.widget_bar_badge,
                                metrics.badgeSizeDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )
                            setViewLayoutWidth(
                                R.id.widget_bar_play_pause,
                                metrics.playSizeDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )
                            setViewLayoutHeight(
                                R.id.widget_bar_play_pause,
                                metrics.playSizeDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )
                            setViewLayoutWidth(
                                R.id.widget_bar_next,
                                metrics.nextWidthDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )
                            setViewLayoutHeight(
                                R.id.widget_bar_next,
                                metrics.nextHeightDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )
                        }

                        setTextViewText(R.id.widget_bar_title, displayTitle)
                        setTextColor(R.id.widget_bar_title, colors.titleColor)
                        setTextViewText(R.id.widget_bar_artist, displayArtist)
                        setTextColor(R.id.widget_bar_artist, colors.artistColor)

                        setImageViewBitmap(R.id.widget_bar_thumb, bitmaps.thumbnail)
                        setImageViewBitmap(R.id.widget_bar_badge, bitmaps.badge)
                        setImageViewBitmap(R.id.widget_bar_play_pause, bitmaps.playPauseButton)
                        setImageViewBitmap(R.id.widget_bar_next, bitmaps.nextButton)

                        setOnClickPendingIntent(R.id.widget_bar_thumb, openAppIntent)
                        setOnClickPendingIntent(R.id.widget_bar_text_column, openAppIntent)
                        setOnClickPendingIntent(R.id.widget_bar_badge, toggleFavoriteIntent)
                        setOnClickPendingIntent(R.id.widget_bar_play_pause, togglePlayIntent)
                        setOnClickPendingIntent(R.id.widget_bar_next, skipNextIntent)
                    }
                    manager.updateAppWidget(appWidgetId, views)
                }
            }
        }
    }
}

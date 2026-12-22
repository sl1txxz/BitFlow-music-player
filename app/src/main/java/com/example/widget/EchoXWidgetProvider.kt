package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import androidx.core.net.toUri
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
import kotlin.math.min
import kotlin.math.roundToInt

data class EchoXWidgetColors(
    val circleBg: Int,
    val playButtonBg: Int,
    val playIconColor: Int,
    val favoriteButtonBg: Int,
    val favoriteIconColor: Int,
    val favoriteActiveColor: Int,
    val buttonRimColor: Int,
    val emptyNoteColor: Int
)

data class EchoXWidgetBitmaps(
    val albumCircle: Bitmap,
    val playPauseButton: Bitmap,
    val favoriteButton: Bitmap
)

data class SquareWidgetMetrics(
    val sideDp: Float,
    val padXPx: Int,
    val padYPx: Int,
    val playSizeDp: Float,
    val favSizeDp: Float,
    val edgeMarginDp: Float
)

object EchoXWidgetSizer {
    fun computeSquareMetrics(
        options: Bundle?,
        density: Float,
        isLandscape: Boolean
    ): SquareWidgetMetrics {
        val safeDensity = density.coerceAtLeast(1f)
        val minW = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0) ?: 0
        val maxW = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0) ?: 0
        val minH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0) ?: 0
        val maxH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0) ?: 0

        val widthDp = if (isLandscape) {
            maxW.takeIf { it > 0 } ?: minW
        } else {
            minW.takeIf { it > 0 } ?: maxW
        }
        val heightDp = if (isLandscape) {
            minH.takeIf { it > 0 } ?: maxH
        } else {
            maxH.takeIf { it > 0 } ?: minH
        }

        val sideDp: Float
        val padXPx: Int
        val padYPx: Int
        if (widthDp > 0 && heightDp > 0) {
            sideDp = min(widthDp, heightDp).toFloat().coerceAtLeast(96f)
            padXPx = (((widthDp - sideDp) / 2f) * safeDensity).roundToInt().coerceAtLeast(0)
            padYPx = (((heightDp - sideDp) / 2f) * safeDensity).roundToInt().coerceAtLeast(0)
        } else {
            sideDp = 160f
            padXPx = 0
            padYPx = 0
        }

        return SquareWidgetMetrics(
            sideDp = sideDp,
            padXPx = padXPx,
            padYPx = padYPx,
            playSizeDp = (sideDp * 0.325f).coerceIn(48f, 88f),
            favSizeDp = (sideDp * 0.285f).coerceIn(44f, 76f),
            edgeMarginDp = (sideDp * 0.025f).coerceIn(2f, 8f)
        )
    }
}

object EchoXWidgetRenderer {
    fun resolveColors(
        palette: AlbumArtPalette?,
        context: Context? = null
    ): EchoXWidgetColors {
        return if (palette != null) {
            val baseDark = palette.darkSurface.toArgb()
            val buttonBg = blendColor(0xFF14060A.toInt(), baseDark, 0.38f)
            val iconTint = liftAccentForDarkSurface(
                primary = palette.vibrant.toArgb(),
                fallback = palette.seed.toArgb()
            )
            val circleBg = blendColor(baseDark, palette.vibrant.toArgb(), 0.22f)
            EchoXWidgetColors(
                circleBg = circleBg,
                playButtonBg = buttonBg,
                playIconColor = iconTint,
                favoriteButtonBg = buttonBg,
                favoriteIconColor = iconTint,
                favoriteActiveColor = blendColor(0xFFFF5E7E.toInt(), iconTint, 0.20f),
                buttonRimColor = blendColor(buttonBg, 0xFFFFFFFF.toInt(), 0.14f),
                emptyNoteColor = resolveGrayedNoteColor(circleBg)
            )
        } else {
            resolveMonetFallbackColors(context)
        }
    }

    private fun resolveMonetFallbackColors(context: Context?): EchoXWidgetColors {
        if (context != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val monetColors = runCatching {
                val accent1Dark = context.getColor(android.R.color.system_accent1_800)
                val accent1MidDark = context.getColor(android.R.color.system_accent1_700)
                val circleBg = blendColor(accent1MidDark, accent1Dark, 0.25f)
                val playBg = context.getColor(android.R.color.system_accent1_600)
                val playFg = context.getColor(android.R.color.system_accent1_100)
                val favBg = context.getColor(android.R.color.system_accent3_600)
                val favFg = context.getColor(android.R.color.system_accent3_100)
                EchoXWidgetColors(
                    circleBg = circleBg,
                    playButtonBg = playBg,
                    playIconColor = playFg,
                    favoriteButtonBg = favBg,
                    favoriteIconColor = favFg,
                    favoriteActiveColor = blendColor(0xFFFF5E7E.toInt(), favFg, 0.25f),
                    buttonRimColor = 0x00000000,
                    emptyNoteColor = resolveGrayedNoteColor(circleBg)
                )
            }.getOrNull()
            if (monetColors != null) return monetColors
        }
        val fallbackCircleBg = 0xFF6B021C.toInt()
        return EchoXWidgetColors(
            circleBg = fallbackCircleBg,
            playButtonBg = 0xFFA40007.toInt(),
            playIconColor = 0xFFFFDAD8.toInt(),
            favoriteButtonBg = 0xFF6A238C.toInt(),
            favoriteIconColor = 0xFFF3DAFF.toInt(),
            favoriteActiveColor = 0xFFFF6B88.toInt(),
            buttonRimColor = 0x00000000,
            emptyNoteColor = resolveGrayedNoteColor(fallbackCircleBg)
        )
    }

    private fun resolveGrayedNoteColor(circleBg: Int): Int {
        val r = android.graphics.Color.red(circleBg) / 255f
        val g = android.graphics.Color.green(circleBg) / 255f
        val b = android.graphics.Color.blue(circleBg) / 255f
        val lum = 0.2126f * r + 0.7152f * g + 0.0722f * b
        return if (lum < 0.45f) {
            0xCC9FA4AE.toInt()
        } else {
            0xCC5E636D.toInt()
        }
    }

    fun decodeSampledAlbumArt(
        context: Context,
        artUri: String?,
        targetSizePx: Int = 340
    ): Bitmap? {
        if (artUri.isNullOrBlank()) return null
        val uri = artUri.toUri()
        return runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val srcW = boundsOpts.outWidth
            val srcH = boundsOpts.outHeight
            if (srcW <= 0 || srcH <= 0) return@runCatching null

            var sampleSize = 1
            val minDim = min(srcW, srcH)
            while (minDim / (sampleSize * 2) >= targetSizePx) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        }.getOrNull()
    }

    fun render(
        context: Context,
        albumArt: Bitmap?,
        isPlaying: Boolean,
        isFavorite: Boolean,
        palette: AlbumArtPalette?,
        targetSideDp: Float = 160f
    ): EchoXWidgetBitmaps {
        val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
        val hasAlbumArt = albumArt != null && !albumArt.isRecycled && albumArt.width > 0 && albumArt.height > 0
        val colors = resolveColors(if (hasAlbumArt) palette else null, context)

        val circleSize = (targetSideDp * density).roundToInt().coerceIn(200, 360)
        val circleBitmap = renderCircularAlbumArt(
            size = circleSize,
            albumArt = if (hasAlbumArt) albumArt else null,
            colors = colors
        )

        val playSize = (circleSize * 0.325f).roundToInt().coerceIn(72, 128)
        val playBitmap = renderPlayPauseSquircle(
            size = playSize,
            isPlaying = isPlaying,
            colors = colors
        )

        val favSize = (circleSize * 0.285f).roundToInt().coerceIn(64, 114)
        val favBitmap = renderFavoriteCircle(
            size = favSize,
            isFavorite = isFavorite,
            colors = colors
        )

        return EchoXWidgetBitmaps(
            albumCircle = circleBitmap,
            playPauseButton = playBitmap,
            favoriteButton = favBitmap
        )
    }

    private fun renderCircularAlbumArt(
        size: Int,
        albumArt: Bitmap?,
        colors: EchoXWidgetColors
    ): Bitmap {
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val cx = size / 2f
        val cy = size / 2f
        val radius = size / 2f - 1.5f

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
            canvas.drawCircle(cx, cy, radius, artPaint)
        } else {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.circleBg
                style = Paint.Style.FILL
            }
            canvas.drawCircle(cx, cy, radius, bgPaint)

            drawCenteredMusicNote(canvas, cx, cy, size * 0.28f, colors.emptyNoteColor)
        }

        return out
    }

    private fun renderPlayPauseSquircle(
        size: Int,
        isPlaying: Boolean,
        colors: EchoXWidgetColors
    ): Bitmap {
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val inset = 1.5f
        val rect = RectF(inset, inset, size - inset, size - inset)
        val cornerRadius = size * 0.28f

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.playButtonBg
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, bgPaint)

        if (android.graphics.Color.alpha(colors.buttonRimColor) > 0) {
            val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.buttonRimColor
                style = Paint.Style.STROKE
                strokeWidth = (size * 0.016f).coerceAtLeast(1.2f)
            }
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, rimPaint)
        }

        val cx = size / 2f
        val cy = size / 2f
        val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.playIconColor
            style = Paint.Style.FILL
        }

        if (isPlaying) {
            val barW = size * 0.095f
            val barH = size * 0.29f
            val gap = size * 0.065f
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
            val r = size * 0.145f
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

    private fun renderFavoriteCircle(
        size: Int,
        isFavorite: Boolean,
        colors: EchoXWidgetColors
    ): Bitmap {
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val cx = size / 2f
        val cy = size / 2f
        val radius = size / 2f - 1.5f

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.favoriteButtonBg
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, radius, bgPaint)

        if (android.graphics.Color.alpha(colors.buttonRimColor) > 0) {
            val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.buttonRimColor
                style = Paint.Style.STROKE
                strokeWidth = (size * 0.018f).coerceAtLeast(1.2f)
            }
            canvas.drawCircle(cx, cy, radius, rimPaint)
        }

        val heartScale = size * 0.36f
        val heartPath = buildHeartPath(cx, cy + heartScale * 0.06f, heartScale)
        val heartPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            if (isFavorite) {
                color = colors.favoriteActiveColor
                style = Paint.Style.FILL
            } else {
                color = colors.favoriteIconColor
                style = Paint.Style.STROKE
                strokeWidth = (size * 0.068f).coerceAtLeast(2.2f)
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
        }
        canvas.drawPath(heartPath, heartPaint)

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
        val headRadius = noteSize * 0.21f
        val headCx = cx - noteSize * 0.14f
        val headCy = cy + noteSize * 0.24f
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
            lineTo(stemLeft + noteSize * 0.42f, stemTop + noteSize * 0.14f)
            lineTo(stemLeft + noteSize * 0.42f, stemTop + noteSize * 0.30f)
            lineTo(stemLeft + stemW * 0.5f, stemTop + noteSize * 0.16f)
            close()
        }
        canvas.drawPath(flagPath, paint)
    }

    private fun liftAccentForDarkSurface(primary: Int, fallback: Int): Int {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(primary, hsv)
        if (hsv[1] < 0.12f) {
            android.graphics.Color.colorToHSV(fallback, hsv)
        }
        hsv[1] = hsv[1].coerceIn(0.32f, 0.68f)
        hsv[2] = hsv[2].coerceAtLeast(0.80f)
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

class EchoXWidgetProvider : AppWidgetProvider() {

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
            ACTION_TOGGLE_PLAY_PAUSE -> {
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
            ACTION_TOGGLE_FAVORITE -> {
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
            ACTION_SKIP_NEXT -> {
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
        const val ACTION_TOGGLE_PLAY_PAUSE =
            "com.echoexpressive.music.app.action.WIDGET_TOGGLE_PLAY_PAUSE"
        const val ACTION_TOGGLE_FAVORITE =
            "com.echoexpressive.music.app.action.WIDGET_TOGGLE_FAVORITE"
        const val ACTION_SKIP_NEXT =
            "com.echoexpressive.music.app.action.WIDGET_SKIP_NEXT"

        private val renderScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            return runCatching {
                val manager = AppWidgetManager.getInstance(context)
                if (!manager.isRequestPinAppWidgetSupported) return false
                val provider = ComponentName(context, EchoXWidgetProvider::class.java)
                manager.requestPinAppWidget(provider, null, null)
            }.getOrDefault(false)
        }

        fun updateAllWidgets(context: Context, song: SongEntity?, isPlaying: Boolean) {
            EchoXControlsWidgetProvider.updateAllWidgets(context, song, isPlaying)
            val positionMs = (context.applicationContext as? SonoraApplication)
                ?.playbackController
                ?.progressState
                ?.value
                ?.positionMs
                ?: 0L
            EchoXLyricsWidgetProvider.updateAllWidgets(context, song, isPlaying, positionMs)
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, EchoXWidgetProvider::class.java))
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
                    EchoXWidgetSizer.computeSquareMetrics(opts, density, isLandscape)
                }
                val maxSideDp = perIdMetrics.values.maxOfOrNull { it.sideDp } ?: 160f
                val targetDecodePx = (maxSideDp * density).roundToInt().coerceIn(220, 380)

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
                val bitmaps = try {
                    EchoXWidgetRenderer.render(
                        context = context,
                        albumArt = rawArt,
                        isPlaying = isPlaying,
                        isFavorite = song?.isFavorite == true,
                        palette = palette,
                        targetSideDp = maxSideDp
                    )
                } finally {
                    rawArt?.recycle()
                }

                val openAppIntent = PendingIntent.getActivity(
                    context,
                    0,
                    Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    },
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                val togglePlayIntent = PendingIntent.getBroadcast(
                    context,
                    1,
                    Intent(context, EchoXWidgetProvider::class.java).apply {
                        action = ACTION_TOGGLE_PLAY_PAUSE
                    },
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                val toggleFavoriteIntent = PendingIntent.getBroadcast(
                    context,
                    3,
                    Intent(context, EchoXWidgetProvider::class.java).apply {
                        action = ACTION_TOGGLE_FAVORITE
                    },
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )

                ids.forEach { appWidgetId ->
                    val metrics = perIdMetrics[appWidgetId]
                        ?: EchoXWidgetSizer.computeSquareMetrics(null, density, isLandscape)
                    val views = RemoteViews(context.packageName, R.layout.widget_echox_player).apply {
                        setViewPadding(
                            R.id.widget_root,
                            metrics.padXPx,
                            metrics.padYPx,
                            metrics.padXPx,
                            metrics.padYPx
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            setViewLayoutWidth(
                                R.id.widget_favorite_button,
                                metrics.favSizeDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )
                            setViewLayoutHeight(
                                R.id.widget_favorite_button,
                                metrics.favSizeDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )
                            setViewLayoutMargin(
                                R.id.widget_favorite_button,
                                RemoteViews.MARGIN_TOP,
                                metrics.edgeMarginDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )
                            setViewLayoutMargin(
                                R.id.widget_favorite_button,
                                RemoteViews.MARGIN_END,
                                metrics.edgeMarginDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )

                            setViewLayoutWidth(
                                R.id.widget_play_pause_button,
                                metrics.playSizeDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )
                            setViewLayoutHeight(
                                R.id.widget_play_pause_button,
                                metrics.playSizeDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )
                            setViewLayoutMargin(
                                R.id.widget_play_pause_button,
                                RemoteViews.MARGIN_BOTTOM,
                                metrics.edgeMarginDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )
                            setViewLayoutMargin(
                                R.id.widget_play_pause_button,
                                RemoteViews.MARGIN_START,
                                metrics.edgeMarginDp,
                                TypedValue.COMPLEX_UNIT_DIP
                            )
                        }

                        setImageViewBitmap(R.id.widget_art_circle, bitmaps.albumCircle)
                        setImageViewBitmap(R.id.widget_play_pause_button, bitmaps.playPauseButton)
                        setImageViewBitmap(R.id.widget_favorite_button, bitmaps.favoriteButton)

                        setOnClickPendingIntent(R.id.widget_art_circle, openAppIntent)
                        setOnClickPendingIntent(R.id.widget_play_pause_button, togglePlayIntent)
                        setOnClickPendingIntent(R.id.widget_favorite_button, toggleFavoriteIntent)
                    }
                    manager.updateAppWidget(appWidgetId, views)
                }
            }
        }
    }
}

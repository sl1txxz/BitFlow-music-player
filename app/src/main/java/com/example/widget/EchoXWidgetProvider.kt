package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.text.TextPaint
import android.text.TextUtils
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

data class EchoXWidgetColors(
    val containerBg: Int,
    val leftCardBg: Int,
    val playCardBg: Int,
    val nextCardBg: Int,
    val titleColor: Int,
    val artistColor: Int,
    val iconColor: Int
)

data class EchoXWidgetBitmaps(
    val background: Bitmap,
    val leftCard: Bitmap,
    val playPauseCard: Bitmap,
    val nextCard: Bitmap
)

object EchoXWidgetRenderer {
    fun resolveColors(palette: AlbumArtPalette?): EchoXWidgetColors {
        return if (palette != null) {
            val base = palette.darkSurface.toArgb()
            val accent = palette.vibrant.toArgb()
            val alt = palette.accent.toArgb()
            EchoXWidgetColors(
                containerBg = blendColor(base, 0xFF120C0C.toInt(), 0.35f),
                leftCardBg = blendColor(base, accent, 0.32f),
                playCardBg = blendColor(accent, 0xFFFFFFFF.toInt(), 0.25f),
                nextCardBg = blendColor(alt, 0xFFFFFFFF.toInt(), 0.18f),
                titleColor = 0xFFFFFFFF.toInt(),
                artistColor = 0xDDFFFFFF.toInt(),
                iconColor = 0xFF181111.toInt()
            )
        } else {
            EchoXWidgetColors(
                containerBg = 0xFF160D0C.toInt(),
                leftCardBg = 0xFF2B1817.toInt(),
                playCardBg = 0xFFFF8F85.toInt(),
                nextCardBg = 0xFFD9B8FF.toInt(),
                titleColor = 0xFFFFFFFF.toInt(),
                artistColor = 0xCCFFDAD6.toInt(),
                iconColor = 0xFF1F1211.toInt()
            )
        }
    }

    fun render(
        context: Context,
        title: String,
        artist: String,
        isPlaying: Boolean,
        palette: AlbumArtPalette?
    ): EchoXWidgetBitmaps {
        val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
        val colors = resolveColors(palette)
        val radius = 20f * density

        val bgBitmap = createRoundedCard(
            width = (320f * density).toInt().coerceAtLeast(120),
            height = (112f * density).toInt().coerceAtLeast(48),
            topColor = colors.containerBg,
            bottomColor = blendColor(colors.containerBg, 0xFF000000.toInt(), 0.22f),
            radius = 26f * density
        )

        val leftW = (200f * density).toInt().coerceAtLeast(96)
        val cardH = (92f * density).toInt().coerceAtLeast(48)
        val leftBitmap = createRoundedCard(
            width = leftW,
            height = cardH,
            topColor = colors.leftCardBg,
            bottomColor = blendColor(colors.leftCardBg, 0xFF000000.toInt(), 0.18f),
            radius = radius
        ).also { bmp ->
            val canvas = Canvas(bmp)
            val padX = 14f * density
            val textWidth = (bmp.width - padX * 2f).coerceAtLeast(24f)

            val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = blendColor(colors.artistColor, 0xFFFFFFFF.toInt(), 0.15f)
                textSize = 10f * density
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(if (isPlaying) "PLAYING" else "ECHOX", padX, 24f * density, badgePaint)

            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.titleColor
                textSize = 15f * density
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val safeTitle = TextUtils.ellipsize(
                title.ifBlank { "EchoX Player" },
                titlePaint,
                textWidth,
                TextUtils.TruncateAt.END
            ).toString()
            canvas.drawText(safeTitle, padX, 50f * density, titlePaint)

            val artistPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.artistColor
                textSize = 12f * density
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val safeArtist = TextUtils.ellipsize(
                artist.ifBlank { "Tap to open library" },
                artistPaint,
                textWidth,
                TextUtils.TruncateAt.END
            ).toString()
            canvas.drawText(safeArtist, padX, 70f * density, artistPaint)
        }

        val playW = (86f * density).toInt().coerceAtLeast(52)
        val playBitmap = createRoundedCard(
            width = playW,
            height = cardH,
            topColor = colors.playCardBg,
            bottomColor = blendColor(colors.playCardBg, 0xFF000000.toInt(), 0.10f),
            radius = radius
        ).also { bmp ->
            val canvas = Canvas(bmp)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.iconColor
                style = Paint.Style.FILL
            }
            val cx = bmp.width / 2f
            val cy = bmp.height / 2f
            val s = 12f * density
            if (isPlaying) {
                val barW = 5.5f * density
                val gap = 4.5f * density
                canvas.drawRoundRect(RectF(cx - gap - barW, cy - s, cx - gap, cy + s), 3f * density, 3f * density, paint)
                canvas.drawRoundRect(RectF(cx + gap, cy - s, cx + gap + barW, cy + s), 3f * density, 3f * density, paint)
            } else {
                val path = Path().apply {
                    moveTo(cx - s * 0.65f, cy - s)
                    lineTo(cx + s * 0.95f, cy)
                    lineTo(cx - s * 0.65f, cy + s)
                    close()
                }
                canvas.drawPath(path, paint)
            }
        }

        val nextW = (48f * density).toInt().coerceAtLeast(36)
        val nextBitmap = createRoundedCard(
            width = nextW,
            height = cardH,
            topColor = colors.nextCardBg,
            bottomColor = blendColor(colors.nextCardBg, 0xFF000000.toInt(), 0.12f),
            radius = radius
        ).also { bmp ->
            val canvas = Canvas(bmp)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.iconColor
                style = Paint.Style.FILL
            }
            val cx = bmp.width / 2f
            val cy = bmp.height / 2f
            val s = 9f * density
            val path = Path().apply {
                moveTo(cx - s * 0.85f, cy - s)
                lineTo(cx + s * 0.35f, cy)
                lineTo(cx - s * 0.85f, cy + s)
                close()
            }
            canvas.drawPath(path, paint)
            canvas.drawRoundRect(
                RectF(cx + s * 0.45f, cy - s, cx + s * 0.85f, cy + s),
                2f * density,
                2f * density,
                paint
            )
        }

        return EchoXWidgetBitmaps(
            background = bgBitmap,
            leftCard = leftBitmap,
            playPauseCard = playBitmap,
            nextCard = nextBitmap
        )
    }

    private fun createRoundedCard(
        width: Int,
        height: Int,
        topColor: Int,
        bottomColor: Int,
        radius: Float
    ): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                0f,
                height.toFloat(),
                topColor,
                bottomColor,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), radius, radius, paint)
        return bmp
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
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, EchoXWidgetProvider::class.java))
            if (ids.isEmpty()) return

            renderScope.launch {
                val palette = extractAlbumArtPalette(context, song?.artUri)
                val bitmaps = EchoXWidgetRenderer.render(
                    context = context,
                    title = song?.title ?: "EchoX Player",
                    artist = song?.artist ?: "Tap to open music",
                    isPlaying = isPlaying,
                    palette = palette
                )

                val openAppIntent = PendingIntent.getActivity(
                    context,
                    0,
                    Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    },
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                val toggleIntent = PendingIntent.getBroadcast(
                    context,
                    1,
                    Intent(context, EchoXWidgetProvider::class.java).apply {
                        action = ACTION_TOGGLE_PLAY_PAUSE
                    },
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                val nextIntent = PendingIntent.getBroadcast(
                    context,
                    2,
                    Intent(context, EchoXWidgetProvider::class.java).apply {
                        action = ACTION_SKIP_NEXT
                    },
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )

                ids.forEach { appWidgetId ->
                    val views = RemoteViews(context.packageName, R.layout.widget_echox_player).apply {
                        setImageViewBitmap(R.id.widget_bg_image, bitmaps.background)
                        setImageViewBitmap(R.id.widget_left_card, bitmaps.leftCard)
                        setImageViewBitmap(R.id.widget_play_pause_card, bitmaps.playPauseCard)
                        setImageViewBitmap(R.id.widget_next_card, bitmaps.nextCard)
                        setOnClickPendingIntent(R.id.widget_left_card, openAppIntent)
                        setOnClickPendingIntent(R.id.widget_play_pause_card, toggleIntent)
                        setOnClickPendingIntent(R.id.widget_next_card, nextIntent)
                    }
                    manager.updateAppWidget(appWidgetId, views)
                }
            }
        }
    }
}

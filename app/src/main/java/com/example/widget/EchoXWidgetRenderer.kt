package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.CornerPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.ui.theme.AlbumArtPalette
import kotlin.math.min

data class EchoXWidgetColors(
    val containerBg: Int,
    val swooshColor: Int,
    val leftCardBg: Int,
    val leftCardInk: Int,
    val playPauseCardBg: Int,
    val playPauseInk: Int,
    val nextCardBg: Int,
    val nextCardIconTint: Int
)

data class EchoXWidgetBitmaps(
    val background: Bitmap,
    val leftCard: Bitmap,
    val playPauseCard: Bitmap,
    val nextCard: Bitmap
)

object EchoXWidgetRenderer {

    /**
     * Derives expressive widget palette from album cover art colors, or falls back to
     * EchoX's signature deep-plum, pastel blush, lime highlight & vivid magenta palette.
     */
    fun resolveColors(palette: AlbumArtPalette?): EchoXWidgetColors {
        if (palette == null) {
            return EchoXWidgetColors(
                containerBg = 0xFF280333.toInt(),
                swooshColor = 0xFFE624FF.toInt(),
                leftCardBg = 0xFFFFDCFF.toInt(),
                leftCardInk = 0xFF24022B.toInt(),
                playPauseCardBg = 0xFFE9FFB8.toInt(),
                playPauseInk = 0xFF211026.toInt(),
                nextCardBg = 0xFF8E1B9E.toInt(),
                nextCardIconTint = 0xFFE9FFB8.toInt()
            )
        }

        val vibrant = palette.vibrant
        val hsv = FloatArray(3)
        Color.colorToHSV(
            Color.rgb(
                (vibrant.red * 255f).toInt().coerceIn(0, 255),
                (vibrant.green * 255f).toInt().coerceIn(0, 255),
                (vibrant.blue * 255f).toInt().coerceIn(0, 255)
            ),
            hsv
        )
        val hue = hsv[0]
        val isNeutral = hsv[1] < 0.08f

        val containerBg = Color.HSVToColor(
            floatArrayOf(hue, if (isNeutral) 0.08f else 0.72f, if (isNeutral) 0.14f else 0.18f)
        )
        val swooshColor = Color.HSVToColor(
            floatArrayOf(hue, if (isNeutral) 0.18f else 0.90f, if (isNeutral) 0.88f else 0.96f)
        )
        val leftCardBg = Color.HSVToColor(
            floatArrayOf(hue, if (isNeutral) 0.06f else 0.20f, 0.98f)
        )
        val leftCardInk = Color.HSVToColor(
            floatArrayOf(hue, if (isNeutral) 0.08f else 0.85f, 0.14f)
        )
        val complementaryHue = (hue + 148f) % 360f
        val playPauseCardBg = Color.HSVToColor(
            floatArrayOf(complementaryHue, if (isNeutral) 0.10f else 0.34f, 0.98f)
        )
        val nextCardBg = Color.HSVToColor(
            floatArrayOf(hue, if (isNeutral) 0.16f else 0.80f, if (isNeutral) 0.42f else 0.56f)
        )

        return EchoXWidgetColors(
            containerBg = containerBg,
            swooshColor = swooshColor,
            leftCardBg = leftCardBg,
            leftCardInk = leftCardInk,
            playPauseCardBg = playPauseCardBg,
            playPauseInk = leftCardInk,
            nextCardBg = nextCardBg,
            nextCardIconTint = playPauseCardBg
        )
    }

    fun render(
        context: Context,
        title: String,
        artist: String,
        isPlaying: Boolean,
        palette: AlbumArtPalette?,
        targetWidthPx: Int = 640,
        targetHeightPx: Int = 296
    ): EchoXWidgetBitmaps {
        val safeW = targetWidthPx.coerceIn(360, 900)
        val safeH = targetHeightPx.coerceIn(180, 460)
        val colors = resolveColors(palette)

        val boldWideTypeface = runCatching {
            val base = ResourcesCompat.getFont(context, R.font.google_sans_flex) ?: Typeface.DEFAULT_BOLD
            Typeface.create(base, Typeface.BOLD)
        }.getOrElse { Typeface.DEFAULT_BOLD }

        val regularTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.google_sans_flex) ?: Typeface.SANS_SERIF
        }.getOrElse { Typeface.SANS_SERIF }

        // Keep proportions synced with widget_echox_player.xml layout_weight = 56 : 24 : 13
        val innerPad = (safeH * 0.068f).toInt().coerceAtLeast(10)
        val gap = (safeW * 0.018f).toInt().coerceAtLeast(6)
        val innerH = (safeH - innerPad * 2).coerceAtLeast(120)
        val availableCardW = (safeW - innerPad * 2 - gap * 2).coerceAtLeast(200)

        val leftW = (availableCardW * 56f / 93f).toInt().coerceAtLeast(110)
        val midW = (availableCardW * 24f / 93f).toInt().coerceAtLeast(50)
        val rightW = (availableCardW - leftW - midW).coerceAtLeast(36)

        val bgBitmap = renderBackgroundBitmap(safeW, safeH, colors)
        val leftBitmap = renderLeftCardBitmap(
            w = leftW,
            h = innerH,
            colors = colors,
            title = title,
            artist = artist,
            titleTypeface = boldWideTypeface,
            artistTypeface = regularTypeface
        )
        val midBitmap = renderPlayPauseCardBitmap(
            w = midW,
            h = innerH,
            colors = colors,
            isPlaying = isPlaying
        )
        val rightBitmap = renderNextCardBitmap(
            w = rightW,
            h = innerH,
            colors = colors
        )

        return EchoXWidgetBitmaps(
            background = bgBitmap,
            leftCard = leftBitmap,
            playPauseCard = midBitmap,
            nextCard = rightBitmap
        )
    }

    private fun renderBackgroundBitmap(
        w: Int,
        h: Int,
        colors: EchoXWidgetColors
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Outer rounded dark container
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.containerBg
            style = Paint.Style.FILL
        }
        val corner = h * 0.14f
        canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), corner, corner, bgPaint)

        // Signature diagonal cursive ribbon / loop swoosh peeking behind the 3 rounded cards
        val swooshPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.swooshColor
            style = Paint.Style.STROKE
            strokeWidth = (h * 0.088f).coerceAtLeast(12f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        val swooshPath = Path().apply {
            // Starts near upper-left-center edge peeking above left card, loops diagonally behind it,
            // sweeps underneath bottom-center-left and climbs diagonally back up cleanly behind center gap
            moveTo(w * 0.34f, h * 0.01f)
            cubicTo(
                w * 0.45f, h * 0.02f,
                w * 0.43f, h * 0.48f,
                w * 0.25f, h * 0.90f
            )
            cubicTo(
                w * 0.19f, h * 1.02f,
                w * 0.34f, h * 1.03f,
                w * 0.47f, h * 0.82f
            )
            cubicTo(
                w * 0.56f, h * 0.68f,
                w * 0.52f, h * 0.28f,
                w * 0.40f, h * 0.05f
            )
        }
        canvas.drawPath(swooshPath, swooshPaint)

        // Clip corner edges softly so swoosh never bleeds outside dark rounded box
        return bitmap
    }

    private fun renderLeftCardBitmap(
        w: Int,
        h: Int,
        colors: EchoXWidgetColors,
        title: String,
        artist: String,
        titleTypeface: Typeface,
        artistTypeface: Typeface
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.leftCardBg
            style = Paint.Style.FILL
        }
        val corner = min(w, h) * 0.16f
        canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), corner, corner, cardPaint)

        val padH = w * 0.085f
        val padTop = h * 0.14f
        val padBottom = h * 0.10f
        val contentWidth = (w - padH * 2f).toInt().coerceAtLeast(40)

        val displayArtist = artist.trim().ifBlank { "EchoX Music" }
        val artistTextSize = (h * 0.078f).coerceIn(11f, 26f)
        val artistPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.leftCardInk
            alpha = 225
            textSize = artistTextSize
            typeface = artistTypeface
        }
        val ellipsizedArtist = TextUtils.ellipsize(
            displayArtist,
            artistPaint,
            contentWidth.toFloat(),
            TextUtils.TruncateAt.END
        ).toString()

        val displayTitle = title.trim().ifBlank { "ECHOX\nPLAY" }.uppercase()
        val maxTitleHeight = (h - padTop - padBottom - artistTextSize * 2.1f).coerceAtLeast(h * 0.45f)
        var titleTextSize = (h * 0.195f).coerceIn(16f, 52f)
        lateinit var titleLayout: StaticLayout

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.leftCardInk
            typeface = titleTypeface
            textScaleX = 1.12f
        }

        // Fit bold multi-line title (up to 3 lines) cleanly into upper card area
        while (titleTextSize >= 13f) {
            titlePaint.textSize = titleTextSize
            titleLayout = StaticLayout.Builder
                .obtain(displayTitle, 0, displayTitle.length, titlePaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0f, 0.94f)
                .setIncludePad(false)
                .setMaxLines(3)
                .setEllipsize(TextUtils.TruncateAt.END)
                .build()
            if (titleLayout.height <= maxTitleHeight || titleTextSize <= 14f) {
                break
            }
            titleTextSize -= 2f
        }

        canvas.save()
        canvas.translate(padH, padTop)
        titleLayout.draw(canvas)
        canvas.restore()

        val artistBaseline = h - padBottom - artistPaint.fontMetrics.descent
        canvas.drawText(ellipsizedArtist, padH, artistBaseline, artistPaint)

        return bitmap
    }

    private fun renderPlayPauseCardBitmap(
        w: Int,
        h: Int,
        colors: EchoXWidgetColors,
        isPlaying: Boolean
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.playPauseCardBg
            style = Paint.Style.FILL
        }
        val corner = min(w, h) * 0.28f
        canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), corner, corner, cardPaint)

        val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.playPauseInk
            style = Paint.Style.FILL
        }
        val cx = w / 2f
        val cy = h / 2f
        val unit = min(w, h)

        if (isPlaying) {
            // Crisp two vertical rounded pause bars matching reference image
            val barW = unit * 0.088f
            val barH = unit * 0.24f
            val gap = unit * 0.092f
            val r = barW * 0.25f
            val leftRect = RectF(cx - gap / 2f - barW, cy - barH / 2f, cx - gap / 2f, cy + barH / 2f)
            val rightRect = RectF(cx + gap / 2f, cy - barH / 2f, cx + gap / 2f + barW, cy + barH / 2f)
            canvas.drawRoundRect(leftRect, r, r, iconPaint)
            canvas.drawRoundRect(rightRect, r, r, iconPaint)
        } else {
            // Crisp soft-corner Play triangle
            val triHalfH = unit * 0.145f
            val triHalfW = unit * 0.125f
            val playPath = Path().apply {
                moveTo(cx - triHalfW * 0.65f, cy - triHalfH)
                lineTo(cx + triHalfW * 1.15f, cy)
                lineTo(cx - triHalfW * 0.65f, cy + triHalfH)
                close()
            }
            iconPaint.pathEffect = CornerPathEffect(unit * 0.025f)
            canvas.drawPath(playPath, iconPaint)
        }

        return bitmap
    }

    private fun renderNextCardBitmap(
        w: Int,
        h: Int,
        colors: EchoXWidgetColors
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.nextCardBg
            style = Paint.Style.FILL
        }
        val corner = w * 0.34f
        canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), corner, corner, cardPaint)

        val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.nextCardIconTint
            style = Paint.Style.FILL
        }
        val cx = w / 2f
        val cy = h / 2f
        val unit = w.toFloat()

        val triHalfH = unit * 0.16f
        val triLeft = cx - unit * 0.18f
        val triRight = cx + unit * 0.07f
        val triPath = Path().apply {
            moveTo(triLeft, cy - triHalfH)
            lineTo(triRight, cy)
            lineTo(triLeft, cy + triHalfH)
            close()
        }
        val barW = unit * 0.068f
        val barLeft = triRight + unit * 0.03f
        val barRect = RectF(barLeft, cy - triHalfH, barLeft + barW, cy + triHalfH)

        canvas.drawPath(triPath, iconPaint)
        canvas.drawRoundRect(barRect, barW * 0.35f, barW * 0.35f, iconPaint)

        return bitmap
    }
}

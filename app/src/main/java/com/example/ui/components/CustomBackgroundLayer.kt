package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Immutable
data class CustomBackgroundConfig(
    val uri: String? = null,
    val blurEnabled: Boolean = false,
    val blurRadiusDp: Float = 18f,
    val dimAlpha: Float = 0.42f,
    val cardOpacity: Float = 0.56f,
    val applyToNowPlaying: Boolean = false
) {
    val isActive: Boolean get() = !uri.isNullOrBlank()
}

val LocalCustomBackgroundConfig = staticCompositionLocalOf { CustomBackgroundConfig() }

/**
 * Copies the user-selected photo from the Android Photo Picker into internal app storage
 * so it remains readable across restarts without requiring any broad storage permission.
 */
suspend fun persistCustomBackgroundImage(context: Context, sourceUri: Uri): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            val targetDir = File(context.filesDir, "backgrounds").apply { mkdirs() }
            // Delete any previous file so cache doesn't grow
            targetDir.listFiles()?.forEach { it.delete() }
            val stamp = System.currentTimeMillis()
            val outFile = File(targetDir, "custom_bg_$stamp.img")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output, bufferSize = 16 * 1024)
                    output.flush()
                }
            } ?: return@withContext null
            Uri.fromFile(outFile).toString()
        }.getOrNull()
    }

suspend fun clearPersistedCustomBackground(context: Context) = withContext(Dispatchers.IO) {
    runCatching {
        val targetDir = File(context.filesDir, "backgrounds")
        targetDir.listFiles()?.forEach { it.delete() }
    }
}

/**
 * Copies the user-selected GIF/image from the Android Photo Picker into internal app storage
 * so it remains readable across restarts without requiring broad storage permissions.
 */
suspend fun persistCustomHeaderGif(context: Context, sourceUri: Uri): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            val targetDir = File(context.filesDir, "header_gifs").apply { mkdirs() }
            targetDir.listFiles()?.forEach { it.delete() }
            val stamp = System.currentTimeMillis()
            val mime = context.contentResolver.getType(sourceUri).orEmpty().lowercase()
            val ext = when {
                mime.contains("gif") -> "gif"
                mime.contains("webp") -> "webp"
                mime.contains("png") -> "png"
                else -> "gif"
            }
            val outFile = File(targetDir, "custom_header_$stamp.$ext")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output, bufferSize = 16 * 1024)
                    output.flush()
                }
            } ?: return@withContext null
            Uri.fromFile(outFile).toString()
        }.getOrNull()
    }

suspend fun clearPersistedCustomHeaderGif(context: Context) = withContext(Dispatchers.IO) {
    runCatching {
        val targetDir = File(context.filesDir, "header_gifs")
        targetDir.listFiles()?.forEach { it.delete() }
    }
}

suspend fun persistHomeUserAvatar(context: Context, sourceUri: Uri): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            val targetDir = File(context.filesDir, "home_avatars").apply { mkdirs() }
            targetDir.listFiles()?.forEach { it.delete() }
            val stamp = System.currentTimeMillis()
            val outFile = File(targetDir, "avatar_$stamp.img")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output, bufferSize = 16 * 1024)
                    output.flush()
                }
            } ?: return@withContext null
            Uri.fromFile(outFile).toString()
        }.getOrNull()
    }

suspend fun clearPersistedHomeUserAvatar(context: Context) = withContext(Dispatchers.IO) {
    runCatching {
        val targetDir = File(context.filesDir, "home_avatars")
        targetDir.listFiles()?.forEach { it.delete() }
    }
}

suspend fun persistHomeCustomBanner(context: Context, sourceUri: Uri): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            val targetDir = File(context.filesDir, "home_banners").apply { mkdirs() }
            targetDir.listFiles()?.forEach { it.delete() }
            val stamp = System.currentTimeMillis()
            val outFile = File(targetDir, "banner_$stamp.img")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output, bufferSize = 16 * 1024)
                    output.flush()
                }
            } ?: return@withContext null
            Uri.fromFile(outFile).toString()
        }.getOrNull()
    }

suspend fun clearPersistedHomeCustomBanner(context: Context) = withContext(Dispatchers.IO) {
    runCatching {
        val targetDir = File(context.filesDir, "home_banners")
        targetDir.listFiles()?.forEach { it.delete() }
    }
}

suspend fun persistCustomSongCover(
    context: Context,
    songId: Long,
    sourceUri: Uri
): String? = withContext(Dispatchers.IO) {
    runCatching {
        val targetDir = File(context.filesDir, "song_covers").apply { mkdirs() }
        val prefix = "cover_${songId}_"
        targetDir.listFiles()
            ?.filter { it.name.startsWith(prefix) }
            ?.forEach { it.delete() }
        val mime = context.contentResolver.getType(sourceUri).orEmpty().lowercase()
        val ext = when {
            mime.contains("gif") || sourceUri.toString().lowercase().endsWith(".gif") -> "gif"
            mime.contains("webp") -> "webp"
            mime.contains("png") -> "png"
            else -> "jpg"
        }
        val stamp = System.currentTimeMillis()
        val outFile = File(targetDir, "${prefix}$stamp.$ext")
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output, bufferSize = 16 * 1024)
                output.flush()
            }
        } ?: return@withContext null
        Uri.fromFile(outFile).toString()
    }.getOrNull()
}

suspend fun clearPersistedCustomSongCover(
    context: Context,
    songId: Long,
    uri: String? = null
) = withContext(Dispatchers.IO) {
    runCatching {
        val targetDir = File(context.filesDir, "song_covers")
        if (targetDir.exists()) {
            val prefix = "cover_${songId}_"
            targetDir.listFiles()
                ?.filter { it.name.startsWith(prefix) }
                ?.forEach { it.delete() }
        }
        if (!uri.isNullOrBlank()) {
            val parsed = Uri.parse(uri)
            if (parsed.scheme == "file" && parsed.path != null) {
                File(parsed.path!!).takeIf {
                    it.exists() && it.parentFile?.name == "song_covers"
                }?.delete()
            }
        }
    }
}

fun isAnimatedCoverUri(uri: String?, context: Context? = null): Boolean {
    if (uri.isNullOrBlank()) return false
    val lower = uri.lowercase()
    if (lower.endsWith(".gif") || lower.contains(".gif?") || lower.contains("image/gif")) {
        return true
    }
    if (context != null && (lower.startsWith("content://") || lower.startsWith("file://"))) {
        val mime = runCatching {
            context.contentResolver.getType(Uri.parse(uri)).orEmpty().lowercase()
        }.getOrDefault("")
        if (mime.contains("gif")) return true
    }
    return false
}

/**
 * Renders the user's custom photo full-bleed behind app content.
 * Uses GPU Modifier.blur on Android 12+ (API 31+) and a fast downsampled box-blur fallback
 * bitmap on Android 7–11 (API 24–30) so both Blurred and Sharp modes work everywhere.
 */
@Composable
fun CustomBackgroundLayer(
    config: CustomBackgroundConfig,
    scrimColor: Color,
    modifier: Modifier = Modifier
) {
    val bgUri = config.uri ?: return
    val context = LocalContext.current

    Box(modifier = modifier.fillMaxSize()) {
        if (config.blurEnabled && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            var blurredBitmap by remember(bgUri, config.blurRadiusDp) { mutableStateOf<ImageBitmap?>(null) }
            LaunchedEffect(bgUri, config.blurRadiusDp) {
                blurredBitmap = loadFallbackBlurredBitmap(context, bgUri, config.blurRadiusDp)
            }
            val bmp = blurredBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                AsyncImage(
                    model = remember(context, bgUri) {
                        ImageRequest.Builder(context)
                            .data(bgUri)
                            .crossfade(180)
                            .build()
                    },
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            val imageRequest = remember(context, bgUri) {
                ImageRequest.Builder(context)
                    .data(bgUri)
                    .crossfade(200)
                    .build()
            }
            val blurMod = if (config.blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.blur(
                    radius = config.blurRadiusDp.coerceIn(4f, 32f).dp,
                    edgeTreatment = BlurredEdgeTreatment.Rectangle
                )
            } else {
                Modifier
            }
            AsyncImage(
                model = imageRequest,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurMod)
            )
        }

        // Subtle scrim gradient for readable typography while preserving the photo's vibrance
        val dim = config.dimAlpha.coerceIn(0f, 0.85f)
        if (dim > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                scrimColor.copy(alpha = (dim * 0.92f).coerceIn(0f, 0.9f)),
                                scrimColor.copy(alpha = (dim * 0.78f).coerceIn(0f, 0.9f)),
                                scrimColor.copy(alpha = (dim * 1.05f).coerceIn(0f, 0.92f))
                            )
                        )
                    )
            )
        }
    }
}

private suspend fun loadFallbackBlurredBitmap(
    context: Context,
    uriString: String,
    radiusDp: Float
): ImageBitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val uri = Uri.parse(uriString)
        val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
            val opts = BitmapFactory.Options().apply {
                inSampleSize = 8
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeStream(stream, null, opts)
        } ?: return@withContext null

        val radius = (radiusDp / 3f).toInt().coerceIn(2, 10)
        val blurred = fastBoxBlur(raw, radius = radius, iterations = 2)
        if (blurred !== raw) raw.recycle()
        blurred.asImageBitmap()
    }.getOrNull()
}

suspend fun loadFallbackBlurredBannerBitmap(
    context: Context,
    uriString: String?,
    defaultDrawableResId: Int,
    radiusDp: Float
): ImageBitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val opts = BitmapFactory.Options().apply {
            inSampleSize = 4
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val raw = if (!uriString.isNullOrBlank()) {
            val uri = Uri.parse(uriString)
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            }
        } else {
            BitmapFactory.decodeResource(context.resources, defaultDrawableResId, opts)
        } ?: return@withContext null

        val radius = (radiusDp / 3f).toInt().coerceIn(2, 10)
        val blurred = fastBoxBlur(raw, radius = radius, iterations = 2)
        if (blurred !== raw) raw.recycle()
        blurred.asImageBitmap()
    }.getOrNull()
}

private fun fastBoxBlur(src: Bitmap, radius: Int, iterations: Int): Bitmap {
    val w = src.width
    val h = src.height
    if (w < 2 || h < 2 || radius < 1) return src
    var pixels = IntArray(w * h)
    src.getPixels(pixels, 0, w, 0, 0, w, h)
    val temp = IntArray(w * h)

    repeat(iterations) {
        // Horizontal pass
        for (y in 0 until h) {
            val rowOffset = y * w
            for (x in 0 until w) {
                var r = 0
                var g = 0
                var b = 0
                var count = 0
                val x0 = (x - radius).coerceAtLeast(0)
                val x1 = (x + radius).coerceAtMost(w - 1)
                for (ix in x0..x1) {
                    val p = pixels[rowOffset + ix]
                    r += (p shr 16) and 0xFF
                    g += (p shr 8) and 0xFF
                    b += p and 0xFF
                    count++
                }
                temp[rowOffset + x] = (0xFF shl 24) or ((r / count) shl 16) or ((g / count) shl 8) or (b / count)
            }
        }
        // Vertical pass
        for (x in 0 until w) {
            for (y in 0 until h) {
                var r = 0
                var g = 0
                var b = 0
                var count = 0
                val y0 = (y - radius).coerceAtLeast(0)
                val y1 = (y + radius).coerceAtMost(h - 1)
                for (iy in y0..y1) {
                    val p = temp[iy * w + x]
                    r += (p shr 16) and 0xFF
                    g += (p shr 8) and 0xFF
                    b += p and 0xFF
                    count++
                }
                pixels[y * w + x] = (0xFF shl 24) or ((r / count) shl 16) or ((g / count) shl 8) or (b / count)
            }
        }
    }

    return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
}

package com.example.ui.theme

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.text.font.FontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class ImportedCustomFont(
    val internalPath: String,
    val displayName: String
)

/**
 * Manages zero-permission SAF import, validation, caching, and reset for
 * user-provided `.ttf` and `.otf` font files applied across EchoX.
 */
object CustomFontManager {
    private const val FONT_DIR_NAME = "custom_fonts"
    private const val MAX_FONT_BYTES = 25L * 1024L * 1024L // 25 MB safety cap
    private val ALLOWED_EXTENSIONS = setOf("ttf", "otf")

    @Volatile
    private var cachedPath: String? = null

    @Volatile
    private var cachedFamily: FontFamily? = null

    fun resolveFontFamily(path: String?): FontFamily? {
        if (path.isNullOrBlank()) {
            cachedPath = null
            cachedFamily = null
            return null
        }
        if (cachedPath == path && cachedFamily != null) {
            return cachedFamily
        }
        return try {
            val file = File(path)
            if (!file.exists() || !file.isFile || file.length() <= 12L) {
                null
            } else {
                val typeface = Typeface.createFromFile(file)
                val family = FontFamily(typeface)
                cachedPath = path
                cachedFamily = family
                family
            }
        } catch (_: Throwable) {
            null
        }
    }

    suspend fun importFontFromUri(
        context: Context,
        uri: Uri
    ): Result<ImportedCustomFont> = withContext(Dispatchers.IO) {
        runCatching {
            val displayName = queryDisplayName(context, uri)
                ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
                ?: "CustomFont.ttf"
            val ext = displayName.substringAfterLast('.', missingDelimiterValue = "").lowercase()
            require(ext in ALLOWED_EXTENSIONS) {
                "Please choose a .ttf or .otf font file."
            }

            val dir = File(context.filesDir, FONT_DIR_NAME).apply { mkdirs() }
            val tempFile = File(dir, "pending_import.$ext")
            val destFile = File(dir, "active_user_font.$ext")

            var totalBytes = 0L
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        totalBytes += read
                        require(totalBytes <= MAX_FONT_BYTES) {
                            "Font file is too large (max 25 MB)."
                        }
                        output.write(buffer, 0, read)
                    }
                    output.flush()
                }
            } ?: error("Unable to open the selected font file.")

            require(hasValidSfntHeader(tempFile)) {
                "Selected file does not look like a valid .ttf or .otf font."
            }

            val typeface = Typeface.createFromFile(tempFile)
            require(typeface != null) { "Android could not parse this font file." }

            // Clean old active font files of any extension before promoting the new file.
            dir.listFiles()?.forEach { existing ->
                if (existing.name.startsWith("active_user_font.")) {
                    existing.delete()
                }
            }
            if (!tempFile.renameTo(destFile)) {
                tempFile.copyTo(destFile, overwrite = true)
                tempFile.delete()
            }

            cachedPath = destFile.absolutePath
            cachedFamily = FontFamily(typeface)

            ImportedCustomFont(
                internalPath = destFile.absolutePath,
                displayName = displayName.substringBeforeLast('.').ifBlank { displayName }
            )
        }
    }

    fun clearCustomFont(context: Context, currentPath: String?) {
        cachedPath = null
        cachedFamily = null
        if (!currentPath.isNullOrBlank()) {
            runCatching { File(currentPath).delete() }
        }
        runCatching {
            File(context.filesDir, FONT_DIR_NAME).listFiles()?.forEach { it.delete() }
        }
    }

    internal fun hasValidSfntHeader(file: File): Boolean {
        if (!file.exists() || file.length() < 12L) return false
        val header = ByteArray(4)
        file.inputStream().use { input ->
            if (input.read(header) != 4) return false
        }
        val b0 = header[0].toInt() and 0xFF
        val b1 = header[1].toInt() and 0xFF
        val b2 = header[2].toInt() and 0xFF
        val b3 = header[3].toInt() and 0xFF
        // TrueType: 0x00010000 or 'true' or 'typ1'; OpenType CFF: 'OTTO'; TTC: 'ttcf'
        val isTrueType = (b0 == 0x00 && b1 == 0x01 && b2 == 0x00 && b3 == 0x00)
        val isOtto = (b0 == 'O'.code && b1 == 'T'.code && b2 == 'T'.code && b3 == 'O'.code)
        val isTrue = (b0 == 't'.code && b1 == 'r'.code && b2 == 'u'.code && b3 == 'e'.code)
        val isTtc = (b0 == 't'.code && b1 == 't'.code && b2 == 'c'.code && b3 == 'f'.code)
        return isTrueType || isOtto || isTrue || isTtc
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        } catch (_: Throwable) {
            null
        }
    }
}

package com.example.data.lyrics

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "LyricsTranslation"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val BATCH_SIZE = 48

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

interface LyricsTranslator {
    suspend fun translateLinesToEnglish(lines: List<String>): Result<Map<Int, String>>
}

class FirebaseLyricsTranslator : LyricsTranslator {

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "translations" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "index" to Schema.integer(description = "0-based index of the lyric line"),
                        "english" to Schema.string(
                            description = "Concise English translation of the line, or empty string if already English"
                        )
                    )
                ),
                description = "1-to-1 English translations corresponding to each input lyric line index"
            )
        )
    )

    private val strictEnglishInstruction = content {
        text(
            "You are a precision song lyrics translator. " +
                "Translate the provided numbered lyric lines ONLY into natural, idiomatic English. " +
                "NEVER translate into any language other than English. " +
                "NEVER alter, rewrite, romanize, or return the original non-English lyrics inside the translation field. " +
                "If a line is already written purely in English, blank, or only non-lexical vocalizations/music tags, " +
                "return an empty string \"\" for that line's english field. " +
                "Keep each English translation concise so it sits neatly below the original lyric line."
        )
    }

    private fun buildGenerationConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = translationSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildGenerationConfig(ThinkingLevel.LOW),
            systemInstruction = strictEnglishInstruction
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildGenerationConfig(ThinkingLevel.MINIMAL),
            systemInstruction = strictEnglishInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary translation model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary translation model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    override suspend fun translateLinesToEnglish(lines: List<String>): Result<Map<Int, String>> {
        if (lines.isEmpty()) return Result.success(emptyMap())
        return try {
            val merged = linkedMapOf<Int, String>()
            var offset = 0
            while (offset < lines.size) {
                val end = minOf(offset + BATCH_SIZE, lines.size)
                val slice = lines.subList(offset, end)
                val prompt = buildEnglishTranslationPrompt(slice, startIndex = offset)
                val jsonString = runWithFallback { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                        }
                    }
                    buffer.toString()
                }
                if (jsonString.isBlank()) {
                    return Result.failure(IllegalStateException("Translation model returned an empty response."))
                }
                val parsed = parseEnglishTranslationsJson(
                    rawJson = jsonString,
                    validRange = offset until end
                )
                merged.putAll(parsed)
                offset = end
            }
            Result.success(merged)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Lyrics English translation timed out after fallback attempt", e)
            Result.failure(IllegalStateException("Translation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Lyrics English translation failed", e)
            Result.failure(IllegalStateException(e.localizedMessage ?: "Unable to translate lyrics to English."))
        }
    }
}

internal fun buildEnglishTranslationPrompt(lines: List<String>, startIndex: Int = 0): String = buildString {
    appendLine("Translate each lyric line below ONLY into English.")
    appendLine("If a line is already English or non-lexical, set \"english\" to \"\".")
    appendLine("Lines:")
    lines.forEachIndexed { localIdx, text ->
        append(startIndex + localIdx).append(": ").appendLine(text)
    }
}

internal fun parseEnglishTranslationsJson(
    rawJson: String,
    validRange: IntRange? = null
): Map<Int, String> {
    val root = JSONObject(rawJson)
    val arr = root.optJSONArray("translations") ?: return emptyMap()
    val result = linkedMapOf<Int, String>()
    for (i in 0 until arr.length()) {
        val item = arr.optJSONObject(i) ?: continue
        if (!item.has("index")) continue
        val index = item.optInt("index", -1)
        if (index < 0) continue
        if (validRange != null && index !in validRange) continue
        val english = item.optString("english", "").trim()
        if (english.isNotBlank()) {
            result[index] = english
        }
    }
    return result
}

internal fun extractTranslatableLyricLines(content: LyricsContent): List<String> {
    return if (content.isSynced) {
        content.syncedLines.map { it.text }
    } else {
        content.plainLyrics.split("\n").filter { it.isNotBlank() }
    }
}

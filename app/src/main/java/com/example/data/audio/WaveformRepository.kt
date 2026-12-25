package com.example.data.audio

import android.content.Context
import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.os.Build
import android.util.Base64
import com.example.data.local.MusicDao
import com.example.data.local.SongEntity
import com.example.data.local.WaveformEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Decodes real audio amplitude peaks using Android's built-in MediaExtractor + MediaCodec
 * and caches compact 72-bar byte arrays in Room so waveform scrubbing is instant on replay.
 */
class WaveformRepository(
    private val context: Context,
    private val dao: MusicDao
) {
    private val memoryCache = ConcurrentHashMap<String, List<Float>>()
    private val decodeMutex = Mutex()

    private sealed interface ExtractionOutcome {
        data class Success(val peaks: List<Float>) : ExtractionOutcome
        data object TransientCodecError : ExtractionOutcome
        data object PermanentFailure : ExtractionOutcome
    }

    suspend fun getCachedWaveform(song: SongEntity): List<Float>? = withContext(Dispatchers.IO) {
        val cacheKey = cacheKeyFor(song)
        memoryCache[cacheKey]?.let { return@withContext it }

        val cached = runCatching { dao.getWaveform(song.id) }.getOrNull()
        if (cached != null &&
            cached.dateModifiedSec == song.dateModifiedSec &&
            cached.sizeBytes == song.sizeBytes
        ) {
            val decoded = decodePeaks(cached.peaksBase64)
            if (decoded.isNotEmpty()) {
                memoryCache[cacheKey] = decoded
                return@withContext decoded
            }
        }
        null
    }

    suspend fun getOrComputeWaveform(song: SongEntity): List<Float> = withContext(Dispatchers.IO) {
        val cacheKey = cacheKeyFor(song)
        getCachedWaveform(song)?.let { return@withContext it }

        decodeMutex.withLock {
            getCachedWaveform(song)?.let { return@withLock it }

            val outcome = try {
                extractAmplitudePeaks(song.uri, BAR_COUNT)
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                if (isTransientCodecThrowable(t)) {
                    ExtractionOutcome.TransientCodecError
                } else {
                    ExtractionOutcome.PermanentFailure
                }
            }

            when (outcome) {
                is ExtractionOutcome.Success -> {
                    val peaks = outcome.peaks
                    memoryCache[cacheKey] = peaks
                    runCatching {
                        dao.upsertWaveform(
                            WaveformEntity(
                                songId = song.id,
                                dateModifiedSec = song.dateModifiedSec,
                                sizeBytes = song.sizeBytes,
                                peaksBase64 = encodePeaks(peaks),
                                updatedAtMs = System.currentTimeMillis()
                            )
                        )
                    }
                    peaks
                }
                ExtractionOutcome.TransientCodecError -> {
                    // Do not poison memoryCache so the track can retry once codecs are free.
                    placeholderWaveform(song.id)
                }
                ExtractionOutcome.PermanentFailure -> {
                    placeholderWaveform(song.id).also { memoryCache[cacheKey] = it }
                }
            }
        }
    }

    private fun cacheKeyFor(song: SongEntity): String =
        "${song.id}_${song.dateModifiedSec}_${song.sizeBytes}"

    private suspend fun extractAmplitudePeaks(uriString: String, targetBars: Int): ExtractionOutcome {
        currentCoroutineContext().ensureActive()
        val uri = Uri.parse(uriString)
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            extractor.setDataSource(context, uri, null)
            var audioTrackIndex = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val trackFormat = extractor.getTrackFormat(i)
                val mime = trackFormat.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    format = trackFormat
                    break
                }
            }
            if (audioTrackIndex < 0 || format == null) return ExtractionOutcome.PermanentFailure

            val mime = format.getString(MediaFormat.KEY_MIME) ?: return ExtractionOutcome.PermanentFailure
            val durationUs = if (format.containsKey(MediaFormat.KEY_DURATION)) {
                format.getLong(MediaFormat.KEY_DURATION).coerceAtLeast(1L)
            } else {
                0L
            }
            val channels = if (format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
            } else {
                1
            }

            currentCoroutineContext().ensureActive()
            extractor.selectTrack(audioTrackIndex)
            codec = createPreferredAudioDecoder(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val bucketSumSquares = DoubleArray(targetBars)
            val bucketCounts = IntArray(targetBars)
            val fallbackBuckets = MutableList(targetBars) { 0.0 }
            var totalSamplesSeen = 0L

            val bufferInfo = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            var outputEncoding = AudioFormat.ENCODING_PCM_16BIT

            // For long tracks, seek across evenly spaced windows so decoding finishes fast (<1s)
            val sampleWindows = if (durationUs > 25_000_000L) targetBars else 0
            var currentWindow = 0
            var framesInWindow = 0
            val maxFramesPerWindow = 4

            if (sampleWindows > 0) {
                extractor.seekTo(0L, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
            }

            var iterations = 0
            val maxIterations = 2400

            while (!outputDone && iterations < maxIterations) {
                currentCoroutineContext().ensureActive()
                iterations++
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(5_000L)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            val readSize = extractor.readSampleData(inBuf, 0)
                            if (readSize < 0) {
                                codec.queueInputBuffer(
                                    inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM
                                )
                                inputDone = true
                            } else {
                                val sampleTimeUs = extractor.sampleTime.coerceAtLeast(0L)
                                codec.queueInputBuffer(inIdx, 0, readSize, sampleTimeUs, 0)
                                if (sampleWindows > 0) {
                                    framesInWindow++
                                    if (framesInWindow >= maxFramesPerWindow) {
                                        currentWindow++
                                        framesInWindow = 0
                                        if (currentWindow >= sampleWindows) {
                                            val eosIdx = codec.dequeueInputBuffer(5_000L)
                                            if (eosIdx >= 0) {
                                                codec.queueInputBuffer(
                                                    eosIdx, 0, 0, sampleTimeUs,
                                                    MediaCodec.BUFFER_FLAG_END_OF_STREAM
                                                )
                                            }
                                            inputDone = true
                                        } else {
                                            val targetUs = (durationUs * currentWindow) / sampleWindows
                                            extractor.seekTo(targetUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
                                        }
                                    } else {
                                        extractor.advance()
                                    }
                                } else {
                                    extractor.advance()
                                }
                            }
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(bufferInfo, 5_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val outFmt = codec.outputFormat
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N &&
                            outFmt.containsKey(MediaFormat.KEY_PCM_ENCODING)
                        ) {
                            outputEncoding = outFmt.getInteger(MediaFormat.KEY_PCM_ENCODING)
                        }
                    }
                    outIdx >= 0 -> {
                        val outBuf = codec.getOutputBuffer(outIdx)
                        if (outBuf != null && bufferInfo.size > 0) {
                            outBuf.position(bufferInfo.offset)
                            outBuf.limit(bufferInfo.offset + bufferInfo.size)
                            val rms = computeBufferRms(outBuf, outputEncoding, channels)
                            if (durationUs > 0L) {
                                val bucket = ((bufferInfo.presentationTimeUs.coerceAtLeast(0L) * targetBars) / durationUs)
                                    .toInt()
                                    .coerceIn(0, targetBars - 1)
                                bucketSumSquares[bucket] += rms * rms
                                bucketCounts[bucket] += 1
                            } else {
                                val idx = ((totalSamplesSeen % targetBars).toInt()).coerceIn(0, targetBars - 1)
                                fallbackBuckets[idx] = max(fallbackBuckets[idx], rms)
                            }
                            totalSamplesSeen++
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            outputDone = true
                        }
                    }
                    else -> {
                        if (inputDone && iterations > 600) outputDone = true
                    }
                }
            }

            if (totalSamplesSeen == 0L) return ExtractionOutcome.PermanentFailure

            val raw = FloatArray(targetBars)
            for (i in 0 until targetBars) {
                raw[i] = if (durationUs > 0L && bucketCounts[i] > 0) {
                    sqrt(bucketSumSquares[i] / bucketCounts[i]).toFloat()
                } else {
                    fallbackBuckets[i].toFloat()
                }
            }

            // Fill sparse empty buckets with neighbor interpolation
            for (i in 0 until targetBars) {
                if (raw[i] <= 0f) {
                    val left = if (i > 0) raw[i - 1] else 0f
                    val right = (i + 1 until targetBars).firstOrNull { raw[it] > 0f }?.let { raw[it] } ?: left
                    raw[i] = (left + right) * 0.5f
                }
            }

            val peak = raw.maxOrNull()?.takeIf { it > 0.0001f } ?: return ExtractionOutcome.PermanentFailure
            return ExtractionOutcome.Success(raw.map { v -> (v / peak).coerceIn(0.14f, 1.0f) })
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: MediaCodec.CodecException) {
            return ExtractionOutcome.TransientCodecError
        } catch (e: IllegalStateException) {
            return ExtractionOutcome.TransientCodecError
        } catch (t: Throwable) {
            return if (isTransientCodecThrowable(t)) {
                ExtractionOutcome.TransientCodecError
            } else {
                ExtractionOutcome.PermanentFailure
            }
        } finally {
            runCatching { codec?.stop() }
            runCatching { codec?.release() }
            codec = null
            runCatching { extractor.release() }
        }
    }

    private fun createPreferredAudioDecoder(mime: String): MediaCodec {
        val preferredName = findPreferredSoftwareDecoderName(mime)
        if (preferredName != null) {
            val created = runCatching { MediaCodec.createByCodecName(preferredName) }.getOrNull()
            if (created != null) return created
        }
        return MediaCodec.createDecoderByType(mime)
    }

    private fun findPreferredSoftwareDecoderName(mime: String): String? {
        val codecInfos = runCatching {
            MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos
        }.getOrNull() ?: return null
        return findPreferredSoftwareDecoderName(
            mime = mime,
            candidates = codecInfos.map { info ->
                CodecCandidate(
                    name = info.name,
                    isEncoder = info.isEncoder,
                    isSoftwareOnly = isSoftwareCodecInfo(info),
                    supportedTypes = info.supportedTypes.toList()
                )
            }
        )
    }

    private fun isSoftwareCodecInfo(info: MediaCodecInfo): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            info.isSoftwareOnly || isSoftwareCodecName(info.name)
        } else {
            isSoftwareCodecName(info.name)
        }
    }

    private fun computeBufferRms(
        buffer: java.nio.ByteBuffer,
        encoding: Int,
        channels: Int
    ): Double {
        buffer.order(ByteOrder.LITTLE_ENDIAN)
        var sumSq = 0.0
        var count = 0
        when (encoding) {
            AudioFormat.ENCODING_PCM_FLOAT -> {
                val fb = buffer.asFloatBuffer()
                val stride = max(1, channels * 2)
                var i = 0
                while (i < fb.remaining()) {
                    val s = fb.get(i).toDouble().coerceIn(-1.0, 1.0)
                    sumSq += s * s
                    count++
                    i += stride
                }
            }
            AudioFormat.ENCODING_PCM_8BIT -> {
                val stride = max(1, channels * 4)
                var i = buffer.position()
                val limit = buffer.limit()
                while (i < limit) {
                    val s = ((buffer.get(i).toInt() and 0xFF) - 128) / 128.0
                    sumSq += s * s
                    count++
                    i += stride
                }
            }
            else -> {
                val sb = buffer.asShortBuffer()
                val stride = max(1, channels * 4)
                var i = 0
                while (i < sb.remaining()) {
                    val s = sb.get(i) / 32768.0
                    sumSq += s * s
                    count++
                    i += stride
                }
            }
        }
        return if (count > 0) sqrt(sumSq / count) else 0.0
    }

    companion object {
        const val BAR_COUNT = 72

        internal data class CodecCandidate(
            val name: String,
            val isEncoder: Boolean,
            val isSoftwareOnly: Boolean,
            val supportedTypes: List<String>
        )

        internal fun isSoftwareCodecName(name: String): Boolean {
            return name.startsWith("c2.android.", ignoreCase = true) ||
                name.startsWith("OMX.google.", ignoreCase = true) ||
                name.contains(".sw.", ignoreCase = true)
        }

        internal fun findPreferredSoftwareDecoderName(
            mime: String,
            candidates: List<CodecCandidate>
        ): String? {
            return candidates.firstOrNull { candidate ->
                !candidate.isEncoder &&
                    candidate.isSoftwareOnly &&
                    candidate.supportedTypes.any { it.equals(mime, ignoreCase = true) }
            }?.name
        }

        internal fun isTransientCodecThrowable(error: Throwable): Boolean {
            var current: Throwable? = error
            while (current != null) {
                if (current is MediaCodec.CodecException || current is IllegalStateException) {
                    return true
                }
                val message = current.message.orEmpty()
                if (message.contains("resource manager", ignoreCase = true) ||
                    message.contains("codec reclaimed", ignoreCase = true) ||
                    message.contains("reclaimed", ignoreCase = true)
                ) {
                    return true
                }
                current = current.cause
            }
            return false
        }

        fun encodePeaks(peaks: List<Float>): String {
            val bytes = ByteArray(peaks.size) { idx ->
                (peaks[idx].coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255).toByte()
            }
            return Base64.encodeToString(bytes, Base64.NO_WRAP)
        }

        fun decodePeaks(base64: String): List<Float> {
            if (base64.isBlank()) return emptyList()
            return runCatching {
                val bytes = Base64.decode(base64, Base64.NO_WRAP)
                bytes.map { b -> ((b.toInt() and 0xFF) / 255f).coerceIn(0.14f, 1.0f) }
            }.getOrDefault(emptyList())
        }

        /**
         * Deterministic subtle bar pattern shown while decoding or if a file cannot be decoded.
         */
        fun placeholderWaveform(seed: Long, barCount: Int = BAR_COUNT): List<Float> {
            val phase = (abs(seed % 1000L) / 1000f) * 6.283f
            return List(barCount) { i ->
                val t = i.toFloat() / (barCount - 1).coerceAtLeast(1)
                val env = 0.45f + 0.35f * sin(t * 3.14159f)
                val detail = 0.18f * abs(sin(t * 17f + phase)) + 0.10f * abs(sin(t * 31f + phase * 1.7f))
                (env + detail).coerceIn(0.18f, 0.95f)
            }
        }
    }
}

package com.example.player

import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.Equalizer
import android.os.Build
import kotlin.math.roundToInt

/**
 * Defines EchoX's 12-band parametric equalizer configuration and built-in presets.
 */
object EqualizerSpec {
    const val BAND_COUNT = 12
    const val MIN_DB = -12f
    const val MAX_DB = 12f

    val FREQUENCIES_HZ = intArrayOf(
        32, 64, 125, 250, 500, 1000, 2000, 4000, 8000, 12000, 16000, 20000
    )

    val FREQUENCY_LABELS = listOf(
        "32", "64", "125", "250", "500", "1k", "2k", "4k", "8k", "12k", "16k", "20k"
    )

    val FLAT_BANDS: List<Float> = List(BAND_COUNT) { 0f }

    data class Preset(val name: String, val bandsDb: List<Float>, val preampDb: Float = 0f)

    val PRESETS: List<Preset> = listOf(
        Preset("Flat", listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)),
        Preset("Bass Boost", listOf(6.5f, 5.5f, 4.0f, 2.5f, 0.5f, 0f, 0f, 0.5f, 1.0f, 1.5f, 1.0f, 0.5f), preampDb = -2.0f),
        Preset("Vocal", listOf(-2.5f, -2.0f, -1.0f, 0.5f, 2.5f, 4.0f, 4.5f, 3.0f, 1.5f, 0f, -1.0f, -1.5f)),
        Preset("Acoustic", listOf(2.5f, 2.0f, 1.0f, 0f, 1.0f, 1.5f, 2.5f, 3.0f, 2.5f, 2.0f, 1.5f, 1.0f)),
        Preset("Electronic", listOf(5.0f, 4.0f, 2.0f, 0f, -1.5f, -1.0f, 0.5f, 2.5f, 4.0f, 4.5f, 3.5f, 2.0f), preampDb = -1.5f),
        Preset("Rock", listOf(4.0f, 3.0f, 1.5f, -0.5f, -1.5f, -0.5f, 1.5f, 3.0f, 4.0f, 3.5f, 2.5f, 1.5f), preampDb = -1.0f),
        Preset("Classical", listOf(3.0f, 2.0f, 1.0f, 0f, 0f, 0f, 0f, 1.0f, 2.0f, 2.5f, 3.0f, 2.5f)),
        Preset("Late Night", listOf(2.5f, 2.0f, 1.0f, 0.5f, 0f, 0.5f, 1.0f, 0f, -1.5f, -2.5f, -3.5f, -4.0f))
    )

    fun normalizeBands(raw: List<Float>): List<Float> {
        if (raw.size == BAND_COUNT) return raw.map { it.coerceIn(MIN_DB, MAX_DB) }
        return List(BAND_COUNT) { idx -> (raw.getOrNull(idx) ?: 0f).coerceIn(MIN_DB, MAX_DB) }
    }

    fun encodeBands(bands: List<Float>): String {
        return normalizeBands(bands).joinToString(",") { "%.1f".format(java.util.Locale.US, it) }
    }

    fun decodeBands(raw: String?): List<Float> {
        if (raw.isNullOrBlank()) return FLAT_BANDS
        val parsed = raw.split(",").mapNotNull { it.trim().toFloatOrNull() }
        return normalizeBands(parsed)
    }

    fun findPresetByName(name: String?): Preset? {
        if (name.isNullOrBlank()) return null
        return PRESETS.firstOrNull { it.name.equals(name, ignoreCase = true) }
    }
}

/**
 * Applies EchoX's 12-band EQ + preamp directly to ExoPlayer's audio session.
 * Uses [DynamicsProcessing] on API 28+ for a genuine 12-band parametric stage,
 * and falls back to [Equalizer] (mapped across available hardware bands) on older APIs.
 */
class EqualizerController {
    private var attachedSessionId: Int = 0
    private var dynamicsProcessing: DynamicsProcessing? = null
    private var legacyEqualizer: Equalizer? = null

    private var currentEnabled: Boolean = false
    private var currentBands: List<Float> = EqualizerSpec.FLAT_BANDS
    private var currentPreampDb: Float = 0f

    fun attachToAudioSession(audioSessionId: Int) {
        if (audioSessionId <= 0 || audioSessionId == attachedSessionId) return
        releaseEffects()
        attachedSessionId = audioSessionId
        initEffects(audioSessionId)
        applyState()
    }

    fun updateSettings(enabled: Boolean, bandsDb: List<Float>, preampDb: Float) {
        currentEnabled = enabled
        currentBands = EqualizerSpec.normalizeBands(bandsDb)
        currentPreampDb = preampDb.coerceIn(EqualizerSpec.MIN_DB, EqualizerSpec.MAX_DB)
        applyState()
    }

    fun release() {
        releaseEffects()
        attachedSessionId = 0
    }

    private fun initEffects(sessionId: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                val config = DynamicsProcessing.Config.Builder(
                    DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                    /* channelCount = */ 1,
                    /* preEqInUse = */ true,
                    /* preEqBandCount = */ EqualizerSpec.BAND_COUNT,
                    /* mbcInUse = */ false,
                    /* mbcBandCount = */ 0,
                    /* postEqInUse = */ false,
                    /* postEqBandCount = */ 0,
                    /* limiterInUse = */ true
                ).build()
                val dp = DynamicsProcessing(0, sessionId, config)
                val eq = DynamicsProcessing.Eq(true, true, EqualizerSpec.BAND_COUNT)
                for (i in 0 until EqualizerSpec.BAND_COUNT) {
                    val band = eq.getBand(i)
                    band.isEnabled = true
                    band.cutoffFrequency = EqualizerSpec.FREQUENCIES_HZ[i].toFloat()
                    band.gain = 0f
                    eq.setBand(i, band)
                }
                dp.setPreEqAllChannelsTo(eq)
                dynamicsProcessing = dp
                return
            } catch (_: Throwable) {
                dynamicsProcessing = null
            }
        }

        // Graceful fallback on API < 28 or devices without DynamicsProcessing support
        try {
            legacyEqualizer = Equalizer(0, sessionId)
        } catch (_: Throwable) {
            legacyEqualizer = null
        }
    }

    private fun applyState() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            dynamicsProcessing?.let { dp ->
                try {
                    dp.enabled = currentEnabled
                    dp.setInputGainAllChannelsTo(if (currentEnabled) currentPreampDb else 0f)
                    val eq = DynamicsProcessing.Eq(true, currentEnabled, EqualizerSpec.BAND_COUNT)
                    for (i in 0 until EqualizerSpec.BAND_COUNT) {
                        val band = eq.getBand(i)
                        band.isEnabled = true
                        band.cutoffFrequency = EqualizerSpec.FREQUENCIES_HZ[i].toFloat()
                        band.gain = if (currentEnabled) currentBands[i] else 0f
                        eq.setBand(i, band)
                    }
                    dp.setPreEqAllChannelsTo(eq)
                } catch (_: Throwable) {
                    // Ignore transient AudioEffect binder errors when session resets
                }
                return
            }
        }

        legacyEqualizer?.let { eq ->
            try {
                eq.enabled = currentEnabled
                val hwBands = eq.numberOfBands.toInt()
                val range = eq.bandLevelRange
                val minMb = range.getOrElse(0) { -1500 }.toInt()
                val maxMb = range.getOrElse(1) { 1500 }.toInt()
                for (i in 0 until hwBands) {
                    val mappedIdx = if (hwBands <= 1) 0 else (i * (EqualizerSpec.BAND_COUNT - 1)) / (hwBands - 1)
                    val targetDb = (currentBands[mappedIdx] + currentPreampDb * 0.5f)
                        .coerceIn(EqualizerSpec.MIN_DB, EqualizerSpec.MAX_DB)
                    val mb = (targetDb * 100f).roundToInt().coerceIn(minMb, maxMb).toShort()
                    eq.setBandLevel(i.toShort(), mb)
                }
            } catch (_: Throwable) {
                // Ignore transient hardware EQ errors
            }
        }
    }

    private fun releaseEffects() {
        try {
            dynamicsProcessing?.release()
        } catch (_: Throwable) {
        }
        dynamicsProcessing = null
        try {
            legacyEqualizer?.release()
        } catch (_: Throwable) {
        }
        legacyEqualizer = null
    }
}

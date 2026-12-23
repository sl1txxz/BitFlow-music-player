package com.example.ui.components

import androidx.compose.runtime.compositionLocalOf
import com.example.data.audio.WaveformRepository

/**
 * Provides the decoded amplitude peaks (72 normalized values in 0..1) for the
 * currently playing track so every player layout's seek bar can render the
 * Waveform seek bar style without extra parameter drilling.
 */
val LocalWaveformPeaks = compositionLocalOf<List<Float>> {
    WaveformRepository.placeholderWaveform(seed = 1L)
}

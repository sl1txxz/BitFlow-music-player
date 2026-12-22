package com.example.player

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.sqrt

const val DEFAULT_SHAKE_SENSITIVITY = 0.5f
const val SHAKE_COOLDOWN_MS = 1_500L

/**
 * Maps a normalized sensitivity slider value in [0f, 1f] (0 = Firm, 1 = Gentle)
 * to a gravity-removed linear acceleration peak threshold in m/s^2.
 */
fun shakeThresholdForSensitivity(sensitivity: Float): Float {
    val clamped = sensitivity.coerceIn(0f, 1f)
    // Gentle (1.0) -> ~9.5 m/s^2, Default (0.5) -> ~13.75 m/s^2, Firm (0.0) -> ~18.0 m/s^2
    return 18.0f - (clamped * 8.5f)
}

fun shouldTriggerShake(
    linearAcceleration: Float,
    threshold: Float,
    nowMs: Long,
    lastTriggerMs: Long,
    cooldownMs: Long = SHAKE_COOLDOWN_MS
): Boolean {
    if (linearAcceleration < threshold) return false
    return (nowMs - lastTriggerMs) >= cooldownMs
}

@Composable
fun ObserveShakeToShuffle(
    enabled: Boolean,
    sensitivity: Float,
    onShake: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnShake by rememberUpdatedState(onShake)
    val currentSensitivity by rememberUpdatedState(sensitivity)

    DisposableEffect(context, lifecycleOwner, enabled) {
        if (!enabled) {
            return@DisposableEffect onDispose { }
        }

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sensorManager == null || accelerometer == null) {
            return@DisposableEffect onDispose { }
        }

        var lastTriggerMs = 0L
        var gravityInitialized = false
        val gravity = FloatArray(3)
        var registered = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                if (!gravityInitialized) {
                    gravity[0] = x
                    gravity[1] = y
                    gravity[2] = z
                    gravityInitialized = true
                    return
                }
                val alpha = 0.8f
                gravity[0] = alpha * gravity[0] + (1f - alpha) * x
                gravity[1] = alpha * gravity[1] + (1f - alpha) * y
                gravity[2] = alpha * gravity[2] + (1f - alpha) * z

                val linX = x - gravity[0]
                val linY = y - gravity[1]
                val linZ = z - gravity[2]
                val magnitude = sqrt(linX * linX + linY * linY + linZ * linZ)
                val threshold = shakeThresholdForSensitivity(currentSensitivity)
                val nowMs = System.currentTimeMillis()
                if (shouldTriggerShake(magnitude, threshold, nowMs, lastTriggerMs)) {
                    lastTriggerMs = nowMs
                    currentOnShake()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        fun register() {
            if (!registered) {
                gravityInitialized = false
                registered = sensorManager.registerListener(
                    listener,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_UI
                )
            }
        }

        fun unregister() {
            if (registered) {
                sensorManager.unregisterListener(listener)
                registered = false
            }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> register()
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> unregister()
                else -> Unit
            }
        }

        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            register()
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            unregister()
        }
    }
}

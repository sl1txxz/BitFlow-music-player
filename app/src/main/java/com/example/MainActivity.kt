package com.example

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.MusicViewModel
import com.example.ui.SonoraApp

class MainActivity : ComponentActivity() {

    private val musicViewModel: MusicViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val darkBarColor = 0xFF160D0C.toInt()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(darkBarColor),
            navigationBarStyle = SystemBarStyle.dark(darkBarColor)
        )
        configureHighRefreshRate()
        setContent {
            SonoraApp(viewModel = musicViewModel)
        }
    }

    override fun onResume() {
        super.onResume()
        musicViewModel.refreshPermissionState()
    }

    private fun configureHighRefreshRate() {
        runCatching {
            val activeDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager?.defaultDisplay
            }
            val currentMode = activeDisplay?.mode
            val supportedModes = activeDisplay?.supportedModes
            val highestMode = if (currentMode != null && supportedModes != null) {
                supportedModes
                    .filter {
                        it.physicalWidth == currentMode.physicalWidth &&
                            it.physicalHeight == currentMode.physicalHeight
                    }
                    .maxByOrNull { it.refreshRate }
                    ?: supportedModes.maxByOrNull { it.refreshRate }
            } else {
                null
            }

            window.attributes = window.attributes.apply {
                if (highestMode != null) {
                    preferredDisplayModeId = highestMode.modeId
                    preferredRefreshRate = highestMode.refreshRate.coerceAtLeast(120f)
                } else {
                    preferredRefreshRate = 120f
                }
            }
        }
    }
}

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
        setContent {
            SonoraApp(viewModel = musicViewModel)
        }
        window.decorView.post {
            if (!isDestroyed && !isFinishing) {
                configureHighRefreshRate()
            }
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
            } ?: return
            val currentMode = activeDisplay.mode ?: return
            val supportedModes = activeDisplay.supportedModes ?: return
            if (supportedModes.size <= 1) return

            val highestMode = supportedModes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate }
                ?: return

            if (highestMode.modeId == currentMode.modeId ||
                highestMode.refreshRate <= currentMode.refreshRate + 1f
            ) {
                return
            }

            val attrs = window.attributes
            if (attrs.preferredDisplayModeId != highestMode.modeId) {
                attrs.preferredDisplayModeId = highestMode.modeId
                attrs.preferredRefreshRate = highestMode.refreshRate
                window.attributes = attrs
            }
        }
    }
}

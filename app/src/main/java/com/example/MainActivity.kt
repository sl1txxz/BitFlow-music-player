package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.MusicViewModel
import com.example.ui.SonoraApp

class MainActivity : ComponentActivity() {

    private val musicViewModel: MusicViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SonoraApp(viewModel = musicViewModel)
        }
    }

    override fun onResume() {
        super.onResume()
        musicViewModel.refreshPermissionState()
    }
}

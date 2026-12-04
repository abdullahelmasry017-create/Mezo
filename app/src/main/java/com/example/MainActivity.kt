package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.FarqApp
import com.example.ui.theme.FarqTheme
import com.example.ui.viewmodel.FarqViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as FarqApplication
        setContent {
            val farqViewModel: FarqViewModel = viewModel(
                factory = FarqViewModel.Factory(app.repository),
            )
            val darkPref by farqViewModel.isDarkTheme.collectAsStateWithLifecycle()
            val effectiveDark = darkPref ?: isSystemInDarkTheme()

            FarqTheme(darkTheme = effectiveDark) {
                FarqApp(
                    viewModel = farqViewModel,
                    isDarkTheme = effectiveDark,
                )
            }
        }
    }
}

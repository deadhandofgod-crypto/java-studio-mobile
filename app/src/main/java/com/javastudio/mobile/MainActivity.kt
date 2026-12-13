package com.javastudio.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.javastudio.mobile.ui.JavaStudioApp
import com.javastudio.mobile.ui.theme.JavaStudioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as JavaStudioApplication
        setContent {
            val settings by app.settingsRepository.settings.collectAsState(initial = null)
            val current = settings ?: com.javastudio.mobile.data.settings.AppSettings()
            JavaStudioTheme(
                themeMode = current.themeMode,
                accent = current.accent,
            ) {
                remember { app }
                JavaStudioApp(application = app)
            }
        }
    }
}

package com.gulab.workerbook

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.gulab.workerbook.ui.WorkerBookApp
import com.gulab.workerbook.ui.theme.AppThemeStyle
import com.gulab.workerbook.ui.theme.GulabWorkerBookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences("sn_sharma_settings", Context.MODE_PRIVATE)
        val initialTheme = AppThemeStyle.fromId(prefs.getString("selected_theme", AppThemeStyle.NAVY.id))

        setContent {
            var currentTheme by remember { mutableStateOf(initialTheme) }
            GulabWorkerBookTheme(themeStyle = currentTheme) {
                WorkerBookApp(
                    currentTheme = currentTheme,
                    onSelectTheme = { style ->
                        currentTheme = style
                        prefs.edit().putString("selected_theme", style.id).apply()
                    }
                )
            }
        }
    }
}

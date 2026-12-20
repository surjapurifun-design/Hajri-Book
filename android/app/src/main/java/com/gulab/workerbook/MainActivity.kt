package com.gulab.workerbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.isSystemInDarkTheme
import com.gulab.workerbook.ui.WorkerBookApp
import com.gulab.workerbook.ui.theme.GulabWorkerBookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val systemDark = isSystemInDarkTheme()
            var useDarkTheme by rememberSaveable { mutableStateOf(systemDark) }
            GulabWorkerBookTheme(darkTheme = useDarkTheme) {
                WorkerBookApp(
                    isDarkTheme = useDarkTheme,
                    onToggleTheme = { useDarkTheme = !useDarkTheme }
                )
            }
        }
    }
}

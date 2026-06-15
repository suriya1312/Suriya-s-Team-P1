package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainAppScreen
import com.example.ui.ReminderViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var darkThemeEnabled by remember { mutableStateOf(false) } // False = light theme, True = dark theme

            MyApplicationTheme(darkTheme = darkThemeEnabled) {
                val viewModel: ReminderViewModel = viewModel()

                MainAppScreen(
                    viewModel = viewModel,
                    isDarkTheme = darkThemeEnabled,
                    onThemeToggle = { darkThemeEnabled = !darkThemeEnabled },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

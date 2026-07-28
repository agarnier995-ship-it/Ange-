package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.*
import com.example.ui.EduViewModel
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MainScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.EduGestionTheme

enum class AppScreen {
    SPLASH,
    LOGIN,
    MAIN
}

class MainActivity : ComponentActivity() {
    private val viewModel: EduViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()
            val selectedLanguage by viewModel.selectedLanguage.collectAsState()

            EduGestionTheme(darkTheme = isDarkTheme) {
                var currentScreen by remember { mutableStateOf(AppScreen.SPLASH) }

                when (currentScreen) {
                    AppScreen.SPLASH -> {
                        SplashScreen(
                            onContinueToLogin = {
                                currentScreen = AppScreen.LOGIN
                            }
                        )
                    }
                    AppScreen.LOGIN -> {
                        LoginScreen(
                            currentLanguage = selectedLanguage,
                            onLanguageChange = { viewModel.setLanguage(it) },
                            onLoginSuccess = { username, role ->
                                currentScreen = AppScreen.MAIN
                            }
                        )
                    }
                    AppScreen.MAIN -> {
                        MainScreen(
                            viewModel = viewModel,
                            onLogout = {
                                currentScreen = AppScreen.LOGIN
                            }
                        )
                    }
                }
            }
        }
    }
}


package com.passwordmanager

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.passwordmanager.presentation.navigation.NavHost
import com.passwordmanager.presentation.theme.AppTheme

@Composable
fun App() {
    val darkTheme = isSystemInDarkTheme()

    AppTheme(darkTheme = darkTheme) {
        NavHost()
    }
}

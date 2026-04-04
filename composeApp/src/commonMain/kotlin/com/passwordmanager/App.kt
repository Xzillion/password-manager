package com.passwordmanager

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.passwordmanager.presentation.navigation.NavHost
import com.passwordmanager.presentation.theme.AppTheme

@Composable
fun App() {
    val darkTheme = isSystemInDarkTheme()
    
    AppTheme(darkTheme = darkTheme) {
        NavHost()
    }
}

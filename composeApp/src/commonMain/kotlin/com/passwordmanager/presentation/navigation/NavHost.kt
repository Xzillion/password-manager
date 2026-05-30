@file:OptIn(ExperimentalMaterial3Api::class)

package com.passwordmanager.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.passwordmanager.domain.usecase.AuthenticateUseCase
import com.passwordmanager.platform.ScreenCaptureProtection
import com.passwordmanager.presentation.components.WindowSize
import com.passwordmanager.presentation.components.WindowSizeClass
import com.passwordmanager.presentation.screens.AppShell
import com.passwordmanager.presentation.screens.AuthScreen
import com.passwordmanager.presentation.theme.AppThemeColors
import org.koin.compose.koinInject

@Composable
fun NavHost(
    isDarkTheme: Boolean = true,
    autoLockMillis: Long = 60_000L,
    onThemeChange: (Boolean) -> Unit = {},
    onAutoLockChange: (Long) -> Unit = {}
) {
    val colors = AppThemeColors.current
    val authUseCase: AuthenticateUseCase = koinInject()
    val screenCaptureProtection: ScreenCaptureProtection = koinInject()
    val density = LocalDensity.current

    var isAuthenticated by remember { mutableStateOf(false) }
    var windowWidthDp by remember { mutableStateOf(800.dp) }

    val windowSize = remember(windowWidthDp) {
        val sizeClass = when {
            windowWidthDp < 600.dp -> WindowSizeClass.COMPACT
            windowWidthDp < 840.dp -> WindowSizeClass.MEDIUM
            else -> WindowSizeClass.EXPANDED
        }
        WindowSize(windowWidthDp, 0.dp, sizeClass)
    }

    // Screen capture protection
    LaunchedEffect(isAuthenticated) {
        if (isAuthenticated) {
            screenCaptureProtection.enableProtection()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            screenCaptureProtection.disableProtection()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .onSizeChanged { size ->
                windowWidthDp = with(density) { size.width.toDp() }
            }
    ) {
        if (!isAuthenticated) {
            AuthScreen(
                authUseCase = authUseCase,
                onAuthenticated = { isAuthenticated = true }
            )
        } else {
            AppShell(
                authUseCase = authUseCase,
                windowSize = windowSize,
                isDarkTheme = isDarkTheme,
                autoLockMillis = autoLockMillis,
                onThemeChange = onThemeChange,
                onAutoLockChange = onAutoLockChange,
                onLogout = { isAuthenticated = false },
                onLock = { isAuthenticated = false }
            )
        }
    }
}

package com.passwordmanager.platform

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat
import com.passwordmanager.presentation.theme.LocalAppSkin

@Composable
actual fun PlatformChromeEffect() {
    val view = LocalView.current
    val isDark = LocalAppSkin.current.skin.isDark
    if (!view.isInEditMode) {
        val activity = LocalContext.current as? Activity
        SideEffect {
            val window = activity?.window ?: return@SideEffect
            val insetsController = WindowInsetsControllerCompat(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }
}

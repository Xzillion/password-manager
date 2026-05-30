@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.passwordmanager.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.text.input.VisualTransformation
import kotlinx.cinterop.useContents
import platform.UIKit.UIApplication
import platform.UIKit.UIWindow

@Composable
actual fun Modifier.platformImePadding(): Modifier {
    return this
}

@Composable
actual fun platformPasswordVisualTransformation(): VisualTransformation {
    // iOS 上暂时禁用密码遮罩，避免崩溃
    return VisualTransformation.None
}

@Composable
actual fun Modifier.platformStatusBarPadding(): Modifier {
    val topInset = currentSafeAreaInsets()?.useContents { top } ?: 0.0
    return this.padding(top = topInset.toFloat().dp)
}

@Composable
actual fun Modifier.platformNavigationBarPadding(): Modifier {
    val bottomInset = currentSafeAreaInsets()?.useContents { bottom } ?: 0.0
    return this.padding(bottom = bottomInset.toFloat().dp)
}

private fun currentSafeAreaInsets() = currentKeyWindow()?.safeAreaInsets

private fun currentKeyWindow(): UIWindow? {
    return UIApplication.sharedApplication.windows
        .filterIsInstance<UIWindow>()
        .firstOrNull { it.isKeyWindow() }
}

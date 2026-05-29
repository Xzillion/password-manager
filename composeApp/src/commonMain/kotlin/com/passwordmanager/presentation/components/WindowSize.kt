package com.passwordmanager.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class WindowSizeClass {
    COMPACT,    // Mobile portrait: < 600dp
    MEDIUM,     // Tablet / Mobile landscape: 600-840dp
    EXPANDED    // Desktop: > 840dp
}

@Immutable
data class WindowSize(
    val width: Dp,
    val height: Dp,
    val sizeClass: WindowSizeClass
) {
    val isMobile: Boolean get() = sizeClass == WindowSizeClass.COMPACT
    val isDesktop: Boolean get() = sizeClass == WindowSizeClass.EXPANDED
    val isTablet: Boolean get() = sizeClass == WindowSizeClass.MEDIUM
}

@Composable
fun rememberWindowSize(): WindowSize {
    // Use a reasonable default for desktop/mobile detection
    // The actual window size will be set by the platform
    return remember { WindowSize(800.dp, 600.dp, WindowSizeClass.EXPANDED) }
}

@Composable
fun calculateWindowSize(width: Dp): WindowSize {
    val sizeClass = when {
        width < 600.dp -> WindowSizeClass.COMPACT
        width < 840.dp -> WindowSizeClass.MEDIUM
        else -> WindowSizeClass.EXPANDED
    }
    return WindowSize(width, 0.dp, sizeClass)
}

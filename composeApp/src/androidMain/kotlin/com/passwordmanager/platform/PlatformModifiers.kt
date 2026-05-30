package com.passwordmanager.platform

import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

@Composable
actual fun Modifier.platformImePadding(): Modifier {
    return this.imePadding()
}

@Composable
actual fun platformPasswordVisualTransformation(): VisualTransformation {
    return PasswordVisualTransformation()
}

@Composable
actual fun Modifier.platformStatusBarPadding(): Modifier {
    return this.statusBarsPadding()
}

@Composable
actual fun Modifier.platformNavigationBarPadding(): Modifier {
    return this.navigationBarsPadding()
}

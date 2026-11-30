package com.passwordmanager.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.DialogProperties

@Composable
internal expect fun PasswordQrScanner(
    modifier: Modifier,
    onCode: (String) -> Boolean,
    onError: (String) -> Unit
)

internal expect fun passwordQrDialogProperties(): DialogProperties

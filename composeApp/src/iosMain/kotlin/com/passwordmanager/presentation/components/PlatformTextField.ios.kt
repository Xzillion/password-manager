package com.passwordmanager.presentation.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.passwordmanager.presentation.theme.AppThemeColors

@Composable
actual fun PlatformTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    label: String?,
    placeholder: String,
    isError: Boolean,
    supportingText: String?,
    enabled: Boolean,
    singleLine: Boolean,
    visualTransformation: VisualTransformation
) {
    val colors = AppThemeColors.current

    TextField(
        value = value,
        onValueChange = onValueChange,
        label = label?.let { { Text(it) } },
        placeholder = { Text(placeholder, color = colors.fg3) },
        visualTransformation = visualTransformation,
        isError = isError,
        supportingText = supportingText?.let { { Text(it, color = colors.danger) } },
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = colors.accent,
            unfocusedIndicatorColor = colors.border,
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
            cursorColor = colors.accent,
            focusedTextColor = colors.fg,
            unfocusedTextColor = colors.fg,
            focusedLabelColor = colors.accent,
            unfocusedLabelColor = colors.fg3,
            errorIndicatorColor = colors.danger,
        ),
        modifier = modifier,
        enabled = enabled,
        singleLine = singleLine
    )
}

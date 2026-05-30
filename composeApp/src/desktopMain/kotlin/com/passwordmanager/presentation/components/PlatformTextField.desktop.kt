package com.passwordmanager.presentation.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = label?.let { { Text(it, color = colors.fg3) } },
        placeholder = { Text(placeholder, color = colors.fg3) },
        visualTransformation = visualTransformation,
        isError = isError,
        supportingText = supportingText?.let { { Text(it, color = colors.danger) } },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.accent,
            unfocusedBorderColor = colors.border,
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
            cursorColor = colors.accent,
            focusedTextColor = colors.fg,
            unfocusedTextColor = colors.fg,
        ),
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        enabled = enabled,
        singleLine = singleLine
    )
}

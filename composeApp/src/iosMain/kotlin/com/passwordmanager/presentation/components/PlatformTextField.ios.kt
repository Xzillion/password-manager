package com.passwordmanager.presentation.components

import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.VisualTransformation
import com.passwordmanager.presentation.theme.LocalAppSkin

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
    val skin = LocalAppSkin.current
    val colors = skin.colors
    val isAnimal = skin.effects.buttonStackShadow != null

    TextField(
        value = value,
        onValueChange = onValueChange,
        label = label?.let {
            { Text(it, color = if (isAnimal) colors.placeholder else colors.fg3) }
        },
        placeholder = {
            Text(placeholder, color = if (isAnimal) colors.placeholder else colors.fg3)
        },
        visualTransformation = visualTransformation,
        isError = isError,
        supportingText = supportingText?.let { { Text(it, color = colors.danger) } },
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = if (isAnimal) colors.focusRing else colors.accent,
            unfocusedIndicatorColor = if (isAnimal) Color.Transparent else colors.border,
            focusedContainerColor = if (isAnimal) colors.inputBg else colors.surface,
            unfocusedContainerColor = if (isAnimal) colors.inputBg else colors.surface,
            cursorColor = if (isAnimal) colors.focusRing else colors.accent,
            focusedTextColor = colors.fg,
            unfocusedTextColor = colors.fg,
            focusedLabelColor = if (isAnimal) colors.focusRing else colors.accent,
            unfocusedLabelColor = colors.placeholder,
            errorIndicatorColor = colors.danger,
        ),
        modifier = modifier,
        enabled = enabled,
        singleLine = singleLine
    )
}

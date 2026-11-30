package com.passwordmanager.presentation.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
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

    OutlinedTextField(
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
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = if (isAnimal) colors.focusRing else colors.accent,
            unfocusedBorderColor = if (isAnimal) Color.Transparent else colors.border,
            focusedContainerColor = if (isAnimal) colors.inputBg else colors.surface,
            unfocusedContainerColor = if (isAnimal) colors.inputBg else colors.surface,
            cursorColor = if (isAnimal) colors.focusRing else colors.accent,
            focusedTextColor = colors.fg,
            unfocusedTextColor = colors.fg,
        ),
        modifier = modifier,
        shape = if (isAnimal) skin.shapes.input else RoundedCornerShape(12.dp),
        enabled = enabled,
        singleLine = singleLine
    )
}

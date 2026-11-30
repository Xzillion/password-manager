package com.passwordmanager.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.passwordmanager.presentation.theme.AppThemeColors
import com.passwordmanager.presentation.theme.LocalAppSkin

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "搜索密码..."
) {
    val skin = LocalAppSkin.current
    val colors = skin.colors
    val isAnimal = skin.effects.buttonStackShadow != null

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(placeholder, color = if (isAnimal) colors.placeholder else colors.fg3)
        },
        leadingIcon = {
            Icon(
                AppIcons.Search,
                contentDescription = "搜索",
                tint = if (isAnimal) colors.placeholder else colors.fg3,
                modifier = Modifier.size(16.dp)
            )
        },
        modifier = modifier.fillMaxWidth(),
        shape = if (isAnimal) skin.shapes.input else androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = if (isAnimal) colors.focusRing else colors.accent,
            unfocusedBorderColor = if (isAnimal) Color.Transparent else colors.border,
            focusedContainerColor = if (isAnimal) colors.inputBg else colors.surface,
            unfocusedContainerColor = if (isAnimal) colors.inputBg else colors.surface,
            cursorColor = if (isAnimal) colors.focusRing else colors.accent,
            focusedTextColor = colors.fg,
            unfocusedTextColor = colors.fg,
        )
    )
}

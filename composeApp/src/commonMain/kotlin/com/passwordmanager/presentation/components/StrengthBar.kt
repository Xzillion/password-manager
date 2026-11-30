package com.passwordmanager.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.passwordmanager.presentation.theme.AppThemeColors
import com.passwordmanager.presentation.theme.LocalAppSkin

@Composable
fun StrengthBar(
    strength: Int, // 0-5
    modifier: Modifier = Modifier
) {
    val colors = AppThemeColors.current
    val isAnimal = LocalAppSkin.current.effects.buttonStackShadow != null
    val barShape = if (isAnimal) RoundedCornerShape(999.dp) else RoundedCornerShape(2.dp)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        repeat(5) { index ->
            val barColor = when {
                index >= strength -> colors.border
                strength <= 2 -> colors.danger
                strength <= 3 -> colors.warning
                else -> colors.accent
            }
            Box(
                modifier = Modifier
                    .width(18.dp)
                    .height(3.dp)
                    .clip(barShape)
                    .background(barColor)
            )
        }
    }
}

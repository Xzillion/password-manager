package com.passwordmanager.presentation.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.passwordmanager.presentation.theme.LocalAppSkin
import com.passwordmanager.presentation.theme.StackShadow
import com.passwordmanager.presentation.theme.animalStackShadow

enum class ButtonVariant {
    PRIMARY, SECONDARY, DANGER, GHOST
}

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.PRIMARY,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val skin = LocalAppSkin.current
    val colors = skin.colors
    val interactionSource = remember { MutableInteractionSource() }

    // 动森皮肤：primary 按钮为羊皮纸底 + 大地棕字 + 3D 堆叠阴影（游戏按键）
    val isAnimalPrimary = variant == ButtonVariant.PRIMARY && skin.effects.buttonStackShadow != null

    val bgColor: Color
    val textColor: Color
    if (isAnimalPrimary) {
        bgColor = if (enabled) colors.bgElevated else colors.border
        textColor = colors.fg
    } else {
        bgColor = when (variant) {
            ButtonVariant.PRIMARY -> if (enabled) colors.accent else colors.border
            ButtonVariant.SECONDARY -> colors.surface
            ButtonVariant.DANGER -> if (enabled) colors.danger else colors.border
            ButtonVariant.GHOST -> Color.Transparent
        }
        textColor = when (variant) {
            ButtonVariant.PRIMARY -> Color.White
            ButtonVariant.SECONDARY -> colors.fg2
            ButtonVariant.DANGER -> Color.White
            ButtonVariant.GHOST -> colors.fg2
        }
    }

    val stackShadow: StackShadow? = when (variant) {
        ButtonVariant.PRIMARY -> skin.effects.buttonStackShadow
        ButtonVariant.DANGER -> skin.effects.dangerStackShadow
        else -> null
    }

    val shape = skin.shapes.button

    Box(
        modifier = modifier
            .then(
                if (stackShadow != null && enabled) {
                    Modifier.animalStackShadow(shape, stackShadow, interactionSource)
                } else {
                    Modifier
                }
            )
            .defaultMinSize(minHeight = 40.dp)
            .clip(shape)
            .background(bgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
        }
    }
}

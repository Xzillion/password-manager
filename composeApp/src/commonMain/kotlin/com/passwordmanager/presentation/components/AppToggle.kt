package com.passwordmanager.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.passwordmanager.presentation.theme.AppColorScheme
import com.passwordmanager.presentation.theme.AppThemeColors
import com.passwordmanager.presentation.theme.LocalAppSkin

@Composable
fun AppToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val skin = LocalAppSkin.current
    if (skin.effects.buttonStackShadow != null) {
        AnimalToggle(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            colors = skin.colors
        )
    } else {
        ClassicToggle(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier
        )
    }
}

/** 经典开关：保持原有视觉。 */
@Composable
private fun ClassicToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier
) {
    val colors = AppThemeColors.current

    Box(
        modifier = modifier
            .width(48.dp)
            .height(28.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (checked) colors.accent else colors.borderStrong)
            .clickable { onCheckedChange(!checked) }
            .padding(3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

/** 动森开关：2.5dp 描边胶囊轨道 + 扁平圆手柄，颜色平滑过渡。 */
@Composable
private fun AnimalToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier,
    colors: AppColorScheme
) {
    val borderWidth = 2.5.dp
    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.switchTrackOn else colors.switchTrackOff
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) colors.switchBorderOn else colors.switchBorderOff
    )
    val thumbOffset by animateDpAsState(if (checked) 21.dp else 0.dp)

    Box(
        modifier = modifier
            .width(52.dp)
            .height(28.dp)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
            .border(borderWidth, borderColor, RoundedCornerShape(50))
            .clickable { onCheckedChange(!checked) }
            .padding(2.5.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(21.dp)
                .offset(x = thumbOffset)
                .clip(CircleShape)
                .background(colors.switchHandle)
                .border(borderWidth, borderColor, CircleShape)
        )
    }
}

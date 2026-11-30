package com.passwordmanager.presentation.theme.skins

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.dp
import com.passwordmanager.domain.model.ThemeSkin
import com.passwordmanager.presentation.theme.AppEffects
import com.passwordmanager.presentation.theme.AppMotion
import com.passwordmanager.presentation.theme.AppShapeSystem
import com.passwordmanager.presentation.theme.AppSkin
import com.passwordmanager.presentation.theme.DarkColors
import com.passwordmanager.presentation.theme.LightColors

// 经典皮肤：对齐改造前的视觉基准（零回归约束）。
private val ClassicShapes = AppShapeSystem(
    button = RoundedCornerShape(12.dp),
    input = RoundedCornerShape(12.dp),
    card = RoundedCornerShape(16.dp),
    dialog = RoundedCornerShape(20.dp),
    tag = RoundedCornerShape(999.dp),
    material = Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(20.dp),
        extraLarge = RoundedCornerShape(24.dp)
    )
)

private val ClassicMotion = AppMotion(
    normalMs = 220,
    slowMs = 300
)

object ClassicSkins {
    val light: AppSkin = AppSkin(
        skin = ThemeSkin.CLASSIC_LIGHT,
        colors = LightColors,
        shapes = ClassicShapes,
        effects = AppEffects(),
        motion = ClassicMotion
    )

    val dark: AppSkin = AppSkin(
        skin = ThemeSkin.CLASSIC_DARK,
        colors = DarkColors,
        shapes = ClassicShapes,
        effects = AppEffects(),
        motion = ClassicMotion
    )
}

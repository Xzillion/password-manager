package com.passwordmanager.presentation.theme

import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.CubicBezierEasing
import com.passwordmanager.domain.model.ThemeSkin
import com.passwordmanager.presentation.theme.skins.AnimalIslandSkin
import com.passwordmanager.presentation.theme.skins.ClassicSkins

/**
 * 皮肤 = 颜色 + 形状 + 字体 + 阴影/装饰效果 + 动效的完整集合。
 * 新增皮肤只需新增一个 Skin 定义并注册到 [appSkin]，组件零改动。
 */
@Immutable
data class AppShapeSystem(
    val button: Shape,
    val input: Shape,
    val card: Shape,
    val dialog: Shape,
    val tag: Shape,
    val material: Shapes
)

/** 游戏按键式 3D 堆叠阴影（仅 primary/danger 按钮、输入框使用）。 */
@Immutable
data class StackShadow(
    val color: Color,
    val restHeight: Dp,
    val hoverHeight: Dp,
    val pressedHeight: Dp,
    val hoverLift: Dp = (-1).dp,
    val pressSink: Dp = 2.dp
)

@Immutable
data class AppEffects(
    val buttonStackShadow: StackShadow? = null,
    val dangerStackShadow: StackShadow? = null,
    val inputStackShadow: StackShadow? = null
)

@Immutable
data class AppMotion(
    val easing: CubicBezierEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f),
    val fastMs: Int = 150,
    val normalMs: Int = 250,
    val slowMs: Int = 350
)

@Immutable
data class AppSkin(
    val skin: ThemeSkin,
    val colors: AppColorScheme,
    val shapes: AppShapeSystem,
    val effects: AppEffects = AppEffects(),
    val motion: AppMotion = AppMotion(),
    val fontFamily: FontFamily? = null
)

val LocalAppSkin = staticCompositionLocalOf { ClassicSkins.light }

/** 皮肤注册表：皮肤枚举到完整皮肤定义的唯一映射。 */
val ThemeSkin.appSkin: AppSkin
    get() = when (this) {
        ThemeSkin.CLASSIC_LIGHT -> ClassicSkins.light
        ThemeSkin.CLASSIC_DARK -> ClassicSkins.dark
        ThemeSkin.ANIMAL_ISLAND -> AnimalIslandSkin
    }

object AppSkins {
    val current: AppSkin
        @Composable
        get() = LocalAppSkin.current
}

/** 兼容转发：现有组件统一通过该入口消费颜色 token。 */
object AppThemeColors {
    val current: AppColorScheme
        @Composable
        get() = LocalAppSkin.current.colors
}

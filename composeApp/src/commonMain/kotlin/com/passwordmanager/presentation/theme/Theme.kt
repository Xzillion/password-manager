package com.passwordmanager.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.passwordmanager.domain.model.ThemeSkin
import com.passwordmanager.presentation.theme.skins.animalIslandFontFamily

// Design prototype color system - Green accent theme
@Immutable
data class AppColorScheme(
    // Backgrounds
    val bg: Color,
    val bgElevated: Color,
    val surface: Color,
    val surfaceHover: Color,
    val surfaceActive: Color,

    // Foregrounds / Text
    val fg: Color,
    val fg2: Color,
    val fg3: Color,

    // Borders
    val border: Color,
    val borderStrong: Color,

    // Accent (Green)
    val accent: Color,
    val accentHover: Color,
    val accentSubtle: Color,

    // Semantic colors
    val info: Color,
    val infoSubtle: Color,
    val danger: Color,
    val dangerSubtle: Color,
    val warning: Color,
    val warningSubtle: Color,

    // Category colors
    val catSocial: Color,
    val catFinance: Color,
    val catShopping: Color,
    val catEmail: Color,
    val catDev: Color,
    val catOther: Color,

    // Disabled / placeholder text
    val fg4: Color,

    // Input
    val inputBg: Color,
    val inputBgDisabled: Color,
    val placeholder: Color,
    val focusRing: Color,
    val focusGlow: Color,

    // Switch
    val switchTrackOff: Color,
    val switchTrackOn: Color,
    val switchBorderOff: Color,
    val switchBorderOn: Color,
    val switchHandle: Color,
)

val LightColors = AppColorScheme(
    bg = Color(0xFFF5F7FA),
    bgElevated = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    surfaceHover = Color(0xFFF0F2F5),
    surfaceActive = Color(0xFFE5E8EC),

    fg = Color(0xFF1A1D24),
    fg2 = Color(0xFF5A6170),
    fg3 = Color(0xFF8A8F9A),

    border = Color(0xFFDDE0E5),
    borderStrong = Color(0xFFC5C9D0),

    accent = Color(0xFF2DB87A),
    accentHover = Color(0xFF25A06A),
    accentSubtle = Color(0xFFE8F8F0),

    info = Color(0xFF3B82F6),
    infoSubtle = Color(0xFFEFF6FF),
    danger = Color(0xFFEF4444),
    dangerSubtle = Color(0xFFFEF2F2),
    warning = Color(0xFFF59E0B),
    warningSubtle = Color(0xFFFFFBEB),

    catSocial = Color(0xFFA855F7),
    catFinance = Color(0xFFF59E0B),
    catShopping = Color(0xFF22C55E),
    catEmail = Color(0xFF3B82F6),
    catDev = Color(0xFF2DB87A),
    catOther = Color(0xFF6B7280),

    fg4 = Color(0xFF8A8F9A),

    inputBg = Color(0xFFFFFFFF),
    inputBgDisabled = Color(0xFFF0F2F5),
    placeholder = Color(0xFF8A8F9A),
    focusRing = Color(0xFF2DB87A),
    focusGlow = Color.Transparent,

    switchTrackOff = Color(0xFFC5C9D0),
    switchTrackOn = Color(0xFF2DB87A),
    switchBorderOff = Color(0xFFC5C9D0),
    switchBorderOn = Color(0xFF2DB87A),
    switchHandle = Color.White,
)

val DarkColors = AppColorScheme(
    bg = Color(0xFF0A0C10),
    bgElevated = Color(0xFF131620),
    surface = Color(0xFF1A1D24),
    surfaceHover = Color(0xFF252830),
    surfaceActive = Color(0xFF2E3240),

    fg = Color(0xFFE8EAED),
    fg2 = Color(0xFF9CA3AF),
    fg3 = Color(0xFF6B7280),

    border = Color(0xFF2E3240),
    borderStrong = Color(0xFF3D4250),

    accent = Color(0xFF34D399),
    accentHover = Color(0xFF2ABF8A),
    accentSubtle = Color(0xFF0F2A1E),

    info = Color(0xFF60A5FA),
    infoSubtle = Color(0xFF1A2332),
    danger = Color(0xFFF87171),
    dangerSubtle = Color(0xFF2A1515),
    warning = Color(0xFFFBBF24),
    warningSubtle = Color(0xFF2A2210),

    catSocial = Color(0xFFA855F7),
    catFinance = Color(0xFFFBBF24),
    catShopping = Color(0xFF4ADE80),
    catEmail = Color(0xFF60A5FA),
    catDev = Color(0xFF34D399),
    catOther = Color(0xFF9CA3AF),

    fg4 = Color(0xFF6B7280),

    inputBg = Color(0xFF1A1D24),
    inputBgDisabled = Color(0xFF252830),
    placeholder = Color(0xFF6B7280),
    focusRing = Color(0xFF34D399),
    focusGlow = Color.Transparent,

    switchTrackOff = Color(0xFF3D4250),
    switchTrackOn = Color(0xFF34D399),
    switchBorderOff = Color(0xFF3D4250),
    switchBorderOn = Color(0xFF34D399),
    switchHandle = Color.White,
)

// Material3 color scheme mapping
private fun AppColorScheme.toMaterial3Light() = lightColorScheme(
    primary = accent,
    onPrimary = Color.White,
    primaryContainer = accentSubtle,
    onPrimaryContainer = accent,
    secondary = info,
    onSecondary = Color.White,
    background = bg,
    onBackground = fg,
    surface = surface,
    onSurface = fg,
    surfaceVariant = surfaceHover,
    onSurfaceVariant = fg2,
    error = danger,
    onError = Color.White,
    outline = border,
    outlineVariant = borderStrong,
)

private fun AppColorScheme.toMaterial3Dark() = darkColorScheme(
    primary = accent,
    onPrimary = Color.Black,
    primaryContainer = accentSubtle,
    onPrimaryContainer = accent,
    secondary = info,
    onSecondary = Color.Black,
    background = bg,
    onBackground = fg,
    surface = surface,
    onSurface = fg,
    surfaceVariant = surfaceHover,
    onSurfaceVariant = fg2,
    error = danger,
    onError = Color.Black,
    outline = border,
    outlineVariant = borderStrong,
)

private val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.03).sp
    ),
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.02).sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.04.sp
    )
)

object AppDimens {
    val sidebarWidth = 240.dp
    val bottomNavHeight = 68.dp
    val cardRadius = 16.dp
    val buttonRadius = 12.dp
    val iconSize = 18.dp
    val fabSize = 56.dp
}

@Composable
fun AppTheme(
    skin: ThemeSkin = ThemeSkin.CLASSIC_LIGHT,
    content: @Composable () -> Unit
) {
    val appSkin = skin.appSkin
    val colors = appSkin.colors
    val materialScheme = if (skin.isDark) colors.toMaterial3Dark() else colors.toMaterial3Light()
    val fontFamily: FontFamily? = when {
        appSkin.fontFamily != null -> appSkin.fontFamily
        skin == ThemeSkin.ANIMAL_ISLAND -> animalIslandFontFamily()
        else -> null
    }
    val typography = fontFamily?.let { AppTypography.withFontFamily(it) } ?: AppTypography

    CompositionLocalProvider(LocalAppSkin provides appSkin) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = typography,
            shapes = appSkin.shapes.material,
            content = content
        )
    }
}

private fun Typography.withFontFamily(family: FontFamily) = Typography(
    displayLarge = displayLarge.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family)
)

fun Long.toComposeColor(): Color = Color(this)

package com.passwordmanager.presentation.theme.skins

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.passwordmanager.domain.model.ThemeSkin
import com.passwordmanager.presentation.theme.AppColorScheme
import com.passwordmanager.presentation.theme.AppEffects
import com.passwordmanager.presentation.theme.AppMotion
import com.passwordmanager.presentation.theme.AppShapeSystem
import com.passwordmanager.presentation.theme.AppSkin
import com.passwordmanager.presentation.theme.StackShadow
import org.jetbrains.compose.resources.Font
import password_manager.composeapp.generated.resources.Res
import password_manager.composeapp.generated.resources.nunito_black
import password_manager.composeapp.generated.resources.nunito_bold
import password_manager.composeapp.generated.resources.nunito_regular
import password_manager.composeapp.generated.resources.nunito_semibold

// 动森皮肤：Animal Island UI 设计体系（完整 token 见
// .agents/knowledge/animal-island-design-tokens.md）。纯亮色羊皮纸设计。
val AnimalIslandColors = AppColorScheme(
    bg = Color(0xFFF8F8F0),
    bgElevated = Color(0xFFF7F3DF),
    surface = Color(0xFFF7F3DF),
    surfaceHover = Color(0xFFF0E8D8),
    surfaceActive = Color(0xFFE6F9F6),

    fg = Color(0xFF794F27),
    fg2 = Color(0xFF725D42),
    fg3 = Color(0xFF9F927D),
    fg4 = Color(0xFFC4B89E),

    border = Color(0xFFC4B89E),
    borderStrong = Color(0xFF9F927D),

    accent = Color(0xFF19C8B9),
    accentHover = Color(0xFF3DD4C6),
    accentSubtle = Color(0xFFE6F9F6),

    info = Color(0xFF889DF0),
    infoSubtle = Color(0xFFE6F0FF),
    danger = Color(0xFFE05A5A),
    dangerSubtle = Color(0xFFFBE0E0),
    warning = Color(0xFFF5C31C),
    warningSubtle = Color(0xFFFDF3C4),

    catSocial = Color(0xFFB77DEE),
    catFinance = Color(0xFFF7CD67),
    catShopping = Color(0xFF8AC68A),
    catEmail = Color(0xFF889DF0),
    catDev = Color(0xFF82D5BB),
    catOther = Color(0xFF9A835A),

    inputBg = Color(0xFFFFFBE7),
    inputBgDisabled = Color(0xFFECE8DC),
    placeholder = Color(0xFFC4B89E),
    focusRing = Color(0xFFFFCC00),
    focusGlow = Color(0x26FFCC00),
    switchTrackOff = Color(0xFFD4C9B4),
    switchTrackOn = Color(0xFF86D67A),
    switchBorderOff = Color(0xFFC4B89E),
    switchBorderOn = Color(0xFF6FBA2C),
    switchHandle = Color(0xFFF7F3DF)
)

/** Modal 有机 blob 形状：还原官方 SVG clip-path（归一化贝塞尔按 bounds 缩放）。 */
val AnimalBlobShape: Shape = object : Shape {
    private val segments: List<BlobSegment> by lazy { parseBlobPath(BLOB_PATH_DATA) }

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path()
        segments.forEach { segment ->
            when (segment) {
                is BlobSegment.MoveTo -> path.moveTo(
                    segment.x * size.width,
                    segment.y * size.height
                )
                is BlobSegment.LineTo -> path.lineTo(
                    segment.x * size.width,
                    segment.y * size.height
                )
                is BlobSegment.CurveTo -> path.cubicTo(
                    segment.c1x * size.width, segment.c1y * size.height,
                    segment.c2x * size.width, segment.c2y * size.height,
                    segment.x * size.width, segment.y * size.height
                )
            }
        }
        path.close()
        return Outline.Generic(path)
    }
}

private const val BLOB_PATH_DATA =
    "M0.501,0.005 L0.501,0.005 L0.523,0.005 L0.549,0.006 C0.704,0.01,0.796,0.017,0.825,0.027 " +
        "L0.827,0.028 C0.872,0.045,0.939,0.044,0.978,0.17 C1,0.254,1,0.365,0.99,0.505 " +
        "L0.988,0.513 C0.979,0.558,0.971,0.598,0.965,0.633 C0.956,0.689,0.979,0.77,0.964,0.865 " +
        "C0.953,0.928,0.921,0.966,0.869,0.979 C0.821,0.986,0.773,0.992,0.726,0.995 " +
        "L0.712,0.996 L0.694,0.997 C0.648,1,0.586,1,0.507,1 L0.501,1 L0.464,1 " +
        "C0.385,1,0.325,0.998,0.283,0.995 C0.234,0.992,0.184,0.987,0.133,0.979 " +
        "C0.081,0.966,0.05,0.928,0.039,0.865 C0.023,0.77,0.047,0.689,0.037,0.633 " +
        "C0.031,0.595,0.023,0.552,0.013,0.505 C-0.006,0.365,-0.002,0.254,0.024,0.17 " +
        "C0.064,0.045,0.13,0.045,0.174,0.028 L0.175,0.028 C0.204,0.017,0.303,0.009,0.474,0.005 L0.501,0.005"

private sealed interface BlobSegment {
    data class MoveTo(val x: Float, val y: Float) : BlobSegment
    data class LineTo(val x: Float, val y: Float) : BlobSegment
    data class CurveTo(
        val c1x: Float,
        val c1y: Float,
        val c2x: Float,
        val c2y: Float,
        val x: Float,
        val y: Float
    ) : BlobSegment
}

private fun parseBlobPath(data: String): List<BlobSegment> {
    val segments = mutableListOf<BlobSegment>()
    val commandRegex = Regex("([MLC])([^MLC]+)")
    for (match in commandRegex.findAll(data)) {
        val command = match.groupValues[1]
        val numbers = match.groupValues[2]
            .split(',')
            .mapNotNull { it.trim().toFloatOrNull() }
        when (command) {
            "M" -> if (numbers.size >= 2) {
                segments += BlobSegment.MoveTo(numbers[0], numbers[1])
            }
            "L" -> if (numbers.size >= 2) {
                segments += BlobSegment.LineTo(numbers[0], numbers[1])
            }
            "C" -> if (numbers.size >= 6) {
                segments += BlobSegment.CurveTo(
                    numbers[0], numbers[1],
                    numbers[2], numbers[3],
                    numbers[4], numbers[5]
                )
            }
        }
    }
    return segments
}

private val AnimalIslandShapes = AppShapeSystem(
    button = RoundedCornerShape(50),
    input = RoundedCornerShape(50),
    card = RoundedCornerShape(20.dp),
    dialog = AnimalBlobShape,
    tag = RoundedCornerShape(50),
    material = Shapes(
        extraSmall = RoundedCornerShape(50),
        small = RoundedCornerShape(50),
        medium = RoundedCornerShape(18.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(28.dp)
    )
)

private val AnimalIslandEffects = AppEffects(
    buttonStackShadow = StackShadow(
        color = Color(0xFFBDAEA0),
        restHeight = 5.dp,
        hoverHeight = 6.dp,
        pressedHeight = 1.dp
    ),
    dangerStackShadow = StackShadow(
        color = Color(0xFFC94444),
        restHeight = 5.dp,
        hoverHeight = 6.dp,
        pressedHeight = 1.dp
    ),
    inputStackShadow = StackShadow(
        color = Color(0xFFD4C9B4),
        restHeight = 3.dp,
        hoverHeight = 3.dp,
        pressedHeight = 3.dp
    )
)

val AnimalIslandSkin: AppSkin = AppSkin(
    skin = ThemeSkin.ANIMAL_ISLAND,
    colors = AnimalIslandColors,
    shapes = AnimalIslandShapes,
    effects = AnimalIslandEffects,
    motion = AppMotion()
)

/** Nunito 圆体（拉丁）+ Skia 按字形回退系统中文字体。需在 Composable 上下文调用。 */
@Composable
fun animalIslandFontFamily(): FontFamily = FontFamily(
    Font(Res.font.nunito_regular, FontWeight.Normal),
    Font(Res.font.nunito_semibold, FontWeight.SemiBold),
    Font(Res.font.nunito_bold, FontWeight.Bold),
    Font(Res.font.nunito_black, FontWeight.Black)
)

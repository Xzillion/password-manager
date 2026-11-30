package com.passwordmanager.presentation.theme

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 游戏按键式 3D 堆叠阴影：在控件下方绘制同形状实色偏移块，
 * 悬停抬升、按压下沉（高度随交互态动画变化）。
 * 仅动森皮肤的 primary/danger 按钮与输入框使用。
 */
fun Modifier.animalStackShadow(
    shape: Shape,
    shadow: StackShadow,
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true
): Modifier = composed {
    if (!enabled) {
        return@composed Modifier
    }
    val skin = LocalAppSkin.current
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val height by animateDpAsState(
        targetValue = when {
            pressed -> shadow.pressedHeight
            hovered -> shadow.hoverHeight
            else -> shadow.restHeight
        },
        animationSpec = tween(skin.motion.fastMs, easing = skin.motion.easing),
        label = "stackShadowHeight"
    )
    val offsetY by animateDpAsState(
        targetValue = when {
            pressed -> shadow.pressSink
            hovered -> shadow.hoverLift
            else -> 0.dp
        },
        animationSpec = tween(skin.motion.fastMs, easing = skin.motion.easing),
        label = "stackShadowOffset"
    )

    Modifier
        .graphicsLayer { translationY = offsetY.toPx() }
        .drawWithContent {
            val outline = shape.createOutline(size, layoutDirection, this)
            val shadowPath = Path().apply { addOutline(outline) }
            translate(0f, height.toPx()) {
                drawPath(shadowPath, shadow.color)
            }
            drawContent()
        }
}

/**
 * 双层错位波点墙纸（动森 Card pattern 变体）：
 * 大点 1.5dp/28dp 网格 + 小点 1dp/14dp 网格错位 7dp，叠在纯色底上。
 */
fun Modifier.animalPolkaDots(
    baseColor: Color,
    largeDotColor: Color,
    smallDotColor: Color,
    gridSize: Dp = 28.dp,
    smallGridSize: Dp = 14.dp
): Modifier = drawBehind {
    drawRect(baseColor)
    val largeRadius = 0.75.dp.toPx()
    val grid = gridSize.toPx()
    var y = grid / 2
    while (y < size.height + grid) {
        var x = grid / 2
        while (x < size.width + grid) {
            drawCircle(largeDotColor, largeRadius, Offset(x, y))
            x += grid
        }
        y += grid
    }
    val smallRadius = 0.5.dp.toPx()
    val smallGrid = smallGridSize.toPx()
    val offset = smallGrid / 2
    y = offset
    while (y < size.height + smallGrid) {
        var x = offset
        while (x < size.width + smallGrid) {
            drawCircle(smallDotColor, smallRadius, Offset(x, y))
            x += smallGrid
        }
        y += smallGrid
    }
}

/**
 * -45° 斜条纹填充（动森 Progress/Loading 效果）：
 * 两种同系色交替的斜条纹，可配合 offset 做滚动动画。
 */
fun DrawScope.drawAnimalStripes(
    colorA: Color,
    colorB: Color,
    stripeWidth: Dp = 10.dp,
    stripeOffset: Float = 0f
) {
    val w = stripeWidth.toPx()
    val h = size.height
    var pos = -h + (stripeOffset % (w * 2))
    var isA = false
    while (pos < size.width) {
        drawLine(
            color = if (isA) colorA else colorB,
            start = Offset(pos, 0f),
            end = Offset(pos + h, h),
            strokeWidth = w
        )
        pos += w
        isA = !isA
    }
}

package com.passwordmanager.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AnimatedDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    properties: DialogProperties = DialogProperties(),
    content: @Composable (dismiss: () -> Unit, finishWith: (() -> Unit) -> Unit) -> Unit
) {
    val scope = rememberCoroutineScope()
    var visible by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
    )

    LaunchedEffect(Unit) {
        visible = true
    }

    fun dismiss() {
        if (closing) return
        closing = true
        visible = false
        scope.launch {
            delay(180)
            onDismissRequest()
        }
    }

    fun finishWith(action: () -> Unit) {
        if (closing) return
        closing = true
        visible = false
        scope.launch {
            delay(180)
            action()
        }
    }

    Dialog(onDismissRequest = ::dismiss, properties = properties) {
        Box(
            modifier = modifier.graphicsLayer {
                alpha = progress
                val scale = 0.96f + progress * 0.04f
                scaleX = scale
                scaleY = scale
            }
        ) {
            content(::dismiss, ::finishWith)
        }
    }
}

@Composable
fun AnimatedBottomSheetDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    properties: DialogProperties = DialogProperties(),
    content: @Composable (dismiss: () -> Unit, finishWith: (() -> Unit) -> Unit) -> Unit
) {
    val scope = rememberCoroutineScope()
    var visible by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
    )

    LaunchedEffect(Unit) {
        visible = true
    }

    fun dismiss() {
        if (closing) return
        closing = true
        visible = false
        scope.launch {
            delay(220)
            onDismissRequest()
        }
    }

    fun finishWith(action: () -> Unit) {
        if (closing) return
        closing = true
        visible = false
        scope.launch {
            delay(220)
            action()
        }
    }

    Dialog(onDismissRequest = ::dismiss, properties = properties) {
        Box(
            modifier = modifier
                .alpha(progress)
                .offset { IntOffset(0, ((1f - progress) * 28f).roundToInt()) }
        ) {
            content(::dismiss, ::finishWith)
        }
    }
}

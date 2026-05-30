package com.passwordmanager.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import com.passwordmanager.platform.platformImePadding
import com.passwordmanager.platform.platformStatusBarPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.passwordmanager.domain.model.AuthState
import com.passwordmanager.domain.usecase.AuthenticateUseCase
import com.passwordmanager.presentation.components.AppIcons
import com.passwordmanager.presentation.theme.AppThemeColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    authUseCase: AuthenticateUseCase,
    onAuthenticated: () -> Unit
) {
    val colors = AppThemeColors.current
    var isError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var isFirstTime by remember { mutableStateOf(true) }
    var biometricAvailable by remember { mutableStateOf(false) }
    var biometricEnabled by remember { mutableStateOf(false) }
    var authMode by remember { mutableStateOf("pin") } // "fp" or "pin"
    var pinCode by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val canUseBiometric = !isFirstTime && biometricAvailable && biometricEnabled

    fun clearError() {
        isError = false
        errorMessage = ""
    }

    fun triggerBiometric() {
        if (!canUseBiometric || isLoading) return
        isLoading = true
        scope.launch {
            when (authUseCase.authenticateWithBiometric()) {
                is AuthState.Authenticated -> onAuthenticated()
                is AuthState.Failed -> {
                    isError = true
                    errorMessage = "指纹验证失败"
                    isLoading = false
                }
                else -> {
                    isError = true
                    errorMessage = "验证失败"
                    isLoading = false
                }
            }
        }
    }

    fun submitPin(pin: String) {
        if (isLoading) return
        isLoading = true
        scope.launch {
            try {
                when (authUseCase.authenticateWithPin(pin)) {
                    is AuthState.Authenticated -> onAuthenticated()
                    is AuthState.Failed -> {
                        isError = true
                        errorMessage = if (isFirstTime) "设置失败，请重试" else "PIN 码错误，请重试"
                        delay(600)
                        pinCode = ""
                    }
                    else -> {
                        isError = true
                        errorMessage = "验证失败"
                        delay(600)
                        pinCode = ""
                    }
                }
            } catch (e: Exception) {
                isError = true
                errorMessage = buildAuthErrorMessage(isFirstTime, e)
                delay(600)
                pinCode = ""
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        val firstTime = !authUseCase.hasPin()
        val available = authUseCase.isBiometricAvailable()
        val enabled = authUseCase.isBiometricEnabled()
        isFirstTime = firstTime
        biometricAvailable = available
        biometricEnabled = enabled

        if (available && enabled && !firstTime) {
            authMode = "fp"
            isLoading = true
            when (authUseCase.authenticateWithBiometric()) {
                is AuthState.Authenticated -> onAuthenticated()
                else -> isLoading = false
            }
        } else {
            authMode = "pin"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .platformImePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth(0.92f)
                .platformStatusBarPadding()
                .padding(horizontal = 16.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                AppIcons.Security,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Password Manager",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                color = colors.fg,
                maxLines = 1,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "安全 · 私密 · 跨平台",
                style = MaterialTheme.typography.bodySmall,
                color = colors.fg3,
                letterSpacing = MaterialTheme.typography.labelSmall.letterSpacing,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(44.dp))

            if (canUseBiometric) {
                AnimatedVisibility(
                    visible = authMode == "fp",
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "触摸传感器以解锁",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.fg2
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        FingerprintButton(
                            enabled = !isLoading,
                            onClick = {
                                clearError()
                                triggerBiometric()
                            }
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = authMode == "pin" || !canUseBiometric,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isFirstTime) {
                        Text(
                            text = "首次使用，请设置 6 位 PIN 码",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.fg2
                        )
                    } else {
                        Text(
                            text = "输入 PIN 码解锁",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.fg2
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    PinDots(
                        length = 6,
                        filled = pinCode.length,
                        isError = isError
                    )

                    Spacer(modifier = Modifier.height(30.dp))

                    PinPad(
                        canUseBiometric = canUseBiometric,
                        enabled = !isLoading,
                        onNumber = { number ->
                            if (pinCode.length >= 6 || isLoading) return@PinPad
                            clearError()
                            val next = pinCode + number.toString()
                            pinCode = next
                            if (next.length == 6) {
                                submitPin(next)
                            }
                        },
                        onDelete = {
                            if (isLoading) return@PinPad
                            clearError()
                            pinCode = pinCode.dropLast(1)
                        },
                        onBiometric = {
                            clearError()
                            authMode = "fp"
                            pinCode = ""
                            triggerBiometric()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (canUseBiometric) {
                Text(
                    text = if (authMode == "fp") "使用 PIN 码解锁" else "使用指纹解锁",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.fg3,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            authMode = if (authMode == "fp") "pin" else "fp"
                            pinCode = ""
                            clearError()
                        }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isError && errorMessage.isNotEmpty()) errorMessage else "",
                style = MaterialTheme.typography.bodySmall,
                color = colors.danger,
                minLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FingerprintButton(
    enabled: Boolean,
    onClick: () -> Unit
) {
    val colors = AppThemeColors.current
    val transition = rememberInfiniteTransition(label = "fingerprint-pulse")
    val pulseScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.32f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = Modifier.size(104.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .scale(pulseScale)
                .border(BorderStroke(1.5.dp, colors.accent.copy(alpha = pulseAlpha)), CircleShape)
        )
        Surface(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .clickable(
                    enabled = enabled,
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = onClick
                ),
            shape = CircleShape,
            color = colors.accentSubtle,
            border = BorderStroke(2.dp, colors.accent)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    AppIcons.Fingerprint,
                    contentDescription = "指纹解锁",
                    tint = colors.accent,
                    modifier = Modifier.size(42.dp)
                )
            }
        }
    }
}

@Composable
private fun PinDots(
    length: Int,
    filled: Int,
    isError: Boolean
) {
    val colors = AppThemeColors.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(length) { index ->
            val active = index < filled
            val targetColor = when {
                isError -> colors.danger
                active -> colors.accent
                else -> Color.Transparent
            }
            val targetBorder = when {
                isError -> colors.danger
                active -> colors.accent
                else -> colors.borderStrong
            }
            val dotColor by animateColorAsState(targetColor, label = "pinDotColor")
            val borderColor by animateColorAsState(targetBorder, label = "pinDotBorder")
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(dotColor)
                    .border(BorderStroke(2.dp, borderColor), CircleShape)
            )
        }
    }
}

@Composable
private fun PinPad(
    canUseBiometric: Boolean,
    enabled: Boolean,
    onNumber: (Int) -> Unit,
    onDelete: () -> Unit,
    onBiometric: () -> Unit
) {
    val keys = listOf(
        PinKey.Number(1), PinKey.Number(2), PinKey.Number(3),
        PinKey.Number(4), PinKey.Number(5), PinKey.Number(6),
        PinKey.Number(7), PinKey.Number(8), PinKey.Number(9),
        PinKey.Biometric, PinKey.Number(0), PinKey.Delete
    )
    Column(
        modifier = Modifier.widthIn(max = 300.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        keys.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { key ->
                    PinKeyButton(
                        key = key,
                        enabled = enabled && (key !is PinKey.Biometric || canUseBiometric),
                        visible = key !is PinKey.Biometric || canUseBiometric,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            when (key) {
                                is PinKey.Number -> onNumber(key.value)
                                PinKey.Delete -> onDelete()
                                PinKey.Biometric -> onBiometric()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PinKeyButton(
    key: PinKey,
    enabled: Boolean,
    visible: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = AppThemeColors.current
    val label = (key as? PinKey.Number)?.value?.toString()
    Surface(
        modifier = modifier
            .aspectRatio(1.25f)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                enabled = enabled && visible,
                onClick = onClick
            ),
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        border = if (visible) BorderStroke(1.dp, colors.border) else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            when (key) {
                is PinKey.Number -> Text(
                    text = label.orEmpty(),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.fg,
                    fontWeight = FontWeight.Medium
                )
                PinKey.Delete -> Icon(
                    AppIcons.Backspace,
                    contentDescription = "删除",
                    tint = colors.fg3,
                    modifier = Modifier.size(22.dp)
                )
                PinKey.Biometric -> if (visible) {
                    Icon(
                        AppIcons.Fingerprint,
                        contentDescription = "指纹解锁",
                        tint = colors.fg3,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

private sealed interface PinKey {
    data class Number(val value: Int) : PinKey
    data object Biometric : PinKey
    data object Delete : PinKey
}

private fun buildAuthErrorMessage(isFirstTime: Boolean, error: Exception): String {
    val detail = error.message
        ?.trim()
        ?.takeIf { it.isNotEmpty() && it != "null" }
        ?: error::class.simpleName
            ?.takeIf { it.isNotEmpty() && it != "Exception" }

    val fallback = if (isFirstTime) "设置密码失败，请重试" else "验证失败，请重试"
    return detail?.let { "$fallback：$it" } ?: fallback
}

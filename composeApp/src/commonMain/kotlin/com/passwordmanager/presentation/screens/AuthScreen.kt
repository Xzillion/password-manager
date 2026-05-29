package com.passwordmanager.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.passwordmanager.domain.model.AuthState
import com.passwordmanager.domain.usecase.AuthenticateUseCase
import com.passwordmanager.presentation.components.AppButton
import com.passwordmanager.presentation.components.AppIcons
import com.passwordmanager.presentation.components.ButtonVariant
import com.passwordmanager.presentation.theme.AppThemeColors
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    authUseCase: AuthenticateUseCase,
    onAuthenticated: () -> Unit
) {
    val colors = AppThemeColors.current
    var password by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var isFirstTime by remember { mutableStateOf(true) }
    var biometricAvailable by remember { mutableStateOf(false) }
    var biometricEnabled by remember { mutableStateOf(false) }
    var authMode by remember { mutableStateOf("fp") } // "fp" or "pin"
    var pinCode by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        isFirstTime = !authUseCase.hasPin()
        biometricAvailable = authUseCase.isBiometricAvailable()
        biometricEnabled = authUseCase.isBiometricEnabled()

        if (biometricAvailable && biometricEnabled && !isFirstTime) {
            isLoading = true
            val result = authUseCase.authenticateWithBiometric()
            when (result) {
                is AuthState.Authenticated -> onAuthenticated()
                else -> isLoading = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Logo
            Icon(
                AppIcons.Security,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(56.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Password Manager",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                color = colors.fg
            )

            Text(
                text = "安全 · 私密 · 跨平台",
                style = MaterialTheme.typography.bodySmall,
                color = colors.fg3
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Auth mode: Fingerprint
            AnimatedVisibility(
                visible = authMode == "fp" && !isFirstTime,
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

                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(colors.accentSubtle)
                            .clickable(enabled = !isLoading) {
                                isLoading = true
                                scope.launch {
                                    val result = authUseCase.authenticateWithBiometric()
                                    when (result) {
                                        is AuthState.Authenticated -> onAuthenticated()
                                        else -> {
                                            isError = true
                                            errorMessage = "指纹验证失败"
                                            isLoading = false
                                        }
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            AppIcons.Security,
                            contentDescription = "指纹解锁",
                            tint = colors.accent,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }

            // Auth mode: PIN
            AnimatedVisibility(
                visible = authMode == "pin" || isFirstTime,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isFirstTime) {
                        Text(
                            text = "首次使用，请设置您的主密码",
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

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            isError = false
                            errorMessage = ""
                        },
                        label = {
                            Text(
                                if (isFirstTime) "设置密码" else "主密码",
                                color = colors.fg3
                            )
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        isError = isError,
                        supportingText = if (isError) {
                            { Text(errorMessage, color = colors.danger) }
                        } else null,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accent,
                            unfocusedBorderColor = colors.border,
                            focusedContainerColor = colors.surface,
                            unfocusedContainerColor = colors.surface,
                            cursorColor = colors.accent,
                            focusedTextColor = colors.fg,
                            unfocusedTextColor = colors.fg,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isLoading,
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    AppButton(
                        text = if (isLoading) "验证中..."
                        else if (isFirstTime) "设置密码"
                        else "解锁",
                        onClick = {
                            if (password.isEmpty()) {
                                isError = true
                                errorMessage = "请输入密码"
                                return@AppButton
                            }
                            if (password.length < 4) {
                                isError = true
                                errorMessage = "密码至少需要4位"
                                return@AppButton
                            }
                            isLoading = true
                            scope.launch {
                                try {
                                    val result = authUseCase.authenticateWithPin(password)
                                    when (result) {
                                        is AuthState.Authenticated -> onAuthenticated()
                                        is AuthState.Failed -> {
                                            isError = true
                                            errorMessage = "密码错误，请重试"
                                            password = ""
                                        }
                                        else -> {
                                            isError = true
                                            errorMessage = "验证失败"
                                        }
                                    }
                                } catch (e: Exception) {
                                    isError = true
                                    errorMessage = "验证出错: ${e.message}"
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        enabled = !isLoading
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Switch auth mode
            if (!isFirstTime) {
                Text(
                    text = if (authMode == "fp") "使用 PIN 码解锁" else "使用指纹解锁",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.fg3,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            authMode = if (authMode == "fp") "pin" else "fp"
                            isError = false
                            errorMessage = ""
                        }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }

            // Error status
            if (isError && errorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.danger
                )
            }
        }
    }
}

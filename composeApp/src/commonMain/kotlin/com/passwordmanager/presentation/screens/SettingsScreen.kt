package com.passwordmanager.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.passwordmanager.domain.model.AuthState
import com.passwordmanager.domain.usecase.AuthenticateUseCase
import com.passwordmanager.presentation.components.AppButton
import com.passwordmanager.presentation.components.AppToggle
import com.passwordmanager.presentation.components.ButtonVariant
import com.passwordmanager.presentation.components.SettingsItem
import com.passwordmanager.presentation.components.SettingsItemWithButton
import com.passwordmanager.presentation.components.SettingsItemWithToggle
import com.passwordmanager.presentation.components.SettingsItemWithValue
import com.passwordmanager.presentation.components.SettingsSection
import com.passwordmanager.presentation.theme.AppThemeColors
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    authUseCase: AuthenticateUseCase,
    isDesktop: Boolean,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppThemeColors.current
    val scope = rememberCoroutineScope()
    var biometricEnabled by remember { mutableStateOf(false) }
    var biometricAvailable by remember { mutableStateOf(false) }
    var isDarkMode by remember { mutableStateOf(true) } // Default to dark

    LaunchedEffect(Unit) {
        biometricAvailable = authUseCase.isBiometricAvailable()
        biometricEnabled = authUseCase.isBiometricEnabled()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (isDesktop) 32.dp else 16.dp, vertical = 20.dp)
    ) {
        // Appearance
        SettingsSection(title = "外观") {
            SettingsItemWithToggle(
                title = "深色模式",
                description = "切换深色 / 浅色主题",
                checked = isDarkMode,
                onCheckedChange = { isDarkMode = it }
            )
        }

        // Login settings
        SettingsSection(title = "登录设置") {
            SettingsItemWithToggle(
                title = "生物识别解锁",
                description = "使用指纹或 Face ID 快速解锁应用",
                checked = biometricEnabled,
                onCheckedChange = { enabled ->
                    scope.launch {
                        if (enabled) {
                            val result = authUseCase.authenticateWithBiometric()
                            if (result is AuthState.Authenticated) {
                                authUseCase.setBiometricEnabled(true)
                                biometricEnabled = true
                            }
                        } else {
                            authUseCase.setBiometricEnabled(false)
                            biometricEnabled = false
                        }
                    }
                }
            )
            SettingsItem(
                title = "数字 PIN 码",
                description = "设置 6 位数字 PIN 码作为备用解锁方式",
                trailing = {
                    AppButton(
                        text = "修改",
                        onClick = { /* TODO: show change password dialog */ },
                        variant = ButtonVariant.SECONDARY,
                        modifier = Modifier.height(34.dp)
                    )
                }
            )
            SettingsItemWithValue(
                title = "自动锁定",
                value = "1 分钟"
            )
        }

        // Key management
        SettingsSection(title = "密钥管理") {
            SettingsItemWithValue(
                title = "当前加密密钥",
                value = "••••••••••••••••"
            )
            SettingsItemWithButton(
                title = "密钥轮换",
                description = "生成新密钥并重新加密所有数据",
                buttonText = "轮换密钥",
                onClick = { /* TODO: key rotation */ }
            )
        }

        // Data management
        SettingsSection(title = "数据管理") {
            SettingsItemWithButton(
                title = "导出密码",
                description = "将所有密码导出为加密文件",
                buttonText = "导出",
                onClick = { /* TODO: export */ }
            )
            SettingsItemWithButton(
                title = "一键销毁",
                description = "永久删除所有密码数据，此操作不可恢复",
                buttonText = "销毁",
                isDanger = true,
                onClick = { /* TODO: show confirm dialog */ }
            )
        }

        // About
        SettingsSection(title = "关于") {
            SettingsItemWithValue(title = "版本", value = "v1.0.0 (Build 247)")
            SettingsItemWithValue(title = "技术栈", value = "Kotlin Multiplatform")
            SettingsItem(
                title = "支持平台",
                trailing = {
                    Text(
                        text = "Android · iOS · Desktop",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.fg3
                    )
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Logout button
        AppButton(
            text = "退出登录",
            onClick = {
                scope.launch {
                    authUseCase.logout()
                    onLogout()
                }
            },
            variant = ButtonVariant.DANGER,
            modifier = Modifier.fillMaxWidth().height(44.dp)
        )

        Spacer(modifier = Modifier.height(40.dp))
    }
}

package com.passwordmanager.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.passwordmanager.domain.usecase.AuthenticateUseCase
import com.passwordmanager.platform.ClipboardManager
import com.passwordmanager.presentation.components.AppIcons
import com.passwordmanager.presentation.components.BottomNav
import com.passwordmanager.presentation.components.BottomNavItem
import com.passwordmanager.presentation.components.PasswordEditModal
import com.passwordmanager.presentation.components.Sidebar
import com.passwordmanager.presentation.components.SidebarNavItem
import com.passwordmanager.presentation.components.AppToast
import com.passwordmanager.presentation.components.WindowSize
import com.passwordmanager.presentation.theme.AppThemeColors
import org.koin.compose.koinInject

enum class MainTab(val label: String) {
    PASSWORDS("密码库"),
    GENERATOR("生成工具"),
    SETTINGS("设置")
}

@Composable
fun AppShell(
    authUseCase: AuthenticateUseCase,
    windowSize: WindowSize,
    isDarkTheme: Boolean = true,
    onThemeChange: (Boolean) -> Unit = {},
    onLogout: () -> Unit,
    onLock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppThemeColors.current
    val isDesktop = windowSize.isDesktop
    val clipboardManager: ClipboardManager = koinInject()

    var selectedTab by remember { mutableStateOf(MainTab.PASSWORDS) }
    var showPasswordEditModal by remember { mutableStateOf(false) }
    var selectedPasswordId by remember { mutableStateOf<String?>(null) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    fun showToast(message: String) {
        toastMessage = message
    }

    fun copyToClipboard(text: String, label: String) {
        clipboardManager.copyText(text)
        showToast("${label}已复制")
    }

    val sidebarItems = listOf(
        SidebarNavItem("passwords", "密码库", AppIcons.Key),
        SidebarNavItem("generator", "生成工具", AppIcons.Refresh),
        SidebarNavItem("settings", "设置", AppIcons.Settings),
    )

    val bottomNavItems = listOf(
        BottomNavItem("passwords", "密码库", AppIcons.Key),
        BottomNavItem("generator", "生成工具", AppIcons.Refresh),
        BottomNavItem("settings", "设置", AppIcons.Settings),
    )

    if (isDesktop) {
        // Desktop layout: Sidebar + Main content
        Row(modifier = modifier.fillMaxSize()) {
            Sidebar(
                items = sidebarItems,
                selectedId = selectedTab.name.lowercase(),
                onSelect = { id ->
                    selectedTab = when (id) {
                        "passwords" -> MainTab.PASSWORDS
                        "generator" -> MainTab.GENERATOR
                        "settings" -> MainTab.SETTINGS
                        else -> MainTab.PASSWORDS
                    }
                },
                onLock = onLock
            )

            // Main content
            Box(modifier = Modifier.weight(1f).fillMaxSize().background(colors.bg)) {
                when (selectedTab) {
                    MainTab.PASSWORDS -> PasswordListScreen(
                        isDesktop = true,
                        windowWidth = windowSize.width,
                        onAddPassword = {
                            selectedPasswordId = null
                            showPasswordEditModal = true
                        },
                        onPasswordClick = { id ->
                            selectedPasswordId = id
                            showPasswordEditModal = true
                        },
                        onCopyUsername = { username -> copyToClipboard(username, "用户名") },
                        onCopyPassword = { password -> copyToClipboard(password, "密码") }
                    )
                    MainTab.GENERATOR -> GeneratorScreen(
                        isDesktop = true,
                        onCopy = { text -> copyToClipboard(text, "内容") }
                    )
                    MainTab.SETTINGS -> SettingsScreen(
                        authUseCase = authUseCase,
                        isDesktop = true,
                        isDarkTheme = isDarkTheme,
                        onThemeChange = onThemeChange,
                        onLogout = onLogout
                    )
                }
            }
        }
    } else {
        // Mobile layout: Main content + Bottom nav
        Column(modifier = modifier.fillMaxSize().background(colors.bg)) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (selectedTab) {
                    MainTab.PASSWORDS -> PasswordListScreen(
                        isDesktop = false,
                        windowWidth = windowSize.width,
                        onAddPassword = {
                            selectedPasswordId = null
                            showPasswordEditModal = true
                        },
                        onPasswordClick = { id ->
                            selectedPasswordId = id
                            showPasswordEditModal = true
                        },
                        onCopyUsername = { username -> copyToClipboard(username, "用户名") },
                        onCopyPassword = { password -> copyToClipboard(password, "密码") }
                    )
                    MainTab.GENERATOR -> GeneratorScreen(
                        isDesktop = false,
                        onCopy = { text -> copyToClipboard(text, "内容") }
                    )
                    MainTab.SETTINGS -> SettingsScreen(
                        authUseCase = authUseCase,
                        isDesktop = false,
                        isDarkTheme = isDarkTheme,
                        onThemeChange = onThemeChange,
                        onLogout = onLogout
                    )
                }
            }

            BottomNav(
                items = bottomNavItems,
                selectedId = selectedTab.name.lowercase(),
                onSelect = { id ->
                    selectedTab = when (id) {
                        "passwords" -> MainTab.PASSWORDS
                        "generator" -> MainTab.GENERATOR
                        "settings" -> MainTab.SETTINGS
                        else -> MainTab.PASSWORDS
                    }
                }
            )
        }
    }

    // Password edit modal
    if (showPasswordEditModal) {
        PasswordEditModal(
            title = if (selectedPasswordId != null) "编辑密码" else "新增密码",
            isEditing = selectedPasswordId != null,
            onSave = { name, category, platform, url, username, password, notes ->
                // TODO: save to repository
                showPasswordEditModal = false
                selectedPasswordId = null
                showToast("密码已保存")
            },
            onDelete = {
                // TODO: delete from repository
                showPasswordEditModal = false
                selectedPasswordId = null
                showToast("密码已删除")
            },
            onDismiss = {
                showPasswordEditModal = false
                selectedPasswordId = null
            }
        )
    }

    // Toast
    toastMessage?.let { message ->
        AppToast(
            message = message,
            visible = true,
            onDismiss = { toastMessage = null }
        )
    }
}

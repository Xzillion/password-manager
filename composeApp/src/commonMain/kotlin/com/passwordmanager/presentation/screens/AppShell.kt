package com.passwordmanager.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.passwordmanager.domain.usecase.AuthenticateUseCase
import com.passwordmanager.presentation.components.AppFloatingActionButton
import com.passwordmanager.presentation.components.AppIcons
import com.passwordmanager.presentation.components.BottomNav
import com.passwordmanager.presentation.components.BottomNavItem
import com.passwordmanager.presentation.components.Sidebar
import com.passwordmanager.presentation.components.SidebarNavItem
import com.passwordmanager.presentation.components.WindowSize
import com.passwordmanager.presentation.components.WindowSizeClass
import com.passwordmanager.presentation.theme.AppThemeColors

enum class MainTab(val label: String) {
    PASSWORDS("密码库"),
    GENERATOR("生成工具"),
    SETTINGS("设置")
}

@Composable
fun AppShell(
    authUseCase: AuthenticateUseCase,
    windowSize: WindowSize,
    onLogout: () -> Unit,
    onLock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppThemeColors.current
    val isDesktop = windowSize.isDesktop
    var selectedTab by remember { mutableStateOf(MainTab.PASSWORDS) }
    var showPasswordEditModal by remember { mutableStateOf(false) }
    var selectedPasswordId by remember { mutableStateOf<String?>(null) }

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
                        onAddPassword = { showPasswordEditModal = true },
                        onPasswordClick = { id -> selectedPasswordId = id }
                    )
                    MainTab.GENERATOR -> GeneratorScreen(isDesktop = true)
                    MainTab.SETTINGS -> SettingsScreen(
                        authUseCase = authUseCase,
                        isDesktop = true,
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
                        onAddPassword = { showPasswordEditModal = true },
                        onPasswordClick = { id -> selectedPasswordId = id }
                    )
                    MainTab.GENERATOR -> GeneratorScreen(isDesktop = false)
                    MainTab.SETTINGS -> SettingsScreen(
                        authUseCase = authUseCase,
                        isDesktop = false,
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
        com.passwordmanager.presentation.components.PasswordEditModal(
            title = if (selectedPasswordId != null) "编辑密码" else "新增密码",
            isEditing = selectedPasswordId != null,
            onSave = { name, category, platform, url, username, password, notes ->
                // TODO: save to repository
                showPasswordEditModal = false
                selectedPasswordId = null
            },
            onDelete = {
                // TODO: delete from repository
                showPasswordEditModal = false
                selectedPasswordId = null
            },
            onDismiss = {
                showPasswordEditModal = false
                selectedPasswordId = null
            }
        )
    }
}

package com.passwordmanager.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.passwordmanager.domain.model.AuthState
import com.passwordmanager.domain.model.CategoryDefaults
import com.passwordmanager.domain.model.CategoryDefinition
import com.passwordmanager.domain.usecase.AuthenticateUseCase
import com.passwordmanager.presentation.components.AnimatedDialog
import com.passwordmanager.presentation.components.AppButton
import com.passwordmanager.presentation.components.ButtonVariant
import com.passwordmanager.presentation.components.ConfirmDialog
import com.passwordmanager.presentation.components.SettingsItem
import com.passwordmanager.presentation.components.SettingsItemWithButton
import com.passwordmanager.presentation.components.SettingsItemWithToggle
import com.passwordmanager.presentation.components.SettingsItemWithValue
import com.passwordmanager.presentation.components.SettingsSection
import com.passwordmanager.platform.platformPasswordVisualTransformation
import com.passwordmanager.presentation.theme.AppThemeColors
import com.passwordmanager.presentation.theme.toComposeColor
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    authUseCase: AuthenticateUseCase,
    isDesktop: Boolean,
    isDarkTheme: Boolean = true,
    autoLockMillis: Long = 60_000L,
    onThemeChange: (Boolean) -> Unit = {},
    onAutoLockChange: (Long) -> Unit = {},
    onMessage: (String) -> Unit = {},
    onChangePin: suspend (oldPin: String, newPin: String) -> Boolean = { _, _ -> false },
    onExportPasswords: suspend (backupPassword: String) -> String = { "" },
    onListBackups: () -> List<String> = { emptyList() },
    onImportBackup: suspend (filePath: String, backupPassword: String) -> String = { _, _ -> "" },
    onRotateKeys: suspend () -> Int = { 0 },
    onDestroyData: suspend () -> Int = { 0 },
    categories: List<CategoryDefinition> = CategoryDefaults.definitions,
    onAddCategory: suspend (name: String, icon: String) -> Unit = { _, _ -> },
    onUpdateCategory: suspend (id: String, name: String, icon: String) -> Unit = { _, _, _ -> },
    onDeleteCategory: suspend (id: String) -> Unit = {},
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppThemeColors.current
    val scope = rememberCoroutineScope()
    var biometricEnabled by remember { mutableStateOf(false) }
    var biometricAvailable by remember { mutableStateOf(false) }
    var showChangePinDialog by remember { mutableStateOf(false) }
    var showAutoLockDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showRotateConfirm by remember { mutableStateOf(false) }
    var showDestroyConfirm by remember { mutableStateOf(false) }
    var showCategoryManager by remember { mutableStateOf(false) }
    var showCategoryEditor by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryDefinition?>(null) }
    var deletingCategory by remember { mutableStateOf<CategoryDefinition?>(null) }

    LaunchedEffect(Unit) {
        biometricAvailable = authUseCase.isBiometricAvailable()
        biometricEnabled = authUseCase.isBiometricEnabled()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(
            start = if (isDesktop) 32.dp else 16.dp,
            top = 20.dp,
            end = if (isDesktop) 32.dp else 16.dp,
            bottom = if (isDesktop) 32.dp else 96.dp
        )
    ) {
        // Appearance
        item {
            SettingsSection(title = "外观") {
                SettingsItemWithToggle(
                    title = "深色模式",
                    description = "切换深色 / 浅色主题",
                    checked = isDarkTheme,
                    onCheckedChange = { onThemeChange(it) }
                )
            }
        }

        // Login settings
        item {
            SettingsSection(title = "登录设置") {
                SettingsItemWithToggle(
                    title = "生物识别解锁",
                    description = "使用指纹或 Face ID 快速解锁应用",
                    checked = biometricEnabled,
                    onCheckedChange = { enabled ->
                        scope.launch {
                            if (enabled) {
                                if (!biometricAvailable) {
                                    onMessage("当前设备不支持生物识别")
                                } else {
                                    val result = authUseCase.authenticateWithBiometric()
                                    if (result is AuthState.Authenticated) {
                                        authUseCase.setBiometricEnabled(true)
                                        biometricEnabled = true
                                        onMessage("生物识别已开启")
                                    } else {
                                        onMessage("生物识别验证未通过")
                                    }
                                }
                            } else {
                                authUseCase.setBiometricEnabled(false)
                                biometricEnabled = false
                                onMessage("生物识别已关闭")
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
                            onClick = { showChangePinDialog = true },
                            variant = ButtonVariant.SECONDARY,
                            modifier = Modifier.height(34.dp)
                        )
                    }
                )
                SettingsItemWithValue(
                    title = "自动锁定",
                    value = autoLockLabel(autoLockMillis),
                    onClick = { showAutoLockDialog = true }
                )
            }
        }

        item {
            SettingsSection(title = "分类管理") {
                SettingsItemWithButton(
                    title = "密码分类",
                    description = "新增、重命名或删除密码分类",
                    buttonText = "管理",
                    onClick = { showCategoryManager = true }
                )
            }
        }

        // Key management
        item {
            SettingsSection(title = "密钥管理") {
                SettingsItemWithValue(
                    title = "当前加密密钥",
                    value = "••••••••••••••••"
                )
                SettingsItemWithButton(
                    title = "密钥轮换",
                    description = "生成新密钥并重新加密所有数据",
                    buttonText = "轮换密钥",
                    onClick = { showRotateConfirm = true }
                )
            }
        }

        // Data management
        item {
            SettingsSection(title = "数据管理") {
                SettingsItemWithButton(
                    title = "导出密码",
                    description = "将所有密码导出为加密文件",
                    buttonText = "导出",
                    onClick = { showExportDialog = true }
                )
                SettingsItemWithButton(
                    title = "导入密码",
                    description = "从加密备份文件恢复密码",
                    buttonText = "导入",
                    onClick = { showImportDialog = true }
                )
                SettingsItemWithButton(
                    title = "一键销毁",
                    description = "永久删除所有密码数据，此操作不可恢复",
                    buttonText = "销毁",
                    isDanger = true,
                    onClick = { showDestroyConfirm = true }
                )
            }
        }

        item {
            SettingsSection(title = "账户") {
                SettingsItemWithButton(
                    title = "退出登录",
                    description = "返回主密码解锁页面",
                    buttonText = "退出",
                    isDanger = true,
                    onClick = {
                        scope.launch {
                            authUseCase.logout()
                            onLogout()
                        }
                    }
                )
            }
        }

        // About
        item {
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
        }
    }

    if (showChangePinDialog) {
        ChangePinDialog(
            onDismiss = { showChangePinDialog = false },
            onConfirm = { oldPin, newPin ->
                scope.launch {
                    val success = onChangePin(oldPin, newPin)
                    if (success) {
                        showChangePinDialog = false
                        onMessage("PIN 码已修改")
                    } else {
                        onMessage("原 PIN 码不正确")
                    }
                }
            },
            onMessage = onMessage
        )
    }

    if (showAutoLockDialog) {
        AutoLockPickerDialog(
            selectedMillis = autoLockMillis,
            onDismiss = { showAutoLockDialog = false },
            onConfirm = { millis ->
                onAutoLockChange(millis)
                showAutoLockDialog = false
                onMessage("自动锁定时间已更新")
            },
            onMessage = onMessage
        )
    }

    if (showExportDialog) {
        ExportPasswordDialog(
            onDismiss = { showExportDialog = false },
            onConfirm = { backupPassword ->
                scope.launch {
                    val message = onExportPasswords(backupPassword)
                    showExportDialog = false
                    onMessage(message.ifBlank { "导出完成" })
                }
            },
            onMessage = onMessage
        )
    }

    if (showImportDialog) {
        ImportPasswordDialog(
            backups = onListBackups(),
            onDismiss = { showImportDialog = false },
            onConfirm = { filePath, backupPassword ->
                scope.launch {
                    val message = onImportBackup(filePath, backupPassword)
                    showImportDialog = false
                    onMessage(message.ifBlank { "导入完成" })
                }
            },
            onMessage = onMessage
        )
    }

    if (showRotateConfirm) {
        ConfirmDialog(
            title = "轮换密钥",
            message = "将重新加密所有已保存密码。轮换期间请不要关闭应用。",
            confirmText = "开始轮换",
            onConfirm = {
                showRotateConfirm = false
                scope.launch {
                    runCatching { onRotateKeys() }
                        .onSuccess { count -> onMessage("密钥轮换完成，已处理 $count 条密码") }
                        .onFailure { error -> onMessage(error.message ?: "密钥轮换失败") }
                }
            },
            onDismiss = { showRotateConfirm = false }
        )
    }

    if (showDestroyConfirm) {
        ConfirmDialog(
            title = "一键销毁",
            message = "将永久删除所有密码数据，此操作不可恢复。",
            confirmText = "确认销毁",
            isDanger = true,
            onConfirm = {
                showDestroyConfirm = false
                scope.launch {
                    val count = onDestroyData()
                    onMessage("已销毁 $count 条密码")
                }
            },
            onDismiss = { showDestroyConfirm = false }
        )
    }

    if (showCategoryManager) {
        CategoryManagerDialog(
            categories = categories,
            onAdd = {
                editingCategory = null
                showCategoryEditor = true
            },
            onEdit = {
                editingCategory = it
                showCategoryEditor = true
            },
            onDelete = { deletingCategory = it },
            onDismiss = { showCategoryManager = false }
        )
    }

    if (showCategoryEditor) {
        val category = editingCategory
        CategoryEditDialog(
            title = if (category == null) "新增分类" else "编辑分类",
            initialName = category?.name.orEmpty(),
            initialIcon = category?.icon ?: "🏷",
            onDismiss = { showCategoryEditor = false },
            onConfirm = { name, icon ->
                scope.launch {
                    if (category == null) {
                        onAddCategory(name, icon)
                        onMessage("分类已新增")
                    } else {
                        onUpdateCategory(category.id, name, icon)
                        onMessage("分类已更新")
                    }
                    showCategoryEditor = false
                }
            },
            onMessage = onMessage
        )
    }

    deletingCategory?.let { category ->
        ConfirmDialog(
            title = "删除分类",
            message = "确认删除「${category.name}」？该分类下的密码会移动到「其他」。",
            confirmText = "删除",
            isDanger = true,
            onConfirm = {
                scope.launch {
                    onDeleteCategory(category.id)
                    deletingCategory = null
                    onMessage("分类已删除")
                }
            },
            onDismiss = { deletingCategory = null }
        )
    }
}

@Composable
private fun CategoryManagerDialog(
    categories: List<CategoryDefinition>,
    onAdd: () -> Unit,
    onEdit: (CategoryDefinition) -> Unit,
    onDelete: (CategoryDefinition) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AppThemeColors.current
    val normalized = remember(categories) { CategoryDefaults.normalize(categories) }

    AnimatedDialog(onDismissRequest = onDismiss) { dismiss, _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.bgElevated)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "分类管理",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.fg,
                    modifier = Modifier.weight(1f)
                )
                AppButton(
                    text = "新增",
                    onClick = onAdd,
                    modifier = Modifier.height(34.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                normalized.forEach { category ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surface)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(category.colorHex.toComposeColor()),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(category.icon, color = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.fg
                            )
                            Text(
                                text = if (category.builtIn) "内置分类" else "自定义分类",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.fg3
                            )
                        }
                        AppButton(
                            text = "编辑",
                            onClick = { onEdit(category) },
                            variant = ButtonVariant.SECONDARY,
                            modifier = Modifier.height(32.dp)
                        )
                        AppButton(
                            text = "删除",
                            onClick = { onDelete(category) },
                            variant = ButtonVariant.GHOST,
                            enabled = category.id != CategoryDefaults.OTHER_ID,
                            modifier = Modifier.height(32.dp)
                        )
                    }
                }
            }

            AppButton(
                text = "完成",
                onClick = dismiss,
                variant = ButtonVariant.SECONDARY,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CategoryEditDialog(
    title: String,
    initialName: String,
    initialIcon: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, icon: String) -> Unit,
    onMessage: (String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var icon by remember(initialIcon) { mutableStateOf(initialIcon) }

    SettingsInputDialog(
        title = title,
        confirmText = "保存",
        onDismiss = onDismiss,
        onConfirm = {
            if (name.isBlank()) {
                onMessage("分类名称不能为空")
            } else {
                onConfirm(name.trim(), icon.trim().ifBlank { "🏷" })
            }
        }
    ) {
        DialogTextField(label = "分类名称", value = name, onValueChange = { name = it })
        DialogTextField(label = "图标", value = icon, onValueChange = { icon = it.take(2) })
    }
}

@Composable
private fun ChangePinDialog(
    onDismiss: () -> Unit,
    onConfirm: (oldPin: String, newPin: String) -> Unit,
    onMessage: (String) -> Unit
) {
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }

    SettingsInputDialog(
        title = "修改 PIN 码",
        confirmText = "保存",
        onDismiss = onDismiss,
        onConfirm = {
            when {
                oldPin.length != 6 || !oldPin.all { it.isDigit() } -> onMessage("请输入 6 位原 PIN")
                newPin.length != 6 || !newPin.all { it.isDigit() } -> onMessage("新 PIN 必须为 6 位数字")
                newPin != confirmPin -> onMessage("两次输入的新 PIN 不一致")
                else -> onConfirm(oldPin, newPin)
            }
        }
    ) {
        DialogPasswordField(label = "原 PIN", value = oldPin, onValueChange = { oldPin = it.take(6) })
        DialogPasswordField(label = "新 PIN", value = newPin, onValueChange = { newPin = it.take(6) })
        DialogPasswordField(label = "确认新 PIN", value = confirmPin, onValueChange = { confirmPin = it.take(6) })
    }
}

@Composable
private fun AutoLockPickerDialog(
    selectedMillis: Long,
    onDismiss: () -> Unit,
    onConfirm: (millis: Long) -> Unit,
    onMessage: (String) -> Unit
) {
    val colors = AppThemeColors.current
    val presets = remember {
        listOf(
            AutoLockOption("5 分钟", 5 * 60_000L),
            AutoLockOption("10 分钟", 10 * 60_000L),
            AutoLockOption("30 分钟", 30 * 60_000L)
        )
    }
    var customMinutes by remember(selectedMillis) {
        val presetValues = presets.map { it.millis }.toSet()
        mutableStateOf(if (selectedMillis in presetValues) "" else (selectedMillis / 60_000L).toString())
    }

    SettingsInputDialog(
        title = "自动锁定",
        confirmText = "保存自定义时长",
        onDismiss = onDismiss,
        onConfirm = {
            val minutes = customMinutes.toLongOrNull()
            when {
                customMinutes.isBlank() -> onMessage("请输入自定义分钟数，或选择上方预设")
                minutes == null || minutes <= 0L -> onMessage("请输入有效的分钟数")
                minutes > 24 * 60 -> onMessage("自动锁定最长支持 24 小时")
                else -> onConfirm(minutes * 60_000L)
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.forEach { option ->
                val selected = selectedMillis == option.millis
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) colors.accentSubtle else colors.surface)
                        .clickable { onConfirm(option.millis) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = colors.fg,
                        modifier = Modifier.weight(1f)
                    )
                    if (selected) {
                        Text("当前", style = MaterialTheme.typography.labelSmall, color = colors.accent)
                    }
                }
            }
        }
        DialogTextField(
            label = "自定义时长（分钟）",
            value = customMinutes,
            onValueChange = { input ->
                customMinutes = input.filter { it.isDigit() }.take(4)
            }
        )
        Text(
            text = "超过该时长没有任何应用内点击、拖动或滚动操作后，将自动回到解锁页。",
            style = MaterialTheme.typography.labelSmall,
            color = colors.fg3
        )
    }
}

@Composable
private fun ExportPasswordDialog(
    onDismiss: () -> Unit,
    onConfirm: (backupPassword: String) -> Unit,
    onMessage: (String) -> Unit
) {
    var backupPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    SettingsInputDialog(
        title = "导出密码",
        confirmText = "导出",
        onDismiss = onDismiss,
        onConfirm = {
            when {
                backupPassword.length < 8 -> onMessage("备份密码至少 8 位")
                backupPassword != confirmPassword -> onMessage("两次输入的备份密码不一致")
                else -> onConfirm(backupPassword)
            }
        }
    ) {
        DialogPasswordField(label = "备份密码", value = backupPassword, onValueChange = { backupPassword = it })
        DialogPasswordField(label = "确认备份密码", value = confirmPassword, onValueChange = { confirmPassword = it })
    }
}

@Composable
private fun ImportPasswordDialog(
    backups: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (filePath: String, backupPassword: String) -> Unit,
    onMessage: (String) -> Unit
) {
    val colors = AppThemeColors.current
    var selectedBackup by remember(backups) { mutableStateOf(backups.firstOrNull()) }
    var backupPassword by remember { mutableStateOf("") }

    AnimatedDialog(onDismissRequest = onDismiss) { dismiss, _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.bgElevated)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "导入密码",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.fg
            )

            if (backups.isEmpty()) {
                Text(
                    text = "暂无可导入的备份文件。请先导出备份，或将 .enc 备份文件放入应用备份目录。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.fg3
                )
            } else {
                Text(
                    text = "选择备份文件",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.fg2
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    backups.forEach { path ->
                        val selected = path == selectedBackup
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) colors.accentSubtle else colors.surface)
                                .clickable { selectedBackup = path }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = path.substringAfterLast('/'),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = colors.fg
                                )
                                Text(
                                    text = path,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.fg3
                                )
                            }
                            if (selected) {
                                Text("已选", style = MaterialTheme.typography.labelSmall, color = colors.accent)
                            }
                        }
                    }
                }

                DialogPasswordField(
                    label = "备份密码",
                    value = backupPassword,
                    onValueChange = { backupPassword = it }
                )
                Text(
                    text = "导入会合并备份中的密码，遇到相同 ID 会覆盖现有记录。",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.fg3
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            AppButton(
                text = "导入",
                onClick = {
                    val target = selectedBackup
                    when {
                        target == null -> onMessage("请选择备份文件")
                        backupPassword.length < 8 -> onMessage("备份密码至少 8 位")
                        else -> onConfirm(target, backupPassword)
                    }
                },
                enabled = backups.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            )
            AppButton(
                text = "取消",
                onClick = dismiss,
                variant = ButtonVariant.SECONDARY,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private data class AutoLockOption(
    val label: String,
    val millis: Long
)

private fun autoLockLabel(millis: Long): String {
    val minutes = millis / 60_000L
    return when {
        minutes <= 0L -> "关闭"
        minutes < 60L -> "${minutes} 分钟"
        minutes % 60L == 0L -> "${minutes / 60L} 小时"
        else -> "${minutes} 分钟"
    }
}

@Composable
private fun SettingsInputDialog(
    title: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    content: @Composable () -> Unit
) {
    val colors = AppThemeColors.current

    AnimatedDialog(onDismissRequest = onDismiss) { dismiss, _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.bgElevated)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.fg
            )
            content()
            Spacer(modifier = Modifier.height(4.dp))
            AppButton(
                text = confirmText,
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth()
            )
            AppButton(
                text = "取消",
                onClick = dismiss,
                variant = ButtonVariant.SECONDARY,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DialogPasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    val colors = AppThemeColors.current

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = platformPasswordVisualTransformation().takeIf { value.isNotEmpty() }
            ?: VisualTransformation.None,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.accent,
            unfocusedBorderColor = colors.border,
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
            focusedTextColor = colors.fg,
            unfocusedTextColor = colors.fg,
            focusedLabelColor = colors.accent,
            unfocusedLabelColor = colors.fg3
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun DialogTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    val colors = AppThemeColors.current

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.accent,
            unfocusedBorderColor = colors.border,
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
            focusedTextColor = colors.fg,
            unfocusedTextColor = colors.fg,
            focusedLabelColor = colors.accent,
            unfocusedLabelColor = colors.fg3
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

package com.passwordmanager.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.passwordmanager.domain.model.Category
import com.passwordmanager.presentation.theme.AppThemeColors
import com.passwordmanager.presentation.theme.color
import com.passwordmanager.presentation.theme.icon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordEditModal(
    title: String,
    initialName: String = "",
    initialCategory: Category = Category.OTHER,
    initialPlatform: String = "",
    initialUrl: String = "",
    initialUsername: String = "",
    initialPassword: String = "",
    initialNotes: String = "",
    isEditing: Boolean = false,
    onSave: (name: String, category: Category, platform: String, url: String, username: String, password: String, notes: String) -> Unit,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val colors = AppThemeColors.current
    var name by remember { mutableStateOf(initialName) }
    var category by remember { mutableStateOf(initialCategory) }
    var platform by remember { mutableStateOf(initialPlatform) }
    var url by remember { mutableStateOf(initialUrl) }
    var username by remember { mutableStateOf(initialUsername) }
    var password by remember { mutableStateOf(initialPassword) }
    var notes by remember { mutableStateOf(initialNotes) }
    var passwordVisible by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(colors.bgElevated)
                .imePadding()
        ) {
            Column {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.fg
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            AppIcons.ArrowBack,
                            contentDescription = "关闭",
                            tint = colors.fg2
                        )
                    }
                }

                // Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Name & Category row
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AppTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = "名称",
                            placeholder = "如：Google",
                            modifier = Modifier.weight(1f)
                        )
                        CategoryDropdown(
                            selected = category,
                            onSelect = { category = it },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Platform & URL row
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AppTextField(
                            value = platform,
                            onValueChange = { platform = it },
                            label = "平台",
                            placeholder = "如：Gmail",
                            modifier = Modifier.weight(1f)
                        )
                        AppTextField(
                            value = url,
                            onValueChange = { url = it },
                            label = "网址",
                            placeholder = "accounts.google.com",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Username
                    AppTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = "用户名 / 邮箱",
                        placeholder = "输入用户名或邮箱",
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Password
                    Column {
                        Text(
                            text = "密码",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.fg2,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Box {
                            AppTextField(
                                value = password,
                                onValueChange = { password = it },
                                placeholder = "输入密码",
                                isPassword = true,
                                passwordVisible = passwordVisible,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = { passwordVisible = !passwordVisible },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(
                                        if (passwordVisible) AppIcons.VisibilityOff else AppIcons.Visibility,
                                        contentDescription = "切换可见性",
                                        tint = colors.fg3,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        password = generateRandomPassword()
                                    },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(
                                        AppIcons.Refresh,
                                        contentDescription = "随机生成",
                                        tint = colors.fg3,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        StrengthBar(strength = calculateStrength(password))
                    }

                    // Notes
                    AppTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = "备注",
                        placeholder = "可选备注信息",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        minLines = 2
                    )
                }

                // Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isEditing && onDelete != null) {
                        AppButton(
                            text = "删除",
                            onClick = onDelete,
                            variant = ButtonVariant.GHOST,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    AppButton(
                        text = "取消",
                        onClick = onDismiss,
                        variant = ButtonVariant.SECONDARY,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    AppButton(
                        text = "保存",
                        onClick = {
                            onSave(name, category, platform, url, username, password, notes)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    val colors = AppThemeColors.current

    Column(modifier = modifier) {
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.fg2,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = colors.fg3) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = singleLine,
            minLines = minLines,
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.border,
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                cursorColor = colors.accent,
                focusedTextColor = colors.fg,
                unfocusedTextColor = colors.fg,
            )
        )
    }
}

@Composable
private fun CategoryDropdown(
    selected: Category,
    onSelect: (Category) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppThemeColors.current
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(
            text = "分类",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.fg2,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Box {
            OutlinedTextField(
                value = "${selected.icon()} ${selected.name}",
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = true },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.border,
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface,
                    focusedTextColor = colors.fg,
                    unfocusedTextColor = colors.fg,
                )
            )
        }
    }
}

private fun generateRandomPassword(): String {
    val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*"
    return (1..16).map { chars.random() }.joinToString("")
}

private fun calculateStrength(password: String): Int {
    if (password.isEmpty()) return 0
    var score = 0
    if (password.length >= 8) score++
    if (password.length >= 12) score++
    if (password.any { it.isUpperCase() }) score++
    if (password.any { it.isDigit() }) score++
    if (password.any { !it.isLetterOrDigit() }) score++
    return score
}

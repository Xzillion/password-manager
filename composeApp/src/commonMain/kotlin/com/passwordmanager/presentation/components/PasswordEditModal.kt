package com.passwordmanager.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import com.passwordmanager.platform.platformImePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.passwordmanager.domain.model.CategoryDefaults
import com.passwordmanager.domain.model.CategoryDefinition
import com.passwordmanager.platform.platformNavigationBarPadding
import com.passwordmanager.presentation.theme.AppThemeColors
import com.passwordmanager.presentation.theme.LocalAppSkin
import com.passwordmanager.presentation.theme.toComposeColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordEditModal(
    title: String,
    initialName: String = "",
    initialCategory: String = CategoryDefaults.OTHER_ID,
    categories: List<CategoryDefinition> = CategoryDefaults.definitions,
    initialPlatform: String = "",
    initialUrl: String = "",
    initialUsername: String = "",
    initialPassword: String = "",
    initialNotes: String = "",
    isEditing: Boolean = false,
    onSave: (name: String, category: String, platform: String, url: String, username: String, password: String, notes: String) -> Unit,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val colors = AppThemeColors.current
    val skin = LocalAppSkin.current
    val isAnimal = skin.effects.buttonStackShadow != null
    val dialogShape = if (isAnimal) skin.shapes.dialog else RoundedCornerShape(20.dp)
    var name by remember { mutableStateOf(initialName) }
    var category by remember { mutableStateOf(initialCategory) }
    var platform by remember { mutableStateOf(initialPlatform) }
    var url by remember { mutableStateOf(initialUrl) }
    var username by remember { mutableStateOf(initialUsername) }
    var password by remember { mutableStateOf(initialPassword) }
    var notes by remember { mutableStateOf(initialNotes) }
    var passwordVisible by remember { mutableStateOf(false) }
    var showValidationErrors by remember { mutableStateOf(false) }

    val normalizedCategories = remember(categories) { CategoryDefaults.normalize(categories) }
    val nameError = showValidationErrors && name.isBlank()
    val usernameError = showValidationErrors && username.isBlank()
    val passwordError = showValidationErrors && password.isBlank()
    val categoryError = showValidationErrors && normalizedCategories.none { it.id == category }

    LaunchedEffect(initialName, initialCategory, initialPlatform, initialUrl, initialUsername, initialPassword, initialNotes) {
        name = initialName
        category = initialCategory
        platform = initialPlatform
        url = initialUrl
        username = initialUsername
        password = initialPassword
        notes = initialNotes
        showValidationErrors = false
    }

    fun save(finishWith: (() -> Unit) -> Unit) {
        showValidationErrors = true
        if (name.isBlank() || username.isBlank() || password.isBlank() || normalizedCategories.none { it.id == category }) {
            return
        }
        val savedName = name.trim()
        val savedCategory = category
        val savedPlatform = platform.trim()
        val savedUrl = url.trim()
        val savedUsername = username.trim()
        val savedPassword = password
        val savedNotes = notes.trim()
        finishWith {
            onSave(savedName, savedCategory, savedPlatform, savedUrl, savedUsername, savedPassword, savedNotes)
        }
    }

    AnimatedDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) { dismiss, finishWith ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .clip(dialogShape)
                .background(colors.bgElevated)
                .platformImePadding()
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
                    IconButton(onClick = dismiss) {
                        Icon(
                            AppIcons.Close,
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
                            errorText = if (nameError) "请输入名称" else null,
                            modifier = Modifier.weight(1f)
                        )
                        CategoryDropdown(
                            selected = category,
                            categories = normalizedCategories,
                            onSelect = { category = it },
                            errorText = if (categoryError) "请选择分类" else null,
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
                        errorText = if (usernameError) "请输入用户名" else null,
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
                                errorText = if (passwordError) "请输入密码" else null,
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
                            onClick = { finishWith(onDelete) },
                            variant = ButtonVariant.GHOST,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    AppButton(
                        text = "取消",
                        onClick = dismiss,
                        variant = ButtonVariant.SECONDARY,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    AppButton(
                        text = "保存",
                        onClick = { save(finishWith) }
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
    minLines: Int = 1,
    errorText: String? = null
) {
    val colors = AppThemeColors.current
    val skin = LocalAppSkin.current
    val isAnimal = skin.effects.buttonStackShadow != null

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
            placeholder = { Text(placeholder, color = if (isAnimal) colors.placeholder else colors.fg3) },
            modifier = Modifier.fillMaxWidth(),
            shape = if (isAnimal) skin.shapes.input else RoundedCornerShape(12.dp),
            singleLine = singleLine,
            minLines = minLines,
            isError = errorText != null,
            visualTransformation = if (isPassword && !passwordVisible) PasswordMaskTransformation else VisualTransformation.None,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isAnimal) colors.focusRing else colors.accent,
                unfocusedBorderColor = if (isAnimal) Color.Transparent else colors.border,
                errorBorderColor = colors.danger,
                errorContainerColor = if (isAnimal) colors.inputBg else colors.surface,
                errorCursorColor = colors.danger,
                focusedContainerColor = if (isAnimal) colors.inputBg else colors.surface,
                unfocusedContainerColor = if (isAnimal) colors.inputBg else colors.surface,
                cursorColor = if (isAnimal) colors.focusRing else colors.accent,
                focusedTextColor = colors.fg,
                unfocusedTextColor = colors.fg,
            )
        )
        if (errorText != null) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.labelSmall,
                color = colors.danger,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

private object PasswordMaskTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(
            AnnotatedString("•".repeat(text.text.length)),
            OffsetMapping.Identity
        )
    }
}

@Composable
private fun CategoryDropdown(
    selected: String,
    categories: List<CategoryDefinition>,
    onSelect: (String) -> Unit,
    errorText: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = AppThemeColors.current
    var showSheet by remember { mutableStateOf(false) }
    val normalized = remember(categories) { CategoryDefaults.normalize(categories) }
    val selectedCategory = normalized.firstOrNull { it.id == selected }
        ?: normalized.first { it.id == CategoryDefaults.OTHER_ID }

    Column(modifier = modifier) {
        Text(
            text = "分类",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.fg2,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .border(1.dp, if (errorText != null) colors.danger else colors.border, RoundedCornerShape(12.dp))
                    .clickable { showSheet = true },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .padding(start = 14.dp)
                        .size(24.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(selectedCategory.colorHex.toComposeColor()),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = selectedCategory.icon,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
                Text(
                    text = selectedCategory.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.fg,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
            }
        }
        if (errorText != null) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.labelSmall,
                color = colors.danger,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }

    if (showSheet) {
        CategoryPickerBottomSheet(
            categories = normalized,
            selected = selected,
            onSelect = {
                onSelect(it)
                showSheet = false
            },
            onDismiss = { showSheet = false }
        )
    }
}

@Composable
private fun CategoryPickerBottomSheet(
    categories: List<CategoryDefinition>,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AppThemeColors.current
    val sheetInteractionSource = remember { MutableInteractionSource() }

    AnimatedBottomSheetDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) { dismiss, _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f))
                .clickable(onClick = dismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(colors.bgElevated)
                    .platformNavigationBarPadding()
                    .clickable(
                        interactionSource = sheetInteractionSource,
                        indication = null,
                        onClick = {}
                    )
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.borderStrong)
                )
                Text(
                    text = "选择分类",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.fg,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    contentPadding = PaddingValues(bottom = 72.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories, key = { it.id }) { category ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (category.id == selected) colors.accentSubtle else colors.surface)
                                .semantics {
                                    contentDescription = "选择分类 ${category.name}"
                                    onClick {
                                        onSelect(category.id)
                                        true
                                    }
                                }
                                .clickable { onSelect(category.id) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(category.colorHex.toComposeColor()),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(category.icon, color = Color.White)
                            }
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (category.id == selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = colors.fg,
                                modifier = Modifier.weight(1f)
                            )
                            if (category.id == selected) {
                                Text("已选", style = MaterialTheme.typography.labelSmall, color = colors.accent)
                            }
                        }
                    }
                }
            }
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

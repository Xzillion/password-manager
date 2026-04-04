@file:OptIn(ExperimentalMaterial3Api::class)

package com.passwordmanager.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.passwordmanager.domain.model.AuthState
import com.passwordmanager.domain.model.Category
import com.passwordmanager.domain.usecase.AuthenticateUseCase
import com.passwordmanager.presentation.theme.AppColors
import com.passwordmanager.presentation.theme.color
import com.passwordmanager.presentation.theme.icon
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

enum class Screen {
    AUTH,
    PASSWORD_LIST,
    PASSWORD_DETAIL,
    PASSWORD_EDIT,
    GENERATOR,
    BACKUP,
    SETTINGS
}

data class NavigationState(
    val screen: Screen,
    val passwordId: String? = null
)

@Composable
fun NavHost() {
    val navigationStack = remember { listOf(NavigationState(Screen.AUTH)).toMutableStateList() }
    val currentNavigation = navigationStack.last()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val authUseCase: AuthenticateUseCase = koinInject()

    fun navigateTo(screen: Screen, passwordId: String? = null) {
        navigationStack.add(NavigationState(screen, passwordId))
    }

    fun navigateBack() {
        if (navigationStack.size > 1) {
            navigationStack.removeAt(navigationStack.size - 1)
        }
    }

    BackHandler(enabled = navigationStack.size > 1) {
        navigateBack()
    }

    if (currentNavigation.screen == Screen.AUTH) {
        AuthScreen(
            authUseCase = authUseCase,
            onAuthenticated = {
                navigationStack.clear()
                navigationStack.add(NavigationState(Screen.PASSWORD_LIST))
            }
        )
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.width(280.dp),
                    drawerShape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)
                ) {
                    DrawerContent(
                        onSettingsClick = {
                            navigateTo(Screen.SETTINGS)
                            scope.launch { drawerState.close() }
                        },
                        onBackupClick = {
                            navigateTo(Screen.BACKUP)
                            scope.launch { drawerState.close() }
                        },
                        onGeneratorClick = {
                            navigateTo(Screen.GENERATOR)
                            scope.launch { drawerState.close() }
                        }
                    )
                }
            }
        ) {
            when (currentNavigation.screen) {
                Screen.PASSWORD_LIST -> PasswordListScreen(
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onAddPassword = { navigateTo(Screen.PASSWORD_EDIT) },
                    onPasswordClick = { id -> navigateTo(Screen.PASSWORD_DETAIL, id) },
                    onGeneratorClick = { navigateTo(Screen.GENERATOR) }
                )
                Screen.PASSWORD_DETAIL -> PasswordDetailScreen(
                    passwordId = currentNavigation.passwordId ?: "",
                    onBack = { navigateBack() },
                    onEdit = { navigateTo(Screen.PASSWORD_EDIT, currentNavigation.passwordId) }
                )
                Screen.PASSWORD_EDIT -> PasswordEditScreen(
                    passwordId = currentNavigation.passwordId,
                    onSave = { navigateBack() },
                    onCancel = { navigateBack() }
                )
                Screen.GENERATOR -> GeneratorScreen(onBack = { navigateBack() })
                Screen.BACKUP -> BackupScreen(onBack = { navigateBack() })
                Screen.SETTINGS -> SettingsScreen(
                    authUseCase = authUseCase,
                    onBack = { navigateBack() },
                    onLogout = {
                        navigationStack.clear()
                        navigationStack.add(NavigationState(Screen.AUTH))
                    }
                )
                else -> PasswordListScreen(
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onAddPassword = { navigateTo(Screen.PASSWORD_EDIT) },
                    onPasswordClick = { id -> navigateTo(Screen.PASSWORD_DETAIL, id) },
                    onGeneratorClick = { navigateTo(Screen.GENERATOR) }
                )
            }
        }
    }
}

@Composable
private fun DrawerContent(
    onSettingsClick: () -> Unit,
    onBackupClick: () -> Unit,
    onGeneratorClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(AppColors.Primary, AppColors.PrimaryDark)
                    )
                )
                .statusBarsPadding()
                .padding(24.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🔐", fontSize = 32.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Password Manager",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "安全存储您的所有密码",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        DrawerMenuItem("🔑", "密码生成器", onGeneratorClick)
        DrawerMenuItem("💾", "备份与恢复", onBackupClick)

        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))

        DrawerMenuItem("⚙️", "设置", onSettingsClick)

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "版本 1.0.0",
                style = MaterialTheme.typography.bodySmall,
                color = AppColors.TextHint
            )
        }
    }
}

@Composable
private fun DrawerMenuItem(icon: String, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = icon, fontSize = 24.sp, modifier = Modifier.size(28.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = AppColors.TextPrimary
        )
    }
}

@Composable
private fun AuthScreen(
    authUseCase: AuthenticateUseCase,
    onAuthenticated: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var isFirstTime by remember { mutableStateOf(true) }
    var biometricAvailable by remember { mutableStateOf(false) }
    var biometricEnabled by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // 每次进入页面都检查生物识别状态
    LaunchedEffect(Unit) {
        isFirstTime = !authUseCase.hasPin()
        biometricAvailable = authUseCase.isBiometricAvailable()
        biometricEnabled = authUseCase.isBiometricEnabled()
        
        android.util.Log.d("AuthScreen", "isFirstTime=$isFirstTime, biometricAvailable=$biometricAvailable, biometricEnabled=$biometricEnabled")
        
        // 如果生物识别可用且已启用，自动弹出指纹验证
        if (biometricAvailable && biometricEnabled && !isFirstTime) {
            android.util.Log.d("AuthScreen", "Auto launching biometric auth")
            isLoading = true
            val result = authUseCase.authenticateWithBiometric()
            when (result) {
                is AuthState.Authenticated -> {
                    android.util.Log.d("AuthScreen", "Biometric auth success")
                    onAuthenticated()
                }
                is AuthState.Failed -> {
                    android.util.Log.d("AuthScreen", "Biometric auth failed")
                    isLoading = false
                }
                else -> {
                    android.util.Log.d("AuthScreen", "Biometric auth cancelled")
                    isLoading = false
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(AppColors.Primary, AppColors.PrimaryDark)
                )
            )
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
            
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text("🔐", fontSize = 48.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = if (isFirstTime) "设置主密码" else "输入密码解锁",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(48.dp))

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
                        color = Color.White.copy(alpha = 0.8f)
                    ) 
                },
                visualTransformation = PasswordVisualTransformation(),
                isError = isError,
                supportingText = if (isError) {
                    { Text(errorMessage, color = AppColors.Warning) }
                } else null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isLoading) Color.Gray else Color.White)
                    .clickable(enabled = !isLoading) {
                        if (password.isEmpty()) {
                            isError = true
                            errorMessage = "请输入密码"
                            return@clickable
                        }
                        
                        if (password.length < 4) {
                            isError = true
                            errorMessage = "密码至少需要4位"
                            return@clickable
                        }

                        isLoading = true
                        scope.launch {
                            try {
                                val result = authUseCase.authenticateWithPin(password)
                                when (result) {
                                    is AuthState.Authenticated -> {
                                        onAuthenticated()
                                    }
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
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isLoading) "验证中..." 
                           else if (isFirstTime) "设置密码" 
                           else "解锁",
                    style = MaterialTheme.typography.titleMedium,
                    color = AppColors.Primary,
                    fontWeight = FontWeight.Bold
                )
            }

            // 指纹解锁按钮（仅在非首次使用且支持生物识别时显示）
            if (!isFirstTime && biometricAvailable) {
                Spacer(modifier = Modifier.height(16.dp))
                
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                        .clickable(enabled = !isLoading) {
                            isLoading = true
                            scope.launch {
                                try {
                                    val result = authUseCase.authenticateWithBiometric()
                                    when (result) {
                                        is AuthState.Authenticated -> {
                                            onAuthenticated()
                                        }
                                        is AuthState.Failed -> {
                                            isError = true
                                            errorMessage = "指纹验证失败"
                                            isLoading = false
                                        }
                                        else -> {
                                            isError = true
                                            errorMessage = "验证取消"
                                            isLoading = false
                                        }
                                    }
                                } catch (e: Exception) {
                                    isError = true
                                    errorMessage = "验证出错"
                                    isLoading = false
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("👆", fontSize = 28.sp)
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "使用指纹解锁",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }

            if (isFirstTime) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "首次使用，请设置您的主密码",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun PasswordListScreen(
    onMenuClick: () -> Unit,
    onAddPassword: () -> Unit,
    onPasswordClick: (String) -> Unit,
    onGeneratorClick: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }

    val mockPasswords = remember {
        listOf(
            Triple("1", "Google", Category.EMAIL),
            Triple("2", "Facebook", Category.SOCIAL),
            Triple("3", "Chase Bank", Category.BANKING),
            Triple("4", "Visa Card", Category.CREDIT_CARD),
            Triple("5", "GitHub", Category.OTHER),
            Triple("6", "Twitter", Category.SOCIAL),
            Triple("7", "Outlook", Category.EMAIL),
            Triple("8", "PayPal", Category.BANKING)
        )
    }

    val filteredPasswords = mockPasswords.filter { (id, title, category) ->
        (searchQuery.isEmpty() || title.contains(searchQuery, ignoreCase = true)) &&
        (selectedCategory == null || category == selectedCategory)
    }

    Box(modifier = Modifier.fillMaxSize().imePadding()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.statusBarsPadding())
            
            // 搜索框（包含菜单按钮）
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("搜索密码...") },
                leadingIcon = {
                    Row {
                        IconButton(onClick = onMenuClick) {
                            Icon(
                                Icons.Default.Menu, 
                                "菜单", 
                                tint = AppColors.TextPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                },
                trailingIcon = {
                    Icon(Icons.Default.Search, "搜索", tint = AppColors.TextHint)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = AppColors.SurfaceVariant,
                    unfocusedContainerColor = AppColors.SurfaceVariant
                )
            )

            // 分类筛选
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryChip("全部", selectedCategory == null) { selectedCategory = null }
                Category.entries.forEach { category ->
                    CategoryChip(
                        "${category.icon()} ${category.name}",
                        selectedCategory == category,
                        category.color()
                    ) {
                        selectedCategory = if (selectedCategory == category) null else category
                    }
                }
            }

            // 密码列表
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredPasswords) { (id, title, category) ->
                    PasswordCard(title, category) { onPasswordClick(id) }
                }
            }
        }

        // 浮动按钮
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FloatingActionButton(
                onClick = onGeneratorClick,
                containerColor = AppColors.Secondary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("🎲", fontSize = 24.sp)
            }
            FloatingActionButton(
                onClick = onAddPassword,
                containerColor = AppColors.Primary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, "添加", modifier = Modifier.size(28.dp))
            }
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    isSelected: Boolean,
    color: Color = AppColors.Primary,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) color else AppColors.SurfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) Color.White else AppColors.TextSecondary
        )
    }
}

@Composable
private fun PasswordCard(title: String, category: Category, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(category.color().copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(category.icon(), fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextPrimary
                )
                Text(
                    category.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = AppColors.TextSecondary
                )
            }
            Text("›", fontSize = 20.sp, color = AppColors.TextHint)
        }
    }
}

@Composable
private fun PasswordDetailScreen(
    passwordId: String,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val screenCaptureProtection: com.passwordmanager.platform.ScreenCaptureProtection = koinInject()
    
    // 启用禁止截屏
    LaunchedEffect(Unit) {
        screenCaptureProtection.enableProtection()
    }
    
    // 离开页面时禁用
    DisposableEffect(Unit) {
        onDispose {
            screenCaptureProtection.disableProtection()
        }
    }
    
    val mockData = remember {
        mapOf(
            "1" to Triple("Google", "user@gmail.com", Category.EMAIL),
            "2" to Triple("Facebook", "john.doe", Category.SOCIAL),
            "3" to Triple("Chase Bank", "john.doe", Category.BANKING),
            "4" to Triple("Visa Card", "4532 **** **** 1234", Category.CREDIT_CARD),
            "5" to Triple("GitHub", "johndoe", Category.OTHER),
            "6" to Triple("Twitter", "@johndoe", Category.SOCIAL),
            "7" to Triple("Outlook", "john@outlook.com", Category.EMAIL),
            "8" to Triple("PayPal", "john.doe@paypal", Category.BANKING)
        )
    }

    val data = mockData[passwordId] ?: Triple("Unknown", "", Category.OTHER)
    var showPassword by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // 顶部栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回")
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, "编辑")
            }
            IconButton(onClick = { /* 删除 */ }) {
                Icon(Icons.Default.Delete, "删除", tint = AppColors.Error)
            }
        }

        // 内容区域
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(data.third.color().copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(data.third.icon(), fontSize = 32.sp)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        data.first,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        data.third.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppColors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            DetailCard(label = "用户名", value = data.second, onCopy = { /* 复制 */ })
            Spacer(modifier = Modifier.height(12.dp))
            DetailCard(
                label = "密码",
                value = if (showPassword) "MySecretPass123!" else "••••••••••••",
                onCopy = { /* 复制 */ },
                onToggleVisibility = { showPassword = !showPassword },
                isPassword = true
            )
            Spacer(modifier = Modifier.height(12.dp))
            DetailCard(label = "网站", value = "https://example.com", onCopy = { /* 复制 */ })
            Spacer(modifier = Modifier.height(12.dp))
            DetailCard(label = "备注", value = "这是一个示例备注", onCopy = { /* 复制 */ })

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppColors.Primary)
                    .clickable { /* 打开网站 */ },
                contentAlignment = Alignment.Center
            ) {
                Text("🌐 打开网站", color = Color.White, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun DetailCard(
    label: String,
    value: String,
    onCopy: () -> Unit,
    onToggleVisibility: (() -> Unit)? = null,
    isPassword: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.SurfaceVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = AppColors.TextSecondary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    value,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (onToggleVisibility != null) {
                    IconButton(onClick = onToggleVisibility, modifier = Modifier.size(32.dp)) {
                        Text(if (isPassword && value.contains("•")) "👁" else "🙈", fontSize = 16.sp)
                    }
                }
                IconButton(onClick = onCopy, modifier = Modifier.size(32.dp)) {
                    Text("📋", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun PasswordEditScreen(
    passwordId: String?,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    val screenCaptureProtection: com.passwordmanager.platform.ScreenCaptureProtection = koinInject()
    
    // 启用禁止截屏
    LaunchedEffect(Unit) {
        screenCaptureProtection.enableProtection()
    }
    
    // 离开页面时禁用
    DisposableEffect(Unit) {
        onDispose {
            screenCaptureProtection.disableProtection()
        }
    }
    
    var title by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(Category.OTHER) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // 顶部栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onCancel) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "取消")
            }
            Text(
                text = if (passwordId != null) "编辑密码" else "添加密码",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        // 表单内容
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("标题") },
                placeholder = { Text("例如：Google、Facebook") },
                leadingIcon = { Text("📝", fontSize = 20.sp) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = it }
            ) {
                OutlinedTextField(
                    value = "${selectedCategory.icon()} ${selectedCategory.name}",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("分类") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(16.dp)
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Category.entries.forEach { category ->
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(category.color().copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(category.icon(), fontSize = 16.sp)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(category.name)
                                }
                            },
                            onClick = {
                                selectedCategory = category
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("用户名 / 邮箱") },
                leadingIcon = { Text("👤", fontSize = 20.sp) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("密码") },
                leadingIcon = { Text("🔑", fontSize = 20.sp) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Text(if (passwordVisible) "🙈" else "👁", fontSize = 20.sp)
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("网站地址") },
                leadingIcon = { Text("🌐", fontSize = 20.sp) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("备注") },
                leadingIcon = { Text("📄", fontSize = 20.sp) },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                shape = RoundedCornerShape(16.dp),
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppColors.Primary)
                    .clickable { onSave() },
                contentAlignment = Alignment.Center
            ) {
                Text("保存", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun GeneratorScreen(onBack: () -> Unit) {
    val screenCaptureProtection: com.passwordmanager.platform.ScreenCaptureProtection = koinInject()
    
    // 启用禁止截屏
    LaunchedEffect(Unit) {
        screenCaptureProtection.enableProtection()
    }
    
    // 离开页面时禁用
    DisposableEffect(Unit) {
        onDispose {
            screenCaptureProtection.disableProtection()
        }
    }
    
    var password by remember { mutableStateOf("") }
    var length by remember { mutableStateOf(16f) }
    var includeUppercase by remember { mutableStateOf(true) }
    var includeLowercase by remember { mutableStateOf(true) }
    var includeNumbers by remember { mutableStateOf(true) }
    var includeSymbols by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize()) {
        // 顶部栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回")
            }
            Text(
                "密码生成器",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.Primary.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("生成的密码", style = MaterialTheme.typography.labelLarge, color = AppColors.TextSecondary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        if (password.isNotEmpty()) password else "点击生成按钮",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = if (password.isNotEmpty()) AppColors.TextPrimary else AppColors.TextHint
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(AppColors.Primary)
                                .clickable {
                                    val chars = buildString {
                                        if (includeUppercase) append("ABCDEFGHIJKLMNOPQRSTUVWXYZ")
                                        if (includeLowercase) append("abcdefghijklmnopqrstuvwxyz")
                                        if (includeNumbers) append("0123456789")
                                        if (includeSymbols) append("!@#$%^&*()_+-=[]{}|;:,.<>?")
                                    }
                                    if (chars.isNotEmpty()) {
                                        password = (1..length.toInt()).map { chars.random() }.joinToString("")
                                    }
                                }
                                .padding(horizontal = 24.dp, vertical = 12.dp)
                        ) {
                            Text("🎲 生成", color = Color.White, fontWeight = FontWeight.Medium)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(AppColors.SurfaceVariant)
                                .clickable { /* 复制 */ }
                                .padding(horizontal = 24.dp, vertical = 12.dp)
                        ) {
                            Text("📋 复制", color = AppColors.TextPrimary, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("密码长度", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                        Text("${length.toInt()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AppColors.Primary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    androidx.compose.material3.Slider(
                        value = length,
                        onValueChange = { length = it },
                        valueRange = 8f..32f,
                        steps = 23,
                        colors = androidx.compose.material3.SliderDefaults.colors(
                            thumbColor = AppColors.Primary,
                            activeTrackColor = AppColors.Primary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("包含字符", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                    GeneratorOption("🔠 大写字母 (A-Z)", includeUppercase) { includeUppercase = it }
                    GeneratorOption("🔡 小写字母 (a-z)", includeLowercase) { includeLowercase = it }
                    GeneratorOption("🔢 数字 (0-9)", includeNumbers) { includeNumbers = it }
                    GeneratorOption("🔣 特殊符号 (!@#$%)", includeSymbols) { includeSymbols = it }
                }
            }
        }
    }
}

@Composable
private fun GeneratorOption(label: String, isChecked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isChecked) AppColors.Primary.copy(alpha = 0.1f) else Color.Transparent)
            .clickable { onToggle(!isChecked) }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (isChecked) AppColors.Primary else AppColors.SurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (isChecked) {
                Text("✓", color = Color.White, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun BackupScreen(onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        // 顶部栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回")
            }
            Text(
                "备份与恢复",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.Success.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("💾", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("创建备份", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("将所有密码加密后备份到本地", style = MaterialTheme.typography.bodyMedium, color = AppColors.TextSecondary, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AppColors.Success)
                            .clickable { /* 创建备份 */ },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("立即备份", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.Warning.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("📂", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("恢复备份", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("从备份文件恢复您的密码", style = MaterialTheme.typography.bodyMedium, color = AppColors.TextSecondary, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AppColors.Warning)
                            .clickable { /* 恢复备份 */ },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("选择备份文件", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text("备份历史", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            repeat(3) { index ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(AppColors.Primary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📄", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("backup_2024_0${index + 1}.enc", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text("${(index + 1) * 5} 个密码", style = MaterialTheme.typography.bodySmall, color = AppColors.TextSecondary)
                        }
                        IconButton(onClick = { /* 删除 */ }) {
                            Icon(Icons.Default.Delete, "删除", tint = AppColors.Error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    authUseCase: AuthenticateUseCase,
    onBack: () -> Unit,
    onLogout: () -> Unit = {}
) {
    var biometricEnabled by remember { mutableStateOf(false) }
    var biometricAvailable by remember { mutableStateOf(true) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        biometricAvailable = authUseCase.isBiometricAvailable()
        biometricEnabled = authUseCase.isBiometricEnabled()
    }

    // 修改密码对话框
    if (showChangePasswordDialog) {
        ChangePasswordDialog(
            authUseCase = authUseCase,
            onDismiss = { showChangePasswordDialog = false },
            onSuccess = { showChangePasswordDialog = false }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // 顶部栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回")
            }
            Text(
                "设置",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.Primary.copy(alpha = 0.1f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(AppColors.Primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👤", fontSize = 32.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("用户", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("user@example.com", style = MaterialTheme.typography.bodyMedium, color = AppColors.TextSecondary)
                    }
                }
            }

            Text("安全", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AppColors.TextSecondary)
            SettingsItem(
                icon = "🔒",
                title = "修改主密码",
                subtitle = "定期更换密码以提高安全性",
                onClick = { showChangePasswordDialog = true }
            )
            
            // 生物识别开关
            BiometricToggleItem(
                enabled = biometricEnabled,
                available = biometricAvailable,
                onToggle = { enabled ->
                    scope.launch {
                        if (enabled) {
                            // 开启时先验证指纹
                            try {
                                val result = authUseCase.authenticateWithBiometric()
                                if (result is AuthState.Authenticated) {
                                    authUseCase.setBiometricEnabled(true)
                                    biometricEnabled = true
                                }
                            } catch (e: Exception) {
                                // 验证失败
                            }
                        } else {
                            // 关闭时直接关闭
                            authUseCase.setBiometricEnabled(false)
                            biometricEnabled = false
                        }
                    }
                }
            )
            
            SettingsItem("⏱️", "自动锁定", "5 分钟无操作后自动锁定")

            Text("数据", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AppColors.TextSecondary)
            SettingsItem("💾", "自动备份", "每周自动备份数据")
            SettingsItem("📤", "导出数据", "导出为 CSV 格式")

            Text("关于", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AppColors.TextSecondary)
            SettingsItem("ℹ️", "版本", "1.0.0")
            SettingsItem("⭐", "给我们评分", "在应用商店中评价")
            SettingsItem("📧", "联系我们", "feedback@example.com")

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppColors.Error.copy(alpha = 0.1f))
                    .clickable { 
                        scope.launch {
                            authUseCase.logout()
                            onLogout()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("退出登录", color = AppColors.Error, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BiometricToggleItem(
    enabled: Boolean,
    available: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppColors.SurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text("👆", fontSize = 22.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "生物识别解锁",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    if (available) "使用指纹或面部识别解锁" else "点击尝试启用",
                    style = MaterialTheme.typography.bodySmall,
                    color = AppColors.TextSecondary
                )
            }
            
            // 开关 - 始终可点击
            Box(
                modifier = Modifier
                    .width(52.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (enabled) AppColors.Primary 
                        else AppColors.SurfaceVariant
                    )
                    .clickable { onToggle(!enabled) },
                contentAlignment = if (enabled) Alignment.CenterEnd else Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .padding(4.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }
    }
}

@Composable
private fun SettingsItem(
    icon: String,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppColors.SurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 22.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AppColors.TextSecondary)
            }
            if (onClick != null) {
                Text("›", fontSize = 18.sp, color = AppColors.TextHint)
            }
        }
    }
}

@Composable
private fun ChangePasswordDialog(
    authUseCase: AuthenticateUseCase,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "修改密码",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = oldPassword,
                    onValueChange = {
                        oldPassword = it
                        isError = false
                    },
                    label = { Text("当前密码") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    enabled = !isLoading
                )

                OutlinedTextField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        isError = false
                    },
                    label = { Text("新密码") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    enabled = !isLoading
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        isError = false
                    },
                    label = { Text("确认新密码") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    enabled = !isLoading
                )

                if (isError) {
                    Text(
                        errorMessage,
                        color = AppColors.Error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isLoading) Color.Gray else AppColors.Primary)
                    .clickable(enabled = !isLoading) {
                        when {
                            oldPassword.isEmpty() -> {
                                isError = true
                                errorMessage = "请输入当前密码"
                            }
                            newPassword.isEmpty() -> {
                                isError = true
                                errorMessage = "请输入新密码"
                            }
                            newPassword.length < 4 -> {
                                isError = true
                                errorMessage = "新密码至少需要4位"
                            }
                            newPassword != confirmPassword -> {
                                isError = true
                                errorMessage = "两次输入的新密码不一致"
                            }
                            else -> {
                                isLoading = true
                                scope.launch {
                                    try {
                                        val success = authUseCase.changePin(oldPassword, newPassword)
                                        if (success) {
                                            onSuccess()
                                        } else {
                                            isError = true
                                            errorMessage = "当前密码错误"
                                        }
                                    } catch (e: Exception) {
                                        isError = true
                                        errorMessage = "修改失败: ${e.message}"
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    if (isLoading) "修改中..." else "确认修改",
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text("取消")
            }
        }
    )
}

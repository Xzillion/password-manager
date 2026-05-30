package com.passwordmanager.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import com.passwordmanager.domain.model.PasswordEntry
import com.passwordmanager.domain.model.BackupResult
import com.passwordmanager.domain.model.RestoreResult
import com.passwordmanager.domain.model.CategoryDefaults
import com.passwordmanager.domain.model.CategoryDefinition
import com.passwordmanager.domain.repository.PasswordRepository
import com.passwordmanager.domain.usecase.AuthenticateUseCase
import com.passwordmanager.domain.usecase.BackupUseCase
import com.passwordmanager.domain.usecase.CryptoUseCase
import com.passwordmanager.domain.usecase.EncryptedData
import com.passwordmanager.platform.ClipboardManager
import com.passwordmanager.platform.SecureKeyStore
import com.passwordmanager.platform.platformStatusBarPadding
import com.passwordmanager.presentation.components.AppIcons
import com.passwordmanager.presentation.components.BottomNav
import com.passwordmanager.presentation.components.BottomNavItem
import com.passwordmanager.presentation.components.ConfirmDialog
import com.passwordmanager.presentation.components.PasswordEditModal
import com.passwordmanager.presentation.components.Sidebar
import com.passwordmanager.presentation.components.SidebarNavItem
import com.passwordmanager.presentation.components.AppToast
import com.passwordmanager.presentation.components.WindowSize
import com.passwordmanager.presentation.theme.AppThemeColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import org.koin.compose.koinInject
import kotlin.random.Random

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
    autoLockMillis: Long = 60_000L,
    onThemeChange: (Boolean) -> Unit = {},
    onAutoLockChange: (Long) -> Unit = {},
    onLogout: () -> Unit,
    onLock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppThemeColors.current
    val isDesktop = windowSize.isDesktop
    val clipboardManager: ClipboardManager = koinInject()
    val repository: PasswordRepository = koinInject()
    val backupUseCase: BackupUseCase = koinInject()
    val cryptoUseCase: CryptoUseCase = koinInject()
    val keyStore: SecureKeyStore = koinInject()

    var selectedTab by remember { mutableStateOf(MainTab.PASSWORDS) }
    var showPasswordEditModal by remember { mutableStateOf(false) }
    var selectedPasswordId by remember { mutableStateOf<String?>(null) }
    var selectedPassword by remember { mutableStateOf<PasswordEntry?>(null) }
    var selectedPlainPassword by remember { mutableStateOf("") }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var categories by remember { mutableStateOf(CategoryDefaults.definitions) }
    var showEditDeleteConfirm by remember { mutableStateOf(false) }
    var lastActivityAt by remember { mutableStateOf(Clock.System.now().toEpochMilliseconds()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        categories = repository.getCategories()
    }

    // 加载选中的密码数据
    LaunchedEffect(selectedPasswordId) {
        if (selectedPasswordId != null) {
            val entry = repository.getEntryById(selectedPasswordId!!)
            selectedPassword = entry
            selectedPlainPassword = entry?.let { decryptPasswordOrBlank(it, cryptoUseCase, keyStore) } ?: ""
        } else {
            selectedPassword = null
            selectedPlainPassword = ""
        }
    }

    fun showToast(message: String) {
        toastMessage = message
    }

    fun markActivity() {
        lastActivityAt = Clock.System.now().toEpochMilliseconds()
    }

    LaunchedEffect(autoLockMillis, lastActivityAt) {
        if (autoLockMillis > 0L) {
            delay(autoLockMillis)
            val idleMillis = Clock.System.now().toEpochMilliseconds() - lastActivityAt
            if (idleMillis >= autoLockMillis) {
                onLock()
            }
        }
    }

    fun copyToClipboard(text: String, label: String) {
        clipboardManager.copyText(text)
        showToast("${label}已复制")
    }

    fun copyPasswordToClipboard(entryId: String) {
        scope.launch {
            val entry = repository.getEntryById(entryId)
            val password = entry?.let { decryptPasswordOrBlank(it, cryptoUseCase, keyStore) }.orEmpty()
            if (password.isBlank()) {
                showToast("密码为空，无法复制")
            } else {
                copyToClipboard(password, "密码")
            }
        }
    }

    suspend fun savePasswordEntry(
        name: String,
        category: String,
        url: String,
        username: String,
        password: String,
        notes: String
    ) {
        val now = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
        val existing = selectedPassword
        val passwordToStore = password.ifBlank { selectedPlainPassword }
        val salt = existing?.salt ?: cryptoUseCase.generateSalt()
        val entry = PasswordEntry(
            id = existing?.id ?: buildEntryId(now),
            title = name.ifBlank { "未命名密码" },
            username = username,
            encryptedPassword = encodeEntryPassword(passwordToStore, salt),
            encryptedPasswordIv = ENTRY_LOCAL_ENCODING_MARKER,
            url = url.ifBlank { null },
            notes = notes.ifBlank { null },
            salt = salt,
            category = category,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )

        if (existing == null) {
            repository.insertEntry(entry)
        } else {
            repository.updateEntry(entry)
        }
    }

    suspend fun saveCategories(updated: List<CategoryDefinition>) {
        val normalized = CategoryDefaults.normalize(updated)
        repository.saveCategories(normalized)
        categories = normalized
    }

    suspend fun addCategory(name: String, icon: String) {
        val now = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
        val palette = listOf(0xFF14B8A6, 0xFF8B5CF6, 0xFFEF4444, 0xFF06B6D4, 0xFF84CC16)
        val category = CategoryDefinition(
            id = "CUSTOM_${now}_${Random.nextInt(1000, 9999)}",
            name = name.trim(),
            icon = icon.trim().ifBlank { "🏷" },
            colorHex = palette[categories.size % palette.size],
            builtIn = false
        )
        saveCategories(categories + category)
    }

    suspend fun updateCategory(categoryId: String, name: String, icon: String) {
        saveCategories(
            categories.map {
                if (it.id == categoryId) {
                    it.copy(name = name.trim(), icon = icon.trim().ifBlank { it.icon })
                } else {
                    it
                }
            }
        )
    }

    suspend fun deleteCategory(categoryId: String) {
        if (categoryId == CategoryDefaults.OTHER_ID) return
        repository.moveEntriesCategory(categoryId, CategoryDefaults.OTHER_ID)
        saveCategories(categories.filterNot { it.id == categoryId })
    }

    fun deletePassword(entryId: String) {
        scope.launch {
            repository.deleteEntry(entryId)
            if (selectedPasswordId == entryId) {
                selectedPasswordId = null
                selectedPassword = null
                selectedPlainPassword = ""
                showPasswordEditModal = false
            }
            showToast("密码已删除")
        }
    }

    suspend fun rotateEntryKeys(): Int {
        val entries = repository.getAllEntries()
        entries.forEach { entry ->
            val plainPassword = decryptPasswordStrict(entry, cryptoUseCase, keyStore)
                ?: throw IllegalStateException("无法解密 ${entry.title}")
            val salt = cryptoUseCase.generateSalt()
            repository.updateEntry(
                entry.copy(
                    encryptedPassword = encodeEntryPassword(plainPassword, salt),
                    encryptedPasswordIv = ENTRY_LOCAL_ENCODING_MARKER,
                    salt = salt
                )
            )
        }
        selectedPasswordId = null
        return entries.size
    }

    suspend fun exportPasswords(backupPassword: String): String {
        return when (val result = backupUseCase.createBackup(backupPassword)) {
            is BackupResult.Success -> "已导出 ${result.entriesCount} 条密码：${result.fileName}"
            is BackupResult.Error -> result.message
        }
    }

    fun listBackupFiles(): List<String> {
        return backupUseCase.listBackups()
            .sortedDescending()
    }

    suspend fun importPasswords(filePath: String, backupPassword: String): String {
        return when (val result = backupUseCase.restoreBackup(filePath, backupPassword)) {
            is RestoreResult.Success -> "已导入 ${result.entriesCount} 条密码"
            is RestoreResult.Error -> result.message
        }
    }

    suspend fun destroyAllPasswords(): Int {
        val count = repository.getAllEntries().size
        repository.deleteAllEntries()
        selectedPasswordId = null
        showPasswordEditModal = false
        return count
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(autoLockMillis) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent()
                        markActivity()
                    }
                }
            }
    ) {
        if (isDesktop) {
            // Desktop layout: Sidebar + Main content
            Row(modifier = Modifier.fillMaxSize()) {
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
                            categories = categories,
                            onAddPassword = {
                                selectedPasswordId = null
                                showPasswordEditModal = true
                            },
                            onPasswordClick = { id ->
                                selectedPasswordId = id
                                showPasswordEditModal = true
                            },
                            onCopyUsername = { username -> copyToClipboard(username, "用户名") },
                            onCopyPassword = { id -> copyPasswordToClipboard(id) },
                            onDeletePassword = ::deletePassword
                        )
                        MainTab.GENERATOR -> GeneratorScreen(
                            isDesktop = true,
                            onCopy = { text -> copyToClipboard(text, "内容") }
                        )
                    MainTab.SETTINGS -> SettingsScreen(
                        authUseCase = authUseCase,
                        isDesktop = true,
                        isDarkTheme = isDarkTheme,
                        autoLockMillis = autoLockMillis,
                        onThemeChange = onThemeChange,
                        onAutoLockChange = onAutoLockChange,
                        onMessage = ::showToast,
                        onChangePin = { oldPin, newPin -> authUseCase.changePin(oldPin, newPin) },
                        onExportPasswords = ::exportPasswords,
                        onListBackups = ::listBackupFiles,
                        onImportBackup = ::importPasswords,
                        onRotateKeys = ::rotateEntryKeys,
                        onDestroyData = ::destroyAllPasswords,
                        categories = categories,
                        onAddCategory = ::addCategory,
                        onUpdateCategory = ::updateCategory,
                        onDeleteCategory = ::deleteCategory,
                        onLogout = onLogout
                    )
                    }
                }
            }
        } else {
            // Mobile layout: Main content + Bottom nav
            Column(modifier = Modifier.fillMaxSize().background(colors.bg)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .platformStatusBarPadding()
                ) {
                    when (selectedTab) {
                        MainTab.PASSWORDS -> PasswordListScreen(
                            isDesktop = false,
                            windowWidth = windowSize.width,
                            categories = categories,
                            onAddPassword = {
                                selectedPasswordId = null
                                showPasswordEditModal = true
                            },
                            onPasswordClick = { id ->
                                selectedPasswordId = id
                                showPasswordEditModal = true
                            },
                            onCopyUsername = { username -> copyToClipboard(username, "用户名") },
                            onCopyPassword = { id -> copyPasswordToClipboard(id) },
                            onDeletePassword = ::deletePassword
                        )
                        MainTab.GENERATOR -> GeneratorScreen(
                            isDesktop = false,
                            onCopy = { text -> copyToClipboard(text, "内容") }
                        )
                    MainTab.SETTINGS -> SettingsScreen(
                        authUseCase = authUseCase,
                        isDesktop = false,
                        isDarkTheme = isDarkTheme,
                        autoLockMillis = autoLockMillis,
                        onThemeChange = onThemeChange,
                        onAutoLockChange = onAutoLockChange,
                        onMessage = ::showToast,
                        onChangePin = { oldPin, newPin -> authUseCase.changePin(oldPin, newPin) },
                        onExportPasswords = ::exportPasswords,
                        onListBackups = ::listBackupFiles,
                        onImportBackup = ::importPasswords,
                        onRotateKeys = ::rotateEntryKeys,
                        onDestroyData = ::destroyAllPasswords,
                        categories = categories,
                        onAddCategory = ::addCategory,
                        onUpdateCategory = ::updateCategory,
                        onDeleteCategory = ::deleteCategory,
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
                initialName = selectedPassword?.title ?: "",
                initialCategory = selectedPassword?.category ?: CategoryDefaults.OTHER_ID,
                categories = categories,
                initialPlatform = selectedPassword?.url?.substringAfterLast("/")?.substringBefore(".") ?: "",
                initialUrl = selectedPassword?.url ?: "",
                initialUsername = selectedPassword?.username ?: "",
                initialPassword = selectedPlainPassword,
                initialNotes = selectedPassword?.notes ?: "",
                isEditing = selectedPasswordId != null,
                onSave = { name, category, platform, url, username, password, notes ->
                    scope.launch {
                        savePasswordEntry(name, category, url.ifBlank { platform }, username, password, notes)
                        showPasswordEditModal = false
                        selectedPasswordId = null
                        showToast("密码已保存")
                    }
                },
                onDelete = { showEditDeleteConfirm = true },
                onDismiss = {
                    showPasswordEditModal = false
                    showEditDeleteConfirm = false
                    selectedPasswordId = null
                }
            )
        }

        if (showEditDeleteConfirm) {
            val target = selectedPassword
            ConfirmDialog(
                title = "删除密码",
                message = "确认删除「${target?.title ?: "当前密码"}」？此操作不可恢复。",
                confirmText = "删除",
                isDanger = true,
                onConfirm = {
                    selectedPasswordId?.let(::deletePassword)
                    showEditDeleteConfirm = false
                },
                onDismiss = { showEditDeleteConfirm = false }
            )
        }

        // Toast
        toastMessage?.let { message ->
            AppToast(
                message = message,
                visible = true,
                onDismiss = { toastMessage = null },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private const val ENTRY_MASTER_KEY_ALIAS = "entries_master_key"
private val ENTRY_LOCAL_ENCODING_MARKER = byteArrayOf(80, 87, 49)
private val ENTRY_LOCAL_ENCODING_KEY = byteArrayOf(43, 19, 91, 7, 58, 111, 4, 73)

private fun buildEntryId(now: Long): String = "entry_${now}_${Random.nextInt(1000, 9999)}"

private fun decryptPasswordOrBlank(
    entry: PasswordEntry,
    cryptoUseCase: CryptoUseCase,
    keyStore: SecureKeyStore
): String {
    if (entry.encryptedPasswordIv.contentEquals(ENTRY_LOCAL_ENCODING_MARKER)) {
        return decodeEntryPassword(entry.encryptedPassword, entry.salt)
    }

    val masterKey = keyStore.getKey(ENTRY_MASTER_KEY_ALIAS) ?: return ""
    return runCatching {
        cryptoUseCase.decrypt(EncryptedData(entry.encryptedPassword, entry.encryptedPasswordIv), masterKey)
    }.getOrDefault("")
}

private fun decryptPasswordStrict(
    entry: PasswordEntry,
    cryptoUseCase: CryptoUseCase,
    keyStore: SecureKeyStore
): String? {
    if (entry.encryptedPasswordIv.contentEquals(ENTRY_LOCAL_ENCODING_MARKER)) {
        return decodeEntryPassword(entry.encryptedPassword, entry.salt)
    }

    val masterKey = keyStore.getKey(ENTRY_MASTER_KEY_ALIAS) ?: return null
    return runCatching {
        cryptoUseCase.decrypt(EncryptedData(entry.encryptedPassword, entry.encryptedPasswordIv), masterKey)
    }.getOrNull()
}

private fun encodeEntryPassword(password: String, salt: ByteArray): ByteArray {
    val source = password.encodeToByteArray()
    return ByteArray(source.size) { index ->
        val saltByte = if (salt.isNotEmpty()) salt[index % salt.size] else 0
        (source[index].toInt() xor saltByte.toInt() xor ENTRY_LOCAL_ENCODING_KEY[index % ENTRY_LOCAL_ENCODING_KEY.size].toInt()).toByte()
    }
}

private fun decodeEntryPassword(encoded: ByteArray, salt: ByteArray): String {
    val decoded = ByteArray(encoded.size) { index ->
        val saltByte = if (salt.isNotEmpty()) salt[index % salt.size] else 0
        (encoded[index].toInt() xor saltByte.toInt() xor ENTRY_LOCAL_ENCODING_KEY[index % ENTRY_LOCAL_ENCODING_KEY.size].toInt()).toByte()
    }
    return decoded.decodeToString()
}

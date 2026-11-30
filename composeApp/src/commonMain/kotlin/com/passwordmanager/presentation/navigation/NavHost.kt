@file:OptIn(ExperimentalMaterial3Api::class)

package com.passwordmanager.presentation.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.passwordmanager.domain.model.CategoryDefaults
import com.passwordmanager.domain.model.CategoryDefinition
import com.passwordmanager.domain.model.ThemeSkin
import com.passwordmanager.domain.repository.PasswordRepository
import com.passwordmanager.domain.usecase.AuthenticateUseCase
import com.passwordmanager.platform.BackHandler
import com.passwordmanager.platform.ScreenCaptureProtection
import com.passwordmanager.platform.requestAppExit
import com.passwordmanager.presentation.components.AppToast
import com.passwordmanager.presentation.components.WindowSize
import com.passwordmanager.presentation.components.WindowSizeClass
import com.passwordmanager.presentation.screens.AppShell
import com.passwordmanager.presentation.screens.AuthScreen
import com.passwordmanager.presentation.screens.CategoryManagerScreen
import com.passwordmanager.presentation.screens.MainTab
import com.passwordmanager.presentation.theme.AppThemeColors
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock
import org.koin.compose.koinInject
import kotlin.random.Random

private enum class AuthenticatedRoute {
    MAIN,
    CATEGORY_MANAGER
}

private const val EXIT_CONFIRM_WINDOW_MS = 1_500L

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun NavHost(
    skin: ThemeSkin = ThemeSkin.CLASSIC_LIGHT,
    autoLockMillis: Long = 10 * 60_000L,
    onSkinChange: (ThemeSkin) -> Unit = {},
    onAutoLockChange: (Long) -> Unit = {}
) {
    val colors = AppThemeColors.current
    val authUseCase: AuthenticateUseCase = koinInject()
    val repository: PasswordRepository = koinInject()
    val screenCaptureProtection: ScreenCaptureProtection = koinInject()
    val density = LocalDensity.current
    var isAuthenticated by remember { mutableStateOf(false) }
    var authenticatedRoute by remember { mutableStateOf(AuthenticatedRoute.MAIN) }
    var mainTab by remember { mutableStateOf(MainTab.PASSWORDS) }
    var windowWidthDp by remember { mutableStateOf(800.dp) }
    var categories by remember { mutableStateOf(CategoryDefaults.definitions) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var isScreenCaptured by remember { mutableStateOf(false) }
    var lastMainBackAt by remember { mutableStateOf(0L) }

    val windowSize = remember(windowWidthDp) {
        val sizeClass = when {
            windowWidthDp < 600.dp -> WindowSizeClass.COMPACT
            windowWidthDp < 840.dp -> WindowSizeClass.MEDIUM
            else -> WindowSizeClass.EXPANDED
        }
        WindowSize(windowWidthDp, 0.dp, sizeClass)
    }

    val shouldProtectPasswords =
        isAuthenticated &&
            authenticatedRoute == AuthenticatedRoute.MAIN &&
            mainTab == MainTab.PASSWORDS

    // Screen capture protection is only needed while password data is visible.
    LaunchedEffect(shouldProtectPasswords) {
        if (shouldProtectPasswords) {
            screenCaptureProtection.enableProtection()
        } else {
            screenCaptureProtection.disableProtection()
            isScreenCaptured = false
        }
    }

    LaunchedEffect(shouldProtectPasswords) {
        while (shouldProtectPasswords) {
            isScreenCaptured = screenCaptureProtection.isScreenCaptured()
            if (screenCaptureProtection.consumeScreenshotDetected()) {
                toastMessage = "检测到截图，请妥善保护敏感信息"
            }
            delay(500)
        }
    }

    LaunchedEffect(isAuthenticated) {
        if (isAuthenticated) {
            categories = repository.getCategories()
        } else {
            authenticatedRoute = AuthenticatedRoute.MAIN
            lastMainBackAt = 0L
        }
    }

    LaunchedEffect(authenticatedRoute) {
        if (authenticatedRoute != AuthenticatedRoute.MAIN) {
            lastMainBackAt = 0L
        }
    }

    BackHandler(enabled = isAuthenticated && authenticatedRoute == AuthenticatedRoute.CATEGORY_MANAGER) {
        authenticatedRoute = AuthenticatedRoute.MAIN
    }

    BackHandler(enabled = isAuthenticated && authenticatedRoute == AuthenticatedRoute.MAIN) {
        val now = Clock.System.now().toEpochMilliseconds()
        if (now - lastMainBackAt <= EXIT_CONFIRM_WINDOW_MS) {
            if (!requestAppExit()) {
                toastMessage = "当前平台不支持返回退出应用"
            }
        } else {
            lastMainBackAt = now
            toastMessage = "再次返回退出应用"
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
            icon = icon.trim(),
            colorHex = palette[categories.size % palette.size],
            builtIn = false
        )
        saveCategories(categories + category)
    }

    suspend fun updateCategory(categoryId: String, name: String, icon: String) {
        saveCategories(
            categories.map {
                if (it.id == categoryId) {
                    it.copy(name = name.trim(), icon = icon.trim())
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

    suspend fun reorderCategories(orderedIds: List<String>) {
        val normalized = CategoryDefaults.normalize(categories)
        val byId = normalized.associateBy { it.id }
        val reordered = orderedIds.mapNotNull { byId[it] } +
            normalized.filterNot { it.id in orderedIds }
        saveCategories(reordered)
    }

    DisposableEffect(Unit) {
        onDispose {
            screenCaptureProtection.disableProtection()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .onSizeChanged { size ->
                windowWidthDp = with(density) { size.width.toDp() }
            }
    ) {
        if (!isAuthenticated) {
            AuthScreen(
                authUseCase = authUseCase,
                onAuthenticated = { isAuthenticated = true }
            )
        } else {
            AnimatedContent(
                targetState = authenticatedRoute,
                transitionSpec = {
                    if (targetState == AuthenticatedRoute.CATEGORY_MANAGER) {
                        slideInHorizontally(animationSpec = tween(220)) { it / 3 } + fadeIn(tween(180)) togetherWith
                            slideOutHorizontally(animationSpec = tween(220)) { -it / 5 } + fadeOut(tween(160))
                    } else {
                        slideInHorizontally(animationSpec = tween(220)) { -it / 5 } + fadeIn(tween(180)) togetherWith
                            slideOutHorizontally(animationSpec = tween(220)) { it / 3 } + fadeOut(tween(160))
                    }
                },
                label = "authenticated-route"
            ) { route ->
                when (route) {
                    AuthenticatedRoute.MAIN -> AppShell(
                        authUseCase = authUseCase,
                        windowSize = windowSize,
                        skin = skin,
                        autoLockMillis = autoLockMillis,
                        categories = categories,
                        selectedTab = mainTab,
                        onSelectedTabChange = { mainTab = it },
                        onSkinChange = onSkinChange,
                        onAutoLockChange = onAutoLockChange,
                        onOpenCategoryManager = { authenticatedRoute = AuthenticatedRoute.CATEGORY_MANAGER },
                        onLogout = { isAuthenticated = false },
                        onLock = { isAuthenticated = false }
                    )

                    AuthenticatedRoute.CATEGORY_MANAGER -> CategoryManagerScreen(
                        isDesktop = windowSize.isDesktop,
                        categories = categories,
                        onAddCategory = ::addCategory,
                        onUpdateCategory = ::updateCategory,
                        onDeleteCategory = ::deleteCategory,
                        onReorderCategories = ::reorderCategories,
                        onMessage = { toastMessage = it },
                        onBack = { authenticatedRoute = AuthenticatedRoute.MAIN },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            toastMessage?.let { message ->
                AppToast(
                    message = message,
                    visible = true,
                    onDismiss = { toastMessage = null },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (shouldProtectPasswords && isScreenCaptured) {
            ScreenCaptureCover(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun ScreenCaptureCover(modifier: Modifier = Modifier) {
    val colors = AppThemeColors.current
    Box(
        modifier = modifier.background(colors.bg),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "敏感内容已隐藏",
                style = MaterialTheme.typography.titleLarge,
                color = colors.fg
            )
            Text(
                text = "停止录屏或投屏后可继续查看密码库",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.fg2
            )
        }
    }
}

package com.passwordmanager

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.passwordmanager.domain.model.ThemeSkin
import com.passwordmanager.domain.repository.PasswordRepository
import com.passwordmanager.platform.PlatformChromeEffect
import com.passwordmanager.presentation.navigation.NavHost
import com.passwordmanager.presentation.theme.AppTheme
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun App() {
    val systemDarkTheme = isSystemInDarkTheme()
    val repository: PasswordRepository = koinInject()
    val scope = rememberCoroutineScope()
    var skin by remember {
        mutableStateOf(if (systemDarkTheme) ThemeSkin.CLASSIC_DARK else ThemeSkin.CLASSIC_LIGHT)
    }
    var autoLockMillis by remember { mutableStateOf(DEFAULT_AUTO_LOCK_MS) }

    LaunchedEffect(Unit) {
        val savedSkin = ThemeSkin.fromName(repository.getConfig(KEY_THEME_SKIN))
        if (savedSkin != null) {
            skin = savedSkin
        } else {
            // 旧版仅有明暗开关，迁移到统一皮肤键
            repository.getConfig(KEY_THEME_DARK)?.let { legacyDark ->
                val migrated = if (legacyDark == "true") ThemeSkin.CLASSIC_DARK else ThemeSkin.CLASSIC_LIGHT
                skin = migrated
                repository.setConfig(KEY_THEME_SKIN, migrated.name)
            }
        }
        repository.getConfig(KEY_AUTO_LOCK_MS)?.toLongOrNull()?.let { saved ->
            autoLockMillis = saved
        }
    }

    AppTheme(skin = skin) {
        PlatformChromeEffect()
        NavHost(
            skin = skin,
            autoLockMillis = autoLockMillis,
            onSkinChange = { newSkin ->
                skin = newSkin
                scope.launch {
                    repository.setConfig(KEY_THEME_SKIN, newSkin.name)
                }
            },
            onAutoLockChange = { millis ->
                autoLockMillis = millis
                scope.launch {
                    repository.setConfig(KEY_AUTO_LOCK_MS, millis.toString())
                }
            }
        )
    }
}

private const val KEY_THEME_SKIN = "theme.skin"
private const val KEY_THEME_DARK = "theme.dark"
private const val KEY_AUTO_LOCK_MS = "auto_lock.millis"
private const val DEFAULT_AUTO_LOCK_MS = 10 * 60_000L

package com.passwordmanager

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.passwordmanager.domain.repository.PasswordRepository
import com.passwordmanager.presentation.navigation.NavHost
import com.passwordmanager.presentation.theme.AppTheme
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun App() {
    val systemDarkTheme = isSystemInDarkTheme()
    val repository: PasswordRepository = koinInject()
    val scope = rememberCoroutineScope()
    var isDarkTheme by remember { mutableStateOf(systemDarkTheme) }
    var autoLockMillis by remember { mutableStateOf(DEFAULT_AUTO_LOCK_MS) }

    LaunchedEffect(Unit) {
        repository.getConfig(KEY_THEME_DARK)?.let { saved ->
            isDarkTheme = saved == "true"
        }
        repository.getConfig(KEY_AUTO_LOCK_MS)?.toLongOrNull()?.let { saved ->
            autoLockMillis = saved
        }
    }

    AppTheme(darkTheme = isDarkTheme) {
        NavHost(
            isDarkTheme = isDarkTheme,
            autoLockMillis = autoLockMillis,
            onThemeChange = { enabled ->
                isDarkTheme = enabled
                scope.launch {
                    repository.setConfig(KEY_THEME_DARK, enabled.toString())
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

private const val KEY_THEME_DARK = "theme.dark"
private const val KEY_AUTO_LOCK_MS = "auto_lock.millis"
private const val DEFAULT_AUTO_LOCK_MS = 10 * 60_000L

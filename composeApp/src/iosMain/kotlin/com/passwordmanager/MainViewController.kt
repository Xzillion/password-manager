package com.passwordmanager

import androidx.compose.ui.window.ComposeUIViewController
import com.passwordmanager.di.appModule
import org.koin.core.context.startKoin

private var koinStarted = false

fun MainViewController() = run {
    ensureKoinStarted()
    ComposeUIViewController {
        App()
    }
}

private fun ensureKoinStarted() {
    if (!koinStarted) {
        startKoin {
            modules(appModule)
        }
        koinStarted = true
    }
}

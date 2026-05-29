package com.passwordmanager

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.passwordmanager.di.appModule
import org.koin.core.context.startKoin
import java.awt.Dimension

fun main() = application {
    startKoin {
        modules(appModule)
    }

    Window(
        onCloseRequest = ::exitApplication,
        title = "Password Manager",
        state = rememberWindowState()
    ) {
        window.minimumSize = Dimension(800, 600)
        App()
    }
}

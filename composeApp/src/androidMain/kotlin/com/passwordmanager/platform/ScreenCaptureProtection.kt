package com.passwordmanager.platform

import android.app.Activity
import android.content.Context
import android.view.WindowManager
import org.koin.java.KoinJavaComponent.getKoin

actual class ScreenCaptureProtection {
    private var activity: Activity? = null

    init {
        val context: Context = getKoin().get()
        activity = context as? Activity
    }

    actual fun enableProtection() {
        activity?.window?.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
    }

    actual fun disableProtection() {
        activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }
}

actual fun createScreenCaptureProtection(): ScreenCaptureProtection {
    return ScreenCaptureProtection()
}

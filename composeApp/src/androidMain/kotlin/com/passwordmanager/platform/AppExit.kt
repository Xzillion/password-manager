package com.passwordmanager.platform

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import org.koin.java.KoinJavaComponent.getKoin

actual fun requestAppExit(): Boolean {
    ScreenCaptureProtection.currentActivityOrNull()?.let { activity ->
        activity.moveTaskToBack(true)
        return true
    }

    val context: Context = getKoin().get()
    val activity = context.findActivity() ?: return false
    activity.moveTaskToBack(true)
    return true
}

private tailrec fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}

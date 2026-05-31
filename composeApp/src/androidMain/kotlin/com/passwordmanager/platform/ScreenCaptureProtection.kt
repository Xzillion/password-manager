package com.passwordmanager.platform

import android.app.Activity
import android.content.Context
import android.view.WindowManager
import org.koin.java.KoinJavaComponent.getKoin
import java.lang.ref.WeakReference

actual class ScreenCaptureProtection {
    private var activity: Activity? = null

    init {
        val context: Context = getKoin().get()
        activity = context as? Activity
    }

    actual fun enableProtection() {
        if (allowScreenshotsForAutomation) {
            disableProtection()
            return
        }
        currentActivity()?.window?.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
    }

    actual fun disableProtection() {
        currentActivity()?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }

    actual fun isScreenCaptured(): Boolean = false

    actual fun consumeScreenshotDetected(): Boolean = false

    private fun currentActivity(): Activity? {
        return activeActivity?.get() ?: activity
    }

    companion object {
        private var activeActivity: WeakReference<Activity>? = null
        @Volatile
        private var allowScreenshotsForAutomation: Boolean = false

        fun bind(activity: Activity) {
            activeActivity = WeakReference(activity)
        }

        fun unbind(activity: Activity) {
            if (activeActivity?.get() === activity) {
                activeActivity = null
            }
        }

        fun currentActivityOrNull(): Activity? {
            return activeActivity?.get()
        }

        fun setAllowScreenshotsForAutomation(allow: Boolean) {
            allowScreenshotsForAutomation = allow
            if (allow) {
                activeActivity?.get()?.runOnUiThread {
                    activeActivity?.get()?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }
        }
    }
}

actual fun createScreenCaptureProtection(): ScreenCaptureProtection {
    return ScreenCaptureProtection()
}

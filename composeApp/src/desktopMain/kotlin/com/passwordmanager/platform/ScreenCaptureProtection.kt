package com.passwordmanager.platform

actual class ScreenCaptureProtection {
    actual fun enableProtection() {
        // Desktop 平台暂不支持
    }

    actual fun disableProtection() {
        // Desktop 平台暂不支持
    }

    actual fun isScreenCaptured(): Boolean = false

    actual fun consumeScreenshotDetected(): Boolean = false
}

actual fun createScreenCaptureProtection(): ScreenCaptureProtection {
    return ScreenCaptureProtection()
}

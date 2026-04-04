package com.passwordmanager.platform

actual class ScreenCaptureProtection {
    actual fun enableProtection() {
        // iOS 平台暂不支持
    }

    actual fun disableProtection() {
        // iOS 平台暂不支持
    }
}

actual fun createScreenCaptureProtection(): ScreenCaptureProtection {
    return ScreenCaptureProtection()
}

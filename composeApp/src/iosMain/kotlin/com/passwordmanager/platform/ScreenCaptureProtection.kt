package com.passwordmanager.platform

import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSProcessInfo
import platform.UIKit.UIApplicationUserDidTakeScreenshotNotification
import platform.UIKit.UIScreen
import platform.UIKit.UIScreenCapturedDidChangeNotification
import platform.darwin.NSObjectProtocol

actual class ScreenCaptureProtection {
    private val notificationCenter = NSNotificationCenter.defaultCenter
    private var captureObserver: NSObjectProtocol? = null
    private var screenshotObserver: NSObjectProtocol? = null
    private var screenshotDetected = false

    actual fun enableProtection() {
        if (allowScreenshotsForAutomation()) {
            disableProtection()
            return
        }
        if (captureObserver != null && screenshotObserver != null) return

        captureObserver = notificationCenter.addObserverForName(
            name = UIScreenCapturedDidChangeNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue
        ) {
            // State is read through UIScreen.mainScreen.captured.
        }

        screenshotObserver = notificationCenter.addObserverForName(
            name = UIApplicationUserDidTakeScreenshotNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue
        ) {
            screenshotDetected = true
        }
    }

    actual fun disableProtection() {
        captureObserver?.let(notificationCenter::removeObserver)
        screenshotObserver?.let(notificationCenter::removeObserver)
        captureObserver = null
        screenshotObserver = null
        screenshotDetected = false
    }

    actual fun isScreenCaptured(): Boolean {
        if (allowScreenshotsForAutomation()) return false
        return UIScreen.mainScreen.captured
    }

    actual fun consumeScreenshotDetected(): Boolean {
        if (allowScreenshotsForAutomation()) return false
        if (!screenshotDetected) return false
        screenshotDetected = false
        return true
    }

    private fun allowScreenshotsForAutomation(): Boolean {
        return NSProcessInfo.processInfo.environment["PASSWORD_MANAGER_ALLOW_SCREENSHOTS"] == "1"
    }
}

actual fun createScreenCaptureProtection(): ScreenCaptureProtection {
    return ScreenCaptureProtection()
}

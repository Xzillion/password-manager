package com.passwordmanager.platform

import platform.UIKit.UIPasteboard

actual class ClipboardManager {
    actual fun copyText(text: String) {
        UIPasteboard.generalPasteboard.string = text
    }

    actual fun getText(): String? {
        return UIPasteboard.generalPasteboard.string
    }
}

actual fun createClipboardManager(): ClipboardManager = ClipboardManager()

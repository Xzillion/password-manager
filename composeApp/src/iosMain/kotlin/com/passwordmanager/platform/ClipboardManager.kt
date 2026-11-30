package com.passwordmanager.platform

import platform.UIKit.UIPasteboard
import platform.UIKit.UIPasteboardOptionLocalOnly

actual class ClipboardManager {
    actual fun copySensitiveText(text: String) {
        UIPasteboard.generalPasteboard.setItems(
            listOf(mapOf("public.utf8-plain-text" to text)),
            mapOf(UIPasteboardOptionLocalOnly to true)
        )
    }

    actual fun copyText(text: String) {
        UIPasteboard.generalPasteboard.string = text
    }

    actual fun getText(): String? {
        return UIPasteboard.generalPasteboard.string
    }
}

actual fun createClipboardManager(): ClipboardManager = ClipboardManager()

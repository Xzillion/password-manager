package com.passwordmanager.platform

import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

actual class ClipboardManager {
    actual fun copySensitiveText(text: String) = copyText(text)

    private val clipboard = Toolkit.getDefaultToolkit().systemClipboard

    actual fun copyText(text: String) {
        val selection = StringSelection(text)
        clipboard.setContents(selection, selection)
    }

    actual fun getText(): String? {
        return try {
            val contents = clipboard.getContents(null)
            if (contents.isDataFlavorSupported(java.awt.datatransfer.DataFlavor.stringFlavor)) {
                contents.getTransferData(java.awt.datatransfer.DataFlavor.stringFlavor) as? String
            } else null
        } catch (e: Exception) {
            null
        }
    }
}

actual fun createClipboardManager(): ClipboardManager = ClipboardManager()

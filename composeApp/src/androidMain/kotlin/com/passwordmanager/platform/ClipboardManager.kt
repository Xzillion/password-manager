package com.passwordmanager.platform

import android.content.ClipData
import android.content.Context
import org.koin.core.context.GlobalContext

actual class ClipboardManager(private val context: Context) {
    private val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager

    actual fun copyText(text: String) {
        val clip = ClipData.newPlainText("password", text)
        clipboardManager.setPrimaryClip(clip)
    }

    actual fun getText(): String? {
        val clip = clipboardManager.primaryClip
        return if (clip != null && clip.itemCount > 0) {
            clip.getItemAt(0).text?.toString()
        } else null
    }
}

actual fun createClipboardManager(): ClipboardManager {
    val context = GlobalContext.get().get<Context>()
    return ClipboardManager(context)
}

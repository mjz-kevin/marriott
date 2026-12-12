package com.marriott.mrt.v10.core.extensions

import android.content.ClipboardManager
import android.content.Context
import androidx.core.content.getSystemService
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter

fun Context.getFromClipboard(): String? {
    return try {
        val clipboardManager = getSystemService<ClipboardManager>()
        if (clipboardManager != null && clipboardManager.hasPrimaryClip()) {
            clipboardManager.primaryClip?.getItemAt(0)?.text.toString()
        } else {
            null
        }
    } catch (e: Exception) {
        CrashReporter.logWarning("Clipboard", "Failed to get from clipboard: ${e.message}")
        null
    }
}

fun Context.clearClipboard() {
    try {
        val clipboardManager = getSystemService<ClipboardManager>() ?: return
        clipboardManager.clearPrimaryClip()
    } catch (e: Exception) {
        CrashReporter.logWarning("Clipboard", "Failed to clear clipboard: ${e.message}")
    }
}

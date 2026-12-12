package com.marriott.components.view_extensions

import android.content.Context
import android.content.res.Resources
import android.content.res.TypedArray
import android.os.Build
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.view.accessibility.CaptioningManager

/**
 * Utility to check if the Accessibility setting remove motion is enabled.
 *
 * Returns true if the user has elected to not have animations play by default.
 */
fun Context.reduceMotionEnabled(): Boolean {
    return try {
        Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE) == 0f &&
                Settings.Global.getFloat(contentResolver, Settings.Global.TRANSITION_ANIMATION_SCALE) == 0f &&
                Settings.Global.getFloat(contentResolver, Settings.Global.WINDOW_ANIMATION_SCALE) == 0f
    } catch (e: Exception) {
        false
    }
}

/**
 * For APIs 33 and above, audio descriptions can be set as a preference in Accessibility features.
 * If 33 or newer AND the user has it enabled, this will return true.
 * If below 33 or user has it disabled, this will return false.
 */
fun Context.isAudioDescriptionsEnabled(): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val audioManager = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        return audioManager.isAudioDescriptionRequested
    }
    return false
}

/**
 * Returns a pair representing the caption preferences
 */
fun Context.getCaptionPreferences(): Pair<Boolean, String?> {
    val captioningManager = getSystemService(Context.CAPTIONING_SERVICE) as CaptioningManager
    return Pair(captioningManager.isEnabled, captioningManager.locale?.toLanguageTag())
}

/**
 * Safely get a string resource
 *
 * @return the string for the string res id or null if not found
 */
fun TypedArray.getSafeString(index: Int): String? = try {
    getString(index)
} catch (e: Resources.NotFoundException) {
    null
}

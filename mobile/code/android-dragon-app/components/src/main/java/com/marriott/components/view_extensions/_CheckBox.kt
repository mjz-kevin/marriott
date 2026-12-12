package com.marriott.components.view_extensions

import android.content.Context
import android.content.res.Resources
import android.view.View
import android.view.View.IMPORTANT_FOR_ACCESSIBILITY_YES
import android.view.accessibility.AccessibilityEvent
import android.widget.CheckBox
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.marriott.components.R
import com.marriott.mrt.core.logging.TLogger

/**
 * Extension/Binding function to set the button tint for a Material Check Box View.
 *
 * @param colorResId - Color resource for the checkbox.
 */
@BindingAdapter("android:buttonTint")
fun CheckBox.setButtonTint(@ColorRes colorResId: Int) {
    try {
        buttonTintList = ContextCompat.getColorStateList(context, colorResId)
    } catch (e: Resources.NotFoundException) {
        TLogger.e("CheckBox", e.message)
    }
}

/**
 * Extension/Binding function to set the ADA content description on a View that contains a
 * [CheckBox] so that its accessibility role and description behave like the [CheckBox].
 *
 * @param checkableView The view who's accessibility controls should behave like this CheckBox
 * @param contentDescriptionText The text to set as part of the content description. This will be
 * appended to the standard [CheckBox] content description features based on this [CheckBox]'s
 * checked/un-checked state.
 */
@BindingAdapter("checkableView", "contentDescriptionText")
fun CheckBox.setCheckableViewADA(checkableView: View, contentDescriptionText: String?) {
    checkableView.importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
    checkableView.setViewRole(context.getString(R.string.CHECK_BOX_ADA))
    checkableView.contentDescription = getCheckableViewADADescription(context, isChecked, contentDescriptionText)
    setOnCheckedChangeListener { _, isChecked ->
        checkableView.contentDescription = getCheckableViewADADescription(context, isChecked, contentDescriptionText)
        if (isFocused || isAccessibilityFocused) {
            // trigger TalkBack to read the new state if the view is focused
            checkableView.sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED)
        }
    }
}

/**
 * @return the content description that behaves like a [CheckBox] based on the checked state of the
 * [isChecked] parameter.
 */
private fun getCheckableViewADADescription(
    context: Context,
    isChecked: Boolean,
    contentDescriptionText: String?
): String =
        if (isChecked) {
            "${context.getString(R.string.CHECKED_STATE_ADA)}, ${contentDescriptionText.orEmpty()}"
        } else {
            "${context.getString(R.string.UNCHECKED_STATE_ADA)}, ${contentDescriptionText.orEmpty()}"
        }

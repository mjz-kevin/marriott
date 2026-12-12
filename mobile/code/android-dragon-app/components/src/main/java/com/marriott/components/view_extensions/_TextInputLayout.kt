package com.marriott.components.view_extensions

import android.view.View
import androidx.annotation.StringRes
import androidx.databinding.BindingAdapter
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.textfield.TextInputLayout.END_ICON_NONE

/**
 * Extension/Binding function for setting an error message on a TextInputLayout.
 *
 * @param errorMessage - The error message to display to the user. When [null], removes the error.
 */
@BindingAdapter("errorMessage")
fun TextInputLayout.setErrorText(errorMessage: String?) {
    this.error = errorMessage
    this.isErrorEnabled = !error.isNullOrEmpty()
}

/**
 * Extension/Binding function for setting an error message on a TextInputLayout.
 *
 * @param errorMessageResId - The error message to display to the user. When [null], removes the error.
 */
@BindingAdapter("errorMessageResId")
fun TextInputLayout.setErrorResId(@StringRes errorMessageResId: Int?) {
    if (errorMessageResId != null) {
        setErrorText(context.getString(errorMessageResId))
    } else {
        this.isErrorEnabled = false
        this.error = null
    }
}

/**
 * Extension/Binding function for styling a [TextInputLayout] that is conditionally editable.
 * Removes the underline and any dropdown carets.
 *
 * @param isEditable
 */
@BindingAdapter("isEditable")
fun TextInputLayout.setEditable(isEditable: Boolean?) {
    if (isEditable == false) {
        this.boxStrokeWidth = 0 // remove underline
        this.endIconMode = END_ICON_NONE // remove dropdown caret
    }
}

@BindingAdapter("onEndIconClick")
fun TextInputLayout.onEndIconClicked(callback: () -> Unit) {
    this.setEndIconOnClickListener {
        callback.invoke()
    }
}

@BindingAdapter("hintResIdWithVisibility")
fun TextInputLayout.setHintResWithVisibility(@StringRes stringRes: Int) {
    if (stringRes == View.NO_ID) {
        visibility = View.GONE
    } else {
        visibility = View.VISIBLE
        hint = context.getString(stringRes)
    }
}

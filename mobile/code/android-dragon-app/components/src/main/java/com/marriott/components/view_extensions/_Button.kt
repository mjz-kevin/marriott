package com.marriott.components.view_extensions

import android.content.res.Resources
import android.view.MenuInflater
import android.view.View
import android.widget.PopupMenu
import androidx.annotation.DrawableRes
import androidx.annotation.MenuRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.google.android.material.button.MaterialButton
import com.marriott.mrt.core.logging.TLogger

/**
 * Extension/Binding function to set the buttonIcon for a MaterialButton View.
 *
 * @param iconResourceId - Drawable Resource to be used for icon.
 */
@BindingAdapter("android:buttonIcon")
fun MaterialButton.setButtonIcon(@DrawableRes iconResourceId: Int) {
    icon = try {
        ContextCompat.getDrawable(context, iconResourceId)
    } catch (e: Resources.NotFoundException) {
        null
    }
}

/**
 * Extension/Binding function to set the buttonIcon for a MaterialButton View.
 *
 * @param iconResourceId - Drawable Resource to be used for icon.
 */
@BindingAdapter("buttonIconWithVisibility")
fun MaterialButton.setButtonIconWithVisibility(@DrawableRes iconResourceId: Int?) {
    try {
        if (iconResourceId != null && iconResourceId != 0) {
            visibility = View.VISIBLE
            icon = ContextCompat.getDrawable(context, iconResourceId)
        } else {
            visibility = View.GONE
        }
    } catch (e: Resources.NotFoundException) {
        visibility = View.GONE
    }
}

@BindingAdapter("menuItem")
fun MaterialButton.showPopupMenu(@MenuRes menuItem: Int) {
    try {
        this.setOnClickListener {
            val popup = PopupMenu(context, this)
            val inflater: MenuInflater = popup.menuInflater
            inflater.inflate(menuItem, popup.menu)
            popup.show()
        }
    } catch (e: Resources.NotFoundException) {
        TLogger.e("Button", e.message)
    }
}

/**
 * Extension/Binding function that will set a button to Gone if the text provided to it is empty
 *
 * @param bodyText - text to be used in determining visibility
 */
@BindingAdapter("buttonTextWithVisibility")
fun MaterialButton.setButtonTextWithVisibility(bodyText: String?) {
    if (bodyText.isNullOrEmpty()) {
        visibility = View.GONE
    } else {
        visibility = View.VISIBLE
        text = bodyText
    }
}

/**
 * Extension/Binding function that will set a button to Gone if the text resource ID provided to it is empty
 *
 * @param textResId - text resource ID to be used in determining visibility
 */
@BindingAdapter("buttonTextResIdWithVisibility")
fun MaterialButton.setButtonTextResIdWithVisibility(@StringRes textResId: Int?) {
    if (textResId == null || textResId == 0) {
        visibility = View.GONE
    } else {
        visibility = View.VISIBLE
        text = context.getString(textResId)
    }
}

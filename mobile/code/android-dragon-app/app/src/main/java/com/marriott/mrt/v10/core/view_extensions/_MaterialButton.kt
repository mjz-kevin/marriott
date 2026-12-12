package com.marriott.mrt.v10.core.view_extensions

import android.content.res.Resources
import android.view.View
import androidx.annotation.DrawableRes
import androidx.databinding.BindingAdapter
import com.google.android.material.button.MaterialButton
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar

/**
 * On CTA click, verify user has internet connectivity.
 * If so, continue with process.
 * If not, display snack bar "app offline" message
 */
@BindingAdapter("onClickIfConnected")
fun MaterialButton.setOnClickIfConnected(successCallBack: () -> Unit) {
    setOnClickListener {
        if (DeviceUtils.isDeviceConnected(context)) {
            successCallBack()
        } else {
            MRTSnackbar.makeAlertWithUserDismiss(rootView, R.string.APP_OFFLINE).show()
        }
    }
}

/**
 * Extension function that hides a MaterialButton in the event that an invalid resource is provided.
 * View is set to Gone if not provided, visible if valid.
 *
 * @param resource - Resource id for drawable
 */
@BindingAdapter("srcWithVisibility")
fun MaterialButton.setDrawableWithVisibility(@DrawableRes resource: Int?) {
    try {
        if (resource != null && resource != 0 && resource != Int.MIN_VALUE) {
            visibility = View.VISIBLE
            setIconResource(resource)
        } else {
            visibility = View.GONE
        }
    } catch (e: Resources.NotFoundException) {
        visibility = View.GONE
    }
}

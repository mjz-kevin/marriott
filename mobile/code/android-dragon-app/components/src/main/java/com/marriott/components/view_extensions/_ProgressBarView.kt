package com.marriott.components.view_extensions

import android.content.res.ColorStateList
import android.widget.ProgressBar
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.marriott.mrt.core.logging.TLogger

/**
 * Extension/Binding function to set the color to progress bar
 *
 * @param progressColor - Color resource to be used for progress bar
 */

@BindingAdapter("progressColor")
fun ProgressBar.setProgressColor(@ColorRes progressColor: Int) {
    try {
        progressTintList =
            ColorStateList.valueOf(ContextCompat.getColor(context, progressColor))
    } catch (exception: Exception) {
        TLogger.e("ProgressBar", exception.message)
    }
}

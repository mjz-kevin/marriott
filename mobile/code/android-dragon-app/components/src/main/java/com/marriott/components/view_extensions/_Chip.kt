package com.marriott.components.view_extensions

import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.google.android.material.chip.Chip

/**
 * Extension function that sets the start drawable on the Chip given a icon resource ID.
 *
 * @param iconResId icon resource ID
 */
@BindingAdapter("chipStartIcon")
fun Chip.setChipStartIcon(@DrawableRes iconResId: Int?) {
    if (iconResId == null || iconResId == Int.MIN_VALUE || iconResId == 0) {
        return
    }
    chipIcon = ContextCompat.getDrawable(context, iconResId)
}

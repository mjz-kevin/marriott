package com.marriott.components.view_extensions

import android.view.Gravity
import android.view.WindowManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

/**
 * Extension function that will set a dialog fragment max height by percentage
 *
 * @param maxHeightPercent - percent of the screen to set as max height
 * @param gravity placement in the window
 */
fun BottomSheetDialogFragment.setMaxHeightPercent(
        maxHeightPercent: Double,
        gravity: Int = Gravity.BOTTOM
) {
    dialog?.window?.let {
        val params: WindowManager.LayoutParams = it.attributes
        params.height = (resources.displayMetrics.heightPixels * maxHeightPercent).toInt()
        params.gravity = gravity
        it.attributes = params
    }
}

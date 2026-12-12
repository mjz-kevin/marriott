package com.marriott.mrt.v10.features.booking.sub_features.search_results.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup.LayoutParams
import androidx.core.graphics.createBitmap

object OffScreenViewRenderUtil {

    fun generateBitmap(view: View): Bitmap {
        // measure
        val (measuredWidth, measuredHeight) = getViewMeasuredSize(view)

        // layout
        view.layout(0, 0, measuredWidth, measuredHeight)

        // generate bitmap
        val bitmap = createBitmap(view.measuredWidth, view.measuredHeight, Bitmap.Config.ARGB_4444)
        val canvas = Canvas(bitmap)
        view.draw(canvas)

        return bitmap
    }

    private fun getViewMeasuredSize(view: View): Pair<Int, Int> {
        if (view.isLaidOut) {
            return Pair(view.measuredWidth, view.measuredHeight)
        }

        val layoutParams = view.layoutParams ?: LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT
        )

        val widthSpec = getMeasureSpec(
                layoutParams.width,
                view.context.resources.displayMetrics.widthPixels
        )

        val heightSpec = getMeasureSpec(
                layoutParams.height,
                view.context.resources.displayMetrics.heightPixels
        )

        view.measure(widthSpec, heightSpec)

        return Pair(view.measuredWidth, view.measuredHeight)
    }

    private fun getMeasureSpec(paramSize: Int, maxSize: Int): Int {
        return when (paramSize) {
            LayoutParams.MATCH_PARENT -> View.MeasureSpec.makeMeasureSpec(maxSize, View.MeasureSpec.EXACTLY)
            LayoutParams.WRAP_CONTENT -> View.MeasureSpec.makeMeasureSpec(maxSize, View.MeasureSpec.AT_MOST)
            else -> View.MeasureSpec.makeMeasureSpec(paramSize, View.MeasureSpec.EXACTLY)
        }
    }
}
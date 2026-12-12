package com.marriott.components.view_extensions

import android.content.Context
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import androidx.annotation.FloatRange
import androidx.core.util.TypedValueCompat
import androidx.core.view.updateLayoutParams
import androidx.databinding.BindingAdapter
import kotlin.math.roundToInt

sealed interface LayoutSize {

    object MatchParent : LayoutSize
    object WrapContent : LayoutSize

    data class PX(@FloatRange(0.0, Float.MAX_VALUE.toDouble()) val value: Float) : LayoutSize
    data class DP(@FloatRange(0.0, Float.MAX_VALUE.toDouble()) val value: Float) : LayoutSize
    data class SP(@FloatRange(0.0, Float.MAX_VALUE.toDouble()) val value: Float) : LayoutSize
}

@BindingAdapter("layout_width")
fun View.setLayoutWidth(width: LayoutSize?) {
    when (width) {
        is LayoutSize.DP -> setWidthFromInt(width.value.dpToPx(this.context))
        is LayoutSize.SP -> setWidthFromInt(width.value.spToPx(this.context))
        is LayoutSize.PX -> setWidthFromInt(width.value.roundToInt())
        LayoutSize.MatchParent -> setWidthFromInt(ViewGroup.LayoutParams.MATCH_PARENT)
        LayoutSize.WrapContent,
        null -> setWidthFromInt(ViewGroup.LayoutParams.WRAP_CONTENT)
    }
}

@BindingAdapter("layout_height")
fun View.setLayoutHeight(height: LayoutSize?) {
    when (height) {
        is LayoutSize.DP -> setHeightFromInt(height.value.dpToPx(this.context))
        is LayoutSize.SP -> setHeightFromInt(height.value.spToPx(this.context))
        is LayoutSize.PX -> setHeightFromInt(height.value.roundToInt())
        LayoutSize.MatchParent -> setHeightFromInt(ViewGroup.LayoutParams.MATCH_PARENT)
        LayoutSize.WrapContent,
        null -> setHeightFromInt(ViewGroup.LayoutParams.WRAP_CONTENT)
    }
}

@BindingAdapter(value = ["layout_width", "layout_height"], requireAll = false)
fun View.setLayoutSize(width: LayoutSize?, height: LayoutSize?) {
    setLayoutWidth(width)
    setLayoutHeight(height)
}

private fun View.setWidthFromInt(width: Int) {
    updateLayoutParams {
        this.width = width
    }
}

private fun View.setHeightFromInt(height: Int) {
    updateLayoutParams {
        this.height = height
    }
}

fun Float.applyDimension(@TypedValueCompat.ComplexDimensionUnit unit: Int, context: Context): Int {
    return TypedValue.applyDimension(unit, this, context.resources.displayMetrics).roundToInt()
}

fun Float.dpToPx(context: Context): Int {
    return applyDimension(TypedValue.COMPLEX_UNIT_DIP, context)
}

fun Float.spToPx(context: Context): Int {
    return applyDimension(TypedValue.COMPLEX_UNIT_SP, context)
}
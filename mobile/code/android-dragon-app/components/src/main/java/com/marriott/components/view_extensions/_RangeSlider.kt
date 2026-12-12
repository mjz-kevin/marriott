package com.marriott.components.view_extensions

import androidx.databinding.BindingAdapter
import com.google.android.material.slider.RangeSlider
import com.marriott.mrt.core.logging.TLogger

/**
 * Extension / Binding function for setting a change listener on a Range Slider.
 *
 * @param callback - The function to be called after the range slider interaction is complete.
 * [callback] must be a higher order function.
 */
@BindingAdapter("onRangeSliderChange")
fun RangeSlider.setOnRangeSliderChange(callback: ((List<Float>) -> Unit)?) {
    this.addOnChangeListener(
        RangeSlider.OnChangeListener { slider, _, _ ->
        callback?.invoke(slider.values)
    }
    )
}

/**
 * Extension / Binding function for setting the selected min value on a RangeSlider,
 * only if it has changed and is within the valid range.
 */
@BindingAdapter("selectedMin")
fun RangeSlider.setSelectedMin(selectedMin: Int?) {
    selectedMin?.let {
        if (values.first() != it.toFloat() && this.isInRange(selectedMin.toFloat())) {
            val list = values
            list[0] = it.toFloat()
            values = list
        }
    }
}

/**
 * Extension / Binding function for setting the selected max value on a RangeSlider,
 * only if it has changed and is within the valid range.
 */
@BindingAdapter("selectedMax")
fun RangeSlider.setSelectedMax(selectedMax: Int?) {
    selectedMax?.let {
        if (values.last() != it.toFloat() && this.isInRange(selectedMax.toFloat())) {
            val list = values
            list[values.size - 1] = it.toFloat()
            values = list
        }
    }
}

/**
 * Extension / Binding function for setting min / max range values on a Range Slider.
 * Must use this custom one because using the built in android:valueFrom / android:valueTo
 * receives an "IllegalStateException: valueFrom(0.0) must be smaller than valueTo(0.0)"
 * due to LiveData not being initialized yet when view item layout is inflated.
 *
 * Will try to update min, then max. If the min could not be set because the max
 * needed to be updated first, will retry updating min afterwards.
 *
 * @param min the minimum selectable value on the RangeSlider
 * @param max the maximum selectable value on the RangeSlider
 */
@BindingAdapter("minValue", "maxValue", requireAll = true)
fun RangeSlider.setSliderRange(min: Int?, max: Int?): Boolean? {
    if (min != null && max != null) {
        adjustSelectionWithinNewRange(min, max)

        var minUpdated = this.updateSliderMin(min)
        val maxUpdated = this.updateSliderMax(max)
        if (!minUpdated) { // retry update on slider min if range prevented it
            minUpdated = this.updateSliderMin(min)
        }
        return minUpdated && maxUpdated
    }
    return null
}

/**
 * Extension function to safely update RangeSlider's minimum range [valueFrom].
 * Can only set the new minimum value as long as it is less than the maximum.
 * Will also readjust the selected values as necessary to ensure they are within valid range.
 * Returns whether or not the update was successful.
 */
private fun RangeSlider.updateSliderMin(min: Int): Boolean =
        if (min < this.valueTo) {
            this.valueFrom = min.toFloat()
            true
        } else {
            TLogger.e("RangeSlider", "valueFrom [$min] must be less than valueTo [${this.valueTo}]")
            false
        }

/**
 * Extension function to safely update RangeSlider's maximum range [valueTo].
 * Can only set the new maximum value as long as it is greater than the minimum.
 * Will also readjust the selected values as necessary to ensure they are within valid range.
 * Returns whether or not the update was successful.
 */
private fun RangeSlider.updateSliderMax(max: Int): Boolean =
        if (max > this.valueFrom) {
            this.valueTo = max.toFloat()
            true
        } else {
            TLogger.e("RangeSlider", "valueTo [$max] must be greater than valueFrom [${this.valueFrom}]")
            false
        }

/**
 * Extension function to check if the [selection] is within the RangeSlider's valid range.
 */
private fun RangeSlider.isInRange(selection: Float): Boolean =
        selection in this.valueFrom..this.valueTo

/**
 * Ensures the RangeSlider's current selections are valid within the new range.
 * If the selection would no longer in range, will reset entire selection to the appropriate min / max.
 *
 * Without this check, the app will crash when updating the View for RangeSlider's min / max range
 * if it causes the previously selected values to become invalid (out-of-range).
 */
private fun RangeSlider.adjustSelectionWithinNewRange(min: Int, max: Int) {
    if (values.isNotEmpty() &&
            (values.first().toInt() !in min..max || values.last().toInt() !in min..max)
    ) {
        this.valueFrom = Float.MIN_VALUE
        this.valueTo = Float.MAX_VALUE

        values = listOf(min.toFloat(), max.toFloat())
    }
}

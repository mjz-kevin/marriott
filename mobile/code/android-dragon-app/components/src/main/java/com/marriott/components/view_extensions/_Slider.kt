package com.marriott.components.view_extensions

import androidx.databinding.BindingAdapter
import com.google.android.material.slider.Slider

/**
 * Extension / Binding function for setting a change listener on a Slider.
 *
 * @param callback - The function to be called after the slider interaction is complete.
 * [callback] must be a higher order function.
 */
@BindingAdapter("onSliderChange")
fun Slider.setOnSliderChange(callback: ((Float) -> Unit)?) {
    this.addOnChangeListener(
            Slider.OnChangeListener { slider, _, _ ->
                callback?.invoke(slider.value)
            }
    )
}

/**
 * Extension / Binding adapter to set the value of a slider.
 *
 * @param value - The new value to set
 */
@BindingAdapter("sliderValue")
fun Slider.setSliderValue(value: Float) {
   this.value = value
}

package com.marriott.components.view_extensions

import androidx.databinding.BindingAdapter
import com.google.android.material.switchmaterial.SwitchMaterial

/**
 * Extension/Binding function for setting a checked change listener.
 *
 * @param callback - The function to be called after the checked state is changed.
 * [callback] must be a higher order function.
 *
 */
@BindingAdapter("checkedChangeListener")
fun SwitchMaterial.addCheckedChangeListener(callback: (Boolean) -> Unit) =
    this.setOnCheckedChangeListener { _, isChecked -> callback.invoke(isChecked) }

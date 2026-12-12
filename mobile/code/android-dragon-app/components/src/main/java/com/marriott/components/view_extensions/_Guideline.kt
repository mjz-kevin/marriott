package com.marriott.components.view_extensions

import androidx.constraintlayout.widget.Guideline
import androidx.databinding.BindingAdapter

/**
 * Extension/Binding function to set the guideline's begin margin
 *
 * @param margin - margin in px
 */
@BindingAdapter("layout_constraintGuide_begin")
fun Guideline.setConstraintGuideBegin(margin: Int) {
    this.setGuidelineBegin(margin)
}

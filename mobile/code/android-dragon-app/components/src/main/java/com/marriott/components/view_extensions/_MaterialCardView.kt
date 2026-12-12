package com.marriott.components.view_extensions

import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.google.android.material.card.MaterialCardView
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.logging.TLogger

/**
 * Set content description for card tiles with navigation.
 */
@BindingAdapter("index", "loadMoreResId", "size", "stringResId", "tileDescription")
fun MaterialCardView.setHomeTileItemContentDescription(
        index: Int,
        loadMoreResId: Int,
        size: Int,
        stringResId: Int,
        tileDescription: String?
) {
    var altText = context.getString(stringResId, index, size, tileDescription.orEmpty())
    if (index != size) {
        altText += context.getString(loadMoreResId)
    }
    this.contentDescription = altText
}

/**
 * Set a card's stroke color from a [ColorRes] value.
 */
@BindingAdapter("strokeColorRes")
fun MaterialCardView.setStrokeColor(@ColorRes colorRes: Int?) {
    colorRes?.zeroOrNegativeToNull()?.let {
        this.strokeColor = ContextCompat.getColor(context, it)
    }
}

/**
 * Set a card's stroke width from a [DimenRes] value
 */
@BindingAdapter("strokeWidthRes")
fun MaterialCardView.setWidth(@DimenRes width: Int) {
    if (width != 0) {
        try {
            this.strokeWidth = resources.getDimension(width).toInt()
        } catch (e: Exception) {
            TLogger.e("strokeWidthRes", e.message)
        }
    }
}

/**
 * Set a card's elevation from a [DimenRes] value
 */
@BindingAdapter("cardElevationRes")
fun MaterialCardView.setCardElevation(@DimenRes elevation: Int) {
    if (elevation != 0) {
        try {
            this.cardElevation = resources.getDimension(elevation)
        } catch (e: Exception) {
            TLogger.e("strokeWidthRes", e.message)
        }
    }
}

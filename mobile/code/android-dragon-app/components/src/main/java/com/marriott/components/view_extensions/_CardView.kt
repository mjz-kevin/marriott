package com.marriott.components.view_extensions

import android.util.TypedValue
import androidx.annotation.ColorRes
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.databinding.BindingAdapter

/**
 * Extension function and binding adapter for setting radius to a Card View
 * @param cardCornerRadius - radius
 */
@BindingAdapter("cornerRadius")
fun CardView.setCardCornerRadius(cardCornerRadius: Float?) {
    radius = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            cardCornerRadius ?: 0f,
            resources.displayMetrics
    )
}

/**
 * Extension function and binding adapter for setting background color to a Card View
 * @param cardBackgroundColorRes - resource ID of the background color
 */
@BindingAdapter("cardBackgroundColorRes")
fun CardView.setCardBackgroundColorRes(@ColorRes cardBackgroundColorRes: Int) {
    if (cardBackgroundColorRes != 0 && cardBackgroundColorRes != Int.MIN_VALUE) {
        setCardBackgroundColor(ContextCompat.getColor(this.context, cardBackgroundColorRes))
    }
}

@BindingAdapter("cardBackgroundColorRes", "cardBackgroundAlpha")
fun CardView.setCardBackgroundColorResWithAlpha(@ColorRes cardBackgroundColorRes: Int, cardBackgroundAlpha: Int) {
    if (cardBackgroundColorRes != 0 && cardBackgroundColorRes != Int.MIN_VALUE) {
        setCardBackgroundColor(
                ColorUtils.setAlphaComponent(
                        ContextCompat.getColor(this.context, cardBackgroundColorRes),
                        cardBackgroundAlpha
                )
        )
    }
}

package com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter

import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.ScaleDrawable
import android.widget.ProgressBar
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.marriott.mrt.R
import com.marriott.mrt.core.logging.TLogger

private const val ARC_ANIMATION_DELAY_IN_MILLIS = 100L
private var nightsVal = 0

/**
 * Created by vjoy121 on 05/05/2021
 *
 * Binding adapters related to My Account screen
 */

/**
 * This function sets the drawable provided to the Progress bar Scale
 * Drawable changes the progress based on the promotion data Layer
 * Drawable uses the @+id/progress id and sets the drawable to this
 *
 * @param drawableRes - Drawable resource that needs to be set for
 *     progress bar
 */
@BindingAdapter("progressDrawable")
fun ProgressBar.setProgressDrawable(@DrawableRes drawableRes: Int) {
    val layerDrawable = this.progressDrawable as? LayerDrawable
    val scaleDrawable = layerDrawable?.findDrawableByLayerId(R.id.progress) as? ScaleDrawable

    try {
        scaleDrawable?.drawable =
                ContextCompat.getDrawable(this.context, drawableRes)
    } catch (exception: Exception) {
        //Do nothing
        TLogger.d("DRAWABLE", "Invalid drawable")
    }
}
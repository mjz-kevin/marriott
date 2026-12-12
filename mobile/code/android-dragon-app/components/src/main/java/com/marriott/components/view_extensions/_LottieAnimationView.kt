package com.marriott.components.view_extensions

import android.content.res.Resources
import android.view.View
import androidx.annotation.RawRes
import androidx.databinding.BindingAdapter
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.findViewTreeLifecycleOwner
import com.airbnb.lottie.LottieAnimationView

/**
 * Extension function that hides an Lottie Animation View in the event that an invalid resource is provided.
 * View is set to Gone if not provided, visible if valid.
 *
 * @param resource - Resource id for Animation
 */
@BindingAdapter("srcWithVisibility")
fun LottieAnimationView.setRawResource(@RawRes resource: Int?) {
    try {
        if (resource != null && resource != 0 && resource != Int.MIN_VALUE) {
            visibility = View.VISIBLE
            setAnimation(resource)
        } else {
            visibility = View.GONE
        }
    } catch (e: Resources.NotFoundException) {
        visibility = View.GONE
    }
}

/**
 * Sets your Lottie Animation to play one time every time onResume is fired and then stop when
 * onPause is fired.
 */
@BindingAdapter("lottie_autoPlayOnResume")
fun LottieAnimationView.autoPlayOnResume(playOnResume: Boolean) {
    if (playOnResume) {
        val lifecycleOwner = findViewTreeLifecycleOwner()
        lifecycleOwner?.lifecycle?.addObserver(
                LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> {
                            playAnimation()
                        }

                        Lifecycle.Event.ON_PAUSE -> {
                            pauseAnimation()
                        }

                        else -> {
                            //Not used
                        }
                    }
                }
        )
    }
}

package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.helpers

import android.animation.ValueAnimator
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.view.View
import androidx.annotation.RequiresApi
import androidx.core.animation.doOnEnd
import androidx.core.animation.doOnStart
import com.marriott.mrt.v10.core.util.resumeSafe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

private const val VALUE_ANIMATOR_START = 0.001f
private const val VALUE_ANIMATOR_END = 1f

/**
 * Blurs a view by the amount given over the given duration in milliseconds.
 *
 * @param amount The amount of pixels you want to blur by.
 * @param duration The amount of time in milliseconds you want the animation to last.
 */
@RequiresApi(Build.VERSION_CODES.S)
suspend fun View.blur(
        amount: Float,
        duration: Long,
) = createAnimation(duration = duration) { progress ->
    if (progress == 0f) {
        this.setRenderEffect(null)
        return@createAnimation
    }
    this.setRenderEffect(
            RenderEffect.createBlurEffect(
                    progress * amount,
                    progress * amount,
                    Shader.TileMode.CLAMP
            )
    )
}

/**
 * Un-Blurs a view by the amount given over the given duration in milliseconds.
 *
 * @param from The amount of pixels you want to un-blur from.
 * @param duration The amount of time in milliseconds you want the animation to last.
 */
@RequiresApi(Build.VERSION_CODES.S)
suspend fun View.unblur(
        from: Float,
        duration: Long,
) = createAnimation(duration = duration) { progress ->
    if (1f - progress <= 0f) {
        this.setRenderEffect(null)
    } else {
        this.setRenderEffect(
                RenderEffect.createBlurEffect(
                        (1f - progress) * from,
                        (1f - progress) * from,
                        Shader.TileMode.CLAMP
                )
        )
    }
}

/**
 * Sets the view Visible and ensures the alpha is also set to 1.
 *
 * @param also A function that is run after the visibility and alpha are set so that you can run
 * additional code against the view.
 */
fun <T : View> T.setViewVisible(also: T.() -> Unit = {}) {
    this.alpha = 1f
    this.visibility = View.VISIBLE
    also(this)
}

/**
 * Sets the view Invisible and ensures the alpha is also set to 0.
 *
 * @param also A function that is run after the visibility and alpha are set so that you can run
 * additional code against the view.
 */
fun <T : View> T.setViewInvisible(also: T.() -> Unit = {}) {
    this.alpha = 0f
    this.visibility = View.INVISIBLE
    also(this)
}

/**
 * A convenience function that lets you set a list of views to Visible.
 */
fun List<View>.setViewsVisible() {
    this.forEach {
        it.setViewVisible()
    }
}

/**
 * A convenience function that lets you set a list of views to Invisible.
 */
fun List<View>.setViewsInvisible() {
    this.forEach {
        it.setViewInvisible()
    }
}

/**
 * A function that fades a view in over the duration in milliseconds.
 *
 * @param duration The duration of the animation in milliseconds.
 */
suspend fun View.fadeInView(duration: Long) = createAnimation(
        duration = duration,
        onStart = {
            this.visibility = View.VISIBLE
            this.alpha = 0f
        },
) { progress ->
    this.alpha = progress
}

/**
 * A function that fades a view out over the duration in milliseconds.
 *
 * @param duration The duration of the animation in milliseconds.
 */
suspend fun View.fadeOutView(duration: Long) = createAnimation(
        duration = duration,
        onStart = {
            this.visibility = View.VISIBLE
            this.alpha = 1f
        },
        onEnd = {
            this.alpha = 0f
            this.visibility = View.INVISIBLE
        }
) { progress ->
    this.alpha = 1f - progress
}

/**
 * A convenience function that lets you fade a list of views in at the same time.
 */
suspend fun List<View>.fadeInViews(duration: Long) = withContext(Dispatchers.Main) {
    this@fadeInViews.map { async { it.fadeInView(duration = duration) } }
            .awaitAll()
}

/**
 * A convenience function that lets you fade a list of views out at the same time.
 */
suspend fun List<View>.fadeOutViews(duration: Long) = withContext(Dispatchers.Main) {
    this@fadeOutViews.map { async { it.fadeOutView(duration = duration) } }
            .awaitAll()
}

/**
 * A function that lets you create a suspend animation.
 *
 * @param duration The duration in milliseconds.
 * @param onStart A function for things to do when the animation starts.
 * @param onEnd A function for things to do when the animation ends.
 * @param onUpdate A function that gives the current animation duration so th at you can perform
 * the animation.
 */
suspend fun createAnimation(
        duration: Long,
        onStart: () -> Unit = {},
        onEnd: () -> Unit = {},
        onUpdate: (Float) -> Unit,
) = suspendCancellableCoroutine { continuation ->
    ValueAnimator.ofFloat(VALUE_ANIMATOR_START, VALUE_ANIMATOR_END).apply {
        this.duration = duration
        doOnStart {
            onStart()
        }
        doOnEnd {
            onEnd()
            continuation.resumeSafe(Unit)
        }
        addUpdateListener { onUpdate(it.animatedFraction) }
        start()
    }
}

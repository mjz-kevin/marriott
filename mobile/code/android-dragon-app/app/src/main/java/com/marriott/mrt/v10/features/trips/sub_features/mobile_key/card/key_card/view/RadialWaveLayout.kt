package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.view

import android.R.attr.strokeWidth
import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import androidx.core.animation.doOnEnd
import androidx.core.content.ContextCompat
import com.marriott.mrt.R

/**
 * A layout that animates radial waves.
 */
class RadialWaveLayout @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    companion object {
        private const val RADIAL_WAVE_COUNT = 3
        private const val DURATION = 1500L
        private const val DELAY = 500L
        private const val ALPHA_START = 0.38f
        private const val ALPHA_END = 0f
        private const val SCALE_START = 1.0f
        private const val SCALE_END = 6.6667f
    }

    /**
     * The radial waves that are animated by this view.
     * This will always have size equal to [RADIAL_WAVE_COUNT].
     */
    private val childViews = mutableListOf<RadialWave>()

    /**
     * The start radius of each radial wave.
     */
    private var waveRadius = resources.getDimension(R.dimen.space_xxlarge)

    /**
     * The style & color used to draw each radial wave.
     */
    private val paint: Paint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.neutral_35)
        isAntiAlias = true
        style = Paint.Style.FILL
        strokeWidth = 0f
    }

    /**
     * Whether this view is currently animating.
     */
    private var isAnimationRunning = false

    /**
     * Contains the Animator objects used to animate the radial waves.
     */
    private val animatorSet = AnimatorSet().apply {
        interpolator = DecelerateInterpolator()
        doOnEnd {
            if (isAnimationRunning) {
                start()
            }
        }
    }

    init {
        initChildViews()
    }

    /**
     * Initializes the [RadialWave] children that are added to this view and animated when [start] is called.
     */
    private fun initChildViews() {
        val animatorList = mutableListOf<Animator>()

        for (i in 1..RADIAL_WAVE_COUNT) {
            val waveView = RadialWave(context)
            val layoutParams = LayoutParams(
                    /* width = */ 2 * (waveRadius + strokeWidth).toInt(),
                    /* height = */ 2 * (waveRadius + strokeWidth).toInt(),
                    /* gravity = */ Gravity.CENTER
            )
            // Add waveView as a child view
            addView(waveView, layoutParams)
            // Create animators to scale and fade waveView
            animatorList += buildAnimators(waveView, i * DELAY)
            // Keep reference to waveView so we can
            childViews.add(waveView)
        }

        animatorSet.playTogether(animatorList)
    }

    /**
     * Returns Animator objects that can be used to scale and fade [view].
     *
     * @param view the target view to be animated.
     * @param delay the milliseconds to delay starting the animations after start() is called.
     */
    private fun buildAnimators(view: RadialWave, delay: Long): List<Animator> {
        return listOf(
                ObjectAnimator.ofFloat(view, "ScaleX", SCALE_START, SCALE_END).apply {
                    repeatMode = ObjectAnimator.RESTART
                    startDelay = delay
                    duration = DURATION
                },
                ObjectAnimator.ofFloat(view, "ScaleY", SCALE_START, SCALE_END).apply {
                    repeatMode = ObjectAnimator.RESTART
                    startDelay = delay
                    duration = DURATION
                },
                ObjectAnimator.ofFloat(view, "Alpha", ALPHA_START, ALPHA_END).apply {
                    repeatMode = ObjectAnimator.RESTART
                    startDelay = delay
                    duration = DURATION
                }
        )
    }

    /**
     * Call this to start animating radial waves.
     */
    fun start() {
        if (isAnimationRunning) {
            return
        }
        isAnimationRunning = true
        animatorSet.start()
    }

    /**
     * Call this to stop animating radial waves.
     */
    fun stop() {
        isAnimationRunning = false
        animatorSet.end()
        childViews.forEach { it.clearAnimation() }
    }

    /**
     * A circle with radius of [waveRadius].
     */
    inner class RadialWave @JvmOverloads constructor(
            context: Context,
            attrs: AttributeSet? = null,
            defStyleAttr: Int = 0
    ) : View(context, attrs, defStyleAttr) {

        override fun onDraw(canvas: Canvas) {
            val centerX = width / 2
            val centerY = height / 2
            canvas.drawCircle(centerX.toFloat(), centerY.toFloat(), waveRadius, paint)
        }
    }

}

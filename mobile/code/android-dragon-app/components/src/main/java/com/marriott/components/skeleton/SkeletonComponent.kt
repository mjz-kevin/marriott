package com.marriott.components.skeleton

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.view.doOnLayout
import com.google.android.material.card.MaterialCardView
import com.marriott.components.R

/**
 * Component that can be used to add shimmer effects for a skeleton loading layout.
 * Extends CardView and can use attributes such as cardCornerRadius. The "shimmer" for this view
 * comes from the bg_shimmer_gradient gradient drawable resource.
 *
<com.marriott.components.skeleton.SkeletonComponent
android:id="@+id/gallery_skeleton_component"
android:layout_width="match_parent"
android:layout_height="160dp"
app:layout_constraintEnd_toEndOf="parent"
app:layout_constraintStart_toStartOf="parent"
app:skeleton_background="@color/card_border_default"
app:cardCornerRadius="@dimen/border_radius_card_default"
app:layout_constraintTop_toTopOf="parent" />
 */
class SkeletonComponent @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : MaterialCardView(context, attrs, defStyleAttr) {

    private val shimmerSpeedPxPerMs = 1.4f
    private var shimmerDrawable: Drawable? = null
    private var shimmerAnimator: ValueAnimator? = null
    private var shimmerPosition: Float = 0f
    private var shimmerWidth: Int = 0

    init {
        elevation = 0f // remove elevation from the view.
        importantForAccessibility =
                IMPORTANT_FOR_ACCESSIBILITY_NO // we don't want to read this view out.

        setupBackground(attrs)
        doOnLayout {
            // set up the shimmer on layout to ensure dimensions are correct
            setupShimmer()
            startShimmerAnimation()
        }
    }

    override fun onDraw(canvas: Canvas) {
        shimmerDrawable?.setBounds(
                (shimmerPosition - shimmerWidth).toInt(),
                0,
                shimmerPosition.toInt(),
                height
        )
        shimmerDrawable?.draw(canvas)
        super.onDraw(canvas)
    }

    /**
     * If the view has be attached to the window, ensure the shimmer animation is resumed.
     */
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        shimmerAnimator?.resume()
    }

    /**
     * If the view has been detached from the window, pause the shimmer animation.
     */
    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        shimmerAnimator?.pause()
    }

    /**
     * If the view is no longer visible, pause the shimmer animation.
     */
    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        if (visibility == View.VISIBLE) {
            shimmerAnimator?.resume()
        } else {
            shimmerAnimator?.pause()
        }
    }

    /**
     * Set the background of this [MaterialCardView] from the "skeleton_background" attribute. This
     * attribute is set at the theme level, but can also be overridden by any individual layout.
     */
    private fun setupBackground(attrs: AttributeSet?) {
        attrs?.let {
            // Obtain a typed array of attributes
            val typedArray = context.theme.obtainStyledAttributes(
                    attrs,
                    R.styleable.SkeletonComponent,
                    0,
                    0
            )

            val background =
                    typedArray.getColor(R.styleable.SkeletonComponent_skeleton_background, -1)
            if (background != -1) {
                setCardBackgroundColor(background)
            }
        }
    }

    /**
     * Inflate the shimmer gradient resource and initialize it outside of the view so it can be
     * animated in later.
     */
    private fun setupShimmer() {
        shimmerDrawable = ContextCompat.getDrawable(context, R.drawable.bg_shimmer_gradient)
        // use the full width to ensure all shimmers on a screen animate the same
        shimmerWidth = context.resources.displayMetrics.widthPixels
        shimmerDrawable?.setBounds(-shimmerWidth, 0, 0, height)
    }

    /**
     * Start animating the shimmer gradient across the view. This will update the [shimmerPosition]
     * value and invalidate the view so it draws itself again with the new position.
     */
    private fun startShimmerAnimation() {
        if (shimmerAnimator == null) {
            shimmerAnimator = ValueAnimator.ofFloat(0f, shimmerWidth * 2f).apply {
                duration = ((shimmerWidth * 2f) / shimmerSpeedPxPerMs).toLong()
                startDelay = duration / 2
                addUpdateListener {
                    shimmerPosition = animatedValue as Float
                    invalidate()
                }
                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        // manually restart animation instead of using repeatCount to keep startDelay
                        start()
                    }
                })
                start()
            }
        } else {
            shimmerAnimator?.resume()
        }
    }
}

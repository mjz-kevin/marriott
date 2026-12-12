package com.marriott.mrt.v10.ui.common.views

import android.content.Context
import android.graphics.drawable.Animatable2
import android.graphics.drawable.AnimatedVectorDrawable
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import com.marriott.mrt.R

/**
 * This view can display a full screen Marriott logo with either a progress indicator or a reveal
 * animation. By default this view is hidden until
 */
class MLogoRevealView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private val viewElevation = 1000f // always appear on top
    private val logoAnimStartDelay: Long = 400
    private val logoAnimDuration: Long = 500
    private var logoImageView: ImageView?
    private var progressIndicator: View?

    init {
        inflate(getContext(), R.layout.platform_layout_m_logo_reveal_view_10, this)
        logoImageView = findViewById(R.id.logo_image_view)
        progressIndicator = findViewById(R.id.splash_progress_indicator)

        // remove shadow and set high elevation so this always appears on top
        outlineProvider = null
        elevation = viewElevation
        visibility = View.GONE
    }

    /**
     * Show the circular progress indicator below the Marriott Bonvoy logo. The Marriott Bonvoy logo
     * will be shown as well, fading in if [animate] is true.
     */
    fun showProgressIndicator(animate: Boolean = true) {
        visibility = View.VISIBLE

        progressIndicator?.visibility = View.VISIBLE

        if (animate) {
            logoImageView?.alpha = 0f
            logoImageView?.visibility = View.VISIBLE
            logoImageView?.animate()?.apply {
                startDelay = logoAnimStartDelay
                duration = logoAnimDuration
                alpha(1f)
                start()
            }
        } else {
            logoImageView?.alpha = 1f
            logoImageView?.visibility = View.VISIBLE
        }
    }

    /**
     * Show the reveal animation. This draws the Marriott "connector" line and the circle below the
     * Marriott Bonvoy logo and then zooms through the circle.
     */
    fun showRevealAnimation() {
        visibility = View.VISIBLE
        logoImageView?.visibility = View.VISIBLE
        progressIndicator?.visibility = View.GONE

        (logoImageView?.drawable as? AnimatedVectorDrawable)?.apply {
            registerAnimationCallback(object : Animatable2.AnimationCallback() {
                override fun onAnimationEnd(drawable: Drawable?) {
                    super.onAnimationEnd(drawable)
                    visibility = View.GONE
                }
            })
            start()
        }
    }

    /**
     * Hide the logo reveal view.
     */
    fun hideLogoRevealView() {
        visibility = View.GONE
    }
}

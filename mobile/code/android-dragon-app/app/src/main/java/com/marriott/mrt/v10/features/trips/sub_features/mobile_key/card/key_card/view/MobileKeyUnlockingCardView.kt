package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.view

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.content.Context
import android.util.AttributeSet
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import com.marriott.components.view_extensions.setGone
import com.marriott.components.view_extensions.setVisible
import com.marriott.mrt.R
import com.marriott.mrt.databinding.NomadLayoutMobileKeyUnlockingCardView10Binding
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.DeviceUtils.dp
import com.marriott.mrt.v10.core.util.HapticType
import com.marriott.mrt.v10.core.util.HapticUtils
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.helpers.fadeInViews
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.helpers.fadeOutViews
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.helpers.setViewInvisible
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.helpers.setViewVisible
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.helpers.setViewsInvisible
import com.marriott.mrt.v10.ui.common.brands.setBrandCodeForBackground
import com.marriott.mrt.v10.ui.common.brands.setBrandLogo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MobileKeyUnlockingCardView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    companion object {
        private const val CARD_JIGGLE_REPEAT_COUNT = 5
        private const val TRANSLATE_HORIZONTAL_ANIM_VALUE = 6
        private const val TRANSLATE_ANIM_VALUE = 8
        private const val TRANSLATE_ANIM_DURATION = 2000L
        private const val TRANSLATE_ANIM_SHORT_DURATION = 100L
        private const val TRANSLATE_JIGGLE_ANIMATION_DURATION = 50L
        private const val SUCCESS_ANIMATION_TRANSITION_THRESHOLD = 0.55f
        private const val SUCCESS_ANIMATION_PROGRESS_VALUE_WITH_CHECK_MARK = 0.95f
    }

    // Required so that we only transition to part two of the success flow once per unlock attempt
    private var hasCardSucceeded: Boolean = false

    private val binding: NomadLayoutMobileKeyUnlockingCardView10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.nomad_layout_mobile_key_unlocking_card_view_10,
            this,
            true,
    )

    private val mobileKeyViews = listOf(
            binding.mobileKeyBrandLogoImageView,
            binding.mobileKeySubtitleImageView,
            binding.mobileKeySubtitleTextView,
    )

    private val unlockingViews = listOf(
            binding.unlockingIcon,
            binding.unlockingTitle,
            binding.unlockingSubtitle,
    )

    /**
     * Animates card view up and down Y-axis by [TRANSLATE_ANIM_VALUE] dp.
     */
    private val keyCardBouncingAnimation = ObjectAnimator.ofFloat(
            binding.root,
            "TranslationY",
            TRANSLATE_ANIM_VALUE.dp().toFloat()
    ).apply {
        repeatMode = ObjectAnimator.REVERSE
        repeatCount = ObjectAnimator.INFINITE
        duration = TRANSLATE_ANIM_DURATION
    }

    /**
     * Animates card view across X-axis by [TRANSLATE_HORIZONTAL_ANIM_VALUE] dp.
     */
    private val keyCardJiggleAnimation = ObjectAnimator.ofFloat(
            binding.root,
            "TranslationX",
            TRANSLATE_HORIZONTAL_ANIM_VALUE.dp().toFloat()
    ).apply {
        repeatMode = ObjectAnimator.REVERSE
        repeatCount = CARD_JIGGLE_REPEAT_COUNT
        duration = TRANSLATE_JIGGLE_ANIMATION_DURATION
    }

    /**
     * start Jiggle Animation
     */
    fun unlockErrorJiggleAnimation() {
        keyCardJiggleAnimation.start()
        if (DeviceUtils.Versions.isSOrAbove()) {
            this.performHapticFeedback(
                    HapticFeedbackConstants.REJECT
            )
        } else {
            HapticUtils.performHapticFeedback(context = context, hapticType = HapticType.HAPTIC_TYPE_ACTION)
        }
    }

    /**
     * Ends Jiggle animation
     */
    fun unlockErrorStopJiggleAnimation() {
        keyCardJiggleAnimation.end()
        announceUnlockingCardForAccessibility()
    }

    init {
        setSuccessAnimationPartTwoListener()
    }

    /**
     * Stop card bouncing unlock Animation
     * Fade in Retry unlock door views.
     *
     * @param duration: time provided to fade in views.
     */
    suspend fun doUnlockRetryAnimation(
            duration: Long
    ) {
        setUnlockingViewState(
                title = context.getString(R.string.MOBILE_KEY_UNLOCK_TRY_AGAIN),
                subtitle = context.getString(R.string.MOBILE_KEY_UNLOCK_CANT_CONNECT_TO_LOCK),
                iconRes = R.drawable.ic_renew_icon,
        )
        listOf(
                binding.unlockingTitle,
                binding.unlockingSubtitle,
                binding.unlockingIcon
        ).fadeInViews(duration = duration)
        announceUnlockingCardForAccessibility()
    }

    /**
     * fades out the mobileKeyViews, then fades in the unlockingViews
     *
     * @param duration: the duration of the animation in milliseconds
     */
    suspend fun doUnlockStartedAnimation(
            duration: Long,
    ) = withContext(Dispatchers.Main) {
        setInitialUIState()
        mobileKeyViews.fadeOutViews(duration = duration)

        setUnlockingViewState(
                title = context.getString(R.string.MOBILE_KEY_UNLOCK_STARTED_TITLE),
                iconRes = R.drawable.ic_mobile_key_10,
        )

        listOf(
                binding.unlockingTitle,
                binding.unlockingIcon
        ).fadeInViews(duration = duration)

        startBouncing()
        announceUnlockingCardForAccessibility()
    }

    /**
     * Function that will stop all possible animations for this view
     */
    suspend fun stopAllAnimations() {
        withContext(Dispatchers.Main) {
            stopBouncing()
            binding.unlockingProgressIndicator.clearAnimation()
        }
    }

    fun isCardAnimationRunning() = keyCardBouncingAnimation.isRunning
    private fun setUnlockingViewState(
            title: String? = null,
            subtitle: String? = null,
            iconRes: Int? = null,
            progressInd: Boolean = false,
    ) = binding.apply {
        var adaTitle = ""
        var adaSubtitle = ""

        title?.let {
            unlockingTitle.text = it
            adaTitle = it
        } ?: unlockingTitle.setViewInvisible()

        subtitle?.let {
            unlockingSubtitle.text = it
            adaSubtitle = it
        } ?: unlockingSubtitle.setViewInvisible()

        iconRes?.let {
            unlockingIcon.setImageResource(it)
            unlockingIcon.setViewVisible()
        } ?: unlockingIcon.setViewInvisible()

        this.mobileKeyCard.contentDescription = adaTitle + adaSubtitle
        // TODO: Can be removed if we keep the Lottie Animation progress indicator animation
        if (progressInd) {
            unlockingProgressIndicator.visibility = View.VISIBLE
        } else {
            unlockingProgressIndicator.visibility = View.GONE
        }
    }

    private fun setInitialUIState() = binding.apply {
        this@MobileKeyUnlockingCardView.apply {
            visibility = View.VISIBLE
            alpha = 1f
            requestLayout()
        }

        mobileKeySubtitleImageView.setViewVisible {
            setImageResource(R.drawable.ic_mobile_key_10)
        }
        mobileKeySubtitleTextView.setViewVisible {
            text = context.getString(R.string.MOBILE_KEY_UNLOCK_ACTION)
        }
        unlockingViews.setViewsInvisible()

        resetSuccessAnimationView()
        hasCardSucceeded = false
    }
    fun setBrandCodeForBackground(brandCode: String?) {
        if (!hasCardSucceeded) {
            binding.mobileKeyCard.setBrandCodeForBackground(brandCode)
        }
    }

    fun setMobileKeyBrandLogoImageView(brandName: String?, brandCode: String?, propertyCode: String?, hasUniqueLogo: Boolean?) {
        binding.mobileKeyBrandLogoImageView.setBrandLogo(brandCode, propertyCode, hasUniqueLogo)
        binding.mobileKeyBrandLogoImageView.contentDescription = brandName
    }

    /**
     *  Begins part one of the success animation which includes:
     *  - Changing the title
     *  - Ending the bobbing animation
     *  - Stars the loading spinner animation to check mark animation
     */
    fun beginSuccessAnimationPartOne(endSuccessAnimationAction: (() -> Unit)) {
        stopBouncing()
        if (DeviceUtils.Versions.isSOrAbove()) {
            this.performHapticFeedback(
                    HapticFeedbackConstants.CONFIRM
            )
        } else {
            HapticUtils.performHapticFeedback(context = context, hapticType = HapticType.HAPTIC_TYPE_ACTION)
        }
        setUnlockingViewState(title = context.getString(R.string.MOBILE_KEY_UNLOCKING_TITLE_WITH_ELLIPSES))
        binding.unlockSuccessAnimationView.setVisible()
        announceUnlockingCardForAccessibility()
        setSuccessAnimationEndListener { endSuccessAnimationAction() }
        binding.unlockSuccessAnimationView.playAnimation()
    }

    /**
     *  Used to give an ADA announcement of the title text
     *  We currently only use it for when MK unlock successful
     */
    private fun announceUnlockingCardForAccessibility() {
        this.announceForAccessibility(binding.mobileKeyCard.contentDescription)
    }

    /**
     * Begins part two of the success animation which includes:
     * - Changing the title
     * - Setting the color of the card to green
     * - Giving haptic feedback for the unlock
     */
    private fun beginSuccessAnimationPartTwo() {
        binding.mobileKeyCard.setCardBackgroundColor(
                ContextCompat.getColor(context, R.color.mobile_key_unlock_success_color)
        )
        setUnlockingViewState(title = context.getString(R.string.MOBILE_KEY_UNLOCKING_SUCCESS_TITLE))
        announceUnlockingCardForAccessibility()
        hasCardSucceeded = true
    }

    /**
     *  To sync the success animation which goes from loading spinner to white check mark,
     *  we will start the transition from "Loading..." to "You're in" after
     *  the [SUCCESS_ANIMATION_TRANSITION_THRESHOLD] has been reached
     */
    private fun setSuccessAnimationPartTwoListener() {
        binding.unlockSuccessAnimationView.addAnimatorUpdateListener { animation ->
            val progress = animation.animatedValue as Float
            if (progress >= SUCCESS_ANIMATION_TRANSITION_THRESHOLD && !hasCardSucceeded) {
                beginSuccessAnimationPartTwo()
            }
        }
    }

    /**
     * Sets a listener which will trigger when the success animation ends and will:
     * - Sets the progress of the success animation to stop at a point where the checkmark is visible
     * - Invokes a callback which is supposed to do any clean up transitions as we navigate away from this unlocking view
     * - Removes this listener to clean up as we exit this view
     */
    private fun setSuccessAnimationEndListener(endSuccessAnimationAction: (() -> Unit)) {
        val endAnimationListener = object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(p0: Animator) {
                binding.unlockSuccessAnimationView.progress = SUCCESS_ANIMATION_PROGRESS_VALUE_WITH_CHECK_MARK
                endSuccessAnimationAction.invoke()
                binding.unlockSuccessAnimationView.removeAnimatorListener(this)
            }
        }
        binding.unlockSuccessAnimationView.addAnimatorListener(endAnimationListener)
    }

    private fun startBouncing() {
        keyCardBouncingAnimation.start()
    }

    private fun stopBouncing() {
        val from = binding.root.translationY
        val to = 0f
        keyCardBouncingAnimation.end()
        ObjectAnimator.ofFloat(
                binding.root,
                "TranslationY",
                from,
                to
        ).apply {
            duration = TRANSLATE_ANIM_SHORT_DURATION
            repeatCount = 0
            start()
        }
    }

    /**
     * Hides and resets the loading check mark success animation
     */
    fun resetSuccessAnimationView() {
        binding.unlockSuccessAnimationView.setGone()
        binding.unlockSuccessAnimationView.progress = 0f
    }
}

@BindingAdapter(value = ["brandName", "brandCode", "propertyCode", "hasUniqueLogo"], requireAll = false)
fun MobileKeyUnlockingCardView.setBrand(
        brandName: String?,
        brandCode: String?,
        propertyCode: String?,
        hasUniqueLogo: Boolean?
) {
    // set card background color from brand code
    setBrandCodeForBackground(brandCode)
    // set brand logo image view from brand and property codes
    setMobileKeyBrandLogoImageView(brandName, brandCode, propertyCode, hasUniqueLogo)
}

package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.adapter

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.components.generic_adapter.GenericItemViewHolder
import com.marriott.mrt.R
import com.marriott.mrt.databinding.NomadItemMobileKeyCard10Binding

/**
 * [GenericItem] with the Mobile Key card and label
 */
data class MobileKeyCardItem(
        val brandCode: String,
        val brandName: String,
        val propertyCode: String,
        val propertyHasUniqueLogo: Boolean,
        @DrawableRes val subtitleIconRes: Int?,
        @StringRes val subtitleRes: Int,
        var isKeyCardUnlocking: Boolean,
        val action: MobileKeyCardActions,
        val shouldSubtitleIconPopAnimate: Boolean = false
) : GenericItem() {
    companion object {
        private const val POPPING_ANIMATION_DURATION = 300L
        private const val ANIMATION_PROPERTY_SCALE_X = "scaleX"
        private const val ANIMATION_PROPERTY_SCALE_Y = "scaleY"
        private const val POP_ANIMATION_SCALE_DOWN_LIMIT = 0.4f
        private const val POP_ANIMATION_SCALE_UP_LIMIT = 1.4f
        private const val POP_ANIMATION_ORIGINAL_SCALE = 1.0f
    }

    private val _displayView = MutableLiveData<Int>().apply {
        value = if (isKeyCardUnlocking) {
            View.INVISIBLE
        } else {
            View.VISIBLE
        }
    }
    val displayView: LiveData<Int> = _displayView

    override fun getLayoutId() = R.layout.nomad_item_mobile_key_card_10
    override fun getItemActionCallback() = action

    /**
     * This function accepts the visibility of the card item on screen
     * @param visibility: true if the view is visible
     */
    fun setVisibility(visibility: Boolean) {
        isKeyCardUnlocking = !visibility
        _displayView.value = if (visibility) {
            View.VISIBLE
        } else {
            View.INVISIBLE
        }
    }

    override fun bindVariables(binding: ViewDataBinding, holder: GenericItemViewHolder) {
        super.bindVariables(binding, holder)
        // Currently we only need to support the check mark image to pop/animate
        if (shouldSubtitleIconPopAnimate) {
            (binding as? NomadItemMobileKeyCard10Binding)?.let {
                startPopAnimation(it.mobileKeySubtitleImageView)
            }
        }
    }

    /**
     * Animates the image to scale up and scale down to mimic a popping effect
     * @param image: view that we want to pop animate
     */
    private fun startPopAnimation(image: ImageView) {
        val scaleXDown = ObjectAnimator.ofFloat(image, ANIMATION_PROPERTY_SCALE_X, POP_ANIMATION_SCALE_DOWN_LIMIT)
        val scaleYDown = ObjectAnimator.ofFloat(image, ANIMATION_PROPERTY_SCALE_Y, POP_ANIMATION_SCALE_DOWN_LIMIT)

        val scaleXUp = ObjectAnimator.ofFloat(image, ANIMATION_PROPERTY_SCALE_X, POP_ANIMATION_SCALE_UP_LIMIT)
        val scaleYUp = ObjectAnimator.ofFloat(image, ANIMATION_PROPERTY_SCALE_Y, POP_ANIMATION_SCALE_UP_LIMIT)

        val scaleXOriginal = ObjectAnimator.ofFloat(image, ANIMATION_PROPERTY_SCALE_X, POP_ANIMATION_ORIGINAL_SCALE)
        val scaleYOriginal = ObjectAnimator.ofFloat(image, ANIMATION_PROPERTY_SCALE_Y, POP_ANIMATION_ORIGINAL_SCALE)

        val animatorSet = AnimatorSet()
        animatorSet.playSequentially(
                AnimatorSet().apply { playTogether(scaleXDown, scaleYDown) },
                AnimatorSet().apply { playTogether(scaleXUp, scaleYUp) },
                AnimatorSet().apply { playTogether(scaleXOriginal, scaleYOriginal) }
        )
        animatorSet.duration = POPPING_ANIMATION_DURATION
        animatorSet.interpolator = AccelerateDecelerateInterpolator()
        animatorSet.start()
    }
}

interface MobileKeyCardActions : GenericItemActionCallback {
    fun onMobileKeyCardClick()
}

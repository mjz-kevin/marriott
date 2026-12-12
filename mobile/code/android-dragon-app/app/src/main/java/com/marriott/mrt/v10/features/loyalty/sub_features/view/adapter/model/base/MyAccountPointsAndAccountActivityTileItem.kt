package com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.base

import android.animation.ValueAnimator
import android.view.View
import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.components.generic_adapter.GenericItemViewHolder
import com.marriott.mrt.R
import com.marriott.mrt.databinding.LoyaltyListItemMyAccountPointsAndAccountActivityBaseTile10Binding
import com.marriott.mrt.v10.core.util.RewardLevelTypes.RewardsLevels
import java.text.NumberFormat
import java.util.Locale

/**
 *  Created by vjoy121 on 05/05/2021
 *
 * Model class which contains the data for Points and Account Activity Tile item
 */
class MyAccountPointsAndAccountActivityTileItem(
        val pointsText: String,
        val currentPoints: Int,
        val previousPoints: Int,
        val expiredDate: String,
        val isShowExpireDate: Boolean,
        private val rewardsLevel: RewardsLevels,
        private var shouldAnimatePoints: Boolean,
        private val actions: MyAccountPointsAndAccountActivityActions
) : GenericItem() {
    private var viewDataBinding: ViewDataBinding? = null
    private val animator = ValueAnimator.ofInt(previousPoints, currentPoints)

    override fun getLayoutId() = R.layout.loyalty_list_item_my_account_points_and_account_activity_base_tile_10

    override fun getItemActionCallback() = actions

    override fun bindVariables(binding: ViewDataBinding, holder: GenericItemViewHolder) {
        super.bindVariables(binding, holder)
        viewDataBinding = binding
    }

    fun playAnimations() {
        if (shouldAnimatePoints) {
            playPointsAnimation()
            playConfettiAnimation()

            // To prevent the animation from displaying when returning from a different tab, set the flag to false
            shouldAnimatePoints = false
        }
    }

    private fun playPointsAnimation() {
        viewDataBinding?.let {
            (it as? LoyaltyListItemMyAccountPointsAndAccountActivityBaseTile10Binding)?.let { item ->
                animator.duration = 2000 //Duration is in milliseconds
                animator.addUpdateListener { animation ->
                    run {
                        val animatedNumber = NumberFormat.getInstance(Locale.getDefault())
                                .format(animation.animatedValue)
                        item.totalPointsTextView.text = animatedNumber
                    }
                }
                animator.start()
            }
        }
    }

    private fun playConfettiAnimation() {
        viewDataBinding?.let {
            (it as? LoyaltyListItemMyAccountPointsAndAccountActivityBaseTile10Binding)?.let { item ->
                val animationRes = getAnimationResId(rewardsLevel)
                if (animationRes != View.NO_ID) {
                    with(item.confettiAnimationView) {
                        setAnimation(animationRes)
                        playAnimation()
                    }
                }
            }
        }
    }

    private fun getAnimationResId(level: RewardsLevels): Int =
            when (level) {
                RewardsLevels.SILVER -> R.raw.silver_member_points_confetti_10
                RewardsLevels.GOLD -> R.raw.gold_member_points_confetti_10
                RewardsLevels.PLATINUM -> R.raw.platinum_member_points_confetti_10
                RewardsLevels.TITANIUM -> R.raw.titanium_member_points_confetti_10
                RewardsLevels.AMBASSADOR -> R.raw.ambassador_member_points_confetti_10
                RewardsLevels.BASIC -> R.raw.basic_member_points_confetti
            }
}

interface MyAccountPointsAndAccountActivityActions : GenericItemActionCallback {
    fun onAccountActivityClicked()
    fun onPointsExpiredDateClicked()
}

package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model

import android.view.View
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.databinding.LoyaltyListItemRegisteredPromotionInProgress10Binding

/**
 * The "RegisteredPromotionInProgressItem" is a row item that promotion in progress
 * @param promotionId string value
 * @param promotionImageUrl string value
 * @param promotionHeader string value
 * @param promotionBody string value
 * @param promotionPointsEarned string value
 * @param promotionNoOfStay string value
 * @param promotionButtonDetail string value
 * @param endDate string value
 * @param maxHurdle Int value
 * @param hurdleProgress Int value
 * @param promotionPointsEarnedTitle Int value
 * @param isGlobalPromotion Int value
 * @param actionsInProgress RegisteredPromotionInProgressActions
 */
data class RegisteredPromotionInProgressItem(
        val promotionId: String,
        val promotionImageUrl: String?,
        val promotionHeader: String?,
        val promotionBody: String?,
        val promotionPointsEarned: String?,
        val maxHurdle: Int = 0,
        val hurdleAchieved: Int = 0,
        val promotionNoOfStay: String?,
        val promotionButtonDetail: String?,
        val endDate: String?,
        val hurdleProgress: Int,
        @DrawableRes val progressDrawable: Int,
        val hurdleAchievedString: String?,
        val isNightsPromotion: Boolean = false,
        val isTasteOfGoldPromotion: Boolean = false,
        @StringRes val promotionPointsEarnedTitle: Int,
        val isGlobalPromotion: Boolean = false,
        val isLastItem: Boolean = false,
        val rewardLevelType: String? = null,
        private val actionsInProgress: RegisteredPromotionInProgressActions? = null
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_registered_promotion_in_progress_10
    override fun getItemActionCallback() = actionsInProgress

    override fun bindVariables(binding: ViewDataBinding) {
        setPromotionEarningsVisibility(binding as LoyaltyListItemRegisteredPromotionInProgress10Binding)
        super.bindVariables(binding)
    }

    /**
     * Programmatically set the visibility of parts of the promotion
     * i.e. Bonus Points or Bonus Elite Night Credits
     */
    private fun setPromotionEarningsVisibility(binding: LoyaltyListItemRegisteredPromotionInProgress10Binding) {
        with(binding) {
            when {
                isGlobalPromotion.not() -> {
                    accountsRegisteredPromotionBonusNightsTextView.visibility = View.GONE
                    accountsRegisteredPromotionHurdleAchievedTextView.visibility = View.GONE
                }
                isTasteOfGoldPromotion -> {
                    myAccountsRegisteredPromotionPointsEarned.visibility = View.GONE
                    myAccountsRegisteredPromotionPoints.visibility = View.GONE
                    accountsRegisteredPromotionBonusNightsTextView.visibility = View.GONE
                    accountsRegisteredPromotionHurdleAchievedTextView.visibility = View.GONE
                }
                isNightsPromotion.not() -> {
                    accountsRegisteredPromotionBonusNightsTextView.visibility = View.GONE
                    accountsRegisteredPromotionHurdleAchievedTextView.visibility = View.GONE
                }
            }
        }
    }
}

interface RegisteredPromotionInProgressActions : GenericItemActionCallback {
    fun onRegisteredPromotionButtonDetailCLicked(promotionId: String)
    fun onBookStayClicked()
}

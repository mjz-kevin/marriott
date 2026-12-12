package com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.adapter_model

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.alpha
import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.view_extensions.setDrawableBackground
import com.marriott.mrt.R
import com.marriott.mrt.databinding.LoyaltyListItemEarnSummaryPromotionDisclaimer10Binding

class EarningSummaryPromotionDisclaimerTileItem(
        @DrawableRes val tileIcon: Int,
        @DrawableRes val tileIconTint: Int,
        @DrawableRes val cardTint: Int,
        @ColorRes val cardStrokeColor: Int,
        @StringRes val promotionDisclaimerText: Int
) : GenericItem() {

    companion object {
        private const val CARD_OPACITY = 38 // 15% opacity of 255
        private const val CARD_STROKE_OPACITY = 20 // 8% opacity of 255
    }

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)

        with(binding as LoyaltyListItemEarnSummaryPromotionDisclaimer10Binding) {
            val colorWithAlpha = ColorUtils.setAlphaComponent(
                binding.root.context.getColor(cardStrokeColor),
                CARD_STROKE_OPACITY
            )
            promotionDisclaimerCardView.strokeColor = colorWithAlpha

            promotionDisclaimerConstraintLayout.apply {
                setDrawableBackground(cardTint)
                background.alpha = CARD_OPACITY
            }
        }
    }

    override fun getLayoutId(): Int = R.layout.loyalty_list_item_earn_summary_promotion_disclaimer_10
}

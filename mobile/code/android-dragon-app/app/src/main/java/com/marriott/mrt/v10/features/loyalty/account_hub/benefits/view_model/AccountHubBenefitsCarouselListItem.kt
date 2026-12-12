package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

class AccountHubBenefitsCarouselListItem(
        val memberLevelRanking: Int,
        @StringRes val memberLevelText: Int,
        val subTitle: String,
        @DrawableRes val memberIcon: Int,
        @DrawableRes val memberGradientBackground: Int
) : GenericItem() {

    override fun getLayoutId() = R.layout.loyalty_list_item_account_hub_benefits_carousel_item_10
}

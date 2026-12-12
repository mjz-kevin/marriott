package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view_model.adapter_model

import android.content.res.Resources
import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull

data class EarnRedeemVerticalSmallCardTileItem(
        val title: String,
        val subTitle: String?,
        val itemIndex: Int,
        val totalCards: Int = 0,
        val tileDescription: String,
        val imageUrl: String?,
        @DrawableRes val hotelLogoImageRes: Int = Resources.ID_NULL,
        val propertyCode: String? = null,
        private val offerCount: Int = Int.MIN_VALUE,
        val action: EarnRedeemVerticalSmallCardTileAction
) : GenericItem() {
    override fun getLayoutId(): Int =
            R.layout.loyalty_list_item_earn_redeem_vertical_small_card_tile_10

    override fun getItemActionCallback() = action

    val offerBannerValue: Int? = offerCount.zeroOrNegativeToNull()
}

interface EarnRedeemVerticalSmallCardTileAction : GenericItemActionCallback {
    fun onEarnRedeemVerticalSmallCardItemClicked(item: GenericItem)
}

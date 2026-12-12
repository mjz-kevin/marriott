package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.adapter_model

import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

class EarnRedeemPartnerTileItem(
        @DrawableRes val icon: Int,
        val title: String,
        val subtitle: String
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_earn_redeem_partner_tile_10
}

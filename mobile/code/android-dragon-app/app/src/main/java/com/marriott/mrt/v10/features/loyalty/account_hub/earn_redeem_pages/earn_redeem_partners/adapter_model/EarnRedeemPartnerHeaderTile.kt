package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.adapter_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

class EarnRedeemPartnerHeaderTile(
        @DrawableRes val icon: Int,
        @StringRes val title: Int,
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_earn_redeem_partner_header_tile_10
}

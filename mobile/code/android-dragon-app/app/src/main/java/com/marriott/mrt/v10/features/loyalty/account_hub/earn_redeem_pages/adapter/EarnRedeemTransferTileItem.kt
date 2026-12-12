package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

data class EarnRedeemTransferTileItem(
        val position: Int = 0,
        val earnRedeemTransferTileList: List<GenericItem> = listOf()
) : GenericItem(
        itemPosition = position
) {
    override fun getLayoutId() = R.layout.loyalty_list_item_transfer_points_item_10
}

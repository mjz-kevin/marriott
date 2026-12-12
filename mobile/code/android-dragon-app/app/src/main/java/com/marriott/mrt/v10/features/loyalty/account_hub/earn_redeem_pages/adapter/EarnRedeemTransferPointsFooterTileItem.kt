package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

class EarnRedeemTransferPointsFooterTileItem(
        val position: Int = 0,
        val actions: EarnRedeemTransferPointsFooterTileItemActions
) : GenericItem(
        itemPosition = position
) {
    override fun getLayoutId() = R.layout.loyalty_list_item_transfer_points_footer_item_10

    override fun getItemActionCallback() = actions
}

interface EarnRedeemTransferPointsFooterTileItemActions : GenericItemActionCallback {
    fun onAirlineTransferPartnersItemClicked()
}

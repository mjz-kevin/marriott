package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * Class that holds generic tile items
 * @property redeemShoppingMoreTiles : is a list of generic items
 */

class RedeemShoppingMoreTileItem(
        val position: Int = 0,
        val redeemShoppingMoreTiles: List<GenericItem> = listOf()
) : GenericItem(
        itemPosition = position
) {
    override fun getLayoutId() = R.layout.loyalty_list_item_redeem_shopping_more_10
}

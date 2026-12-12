package com.marriott.mrt.v10.features.loyalty.account_hub.view

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * This class will create the dynamic vertical spacing as per height given
 * @property topMargin - Top margin spacing
 */
class AccountHubDividerViewTileItem : GenericItem() {
    override fun getLayoutId(): Int = R.layout.loyalty_list_item_divider_view_tile_item_10
}

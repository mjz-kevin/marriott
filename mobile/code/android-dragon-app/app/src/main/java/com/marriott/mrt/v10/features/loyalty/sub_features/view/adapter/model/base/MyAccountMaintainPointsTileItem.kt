package com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.base

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 *  Created by vjoy121 on 05/05/2021
 *
 * Model class which contains the data for Maintain Points tile
 */
class MyAccountMaintainPointsTileItem(
        val title: String,
        val subTitle: String
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_my_account_maintain_points_base_tile_10
}

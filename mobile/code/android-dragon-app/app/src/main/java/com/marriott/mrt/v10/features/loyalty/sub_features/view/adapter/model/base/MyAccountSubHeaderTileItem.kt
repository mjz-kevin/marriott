package com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.base

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 *  Created by vjoy121 on 05/05/2021
 *
 * Model class which contains the data for Sub Header Tile
 */
class MyAccountSubHeaderTileItem(val titleRes: String) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_my_account_sub_header_base_tile_10

}

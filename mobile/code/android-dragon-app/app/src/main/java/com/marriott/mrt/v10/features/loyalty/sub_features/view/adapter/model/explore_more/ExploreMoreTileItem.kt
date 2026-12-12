package com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.explore_more

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 *  Created by vjoy121 on 05/05/2021
 *
 * Model class which contains the data for Explore More Tile item
 */
class ExploreMoreTileItem(
        val headlineText: String,
        val bodyText: String?,
        val imageUrl: String?
) : GenericItem() {
    override fun getLayoutId() = R.layout.list_item_explore_more_tile_10
}

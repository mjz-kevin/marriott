package com.marriott.mrt.v10.features.booking.sub_features.home.view_model.adapter_model

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * Header tile with title and subtitle textview for the Explore our Brands section
 */
data class ExploreHeaderTileItem(
        @StringRes val title: Int,
        @StringRes val subTitle: Int
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.list_item_explore_header_tile_10
}

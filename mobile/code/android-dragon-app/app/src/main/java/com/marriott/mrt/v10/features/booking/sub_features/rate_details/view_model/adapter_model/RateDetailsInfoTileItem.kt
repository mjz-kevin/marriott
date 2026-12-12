package com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * The "RateDetailsInfoTileTile" tile item is a row item that displays the a subheading, and a corresponding
 * description on a particular detail within the rate details. The isDividerVisible parameter is
 * used to determine the visibility of the view.
 * @param title string value, defaulted to an empty string
 * @param description string value, defaulted to an empty string
 * @param isDividerVisible boolean value, defaulted to true
 */
data class RateDetailsInfoTileItem(
        val title: String = "",
        val description: String = ""
) : GenericItem() {
    override fun getLayoutId() =
            R.layout.commerce_list_item_rate_details_info_tile_10
}

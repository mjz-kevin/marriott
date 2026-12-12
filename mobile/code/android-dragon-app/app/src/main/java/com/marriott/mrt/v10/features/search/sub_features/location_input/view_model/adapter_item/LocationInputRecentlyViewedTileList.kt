package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.adapter_item

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * Adapter item for the list of recently viewed properties for the location input screen.
 *
 * https://www.figma.com/design/aXDmeFFbtJxuP191VJwQ4T/Book-Overview?node-id=7150-17928&t=O2L3h0fzgBImgHB2-0
 */
data class LocationInputRecentlyViewedTileList(
        private val viewOrder: Int,
        val recentlyViewedList: List<GenericItem>
) : LocationInputHeaderTileItem(viewOrder) {

    override fun getItemId() = recentlyViewedList.hashCode()

    override fun getLayoutId() = R.layout.platform_list_item_card_vertical_square_list_10
}

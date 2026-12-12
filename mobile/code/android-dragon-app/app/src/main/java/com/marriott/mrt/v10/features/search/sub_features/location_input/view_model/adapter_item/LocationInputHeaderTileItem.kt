package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.adapter_item

import android.view.View
import android.widget.TextView
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.util.ADAUtils.buildSectionContentDescription
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.LocationInputViewOrder

abstract class LocationInputHeaderTileItem(private val tilePosition: Int) : GenericItem() {

    /**
     * Returns the header layout for location input tiles.
     */
    override fun getHeaderLayoutId() = R.layout.look_list_item_location_input_sub_header_tile_10

    /**
     * Set the title within the header view based on the positional view order value.
     */
    override fun bindHeaderLayout(view: View, sectionCount: Int): String? {
        return when (tilePosition) {
            LocationInputViewOrder.RECENT_SEARCH_POSITION -> R.string.RECENT_SEARCHES_LABEL
            LocationInputViewOrder.RECENTLY_VIEWED_POSITION -> R.string.RECENTLY_VIEWED_HEADER
            else -> null
        }?.let {
            val label = view.resources.getString(it)

            view.findViewById<TextView>(
                    R.id.location_input_sub_header_tile_text_view
            )?.text = label

            view.buildSectionContentDescription(label, sectionCount)
        }
    }
}

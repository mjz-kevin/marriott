package com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter

import android.view.View
import android.widget.TextView
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.view_extensions.setTextWithVisibility
import com.marriott.mrt.R

data class ReservationDetailsRoomPreferenceTileItem(
    val text: String,
    val subheading: String
) : GenericItem() {

    val contentDescription = "$text $subheading"

    override fun getLayoutId() = R.layout.commerce_list_item_room_preference_10

    override fun getHeaderLayoutId(): Int = R.layout.commerce_list_item_guaranteed_preferences_sub_header_tile_10

    override fun bindHeaderLayout(view: View, sectionCount: Int): String? {
        view.findViewById<TextView>(R.id.guaranteed_preference_sub_header_guaranteed_text_view)
            ?.setTextWithVisibility(subheading)
        return null
    }

    override fun sectionMatcher() = subheading.hashCode()
}

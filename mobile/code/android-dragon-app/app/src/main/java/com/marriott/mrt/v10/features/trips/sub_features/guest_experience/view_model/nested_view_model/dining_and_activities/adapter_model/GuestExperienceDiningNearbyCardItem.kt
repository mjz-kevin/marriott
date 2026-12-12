package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * Nearby Dining Card in Guest Experience screen
 */
data class GuestExperienceDiningNearbyCardItem(
        val nearByDining: String? = null,
        val brandCode: String?,
        private val action: GuestExperienceDiningNearbyCardTileActions
) : GenericItem() {

    override fun getItemActionCallback(): GenericItemActionCallback = action
    override fun getLayoutId(): Int =
            R.layout.trips_item_guest_experience_dining_nearby_card_tile_10
}

interface GuestExperienceDiningNearbyCardTileActions : GenericItemActionCallback {
    fun onNearbyDiningOptionsClicked(nearByCount: String)
}

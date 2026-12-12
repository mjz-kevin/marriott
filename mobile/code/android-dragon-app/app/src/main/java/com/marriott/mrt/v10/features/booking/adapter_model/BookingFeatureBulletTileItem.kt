package com.marriott.mrt.v10.features.booking.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * This tile item is a row item that displays feature detail text within the Room Details Screen.
 */
data class BookingFeatureBulletTileItem(
        val featureBulletDetailText: String
) : GenericItem() {
    override fun getLayoutId() = R.layout.list_item_booking_feature_bullet_tile_10
}

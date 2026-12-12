package com.marriott.mrt.v10.features.booking.sub_features.home.view_model.adapter_model

import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull

/**
 * A CardView with a title, distance, and image as a background with brand logo.
 */
data class PropertyNearbyTileItem(
        val title: String,
        val distance: String?,
        val itemIndex: Int,
        val totalCards: Int,
        val tileDescription: String,
        val imageUrl: String?,
        @DrawableRes val hotelLogoImageRes: Int?,
        val propertyCode: String,
        private val offerCount: Int,
        val action: PropertyNearbyTileAction
) : GenericItem() {
    override fun getLayoutId() = R.layout.list_item_booking_home_property_nearby_tile_item_10
    override fun getItemActionCallback() = action

    val offerBannerValue: Int? = offerCount.zeroOrNegativeToNull()
}

interface PropertyNearbyTileAction : GenericItemActionCallback {
    fun onPropertyNearbyItemClicked(propertyCode: String)
}

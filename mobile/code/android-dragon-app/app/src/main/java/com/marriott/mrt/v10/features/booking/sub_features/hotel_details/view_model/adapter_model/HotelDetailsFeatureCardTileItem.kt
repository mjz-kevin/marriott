package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * A CardView with an imageview and title
 */
data class HotelDetailsFeatureCardTileItem(
        @StringRes val titleRes: Int,
        @DrawableRes val featureImageRes: Int,
        val brandCode: String? = null,
        private val action: HotelDetailsFeatureCardTileActions
) : GenericItem() {
    override fun getItemActionCallback(): GenericItemActionCallback = action
    override fun getLayoutId() =
            R.layout.trips_list_item_hotel_details_card_tile_10
}

interface HotelDetailsFeatureCardTileActions : GenericItemActionCallback {
    fun onFeatureTileClicked(@StringRes title: Int, brandCode: String?)
}

package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model

import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.booking.adapter_model.CardTileActions

/**
 * A Hotel offer card view displaying the imageview, title, offer type.
 */
data class HotelDetailsOfferTileItem(
        val offerId: String,
        val label: String,
        val offerCategory: String? = null,
        val imageUrl: String? = null,
        @DrawableRes val fallbackImageRes: Int? = null,
        private val action: CardTileActions?
) : GenericItem() {
    val tileContentDescription: String = mutableListOf<String>().apply {
        offerCategory?.let { add(it) }
        add(label)
    }.joinToString()

    override fun getItemActionCallback() = action
    override fun getLayoutId() = R.layout.trips_list_item_offer_tile_10
}

interface HotelDetailsOfferTileActions : GenericItemActionCallback {
    fun onOfferTileClicked(offerId: String, fallbackImageRes: Int?)
}

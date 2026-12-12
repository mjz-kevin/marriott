package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model

import androidx.annotation.DrawableRes

/**
 * The location tile item contains a MapView and address.
 */
data class HotelDetailsLocationTileItem(
        val address: String,
        val phoneNumber: String,
        val brandCode: String,
        val latitude: Double,
        val longitude: Double,
        val countryCode: String,
        @DrawableRes val hotelLogoResId: Int?,
        val isLocationTitleVisible: Boolean
)

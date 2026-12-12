package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model

import androidx.annotation.StringRes

/**
 * A card tile used to show amenity information with
 * up to three buttons (phone, visit website, make reservation).
 */
data class HotelAmenitiesCardTileItem(
        val title: String,
        val subtitle: String? = null,
        val brandCode: String? = null,
        val description: String? = null,
        @StringRes val infoHeader: Int? = null,
        val info: String? = null,
        @StringRes val secondaryInfoHeader: Int? = null,
        val secondaryInfo: String? = null,
        val hours: String? = null,
        @StringRes val phoneTextRes: Int? = null,
        @StringRes val websiteTextRes: Int? = null,
        @StringRes val reservationTextRes: Int? = null
)

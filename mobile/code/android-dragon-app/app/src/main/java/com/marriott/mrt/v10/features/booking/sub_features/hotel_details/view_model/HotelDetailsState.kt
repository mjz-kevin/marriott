package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.booking.adapter_model.CardTileItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsDescriptionTileItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsLocationTileItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsMaxMboxTileItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsOfferTileItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsRating
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem

data class HotelDetailsState(
    val isLuxury: Boolean = false,
    val brandCode: String? = null,
    @StringRes val brandTierResId: Int? = null,
    val hotelName: String? = null,
    val openingDate: String? = null,
    val roomRenovation: String? = null,
    @DrawableRes val brandLogo: Int? = null,
    val heroGalleryItems: List<RoomGalleryTileComposeItem> = emptyList(),
    val rateLabel: String? = null,
    val currency: String = "",
    val hotelDescription: HotelDetailsDescriptionTileItem? = null,
    val maxTile: HotelDetailsMaxMboxTileItem? = null,
    val rating: HotelDetailsRating? = null,
    val locationTile: HotelDetailsLocationTileItem? = null,
    val showSonderCard: Boolean = false,
    val mainGalleryItems: List<CardTileItem> = emptyList(),
    val hotelMessage: String? = null,
    val offers: List<HotelDetailsOfferTileItem>? = null,
    val showAmenitiesHeader: Boolean = false,
    val amenities: List<HotelFeature> = emptyList(),
    val exploreItems: List<HotelFeature> = emptyList(),
    val featureItems: List<HotelFeature> = emptyList(),
    @StringRes val continueButtonTextRes: Int = R.string.VIEW_RATES,
    val favoriteIconStatus: Boolean? = null,
    val bookingEnabled: Boolean = true,
    val permutationMessageText: String? = null,
    @StringRes val buttonText: Int = R.string.PROPERTY_RESULTS_CHECK_AVAILABILITY,
    val rateAda: String? = null,
    @StringRes val favoriteButtonAda: Int? = null
) {
    val isLoading: Boolean
        get() = heroGalleryItems.isEmpty()

    data class HotelFeature(
            @StringRes val titleRes: Int?,
            @DrawableRes val imageRes: Int
    )
}
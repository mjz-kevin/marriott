package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view_model

import androidx.annotation.DrawableRes
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesCardTileItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.AmenitiesState
import com.marriott.mrt.v10.model.property.ImageModel

data class HotelDiningState(
        val headerToDiningTileItemMap: Map<Int, List<DiningTile>>? = null, // key is the header (as string resource id) that will be displayed above all items in the list
        val showRetryErrorMessage: Boolean = false
): AmenitiesState {
    val isLoading: Boolean
        get() = !showRetryErrorMessage && headerToDiningTileItemMap == null
}

sealed class DiningTile {
    data class ImageGalleryDiningTile(val tile: ImageGalleryCardItem): DiningTile()
    data class AmenitiesDiningTile(val tile: HotelAmenitiesCardTileItem): DiningTile()
}

data class ImageGalleryCardItem(
        val title: String,
        val description: String,
        val imageModels: List<ImageModel>,
        @DrawableRes val defaultImageRes: Int?,
        val diningId: String
)
package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view_model

import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view.adapter_items.PhotoListItem

data class PhotoInfoState(
    val photoListItems: List<PhotoListItem> = emptyList(),
    val startPosition: Int = 0,
)

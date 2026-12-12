package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model

import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items.RateListComposeItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem

data class RateListState(
    val isLoading: Boolean = true,
    val roomName: String? = null,
    val roomNameContentDescription: String? = null,
    val rateCardListItems: List<RateListComposeItem> = emptyList(),
    // gallery items
    val currentImageNo: Int? = null,
    val galleryTileItems: List<RoomGalleryTileComposeItem> = emptyList()
)

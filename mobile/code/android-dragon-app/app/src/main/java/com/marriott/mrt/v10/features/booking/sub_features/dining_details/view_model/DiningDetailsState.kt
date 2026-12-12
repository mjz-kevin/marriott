package com.marriott.mrt.v10.features.booking.sub_features.dining_details.view_model

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.v10.features.booking.adapter_model.ImageViewTileItem

data class DiningDetailsState(
        val title: String = "",
        @StringRes val buttonRes: Int? = null,
        val galleryTiles: List<ImageViewTileItem> = emptyList(),
        val detailTiles: List<GenericItem> = emptyList(),
        val showOnPropertyRestaurantShare: Boolean = false
)

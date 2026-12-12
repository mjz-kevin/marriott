package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model

import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items.RateCardItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem

sealed class RateListIntent {
    data object OnBackClicked : RateListIntent()
    data class OnGalleryImageClicked(val item: RoomGalleryTileComposeItem) : RateListIntent()
    data class OnCurrentImageNoChanged(val currentImageIndex: Int) : RateListIntent()
    data class OnTaxesAndFeesToggleChanged(val isToggled: Boolean) : RateListIntent()
    data object OnPointsAndFNAClicked : RateListIntent()
    data class OnRateSelected(val rateCardItem: RateCardItem) : RateListIntent()
    data class OnRateDetailsSelected(val rateId: String) : RateListIntent()
    data object OnRoomDetailsClicked : RateListIntent()

}

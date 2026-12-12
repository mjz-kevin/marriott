package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model

import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.OnePageRateCardItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.RoomListErrorScenario

sealed class RoomListIntent {

    data object OnBackClicked : RoomListIntent()
    data object OnHotelClicked : RoomListIntent()
    data object OnCustomBrandsHeaderButtonClicked : RoomListIntent()
    data object OnDatesClicked : RoomListIntent()
    data object OnRoomsGuestsClicked : RoomListIntent()
    data class OnRoomDetailsSelected(val roomModel: RoomProductModel?) : RoomListIntent()
    data class OnRoomPicClicked(
        val roomType: String?,
        val roomDescription: String?,
        val imageUrl: String,
    ) : RoomListIntent()
    data object OnMandatoryFeesDetailsSelected : RoomListIntent()
    data class OnErrorActionSelected(val errorType: RoomListErrorScenario) : RoomListIntent()
    data object OnRefresh : RoomListIntent()
    data class OnPointsChipToggled(val isChecked: Boolean) : RoomListIntent()
    data class OnStandardRatesChipToggled(val isChecked: Boolean) : RoomListIntent()
    data object OnSpecialRatesChipClicked : RoomListIntent()
    data class OnIncludeTaxesAndFeesChipClicked(val isChecked: Boolean) : RoomListIntent()
    data class OnFilterButtonClicked(val filterLabel: String) : RoomListIntent()
    data class OnOfferToggle(val offerToggled: Boolean) : RoomListIntent()
    data class OnRateSelected(val rateCardItem: OnePageRateCardItem) : RoomListIntent()
    data class OnRateDetailsSelected(val rateCardItem: OnePageRateCardItem) : RoomListIntent()
    data object OnPointsAndFNAClicked : RoomListIntent()
    data object OnRateSectionExpanded : RoomListIntent()
    data object OnBackToTop : RoomListIntent()
    data class OnRoomRatesToggled(val wasExpanded: Boolean, val roomModel: RoomProductModel?) : RoomListIntent()
    data class OnRoomExposureChanged(
        val roomTypeId: String,
        val roomType: String?,
        val isVisible: Boolean,
    ) : RoomListIntent()
}

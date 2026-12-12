package com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model

import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.RoomListErrorScenario

sealed class RoomListIntent {

    data object OnBackClicked : RoomListIntent()
    data object OnHotelClicked : RoomListIntent()
    data object OnCustomBrandsHeaderButtonClicked : RoomListIntent()
    data object OnDatesClicked : RoomListIntent()
    data object OnRoomsGuestsClicked : RoomListIntent()
    data class OnRoomDetailsSelected(val roomModel: RoomProductModel?) : RoomListIntent()
    data class OnRoomSelected(val roomTypeLowestRate: RoomTypeLowestRate) : RoomListIntent()
    data class OnRoomPicClicked(val roomTypeLowestRate: RoomTypeLowestRate) : RoomListIntent()
    data object OnMandatoryFeesDetailsSelected : RoomListIntent()
    data class OnErrorActionSelected(val errorType: RoomListErrorScenario) : RoomListIntent()
    data object OnRefresh : RoomListIntent()
    data class OnPointsChipToggled(val isChecked: Boolean) : RoomListIntent()
    data class OnStandardRatesChipToggled(val isChecked: Boolean) : RoomListIntent()
    data object OnSpecialRatesChipClicked : RoomListIntent()
    data class OnFilterButtonClicked(val filterLabel: String) : RoomListIntent()
    data class OnOfferToggle(val offerToggled: Boolean) : RoomListIntent()
}

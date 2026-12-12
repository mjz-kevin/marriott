package com.marriott.mrt.v10.features.booking.sub_features.room_details.view_model

data class RoomDetailsState(
    val roomDetailsItems: List<RoomDetailsUiItem> = emptyList()
)

sealed interface RoomDetailsUiItem {
    data object Skeleton : RoomDetailsUiItem

    data class Header(
        val hotelName: String,
        val hotelInfoTextTitle: String? = null,
        val hotelInfoTextDescription: String? = null
    ) : RoomDetailsUiItem

    data class Feature(
        val id: String,
        val title: String,
        val details: List<String>,
        val isExpanded: Boolean = false
    ) : RoomDetailsUiItem
}

package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model

enum class RoomTileDisplayMode {
    ALL_ROOMS,
    OFFER_ONLY,
}

fun RoomTileDisplayMode.isOfferOnly(): Boolean = this == RoomTileDisplayMode.OFFER_ONLY

package com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.view_model

sealed class ClearRoomDBEvents {

    data object NavigateBack : ClearRoomDBEvents()
    data class NavigateToTable(val roomDBTable: RoomDBTable) : ClearRoomDBEvents()
}

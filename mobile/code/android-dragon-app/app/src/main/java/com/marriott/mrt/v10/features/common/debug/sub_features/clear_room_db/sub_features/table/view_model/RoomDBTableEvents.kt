package com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.sub_features.table.view_model

/**
 * Room DB Table Events
 */
sealed class RoomDBTableEvents {
    data object NavigateBack : RoomDBTableEvents()
    data class ShowMessage(val message: String) : RoomDBTableEvents()
}

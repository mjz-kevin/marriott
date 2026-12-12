package com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.view_model

import com.marriott.components.generic_adapter.GenericItem

/**
 * State for virtualized services.
 */
data class ClearRoomDBState(
        val title: String = "Clear RoomDB Table",
        val tables: List<GenericItem> = emptyList()
)

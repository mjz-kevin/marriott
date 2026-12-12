package com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.sub_features.table.view_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.view_model.RoomDBTable

/**
 * State for Room DB Table containing optional fields if list not empty.
 */
data class RoomDBTableState(
        val roomDBTable: RoomDBTable? = null,
        val fields: List<GenericItem> = emptyList()
)

package com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.view.adapter_items

import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.android_components.MarriottStateGenericItem
import com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.view_model.RoomDBTable

/**
 * An label [RoomDBTileItem] screen.
 */
data class RoomDBTileItem(
        val roomDBTable: RoomDBTable,
        private val actions: RoomDBTileItemActions
) : MarriottStateGenericItem<RoomDBTileItemState>() {

    override fun getLayoutId() = R.layout.platform_list_item_clear_room_db_table_tile_10

    override fun getItemActionCallback() = actions

    override fun buildInitialState() = RoomDBTileItemState(
            roomDBTable = roomDBTable
    )

    fun onTableClicked() {
        actions.onTableClicked(roomDBTable = roomDBTable)
    }
}

interface RoomDBTileItemActions : GenericItemActionCallback {
    fun onTableClicked(roomDBTable: RoomDBTable)
}

data class RoomDBTileItemState(
        val roomDBTable: RoomDBTable
)

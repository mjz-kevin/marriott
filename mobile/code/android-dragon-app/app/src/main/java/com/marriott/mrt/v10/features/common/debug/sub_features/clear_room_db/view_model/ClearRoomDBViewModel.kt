package com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.view_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.view.adapter_items.RoomDBTileItem
import com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.view.adapter_items.RoomDBTileItemActions
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * View Model to show tables that can be cleared
 */
@HiltViewModel
class ClearRoomDBViewModel @Inject constructor() :
    MarriottBaseViewModel<ClearRoomDBState, ClearRoomDBEvents>(),
    RoomDBTileItemActions {

    init {
        val tableList = mutableListOf<GenericItem>().apply {
            RoomDBTable.entries.forEach { entry ->
                add(
                        RoomDBTileItem(
                                roomDBTable = entry,
                                actions = this@ClearRoomDBViewModel
                        )
                )
            }
        }

        updateState {
            copy(
                    tables = tableList
            )
        }
    }

    override fun buildInitialState() = ClearRoomDBState()

    /**
     * When Table Is Clicked Navigate to Table Page to Gather Input and Clean Table
     */
    override fun onTableClicked(roomDBTable: RoomDBTable) {
        sendEvent(ClearRoomDBEvents.NavigateToTable(roomDBTable = roomDBTable))
    }

    fun navigateBack() {
        sendEvent(ClearRoomDBEvents.NavigateBack)
    }
}

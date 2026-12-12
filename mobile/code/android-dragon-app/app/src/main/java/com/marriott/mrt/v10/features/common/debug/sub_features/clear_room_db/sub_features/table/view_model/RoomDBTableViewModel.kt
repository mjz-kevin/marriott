package com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.sub_features.table.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.sub_features.table.view.adapter_items.DBFieldItem
import com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.view_model.RoomDBTable
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * View Model to show and clear DB Tables
 */
@HiltViewModel
class RoomDBTableViewModel @Inject constructor(
        private val debugRepository: DebugRepository
) : MarriottBaseViewModel<RoomDBTableState, RoomDBTableEvents>() {

    override fun buildInitialState() = RoomDBTableState()

    fun navigateBack() {
        sendEvent(RoomDBTableEvents.NavigateBack)
    }

    fun initializedRoomDBTable(roomDBTable: RoomDBTable) {
        val fieldItems = mutableListOf<GenericItem>().apply {
            roomDBTable.fields.forEach { field ->
                add(DBFieldItem(field = field))
            }
        }

        updateState {
            copy(
                    roomDBTable = roomDBTable,
                    fields = fieldItems
            )
        }
    }

    fun onClearTableClicked() {
        viewModelScope.launch {
            currentState.roomDBTable?.let { table ->
                //If Fields are there only add if a value has been set
                val fields = mutableMapOf<String, String>().apply {
                    currentState.fields.forEach { item ->
                        val field = item as DBFieldItem
                        field.value?.let { put(field.field, it) }
                    }
                }
                debugRepository.clearRoomDBTable(
                        roomDBTable = table,
                        fields = fields
                )
                val message = "${table.roomDBTableName} has been cleared" + if (fields.isNotEmpty()) {
                    " using $fields"
                } else {
                    ""
                }
                sendEvent(RoomDBTableEvents.ShowMessage(message))
            }
        }
    }
}

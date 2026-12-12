package com.marriott.mrt.v10.features.trips.common.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * [GenericItem] with Room number display and hide option
 */
@Deprecated("Use RoomNumberToggleItem instead")
data class RoomNumberItem(
        val roomNumber: String? = null,
        val isHidden: Boolean = false,
        val action: RoomNumberItemActions? = null
) : GenericItem() {
    override fun getLayoutId() = R.layout.trips_item_room_number_10
    override fun getItemActionCallback(): GenericItemActionCallback? = action
}

@Deprecated("Use RoomNumberToggleItemActions instead")
interface RoomNumberItemActions : GenericItemActionCallback {
    fun onRoomNumberToggle(isHidden: Boolean)
}

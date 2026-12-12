package com.marriott.mrt.v10.features.trips.sub_features.room_upgrade.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * Current Room Item in Room Upgrade Screen
 */
data class RoomUpgradeCurrentRoomItem(
        val roomImage: String? = null,
        val roomName: String? = null,
        val action: RoomUpgradeCurrentItemActions
) : GenericItem() {

    override fun getLayoutId() = R.layout.trips_list_item_room_upgrade_current_room_10

    override fun getItemActionCallback(): GenericItemActionCallback = action
}

/**
 * The actions supported by [RoomUpgradeCurrentRoomItem].
 */
interface RoomUpgradeCurrentItemActions : GenericItemActionCallback {
    fun onRoomDetailsClicked()
}

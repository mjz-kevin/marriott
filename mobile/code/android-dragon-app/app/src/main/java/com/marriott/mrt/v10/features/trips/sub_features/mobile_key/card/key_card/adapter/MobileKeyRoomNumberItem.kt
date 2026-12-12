package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

class MobileKeyRoomNumberItem(
        val roomNumber: String,
        val isHidden: Boolean = false,
        val isKeyCardUnlocking: Boolean = false,
        val actions: MobileKeyRoomNumberItemActions
) : GenericItem() {
    override fun getLayoutId() = R.layout.nomad_item_mobile_key_room_number_10
    override fun getItemActionCallback() = actions
}

interface MobileKeyRoomNumberItemActions : GenericItemActionCallback {
    fun onRoomNumberToggle(isHidden: Boolean)
}

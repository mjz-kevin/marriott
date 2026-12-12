package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model

import com.marriott.components.generic_adapter.GenericItem

data class MobileKeySharedKeysState(
        val roomNumber: String = "",
        val isRoomNumberHidden: Boolean = true,
        val mobileKeySharedKeysItemList: List<GenericItem> = listOf(),
        val isSharedKeysAvailable: Boolean = false,
        val showShareKeyButton: Boolean = true
)

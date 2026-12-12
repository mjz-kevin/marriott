package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.view_model

import com.marriott.components.generic_adapter.GenericItem

data class MobileKeyState(
        var mobileKeyItemList: List<GenericItem> = listOf(),
        val keyShareButtonText: String? = null,
        val brandCode: String? = null,
        val mobileKeyUnlockNestedViewModel: MobileKeyUnlockNestedViewModel? = null,
        val isRoomNumberHidden: Boolean = true,
        val roomNumber: String = "",
        val isUnlockOverlayVisible: Boolean = false
)

package com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model

import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.adapter_model.RoomUpgradeCardItem

data class RoomUpgradeState(
        val upgradeCardListItems: List<RoomUpgradeCardItem> = emptyList(),
        val isLoading: Boolean = false
)

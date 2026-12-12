package com.marriott.mrt.v10.features.trips.sub_features.room_upgrade.view_model

import com.marriott.components.generic_adapter.GenericItem

data class RoomUpgradeState(
        val roomUpgradeList: List<GenericItem> = emptyList(),
        val isRefreshLoaderVisible: Boolean = false
)

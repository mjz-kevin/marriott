package com.marriott.mrt.v10.features.trips.sub_features.room_notification.viewmodel

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem

/**
 * @property title the title for the dialog
 * @property roomNotificationListItems the tiles to display in the dialog rv
 */
data class RoomNotificationState(
        @StringRes val title: Int,
        val roomNotificationListItems: List<GenericItem> = listOf()
)

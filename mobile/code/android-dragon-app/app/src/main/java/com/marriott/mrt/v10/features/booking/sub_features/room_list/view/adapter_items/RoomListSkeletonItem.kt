package com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items

import androidx.compose.runtime.Composable
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.RoomListSkeleton
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.RoomListIntent

class RoomListSkeletonItem : RoomListComposeItem {

    @Composable
    override fun Content(
        processIntent: (RoomListIntent) -> Unit,
    ) {
        RoomListSkeleton()
    }
}

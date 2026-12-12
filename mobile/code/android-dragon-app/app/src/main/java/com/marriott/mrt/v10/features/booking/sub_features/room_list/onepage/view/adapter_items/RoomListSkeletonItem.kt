package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items

import androidx.compose.runtime.Composable
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.RoomListSkeleton
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListIntent

class RoomListSkeletonItem : RoomListComposeItem {

    @Composable
    override fun Content(
        processIntent: (RoomListIntent) -> Unit,
    ) {
        RoomListSkeleton()
    }
}

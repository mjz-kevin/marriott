package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.RoomListComposeItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListIntent

@Composable
fun OnePageRateListContent(
    items: List<RoomListComposeItem>,
    processIntent: (RoomListIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        items.forEach { item ->
            item.Content(processIntent)
        }
    }
}

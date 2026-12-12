package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view

import androidx.compose.runtime.Composable
import com.marriott.mrt.bonvoy_components.composables.ChipFilter
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.RoomListComposeItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListChipsState
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListIntent
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsFilterCarouselTileItem

@Composable
fun RoomListFilterChips(
    roomListChipsState: RoomListChipsState,
    processIntent: (RoomListIntent) -> Unit,
) {
    roomListChipsState.chipListItems.forEach { item ->
        when (item) {
            is SearchResultsFilterCarouselTileItem -> {
                val count = roomListChipsState.filterCount?.zeroOrNegativeToNull()
                ChipFilter(
                    label = item.filterLabel,
                    activatedText = item.filterActivatedText,
                    counter = count,
                    applied = count != null,
                    dropdownType = true,
                    onClick = {
                        processIntent(RoomListIntent.OnFilterButtonClicked(item.filterLabel))
                    },
                )
            }

            is RoomListComposeItem -> {
                item.Content(processIntent = processIntent)
            }
        }
    }
}

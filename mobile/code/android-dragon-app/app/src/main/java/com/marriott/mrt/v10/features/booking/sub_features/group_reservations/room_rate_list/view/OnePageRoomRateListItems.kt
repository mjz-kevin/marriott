package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view.adapter_items.RoomRateListErrorMessageItem
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view.adapter_items.RoomRateTileItem
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view_model.RoomRateListState
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.AccessibleRoomMessageItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem

@Composable
fun OnePageRoomRateListItems(
    state: RoomRateListState,
    listState: LazyListState,
    onRoomDetailsSelected: (RoomProductModel?) -> Unit,
    onRoomSelected: (RoomTypeLowestRate) -> Unit,
    onRateDetailsSelected: (RoomTypeLowestRate) -> Unit,
    onMandatoryFeesDetailsSelected: () -> Unit,
    onGalleryImageClick: (RoomTypeLowestRate?, RoomGalleryTileComposeItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_medium),
        state = listState
    ) {
        items(state.roomCardListItems) {
            when (it) {
                is SkeletonLoaderItem -> OnePageRoomRateListSkeleton()
                is AccessibleRoomMessageItem -> it.Content()
                is RoomRateTileItem -> OnePageRoomRateListCardTile(
                    item = it,
                    onRoomDetailsSelected = onRoomDetailsSelected,
                    onRoomSelected = onRoomSelected,
                    onRateDetailsSelected = onRateDetailsSelected,
                    onMandatoryFeesDetailsSelected = onMandatoryFeesDetailsSelected,
                    onGalleryImageClick = onGalleryImageClick
                )

                is RoomRateListErrorMessageItem -> RoomRateListErrorMessageView(roomRateListErrorMessageItem = it)
            }
        }
    }
}

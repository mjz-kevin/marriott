package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items

import androidx.compose.runtime.Composable
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.OnePagePointsRewardsTileView
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListIntent

/**
 * A tile item displaying points, fna message and info icon.
 */
data class OnePagePointsAndFNAItem(
    val pointsMessage: String,
    val fnaMessage: String?,
    val headerVisible: Boolean = false,
) : RoomListComposeItem {

    @Composable
    override fun Content(processIntent: (RoomListIntent) -> Unit) {
        OnePagePointsRewardsTileView(
            pointMessage = pointsMessage,
            rewardMessage = fnaMessage,
            headerVisible = headerVisible,
            onRewardToolTipClick = { processIntent(RoomListIntent.OnPointsAndFNAClicked) },
        )
    }
}

package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.RateListPointsAndFNAItemView

@Composable
fun OnePagePointsRewardsTileView(
    pointMessage: String,
    rewardMessage: String?,
    headerVisible: Boolean,
    onRewardToolTipClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    RateListPointsAndFNAItemView(
        pointMessage = pointMessage,
        rewardMessage = rewardMessage,
        headerVisible = headerVisible,
        modifier = modifier,
        onRewardToolTipClick = onRewardToolTipClick,
    )
}

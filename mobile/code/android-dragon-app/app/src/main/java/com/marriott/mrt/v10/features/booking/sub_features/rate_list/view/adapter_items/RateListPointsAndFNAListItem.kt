package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items

import androidx.compose.runtime.Composable
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.RateListPointsAndFNAItemView
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateListIntent

/**
 * A tile item displaying points, fna message and info icon.
 */
data class RateListPointsAndFNAListItem(
    val pointsMessage: String,
    val fnaMessage: String?,
    /**
     *  When user is searching with POINTS:
     *  1. not signed in: do not show this item;
     *  2. signed in:
     *    1) If there is POINTS AND MORE section in Rate List page, hide header label, since the POINTS AND MORE
     *    section already has similar label
     *    2) Otherwise, show this header message
     */
    val headerVisible: Boolean = false,
) : RateListComposeItem {
    @Composable
    override fun Content(processIntent: (RateListIntent) -> Unit) {
        RateListPointsAndFNAItemView(
            pointMessage = pointsMessage,
            rewardMessage = fnaMessage,
            headerVisible = headerVisible,
            onRewardToolTipClick = { processIntent(RateListIntent.OnPointsAndFNAClicked) }
        )
    }
}

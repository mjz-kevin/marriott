package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.summary_of_charges

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun SummaryOfChargesTileView(
    item: SummaryOfChargesUiItem,
    modifier: Modifier = Modifier,
    onRateSplitInfoClicked: () -> Unit = {},
) {
    when (item) {
        is SummaryOfChargesUiItem.RateSplit -> RateSplitTileView(item = item, modifier = modifier)
        is SummaryOfChargesUiItem.RateSplitDiscount -> RateSplitDiscountTileView(item = item, modifier = modifier)
        is SummaryOfChargesUiItem.TotalPrice -> BookingTotalPriceTileView(item = item, modifier = modifier)
        is SummaryOfChargesUiItem.RateSplitInfo -> RateSplitInfoTileView(
            item = item,
            modifier = modifier,
            onInfoClicked = onRateSplitInfoClicked,
        )
    }
}

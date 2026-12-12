package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.summary_of_charges

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun RateSplitTileView(
    item: SummaryOfChargesUiItem.RateSplit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (item.isDividerVisible) {
            BoldDivider()
        }
        LabelValueRow(
            label = item.label,
            value = item.rate,
            type = Text.Type.LABEL,
            size = if (item.isAlternateStyle) Text.Size.X_SMALL else Text.Size.SMALL,
            colorType = Text.ColorType.ALTERNATE,
        )
    }
}

@MrtPreview
@Composable
private fun RateSplitTileViewPreview() {
    BonvoyTheme {
        RateSplitTileView(
            item = SummaryOfChargesUiItem.RateSplit(
                label = "6月23日 – 6月24日",
                rate = "2,888.00 CNY",
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
        )
    }
}

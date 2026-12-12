package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.summary_of_charges

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun RateSplitInfoTileView(
    item: SummaryOfChargesUiItem.RateSplitInfo,
    modifier: Modifier = Modifier,
    onInfoClicked: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onInfoClicked() }
            .padding(top = generalDimens.space_small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = generalDimens.space_large),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = item.label,
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE,
                maxLines = 2,
                modifier = Modifier.weight(1f, fill = false),
            )
            Icon(
                painter = painterResource(R.drawable.ic_alert_10),
                contentDescription = null,
                tint = colors.actionDisabledAlternate,
                modifier = Modifier.padding(start = generalDimens.space_small),
            )
        }
        Text(
            text = item.rate,
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            colorType = Text.ColorType.ALTERNATE,
        )
    }
}

@MrtPreview
@Composable
private fun RateSplitInfoTileViewPreview() {
    BonvoyTheme {
        RateSplitInfoTileView(
            item = SummaryOfChargesUiItem.RateSplitInfo(
                label = "首选货币",
                rate = "1,362.45 USD",
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
        )
    }
}

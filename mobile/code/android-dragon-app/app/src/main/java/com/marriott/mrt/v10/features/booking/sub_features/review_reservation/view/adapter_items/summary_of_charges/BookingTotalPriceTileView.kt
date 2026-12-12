package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.summary_of_charges

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun BookingTotalPriceTileView(
    item: SummaryOfChargesUiItem.TotalPrice,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (item.isDividerVisible) {
            BoldDivider()
        }
        if (!item.pointsBeforeDiscount.isNullOrEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Text(
                    text = item.pointsBeforeDiscount,
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    colorType = Text.ColorType.ALTERNATE,
                    textDecoration = TextDecoration.LineThrough,
                    modifier = Modifier
                        .padding(top = generalDimens.space_medium)
                        .semantics {
                            item.pointsBeforeDiscountContentDescription?.let {
                                contentDescription = it
                            }
                        },
                )
            }
        } else {
            Spacer(modifier = Modifier.height(generalDimens.space_large))
        }
        LabelValueRow(
            label = item.description,
            value = item.amount,
            type = Text.Type.SUB_TITLE,
            size = Text.Size.MEDIUM,
            colorType = Text.ColorType.DEFAULT,
        )
    }
}

@MrtPreview
@Composable
private fun BookingTotalPriceTileViewPreview() {
    BonvoyTheme {
        BookingTotalPriceTileView(
            item = SummaryOfChargesUiItem.TotalPrice(
                description = "住宿总数",
                amount = "9,819.20 CNY",
                isDividerVisible = true,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
        )
    }
}

@MrtPreview
@Composable
private fun BookingTotalPriceTileViewWithPointsPreview() {
    BonvoyTheme {
        BookingTotalPriceTileView(
            item = SummaryOfChargesUiItem.TotalPrice(
                description = "住宿总数",
                pointsBeforeDiscount = "80,000点积分",
                pointsBeforeDiscountContentDescription = "80000点积分",
                amount = "10,000点积分",
                isDividerVisible = true,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
        )
    }
}

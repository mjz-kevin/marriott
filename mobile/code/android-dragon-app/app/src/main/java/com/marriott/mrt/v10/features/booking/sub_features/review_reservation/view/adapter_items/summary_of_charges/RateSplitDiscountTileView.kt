package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.summary_of_charges

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun RateSplitDiscountTileView(
    item: SummaryOfChargesUiItem.RateSplitDiscount,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (item.isDividerVisible) {
            BoldDivider()
        }
        LabelValueRow(
            label = item.date,
            value = item.originalRate,
            type = Text.Type.LABEL,
            size = Text.Size.SMALL,
            colorType = Text.ColorType.ALTERNATE,
            valueTextDecoration = if (item.discountAmount != null) {
                TextDecoration.LineThrough
            } else {
                null
            },
        )
        if (item.discountAmount != null) {
            val hasDiscountReason = item.discountReason != Int.MIN_VALUE && item.discountReason != 0
            if (hasDiscountReason) {
                LabelValueRow(
                    label = stringResource(item.discountReason),
                    value = stringResource(R.string.SUMMARY_CHARGES_DISCOUNT_TEXT, item.discountAmount),
                    type = Text.Type.BODY,
                    size = Text.Size.X_SMALL,
                    colorType = Text.ColorType.ALTERNATE,
                    topPadding = true,
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = generalDimens.border_radius_xxs),
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = stringResource(R.string.SUMMARY_CHARGES_DISCOUNT_TEXT, item.discountAmount),
                        type = Text.Type.BODY,
                        textSize = Text.Size.X_SMALL,
                        colorType = Text.ColorType.ALTERNATE,
                    )
                }
            }
        }
        if (item.actualAmount != null) {
            LabelValueRow(
                label = item.actualAmountLabel.orEmpty(),
                value = item.actualAmount.orEmpty(),
                type = Text.Type.BODY,
                size = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE,
                topPadding = true,
            )
        }
    }
}

@MrtPreview
@Composable
private fun RateSplitDiscountTileViewPreview() {
    BonvoyTheme {
        RateSplitDiscountTileView(
            item = SummaryOfChargesUiItem.RateSplitDiscount(
                date = "6月25日 – 6月26日",
                discountReason = R.string.SUMMARY_CHARGES_DISCOUNT_AWARD_USED,
                originalRate = "35,000点积分",
                originalRateContentDescription = "35000点积分",
                discountAmount = "25,000点积分",
                discountAmountContentDescription = "25000点积分优惠",
                actualAmountLabel = "升级费用",
                actualAmount = "10,000点积分",
                actualAmountContentDescription = "10000点积分",
                isDividerVisible = true,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
        )
    }
}

package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.persistence.models.booking.GrandTotalLabelParts
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items.RateCardState
import com.marriott.mrt.v10.ui.common.mbop.MBOPBadge

private const val TITLE_SECTION_WIDTH_WEIGHT = 0.66f
private const val RATE_DETAILS_SECTION_WIDTH_WEIGHT = 0.34f

@SuppressWarnings("LongComposableMethod")
@Composable
fun RateCardView(
    modifier: Modifier = Modifier,
    uiState: RateCardState,
    rateTitle: String,
    rateDescription: String?,
    rateLabel: String?,
    onRateSelected: () -> Unit,
    onRateDetailsSelected: () -> Unit,
    hasOffer: Boolean,
) {
    val cardBorder = if (hasOffer) {
        BorderStroke(generalDimens.border_width_thin, LocalBonvoyColors.current.attentionText)
    } else {
        null
    }

    Card(
        type = Card.Type.TYPE_9,
        modifier = modifier.fillMaxWidth(),
        customBorder = cardBorder
    ) {
        Column(
            modifier = Modifier
                .clickable(onClick = onRateSelected)
                .fillMaxWidth()
                .padding(top = generalDimens.space_large, bottom = generalDimens.space_medium)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = generalDimens.space_large)
            ) {
                // rate title & description
                Column(Modifier.weight(TITLE_SECTION_WIDTH_WEIGHT)) {
                    TitleView(hasOffer, rateTitle)
                    rateDescription?.let {
                        Spacer(Modifier.height(generalDimens.space_small))
                        Text(
                            text = it,
                            type = Text.Type.BODY,
                            textSize = Text.Size.X_SMALL,
                            colorType = Text.ColorType.ALTERNATE,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.width(generalDimens.space_medium))

                // rate details: USD / Points, etc.
                Column(Modifier.weight(RATE_DETAILS_SECTION_WIDTH_WEIGHT), horizontalAlignment = Alignment.End) {
                    uiState.selectedRate?.let {
                        Text(
                            text = it,
                            type = Text.Type.SUB_TITLE,
                            textSize = Text.Size.MEDIUM,
                            colorType = Text.ColorType.DEFAULT,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End
                        )
                    }

                    uiState.secondaryRate?.let {
                        Text(
                            text = it,
                            type = Text.Type.SUB_TITLE,
                            textSize = Text.Size.MEDIUM,
                            colorType = Text.ColorType.DEFAULT,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End
                        )
                    }

                    rateLabel?.let {
                        Text(
                            text = it,
                            type = Text.Type.BODY,
                            textSize = Text.Size.X_SMALL,
                            colorType = Text.ColorType.DEFAULT,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End
                        )
                    }

                }
            }

            uiState.grandTotal?.let { grandTotal ->
                GrandTotalLabelView(
                    labelPart = grandTotal.labelPart,
                    pricePart = grandTotal.pricePart,
                )
            }

            // checked info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = generalDimens.space_demi_large)
                    .padding(horizontal = generalDimens.space_large)
            ) {
                // tax and fee info
                uiState.priceIncludesLabel?.let {
                    CardCheckedInfo(it)
                }

                if (uiState.priceIncludesLabel != null && uiState.cancellationLabel != null) {
                    Spacer(Modifier.height(generalDimens.space_small))
                }

                // cancellation info
                uiState.cancellationLabel?.let {
                    CardCheckedInfo(it)
                }
            }

            HorizontalDivider(
                Modifier.padding(top = generalDimens.space_large, bottom = generalDimens.space_medium),
                color = colors.divider,
            )

            // bottom row
            CardBottomRow(onRateSelected = onRateSelected, onRateDetailsSelected = onRateDetailsSelected)
        }
    }
}

@Composable
private fun GrandTotalLabelView(
    labelPart: String,
    pricePart: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_demi_large)
            .padding(horizontal = generalDimens.space_large),
    ) {
        if (labelPart.isNotEmpty()) {
            Text(
                text = labelPart,
                type = Text.Type.PRICE_CURRENCY_CN,
                textSize = Text.Size.SMALL,
                modifier = Modifier.alignByBaseline()
            )
        }
        Text(
            text = pricePart,
            type = Text.Type.PRICE_CURRENCY,
            textSize = Text.Size.SMALL,
            modifier = Modifier
                .padding(start = 4.dp)
                .alignByBaseline(),
        )
    }
}

@Composable
private fun TitleView(hasOffer: Boolean, rateTitle: String) {
    Row(
        verticalAlignment = Alignment.Top,
    ) {
        if (hasOffer) {
            MBOPBadge()
            Spacer(Modifier.width(generalDimens.space_medium))
        }
        Text(
            text = rateTitle,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.MEDIUM,
            colorType = Text.ColorType.DEFAULT,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CardCheckedInfo(info: String, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_check_small_10),
            contentDescription = null,
            tint = colors.defaultText,
            modifier = Modifier
                .padding(end = generalDimens.space_medium)
                .size(generalDimens.space_large)
                .padding(2.dp)
        )
        Text(
            text = info,
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            colorType = Text.ColorType.ALTERNATE
        )
    }
}

@Composable
private fun CardBottomRow(
    onRateSelected: () -> Unit,
    onRateDetailsSelected: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(horizontal = generalDimens.space_large),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .weight(1f)
                .clickable(onClick = onRateDetailsSelected),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.RATE_TYPE),
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                colorType = Text.ColorType.DEFAULT
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_icp_tooltip_10),
                contentDescription = stringResource(R.string.BUTTON_ADA),
                tint = colors.iconDefault,
                modifier = Modifier
                    .padding(start = generalDimens.space_small, end = generalDimens.space_medium)
                    .size(16.dp)
            )
        }
        Spacer(Modifier.width(generalDimens.space_medium))
        PrimaryButton(
            label = stringResource(R.string.RATE_SELECT_TITLE),
            type = PrimaryButton.Type.SMALL,
            onClick = onRateSelected
        )
    }
}

@MrtPreview
@Composable
private fun RateListPointsAndFNAItemPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxWidth()) {
            RateCardView(
                modifier = Modifier.fillMaxWidth(),
                uiState = RateCardState(
                    isFullPrice = true,
                    selectedRate = "$200",
                    priceIncludesLabel = "价格中已包含税费",
                    rateContentDescription = "",
                    rateDetailContentDescription = "",
                    secondaryRate = "21,000积分",
                    cancellationLabel = "xxxx前可免费取消",
                    grandTotal = GrandTotalLabelParts("2间3晚含税总价", "$2,500")
                ),
                rateTitle = "灵活房价，灵活退改，rate title",
                rateDescription = "rate相关的描述放在这里，rate description",
                rateLabel = "USD/晚",
                onRateSelected = {},
                onRateDetailsSelected = {},
                hasOffer = false,
            )
            Spacer(Modifier.height(12.dp))
            RateCardView(
                modifier = Modifier.fillMaxWidth(),
                uiState = RateCardState(
                    isFullPrice = true,
                    selectedRate = "$200,123,234,338,21,000,000,323,324积分21,000,000,323,324积分21,000,000,323,324积分",
                    priceIncludesLabel = "价格中已包含税费价格中已包含税费价格中已包含税费价格中已包含税费价格中已包含税费",
                    rateContentDescription = "",
                    rateDetailContentDescription = "",
                    secondaryRate = "21,000,000,323,324积分21,000,000,323,324积分21,000,000,323,324积分21,000,000,323,324积分",
                    cancellationLabel = "xxxx前可免费取消, 可免费取消, 可免费取消, 可免费取消, 可免费取消,可免费取消"
                ),
                rateTitle = "灵活房价，灵活退改，rate title，灵活房价，灵活退改，rate title，灵活房价，灵活退改，rate title",
                rateDescription = "rate相关的描述放在这里，rate description, rate相关的描述放在这里，rate description, rate相关的描述放在这里，rate description",
                rateLabel = "USD + Points/晚",
                onRateSelected = {},
                onRateDetailsSelected = {},
                hasOffer = true,
            )
        }
    }
}

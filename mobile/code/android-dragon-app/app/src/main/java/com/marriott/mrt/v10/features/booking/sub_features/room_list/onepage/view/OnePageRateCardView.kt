package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.v10.core.persistence.models.booking.GrandTotalLabelParts
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.OnePageRateCardState

private const val INFO_ICON_TXT = " ⓘ"

@SuppressWarnings("UnusedParameter")
@Composable
fun OnePageRateCardView(
    uiState: OnePageRateCardState,
    rateTitle: String,
    rateDescription: String?,
    rateLabel: String?,
    onRateSelected: () -> Unit,
    onRateDetailsSelected: () -> Unit,
    hasOffer: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_large)
    ) {
        if (hasOffer) {
            OnePageOfferTag()
            Spacer(Modifier.height(generalDimens.space_small))
        }
        // rate title & description
        Text(
            text = rateTitle + INFO_ICON_TXT,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.SMALL,
            colorType = Text.ColorType.DEFAULT,
            modifier = Modifier.clickable(onClick = onRateDetailsSelected)
        )

        rateDescription.nullIfEmpty()?.let {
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

        // cancellation info
        uiState.cancellationLabel.nullIfEmpty()?.let {
            Spacer(Modifier.height(generalDimens.space_medium))
            CardCheckedInfo(it)
        }

        Spacer(Modifier.height(generalDimens.space_demi_large))

        RateDetailsRow(
            selectedRate = uiState.selectedRate.nullIfEmpty(),
            secondaryRate = uiState.secondaryRate.nullIfEmpty(),
            rateLabel = rateLabel.nullIfEmpty(),
            grandTotal = uiState.grandTotal,
            priceIncludesLabel = uiState.priceIncludesLabel.nullIfEmpty(),
            onRateSelected = onRateSelected
        )
    }
}

/**
 * selectedRate: could be like "$250" or "15,000"(for points case)
 * secondaryRate: could be like "+ 18,800"
 * rateLabel: could be like "USD/Night" OR "USD + Points/Stay"
 * Check out the details in PriceData
 */
@Composable
private fun RateDetailsRow(
    selectedRate: String?,
    secondaryRate: String?,
    rateLabel: String?,
    grandTotal: GrandTotalLabelParts?,
    priceIncludesLabel: String?,
    onRateSelected: () -> Unit,
) {
    val isSingleLine = secondaryRate == null && grandTotal == null && priceIncludesLabel == null
    Row(
        verticalAlignment = if (isSingleLine) Alignment.CenterVertically else Alignment.Top,
        horizontalArrangement = Arrangement.End,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onRateSelected)
    ) {
        // rate details: USD / Points, etc.
        Column(
            Modifier.weight(weight = 1f, fill = false),
            horizontalAlignment = Alignment.End
        ) {
            // 1 line: $100 USD/Night, or 10,000 Points/Stay
            if (secondaryRate == null) {
                Row {
                    selectedRate?.let {
                        RateText(it, modifier = Modifier.alignByBaseline())
                    }
                    rateLabel?.let {
                        RateLabelText(
                            text = it,
                            modifier = Modifier
                                .padding(start = generalDimens.space_small)
                                .alignByBaseline()
                        )
                    }
                }
            } else {
                // 2 lines:
                //     $100 + 15,000
                // USD + Points/Stay
                Row {
                    selectedRate?.let {
                        RateText(it, modifier = Modifier.padding(end = generalDimens.space_small))
                    }
                    RateText(secondaryRate)
                }
                rateLabel?.let {
                    RateLabelText(text = it, modifier = Modifier.padding(top = 2.dp))
                }
            }

            grandTotal?.let {
                GrandTotalLabelView(
                    labelPart = it.labelPart,
                    pricePart = it.pricePart,
                )
            }

            if (grandTotal == null) {
                priceIncludesLabel?.let {
                    // same as type: Price/Currency Small CN, since Price/Currency Small CN not ready yet.
                    Text(
                        text = stringResource(R.string.FULL_PRICE_DISPLAY_LABEL),
                        type = Text.Type.LABEL,
                        textSize = Text.Size.X_SMALL,
                        colorType = Text.ColorType.CUSTOM(colors.alternateText),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }
            }
        }
        Spacer(Modifier.width(generalDimens.space_medium))
        // CTA
        PrimaryButton(
            label = stringResource(R.string.ONE_PAGE_RLM_BOOK),
            type = PrimaryButton.Type.SMALL,
            onClick = onRateSelected,
            modifier = Modifier.applyIf(!isSingleLine) {
                offset(y = (-6).dp)
            }
        )
    }
}

@Composable
private fun RateText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        type = Text.Type.PRICE_CURRENCY,
        textSize = Text.Size.MEDIUM,
        colorType = Text.ColorType.CUSTOM(colors.defaultText),
        maxLines = 4,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.End,
        modifier = modifier
    )
}

@Composable
private fun RateLabelText(text: String, modifier: Modifier = Modifier) {
    // same as type: Price/Currency Small CN
    Text(
        text = text,
        type = Text.Type.LABEL,
        textSize = Text.Size.X_SMALL,
        colorType = Text.ColorType.CUSTOM(colors.defaultText),
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.End,
        modifier = modifier
    )
}

@Composable
private fun GrandTotalLabelView(
    labelPart: String,
    pricePart: String
) {
    Row(
        modifier = Modifier.padding(top = 2.dp),
        horizontalArrangement = Arrangement.End
    ) {
        if (labelPart.isNotEmpty()) {
            Text(
                text = labelPart,
                type = Text.Type.PRICE_CURRENCY_CN,
                textSize = Text.Size.SMALL,
                colorType = Text.ColorType.ALTERNATE,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.alignByBaseline()
            )
        }
        Text(
            text = pricePart,
            type = Text.Type.PRICE_CURRENCY,
            textSize = Text.Size.SMALL,
            colorType = Text.ColorType.ALTERNATE,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(start = 4.dp)
                .alignByBaseline(),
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
            tint = colors.iconActionSuccess,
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

@SuppressWarnings("LongComposableMethod")
@MrtPreview
@Composable
private fun RateListCardPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxWidth()) {
            OnePageRateCardView(
                modifier = Modifier.fillMaxWidth(),
                uiState = OnePageRateCardState(
                    isFullPrice = true,
                    selectedRate = "$200",
                    priceIncludesLabel = "价格中已包含税费",
                    rateContentDescription = "",
                    rateDetailContentDescription = "",
                    secondaryRate = "+ 21,000",
                    cancellationLabel = "xxxx前可免费取消",
                    grandTotal = GrandTotalLabelParts("2间3晚含税总价", "$2,500")
                ),
                rateTitle = "灵活房价，灵活退改，rate title",
                rateDescription = "rate相关的描述放在这里，rate description",
                rateLabel = "USD + Points/Stay",
                onRateSelected = {},
                onRateDetailsSelected = {},
                hasOffer = false,
            )
            HorizontalDivider()

            OnePageRateCardView(
                modifier = Modifier.fillMaxWidth(),
                uiState = OnePageRateCardState(
                    isFullPrice = true,
                    selectedRate = "$242,123,200",
                    priceIncludesLabel = "价格中已包含税费",
                    rateContentDescription = "",
                    rateDetailContentDescription = "",
                    secondaryRate = null,
                    cancellationLabel = "xxxx前可免费取消",
                    grandTotal = GrandTotalLabelParts("2间3晚含税总价", "$1,500")
                ),
                rateTitle = "灵活房价，灵活退改，rate title",
                rateDescription = "rate相关的描述放在这里，rate description",
                rateLabel = "USD/晚",
                onRateSelected = {},
                onRateDetailsSelected = {},
                hasOffer = false,
            )
            HorizontalDivider()

            OnePageRateCardView(
                modifier = Modifier.fillMaxWidth(),
                uiState = OnePageRateCardState(
                    isFullPrice = true,
                    selectedRate = "$24,200",
                    priceIncludesLabel = null,
                    rateContentDescription = "",
                    rateDetailContentDescription = "",
                    secondaryRate = null,
                    cancellationLabel = "xxxx前可免费取消",
                    grandTotal = null
                ),
                rateTitle = "灵活房价，灵活退改，rate title",
                rateDescription = "rate相关的描述放在这里，rate description",
                rateLabel = "USD/晚",
                onRateSelected = {},
                onRateDetailsSelected = {},
                hasOffer = false,
            )
            HorizontalDivider()

            OnePageRateCardView(
                modifier = Modifier.fillMaxWidth(),
                uiState = OnePageRateCardState(
                    isFullPrice = true,
                    selectedRate = "860,123",
                    priceIncludesLabel = "价格中已包含税费价格中已包含税费价格中已包含税费价格中已包含税费价格中已包含税费",
                    rateContentDescription = "",
                    rateDetailContentDescription = "",
                    secondaryRate = null,
                    cancellationLabel = "xxxx前可免费取消, 可免费取消, 可免费取消, 可免费取消, 可免费取消,可免费取消"
                ),
                rateTitle = "灵活房价，灵活退改，rate title，灵活房价，灵活退改，rate title，灵活房价，灵活退改，rate title",
                rateDescription = "rate相关的描述放在这里，rate description, rate相关的描述放在这里，rate description, rate相关的描述放在这里，rate description",
                rateLabel = "积分 / 住宿",
                onRateSelected = {},
                onRateDetailsSelected = {},
                hasOffer = true,
            )
            HorizontalDivider()

            OnePageRateCardView(
                modifier = Modifier.fillMaxWidth(),
                uiState = OnePageRateCardState(
                    isFullPrice = true,
                    selectedRate = "$3,200",
                    priceIncludesLabel = "价格中已包含税费",
                    rateContentDescription = "",
                    rateDetailContentDescription = "",
                    secondaryRate = null,
                    cancellationLabel = null,
                    grandTotal = null
                ),
                rateTitle = "灵活房价，灵活退改，rate title",
                rateDescription = null,
                rateLabel = "USD/晚",
                onRateSelected = {},
                onRateDetailsSelected = {},
                hasOffer = false,
            )
        }
    }
}

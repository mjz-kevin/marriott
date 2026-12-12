package com.marriott.mrt.v10.features.booking.sub_features.rate_details.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.marriott.mrt.bonvoy_components.composables.AutoSizeTextConstraint
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsState

private val autoSizeWidthConstraint = AutoSizeTextConstraint.Width()

@Composable
fun RateDetailsPriceSection(
    state: RateDetailsState,
    modifier: Modifier = Modifier,
) {
    val hasSecondaryRate = !state.secondaryRate.isNullOrBlank()
    val hasFeeDescription = !state.feeDescription.isNullOrBlank()

    Column(
        modifier = modifier
            .semantics(mergeDescendants = true) {
                contentDescription = state.rateSectionAda.orEmpty()
            }
            .padding(top = generalDimens.space_large),
    ) {
        state.date?.takeIf { it.isNotBlank() }?.let { date ->
            Text(
                text = date,
                type = Text.Type.OVERLINE,
                textSize = Text.Size.MEDIUM,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                autoSizeTextConstraint = autoSizeWidthConstraint,
                modifier = Modifier
                    .fillMaxWidth()
                    .clearAndSetSemantics {},
            )
        }

        state.primaryRate?.takeIf { it.isNotBlank() }?.let { primaryRate ->
            RatePriceRow(
                rate = primaryRate,
                rateLabel = state.primaryRateLabel,
            )
        }

        if (hasSecondaryRate) {
            RatePriceRow(
                rate = state.secondaryRate.orEmpty(),
                rateLabel = state.secondaryRateLabel,
            )
        }

        if (hasFeeDescription) {
            Text(
                text = state.feeDescription.orEmpty(),
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                autoSizeTextConstraint = autoSizeWidthConstraint,
                modifier = Modifier
                    .fillMaxWidth()
                    .clearAndSetSemantics {},
            )
        } else {
            Spacer(modifier = Modifier.height(generalDimens.space_medium))
        }
    }
}

@Composable
private fun RatePriceRow(
    rate: String,
    rateLabel: String?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            text = rate,
            type = Text.Type.PRICE,
            textSize = Text.Size.MEDIUM,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            autoSizeTextConstraint = autoSizeWidthConstraint,
            modifier = Modifier
                .alignByBaseline()
                .clearAndSetSemantics {},
        )
        rateLabel?.takeIf { it.isNotBlank() }?.let { label ->
            Text(
                text = label,
                type = Text.Type.PRICE_CURRENCY,
                textSize = Text.Size.SMALL,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                autoSizeTextConstraint = autoSizeWidthConstraint,
                modifier = Modifier
                    .alignByBaseline()
                    .weight(1f)
                    .padding(start = generalDimens.space_medium)
                    .clearAndSetSemantics {},
            )
        }
    }
}

@MrtPreview
@Composable
private fun RatePriceRowPreview() {
    BonvoyTheme {
        Column(modifier = Modifier.fillMaxWidth()) {
            RatePriceRow(
                rate = "549",
                rateLabel = "美元/晚",
            )
            RatePriceRow(
                rate = "1,680",
                rateLabel = "人民币/晚",
            )
        }
    }
}

@MrtPreview
@Composable
private fun RatePriceRowLongLabelPreview() {
    BonvoyTheme {
        RatePriceRow(
            rate = "12,345",
            rateLabel = "USD/Night incl. taxes",
        )
    }
}

@MrtPreview
@Composable
private fun RateDetailsPriceSectionSecondaryNoFeePreview() {
    BonvoyTheme {
        RateDetailsPriceSection(
            state = RateDetailsState(
                date = "7 月 23-24 日 (1 晚)",
                primaryRate = "549",
                primaryRateLabel = "美元/晚",
                secondaryRate = "620",
                secondaryRateLabel = "美元/晚",
                isLoading = false,
                rateSectionAda = "房价区域",
            ),
        )
    }
}

@MrtPreview
@Composable
private fun RateDetailsPriceSectionPrimaryAndFeePreview() {
    BonvoyTheme {
        RateDetailsPriceSection(
            state = RateDetailsState(
                date = "7 月 23-24 日 (1 晚)",
                primaryRate = "549",
                primaryRateLabel = "美元/晚",
                feeDescription = "含税费和服务费",
                isLoading = false,
                rateSectionAda = "房价区域",
            ),
        )
    }
}

@MrtPreview
@Composable
private fun RateDetailsPriceSectionPreview() {
    BonvoyTheme {
        RateDetailsPriceSection(
            state = RateDetailsState(
                date = "7 月 23-24 日 (1 晚)",
                primaryRate = "549",
                primaryRateLabel = "美元/晚",
                secondaryRate = "620",
                secondaryRateLabel = "USD/Night",
                feeDescription = "含税费和服务费",
                isLoading = false,
                rateSectionAda = "房价区域",
            ),
        )
    }
}

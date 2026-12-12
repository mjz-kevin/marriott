package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationIntent
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationState
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.summary_of_charges.SummaryOfChargesTileView

/** Summary of charges header and payment tile list. */
@Composable
internal fun SummaryOfChargesSection(
    state: ReservationConfirmationState,
    processIntent: (ReservationConfirmationIntent) -> Unit,
) {
    LazyColumn {
        summaryOfChargesSectionItems(state = state, processIntent = processIntent)
    }
}

internal fun LazyListScope.summaryOfChargesSectionItems(
    state: ReservationConfirmationState,
    processIntent: (ReservationConfirmationIntent) -> Unit,
) {
    item {
        Text(
            text = stringResource(R.string.RESERVATION_REVIEW_SUMMARY_CHARGES_HEADER_TITLE),
            type = Text.Type.OVERLINE,
            textSize = Text.Size.MEDIUM,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = generalDimens.space_xlarge,
                    end = generalDimens.space_xlarge,
                    top = generalDimens.space_xlarge,
                ),
        )
    }
    if (state.summaryOfChargeListItems.isEmpty()) return
    state.summaryOfChargeListItems.forEachIndexed { index, item ->
        item(key = "summary-charge-$index-${item::class.simpleName}") {
            SummaryOfChargesTileView(
                item = item,
                modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
                onRateSplitInfoClicked = {
                    processIntent(ReservationConfirmationIntent.OnRateSplitInfoClicked)
                },
            )
        }
    }
}

@MrtPreview
@Composable
private fun SummaryOfChargesSectionPreview() {
    BonvoyTheme {
        SummaryOfChargesSection(
            state = ReservationConfirmationPreviewData.summaryOfChargesState,
            processIntent = {},
        )
    }
}

@MrtPreview
@Composable
private fun SummaryOfChargesSectionEmptyPreview() {
    BonvoyTheme {
        SummaryOfChargesSection(
            state = ReservationConfirmationState(),
            processIntent = {},
        )
    }
}

package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationIntent
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationState

/** Rate details, modify/cancel, and book-another-room navigation links. */
@Composable
internal fun NavigationLinksSection(
    state: ReservationConfirmationState,
    processIntent: (ReservationConfirmationIntent) -> Unit,
) {
    Column {
        ReservationConfirmationLinkRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
            label = stringResource(R.string.RATE_TYPE),
            onClick = { processIntent(ReservationConfirmationIntent.OnRateDetailsClicked) },
        )
        if (state.displayModifyBooking) {
            ReservationConfirmationLinkRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = generalDimens.space_xlarge),
                label = stringResource(R.string.RESERVATION_CANCEL_RESERVATION_TITLE),
                onClick = { processIntent(ReservationConfirmationIntent.OnModifyOrCancelClicked) },
            )
        }
        if (!state.isGroupBooking) {
            ReservationConfirmationLinkRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = generalDimens.space_xlarge),
                label = stringResource(R.string.RESERVATION_BOOK_ANOTHER_ROOM_TITLE),
                onClick = { processIntent(ReservationConfirmationIntent.OnBookAnotherRoomClicked) },
            )
        }
    }
}

@MrtPreview
@Composable
private fun NavigationLinksSectionFullPreview() {
    BonvoyTheme {
        NavigationLinksSection(
            state = ReservationConfirmationPreviewData.navigationLinksState,
            processIntent = {},
        )
    }
}

@MrtPreview
@Composable
private fun NavigationLinksSectionGroupPreview() {
    BonvoyTheme {
        NavigationLinksSection(
            state = ReservationConfirmationPreviewData.navigationLinksGroupState,
            processIntent = {},
        )
    }
}

package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationState

/** Confirmation number label and value. */
@Composable
internal fun ConfirmationNumberBlock(state: ReservationConfirmationState) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.CONFIRMATION_NUMBER_TITLE),
            type = Text.Type.LABEL,
            textSize = Text.Size.X_SMALL,
            colorType = Text.ColorType.ALTERNATE,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
        )
        Text(
            text = state.confirmationNumber.orEmpty(),
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.MEDIUM,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = generalDimens.space_xlarge,
                    end = generalDimens.space_xlarge,
                    top = generalDimens.space_medium,
                ),
        )
        Divider(
            modifier = Modifier.padding(
                start = generalDimens.space_xlarge,
                end = generalDimens.space_xlarge,
                top = generalDimens.space_xlarge,
            ),
        )
    }
}

@MrtPreview
@Composable
private fun ConfirmationNumberBlockPreview() {
    BonvoyTheme {
        ConfirmationNumberBlock(state = ReservationConfirmationPreviewData.confirmationNumberState)
    }
}

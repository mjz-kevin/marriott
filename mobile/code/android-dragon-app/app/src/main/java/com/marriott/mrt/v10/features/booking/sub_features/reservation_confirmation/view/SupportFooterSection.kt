package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationIntent

/** Support and information footer with privacy link. */
@Composable
internal fun SupportFooterSection(
    processIntent: (ReservationConfirmationIntent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_demi_xlarge)
            .background(colors.baseBackground)
            .padding(
                start = generalDimens.space_xlarge,
                end = generalDimens.space_xlarge,
                bottom = generalDimens.space_xlarge,
            ),
    ) {
        Text(
            text = stringResource(R.string.SETTINGS_PAGE_SECTION_SUPPORT_AND_INFORMATION_TITLE),
            type = Text.Type.OVERLINE,
            textSize = Text.Size.MEDIUM,
            modifier = Modifier
                .padding(
                    top = generalDimens.space_xlarge,
                    bottom = generalDimens.space_medium,
                )
                .semantics { heading() },
        )
        ReservationConfirmationLinkRow(
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(R.string.RESERVATION_PRIVACY_POLICY_TITLE),
            textSize = Text.Size.LARGE,
            onClick = { processIntent(ReservationConfirmationIntent.OnPrivacyRowClicked) },
        )
    }
}

@MrtPreview
@Composable
private fun SupportFooterSectionGlobalPreview() {
    BonvoyTheme {
        SupportFooterSection(processIntent = {})
    }
}

@MrtPreview
@Composable
private fun SupportFooterSectionChinaPreview() {
    BonvoyTheme {
        SupportFooterSection(processIntent = {})
    }
}

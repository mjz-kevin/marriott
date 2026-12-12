package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.InlineMessage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationIntent
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationState

/** Custom-brand pre-arrival notice with complete-verification action. */
@Composable
internal fun CustomBrandPreArrivalInlineMessage(
    state: ReservationConfirmationState,
    processIntent: (ReservationConfirmationIntent) -> Unit,
) {
    if (!state.customBrand) return
    InlineMessage(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = generalDimens.space_xlarge,
                end = generalDimens.space_xlarge,
                top = generalDimens.space_demi_xlarge,
            ),
        headerText = stringResource(R.string.CUSTOM_BRAND_PRE_ARRIVAL_NOTICE_HEADER),
        headerStyle = BonvoyTheme.textStyles.textBodySmall,
        bodyText = stringResource(R.string.CUSTOM_BRAND_PRE_ARRIVAL_TEXT),
        bodyStyle = BonvoyTheme.textStyles.textBodySmall,
        bodyIcon = {
            Icon(
                painter = painterResource(R.drawable.ic_forward_arrow_10),
                contentDescription = null,
                tint = colors.iconDefault,
            )
        },
        onClick = {
            processIntent(ReservationConfirmationIntent.OnCustomBrandCompleteVerificationClicked)
        },
    )
}

@MrtPreview
@Composable
private fun CustomBrandPreArrivalInlineMessagePreview() {
    BonvoyTheme {
        CustomBrandPreArrivalInlineMessage(
            state = ReservationConfirmationPreviewData.customBrandState,
            processIntent = {},
        )
    }
}

@MrtPreview
@Composable
private fun CustomBrandPreArrivalInlineMessageHiddenPreview() {
    BonvoyTheme {
        CustomBrandPreArrivalInlineMessage(
            state = ReservationConfirmationPreviewData.confirmationNumberState,
            processIntent = {},
        )
    }
}

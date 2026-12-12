package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationState

/** Success checkmark, title, and confirmation email message. */
@Composable
internal fun ConfirmationHeaderSection(state: ReservationConfirmationState) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_xlarge),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_check_10),
                contentDescription = null,
                tint = state.brandCode?.let { BonvoyTheme.brandColor(it).icon } ?: colors.iconDefault,
                modifier = Modifier.padding(top = generalDimens.space_large),
            )
        }
        Spacer(modifier = Modifier.height(generalDimens.space_xlarge))
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
            text = stringResource(R.string.YOURE_ALL_SET_TITLE),
            type = Text.Type.TITLE,
            textSize = Text.Size.SMALL,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(generalDimens.space_demi_xlarge))
        Text(
            text = state.confirmationText.orEmpty(),
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = generalDimens.space_xlarge,
                    end = generalDimens.space_xlarge,
                    bottom = generalDimens.space_large,
                ),
        )
    }
}

@MrtPreview
@Composable
private fun ConfirmationHeaderSectionPreview() {
    BonvoyTheme {
        ConfirmationHeaderSection(state = ReservationConfirmationPreviewData.headerState)
    }
}

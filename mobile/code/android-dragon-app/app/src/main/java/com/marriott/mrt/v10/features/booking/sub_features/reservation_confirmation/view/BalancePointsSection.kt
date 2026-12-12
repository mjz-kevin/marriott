package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.InlineMessage
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationState

/** Points balance loading skeleton and remaining-balance message. */
@Composable
internal fun BalancePointsSection(state: ReservationConfirmationState) {
    if (state.balancePointsLoadingState) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = generalDimens.space_xlarge,
                    end = generalDimens.space_xlarge,
                    top = generalDimens.space_xlarge,
                ),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_star_10),
                contentDescription = null,
                tint = colors.iconDefault,
                modifier = Modifier.padding(end = generalDimens.space_xlarge),
            )
            SkeletonLoader(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(generalDimens.space_medium),
            )
        }
    } else {
        state.balancePointsMessage?.let { message ->
            InlineMessage(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = generalDimens.space_xlarge,
                        end = generalDimens.space_xlarge,
                        top = generalDimens.space_xlarge,
                    ),
                bodyText = message,
                bodyStyle = BonvoyTheme.textStyles.textBodySmall,
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_star_10),
                        contentDescription = null,
                        tint = colors.iconDefault,
                    )
                },
            )
        }
    }
}

@MrtPreview
@Composable
private fun BalancePointsSectionLoadingPreview() {
    BonvoyTheme {
        BalancePointsSection(state = ReservationConfirmationPreviewData.balancePointsLoadingState)
    }
}

@MrtPreview
@Composable
private fun BalancePointsSectionMessagePreview() {
    BonvoyTheme {
        BalancePointsSection(state = ReservationConfirmationPreviewData.balancePointsMessageState)
    }
}

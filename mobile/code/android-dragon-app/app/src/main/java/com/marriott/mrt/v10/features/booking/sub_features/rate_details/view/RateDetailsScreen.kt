package com.marriott.mrt.v10.features.booking.sub_features.rate_details.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsIntent
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsState

object RateDetailsScreen : BaseComposeUI<RateDetailsState, RateDetailsIntent>() {

    @Composable
    override fun BuildUI(
        state: RateDetailsState,
        processIntent: (RateDetailsIntent) -> Unit,
    ) {
        val sheetShape = RoundedCornerShape(
            topStart = generalDimens.border_radius_demi_xlarge,
            topEnd = generalDimens.border_radius_demi_xlarge,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(sheetShape)
                .background(colors.contentBackground),
        ) {
            RateDetailsTopBar(
                title = if (state.title != Int.MIN_VALUE) {
                    stringResource(state.title)
                } else {
                    ""
                },
                onCloseClicked = { processIntent(RateDetailsIntent.OnBackClicked) },
            )
            RateDetailsScrollableContent(
                state = state,
                modifier = Modifier.weight(1f),
            )
            if (state.isBookingCTAVisible) {
                RateDetailsCtaBar(
                    state = state,
                    processIntent = processIntent,
                )
            }
        }
    }
}

@Composable
private fun RateDetailsScreenPreviewContainer(
    state: RateDetailsState,
) {
    BonvoyTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(720.dp),
        ) {
            RateDetailsScreen.BuildUI(
                state = state,
                processIntent = {},
            )
        }
    }
}

@MrtPreview
@Composable
private fun RateDetailsScreenTripLoadingPreview() {
    RateDetailsScreenPreviewContainer(
        state = RateDetailsState(
            title = R.string.RATE_TYPE,
            isBookingCTAVisible = false,
            isLoading = true,
        ),
    )
}

@MrtPreview
@Composable
private fun RateDetailsScreenTripDataPreview() {
    RateDetailsScreenPreviewContainer(state = tripRateDetailsDataState())
}

@MrtPreview
@Composable
private fun RateDetailsScreenBookingRateListLoadingPreview() {
    RateDetailsScreenPreviewContainer(
        state = RateDetailsState(
            title = R.string.RATE_TYPE,
            isBookingCTAVisible = true,
            isLoading = true,
        ),
    )
}

@MrtPreview
@Composable
private fun RateDetailsScreenBookingRateListDataPreview() {
    RateDetailsScreenPreviewContainer(state = bookingRateListDataState())
}

@MrtPreview
@Composable
private fun RateDetailsScreenBookingRateListNoSecondaryDataPreview() {
    RateDetailsScreenPreviewContainer(state = bookingRateListNoSecondaryDataState())
}

@MrtPreview
@Composable
private fun RateDetailsScreenBookingTermsLoadingPreview() {
    RateDetailsScreenPreviewContainer(
        state = RateDetailsState(
            title = R.string.TERMS_AND_CONDITIONS_TITLE,
            isBookingCTAVisible = false,
            isLoading = true,
        ),
    )
}

@MrtPreview
@Composable
private fun RateDetailsScreenBookingTermsDataPreview() {
    RateDetailsScreenPreviewContainer(state = bookingTermsOnlyDataState())
}

@MrtPreview
@Composable
private fun RateDetailsScreenBookingRateDetailsReadOnlyLoadingPreview() {
    RateDetailsScreenPreviewContainer(
        state = RateDetailsState(
            title = R.string.RATE_TYPE,
            isBookingCTAVisible = false,
            isLoading = true,
        ),
    )
}

@MrtPreview
@Composable
private fun RateDetailsScreenBookingRateDetailsReadOnlyDataPreview() {
    RateDetailsScreenPreviewContainer(state = bookingRateDetailsReadOnlyDataState())
}

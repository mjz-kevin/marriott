package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationDependencyProvider
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntentLambda
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.launch

/**
 * Used to display Rate Details section for the selected room and rate on Review Reservation.
 * When this section is clicked, opens a sub-screen with more information.
 */
class ReviewReservationRateDetailsItem(
    private val dependencies: ReviewReservationDependencyProvider,
) : ReviewReservationContentBaseItem<ReviewReservationRateDetailsState>(),
    ReviewReservationDependencyProvider by dependencies {

    @Composable
    override fun ContentWithLifecycle(processIntent: ReviewReservationIntentLambda) {
        ReviewReservationRateDetailsContent(
            viewState = viewState,
            onRateDetailsClicked = ::onRateDetailsClicked,
        )
    }

    override fun onItemCreated() {
        lifecycleScope?.launch {
            bookingRepository.booking().distinctUntilChangedBy {
                it.roomRate.selectedRate?.productRates
            }.collect {
                updateRatesInfo(it)
                setInitialized(true)
            }
        }
    }

    override fun buildInitialState() = ReviewReservationRateDetailsState()

    fun onRateDetailsClicked() {
        dispatchEvent(ReviewReservationEvents.NavigateToRateDetails)
    }

    private fun updateRatesInfo(booking: BookingModel) {
        booking.roomRate.selectedRate?.productRates?.firstOrNull()?.let {
            updateState {
                copy(
                    rateName = it.rateName,
                    rateDescription = it.rateDescription,
                )
            }
        }
        logInfo(
            methodName = "updateRatesInfo",
            message = "Room and Rate Info Updated",
            booking = booking,
        )
    }
}

@Composable
internal fun ReviewReservationRateDetailsContent(
    viewState: ReviewReservationRateDetailsState,
    onRateDetailsClicked: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
            thickness = generalDimens.border_width_thin,
            color = colors.divider,
        )

        ListLink(
            modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
            type = ListLink.Type.LARGE,
            overline = stringResource(R.string.RATE_TYPE),
            header1 = viewState.rateName,
            body = viewState.rateDescription,
            autosizeText = false,
            horizontalDivider = true,
            onClick = onRateDetailsClicked,
        )
    }
}

data class ReviewReservationRateDetailsState(
    val rateName: String? = null,
    val rateDescription: String? = null,
)

@MrtPreview
@Composable
private fun ReviewReservationRateDetailsContentPreview() {
    BonvoyTheme {
        ReviewReservationRateDetailsContent(
            viewState = ReviewReservationRateDetailsState(
                rateName = "Discover PHILLY",
                rateDescription = "Off-site parking, fee: 35 USD daily",
            ),
            onRateDetailsClicked = {},
        )
    }
}

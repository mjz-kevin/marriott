package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_PROPERTY_MESSAGES
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreenTimer.TRANSACTION_REVIEW_RES_TIMER
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationDependencyProvider
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntentLambda
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Used to display any hotel messages on ReviewReservation.
 * For example, this could be more information on the fees or taxes,
 * housekeeping services, or renovation alerts.
 */
class ReviewReservationHotelMessagesItem(
    private val dependencies: ReviewReservationDependencyProvider,
) : ReviewReservationContentBaseItem<ReviewReservationHotelMessagesState>(),
    ReviewReservationDependencyProvider by dependencies {

    @Composable
    override fun ContentWithLifecycle(processIntent: ReviewReservationIntentLambda) {
        ReviewReservationHotelMessagesContent(viewState = viewState)
    }

    override fun onItemCreated() {
        lifecycleScope?.launch {
            bookingRepository.booking().distinctUntilChangedBy {
                it.search.area.property?.propertyCode
            }.collectLatest {
                updateHotelMessages(booking = it)
                setInitialized(true)
            }
        }
    }

    override fun buildInitialState() = ReviewReservationHotelMessagesState()

    /**
     * Used to collect changes made to the booking model in regards to Hotel Messages and update state accordingly
     */
    private fun updateHotelMessages(booking: BookingModel) {
        lifecycleScope?.launch {
            booking.search.area.property?.propertyCode?.let { propCode ->
                val hotelMessages: String? = propertyRepository.getMessages(propCode)
                    .observeProperty()
                    .addTransactionTimerProperty(
                        TRANSACTION_REVIEW_RES_TIMER,
                        PROPERTY_TIMER_PROPERTY_MESSAGES
                    )
                    .filterTerminalValues()
                    .first()
                    .value()
                    ?.getAlertMessages()

                updateState { copy(hotelMessages = hotelMessages) }

                logInfo("updateHotelMessages", "Hotel Messages Updated", booking)
            }
        }
    }
}

@Composable
internal fun ReviewReservationHotelMessagesContent(
    viewState: ReviewReservationHotelMessagesState,
) {
    viewState.hotelMessages?.let { hotelMessages ->
        ListLink(
            modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
            header1 = stringResource(R.string.HOTEL_MESSAGES),
            body = hotelMessages,
            autosizeText = false,
            innerPadding = PaddingValues(
                top = 6.dp,
                bottom = generalDimens.space_demi_xlarge,
            ),
        )
    }
}

data class ReviewReservationHotelMessagesState(
    val hotelMessages: String? = null,
)

@MrtPreview
@Composable
private fun ReviewReservationHotelMessagesContentPreview() {
    BonvoyTheme {
        ReviewReservationHotelMessagesContent(
            viewState = ReviewReservationHotelMessagesState(
                hotelMessages = "test test test test test test test test test test test test test test test test test test test test test test ",
            )
        )
    }
}

package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_PROPERTY_INFO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreenTimer.TRANSACTION_REVIEW_RES_TIMER
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationDependencyProvider
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntentLambda
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Used to display the property information (hotel name and picture) on Review Reservation.
 */
class ReviewReservationPropertyInfoItem(
    private val dependencies: ReviewReservationDependencyProvider,
) : ReviewReservationContentBaseItem<ReviewReservationPropertyInfoState>(),
    ReviewReservationDependencyProvider by dependencies {

    @Composable
    override fun ContentWithLifecycle(processIntent: ReviewReservationIntentLambda) {
        ReviewReservationPropertyInfoContent(viewState = viewState)
    }

    override fun onItemCreated() {
        lifecycleScope?.launch {
            bookingRepository.booking().distinctUntilChangedBy {
                it.search.area.property
            }.collect {
                updatePropertyInfo(it)
                setInitialized(true)
            }
        }
    }

    override fun buildInitialState() = ReviewReservationPropertyInfoState()

    private suspend fun updatePropertyInfo(booking: BookingModel) =
        booking.search.area.property?.propertyCode?.let { propertyCode ->
            val loadingState = propertyRepository.getPropertyInformation(propertyCode)
                .observeProperty()
                .addTransactionTimerProperty(TRANSACTION_REVIEW_RES_TIMER, PROPERTY_TIMER_PROPERTY_INFO)
                .filterTerminalValues()
                .first()

            loadingState.value()?.let {
                updateState {
                    copy(
                        hotelImageUrl = it.getPrimaryImage()?.imageUrl,
                        hotelName = it.getLocalizedPropertyName(),
                    )
                }
                logInfo(
                    methodName = "updatePropertyInfo",
                    message = "Property Info Updated",
                    booking = booking,
                )
            } ?: run {
                logContentErrorApiError(
                    methodName = "updatePropertyInfo",
                    message = "Property Information failed to load",
                    apiError = loadingState.getApiError(),
                )
                dispatchEvent(
                    ReviewReservationEvents.DisplayErrorMessage(
                        errorMsg = contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE),
                        navigateBack = true,
                    )
                )
            }
        } ?: run {
            logContentErrorApiError("updatePropertyInfo", "Missing Property ID from Booking Model")
            dispatchEvent(
                ReviewReservationEvents.DisplayErrorMessage(
                    errorMsg = contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE),
                    navigateBack = true,
                )
            )
        }
}

@Composable
internal fun ReviewReservationPropertyInfoContent(
    viewState: ReviewReservationPropertyInfoState,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge)
            .padding(top = generalDimens.space_demi_xlarge),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        viewState.hotelImageUrl?.let { imageUrl ->
            DynamicImage(
                url = imageUrl,
                contentDescription = viewState.hotelName,
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(generalDimens.border_radius_card_sm)),
                loadingDrawable = R.drawable.ic_gray_loading,
                errorDrawable = R.drawable.default_image_blank_10,
                contentScale = ContentScale.Crop,
            )
        }

        viewState.hotelName?.let { hotelName ->
            Text(
                text = hotelName,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
                maxLines = 2,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = generalDimens.space_large, end = generalDimens.space_xlarge),
            )
        }
    }
}

data class ReviewReservationPropertyInfoState(
    val hotelImageUrl: String? = null,
    val hotelName: String? = null,
)

@MrtPreview
@Composable
private fun ReviewReservationPropertyInfoContentPreview() {
    BonvoyTheme {
        ReviewReservationPropertyInfoContent(
            viewState = ReviewReservationPropertyInfoState(
                hotelName = "Ritz-Carlton Philadelphia",
            ),
        )
    }
}

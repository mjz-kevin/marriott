package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreen.PROPERTY_TIMER_GUESTS_INFO_CONTENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreenTimer.TRANSACTION_REVIEW_RES_TIMER
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.repositories.guest.TemporaryGuestInfo
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.GuestInfo
import com.marriott.mrt.v10.core.util.GuestInfoUtils
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.core.util.toTemporaryGuestInfo
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationDependencyProvider
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntentLambda
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewOrder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Used to display the guest contact information on that will be associated with the booking.
 *
 * If the user is signed in then will try to pull from their profile data.
 * If any of the required info is missing from the user's profile, this view will display an error
 * directing the user to enter the missing info on Guest Info before proceeding with the reservation.
 */
class ReviewReservationGuestInfoItem(
    private val dependencies: ReviewReservationDependencyProvider,
) : ReviewReservationContentBaseItem<ReviewReservationGuestInfoState>(),
    ReviewReservationDependencyProvider by dependencies {

    @Composable
    override fun ContentWithLifecycle(processIntent: ReviewReservationIntentLambda) {
        ReviewReservationGuestInfoContent(
            viewState = viewState,
            onGuestInfoClicked = ::onGuestInfoClicked,
        )
    }

    override fun onItemCreated() {
        lifecycleScope?.launch {
            combine(
                authManager.customerIdFlow,
                bookingRepository.booking()
                    .distinctUntilChangedBy { it.reservation.temporaryGuestInfo }
            ) { _, booking ->
                booking
            }.collectLatest {
                updateGuestInfo(it)
                setInitialized(true)
            }
        }
    }

    override fun buildInitialState() = ReviewReservationGuestInfoState()

    /**
     * Navigate to Guest Info screen for user to enter their contact information
     * to be associated with the reservation.
     */
    fun onGuestInfoClicked() {
        analytics.trackGuestInfoClick()
        dispatchEvent(ReviewReservationEvents.NavigateToGuestInfo)
    }

    /**
     * Returns whether or not the existing guest info (either temporary or defaulting
     * back to the signed in user's information) is valid.
     */
    fun isGuestInfoInvalid(): Boolean = viewState.guestInfo == null

    /**
     * Scroll to the error displayed on guest info section.
     * Also makes an ADA announcement by focusing on error message.
     */
    fun scrollToGuestInfoError() {
        dispatchEvent(
            ReviewReservationEvents.NavigateToError(
                ReviewReservationViewOrder.POSITION_GUEST_INFO,
                R.id.item_review_reservation_guest_info
            )
        )
    }

    private suspend fun updateGuestInfo(booking: BookingModel) {
        val guestInfoString = when {
            booking.reservation.temporaryGuestInfo != null -> {
                booking.reservation.temporaryGuestInfo.toFormattedGuestInfoString()
            }

            authManager.customerId != null -> {
                userRepository.userInfo.observeUser()
                    .addTransactionTimerProperty(
                        TRANSACTION_REVIEW_RES_TIMER,
                        PROPERTY_TIMER_GUESTS_INFO_CONTENT
                    )
                    .filterTerminalValues().first().value()
                    .toFormattedGuestInfoString()
            }

            else -> null
        }

        updateState {
            copy(
                isModifyingReservation = booking.reservation.isExistingReservation(),
                guestInfo = guestInfoString?.orNull(),
            )
        }

        if (guestInfoString != null) {
            logInfo("updateGuestInfo", "Guest Info Updated", booking)
        }
    }

    private fun TemporaryGuestInfo?.toFormattedGuestInfoString(): String? = this?.let {
        if (it.isGuestInfoIncomplete()) {
            return null
        }

        val guestInfoModel = GuestInfo(
            firstName = firstName,
            lastName = lastName,
            addressLine1 = addressLine1,
            addressLine2 = addressLine2,
            city = city,
            stateProvince = stateProvince,
            postalCode = postalCode,
            countryCode = countryCode,
            emailAddress = alternateEmailAddress?.orNull() ?: emailAddress
        )

        GuestInfoUtils.formatGuestInfo(guestInfoModel)
    }

    private fun UserInfoModel?.toFormattedGuestInfoString(): String? =
        this?.toTemporaryGuestInfo()
            ?.toFormattedGuestInfoString()
}

@Composable
internal fun ReviewReservationGuestInfoContent(
    viewState: ReviewReservationGuestInfoState,
    onGuestInfoClicked: () -> Unit,
) {
    val isClickable = !viewState.isModifyingReservation
    val showError = viewState.guestInfo == null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isClickable) {
                    Modifier
                        .semantics { role = Role.Button }
                        .clickable(onClick = onGuestInfoClicked)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = generalDimens.space_xlarge)
            .padding(top = generalDimens.space_demi_xlarge),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.RESERVATION_REVIEW_GUEST_INFO_HEADER_TITLE),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = generalDimens.space_medium),
            )

            if (isClickable) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_right_10),
                    contentDescription = null,
                    tint = colors.iconDefault,
                    modifier = Modifier.padding(end = generalDimens.space_medium),
                )
            }
        }

        if (showError) {
            Text(
                text = stringResource(R.string.REVIEW_RESERVATION_GUEST_INFO_ERROR_TEXT),
                type = Text.Type.ERROR,
                textSize = Text.Size.SMALL,
                modifier = Modifier
                    .padding(top = generalDimens.space_medium)
                    .padding(end = generalDimens.space_medium),
            )
        }

        viewState.guestInfo?.let { guestInfo ->
            Text(
                text = guestInfo,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                modifier = Modifier.padding(top = generalDimens.space_small),
            )
        }

        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_demi_xlarge),
            thickness = generalDimens.border_width_thin,
            color = colors.divider,
        )
    }
}

data class ReviewReservationGuestInfoState(
    val isModifyingReservation: Boolean = false,
    val guestInfo: String? = null
)

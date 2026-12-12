package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model

import androidx.annotation.IdRes
import androidx.annotation.StringRes
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardModel
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.PaymentCard
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.room_preferences.RoomPreferenceUiItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.summary_of_charges.SummaryOfChargesUiItem

/**
 * To handle the events related to between ReviewReservationFragment and ReviewReservationViewModel
 */
sealed class ReviewReservationEvents {
    data object NavigateBack : ReviewReservationEvents()
    data object NavigateToModifyRoomsAndRatesDialog : ReviewReservationEvents()
    data object NavigateToRateDetails : ReviewReservationEvents()
    data object NavigateToPreferredCurrencyDialog : ReviewReservationEvents()
    data object NavigateToSelectPaymentInformation : ReviewReservationEvents()
    data object NavigateToAddPaymentInformation : ReviewReservationEvents()
    data object NavigateToGuestInfo : ReviewReservationEvents()
    data object NavigateToRoomPreferences : ReviewReservationEvents()
    data object NavigateToTermsAndConditions : ReviewReservationEvents()
    data object NavigateToCancelChangesDialog : ReviewReservationEvents()
    data object NavigateToCustomizeYourStay : ReviewReservationEvents()

    data object NavigateToPurchasePoints : ReviewReservationEvents()
    data object DisplayCoBrandCardAddedMessage : ReviewReservationEvents()
    data class NavigateToModifyDateRangeConfirmationDialog(
        val isMGPSearchModalsEnabled: Boolean
    ) : ReviewReservationEvents()

    data class NavigateToModifyRoomsAndGuestConfirmationDialog(
        val isMGPSearchModalsEnabled: Boolean
    ) : ReviewReservationEvents()

    data class NavigateToError(val index: Int, @IdRes val viewId: Int) : ReviewReservationEvents()
    data class ScrollToViewPosition(val index: Int) : ReviewReservationEvents()
    data class NavigateToWebView(val url: String) : ReviewReservationEvents()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : ReviewReservationEvents()
    data class DisplayErrorMessage(val errorMsg: String, val navigateBack: Boolean = false) :
        ReviewReservationEvents()

    data class DisplayQRVErrorMessage(
        val errorMsg: String,
        val navigateBack: Boolean = false,
        val showUserDismiss: Boolean = true,
    ) : ReviewReservationEvents()

    data class DisplayNotificationMessage(@StringRes val message: Int) : ReviewReservationEvents()
    data class DisplayInsufficientPointsMessage(
        @StringRes val bodyMessageResId: Int,
        @StringRes val positiveButtonResId: Int,
        val positiveAction: () -> Unit
    ) : ReviewReservationEvents()

    data class NavigateToFreeNightAwardsInfo(val eligibleFNAs: List<FreeNightAwardModel>) :
        ReviewReservationEvents()

    data class NavigateToEligibleAwards(
        val eligibleFNAs: List<FreeNightAwardModel>,
        val cartId: String
    ) : ReviewReservationEvents()

    data class NavigateToPetPolicyInfo(val propertyId: String) : ReviewReservationEvents()

    data class NavigateToReservationDetails(
        val confirmationNumber: String,
        val showNewReservationDetailsUi: Boolean
    ) : ReviewReservationEvents()

    data class NavigateToInstantCreditCardOffer(val cartId: String, val url: String) :
        ReviewReservationEvents()

    data class NavigateToReservationConfirmation(
        val usedPoints: Boolean,
        val paymentCard: PaymentCard,
        val isModifyBooking: Boolean,
        val summaryTiles: List<SummaryOfChargesUiItem>,
        val preferenceTiles: List<RoomPreferenceUiItem>,
        @param:StringRes val preferenceHeading: Int?
    ) : ReviewReservationEvents()

    data class ShowErrorEvent(val errorMessage: String?) : ReviewReservationEvents()
}

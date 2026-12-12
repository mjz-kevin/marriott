package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model

import com.marriott.mrt.v10.core.persistence.models.booking.OrderAddedToProfile
import com.marriott.mrt.v10.core.persistence.models.join.PrefillJoinUserInfo
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode

/**
 * To handle the events related to between ReservationConfirmationFragment and ReservationConfirmationViewModel.
 */
sealed class ReservationConfirmationEvents {
    object NavigateBack : ReservationConfirmationEvents()
    object NavigateToRateDetails : ReservationConfirmationEvents()
    object DisplayNUACancelSuccess : ReservationConfirmationEvents()
    object NavigateToPreferredCurrencyDialog : ReservationConfirmationEvents()
    object NavigateToReviewReservation : ReservationConfirmationEvents()
    object NavigateToOneClickJoinPage : ReservationConfirmationEvents()
    data class NavigateToMemberPrompt(
            val prefillJoinUserInfo: PrefillJoinUserInfo? = null
    ) : ReservationConfirmationEvents()
    data class DisplayErrorMessage(val errorMessage: String) : ReservationConfirmationEvents()
    data class NavigateToTrips(
            val orderAdded: OrderAddedToProfile = OrderAddedToProfile.NONE
    ) : ReservationConfirmationEvents()

    data class NavigateToReservationDetails(val confirmationNumber: String) : ReservationConfirmationEvents()

    @Deprecated("Cleanup when MRTNewReservationDetailsFeature is removed.")
    data class NavigateToLegacyReservationDetails(val confirmationNumber: String) : ReservationConfirmationEvents()
    data class NavigateToWebView(val url: String) : ReservationConfirmationEvents()
    data class NavigateToCoBrandWebView(val url: String) : ReservationConfirmationEvents()
    data class NavigateToShareReservation(
            val shareText: String,
            val emailSubject: String,
            val analyticsPageName: String
    ) : ReservationConfirmationEvents()

    data class AddToCalendar(
            val title: String,
            val description: String,
            val location: String,
            val startMillis: Long,
            val endMillis: Long
    ) : ReservationConfirmationEvents()

    data class NavigateToNUARequest(
            val confirmationNumber: String,
            val isEdit: Boolean = false
    ) : ReservationConfirmationEvents()

    data class NavigateToNUAModify(val brandCode: String?) : ReservationConfirmationEvents()
    data class DisplayFullScreenLoader(val isVisible: Boolean) : ReservationConfirmationEvents()
    data class NavigateToCheckIn(
            val tripId: String,
            val pageName: String,
            val isRedesignEnabled: Boolean,
    ) : ReservationConfirmationEvents()
    data class NavigateToCreateWishList(
            val propertyId: String,
            val wishListMode: WishListMode
    ) : ReservationConfirmationEvents()

    data class DisplayConfirmationMessage(
            val defaultWishList: String,
            val propertyId: String,
            val primaryImageUrl: String
    ) : ReservationConfirmationEvents()

    data class NavigateToSearchOptions(val isMGPYourSearchEnabled: Boolean) : ReservationConfirmationEvents()

    data class NavigateToPhotoFragment(
            val roomType: String,
            val imageURL: String,
            val propertyCode: String,
            val propertyName: String?
    ) : ReservationConfirmationEvents()

    data class NavigateToRoomDetails(val propertyCode: String, val roomType: String) : ReservationConfirmationEvents()
}

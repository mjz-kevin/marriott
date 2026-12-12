package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.annotation.StyleRes
import com.marriott.mrt.v10.features.trips.common.CoachMessage

/**
 * To handle the events related to between GuestExperienceFragment and GuestExperienceViewModel.
 */
sealed class GuestExperienceEvents {
    data object OnUpdate : GuestExperienceEvents()
    data object LoadUpgradeOptionsWithViewScope : GuestExperienceEvents()
    data class DisplayModifyBookingConfirmationDialog(val message: String) : GuestExperienceEvents()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : GuestExperienceEvents()
    data class DisplayMobileKeyDownloadError(val phoneNumber: String) : GuestExperienceEvents()
    data class DisplayCoachMarks(val coachMessages: List<CoachMessage>) : GuestExperienceEvents()
    data class DisplayToast(val message: String, val isError: Boolean = false) :
        GuestExperienceEvents()
    data class DisplayWishlistConfirmationMessage(
            val defaultWishList: String,
            val propertyId: String
    ) : GuestExperienceEvents()

    data class ShowMobileKeyAccessPrompts(
            val brandCode: String? = null,
            val analyticsPageName: String
    ) : GuestExperienceEvents()

    data class ShowInStaySurvey(
            val surveyId: String
    ) : GuestExperienceEvents()

    data class ShowRideShareBottomSheet(
            val latitude: String,
            val longitude: String,
            val address: String
    ) : GuestExperienceEvents()

    data class AddToCalendar(
            val title: String,
            val description: String? = null,
            val location: String,
            val startMillis: Long,
            val endMillis: Long
    ) : GuestExperienceEvents()

    data class ShowActionDialog(
            @DrawableRes val icon: Int? = null,
            @DrawableRes val image: Int? = null,
            @StyleRes val titleStyle: Int? = null,
            @StringRes val title: Int,
            @StringRes val subtitle: Int,
            @StringRes val button: Int,
            val brandCode: String
    ) : GuestExperienceEvents()

    /**
     * To handle navigation events from GuestExperienceFragment and GuestExperienceViewModel
     */
    sealed class GuestExperienceNavEvents : GuestExperienceEvents() {
        data object NavigateBack : GuestExperienceNavEvents()
        data object NavigateToMobileKeyTermsAndConditions : GuestExperienceNavEvents()
        data class NavigateToSpa(val tripId: String) : GuestExperienceNavEvents()
        data class NavigateToFitness(val tripId: String) : GuestExperienceNavEvents()
        data class NavigateToTransit(val tripId: String) : GuestExperienceNavEvents()
        data class NavigateToTripUpdates(val tripId: String) : GuestExperienceNavEvents()
        data class NavigateToCheckOut(val tripId: String) : GuestExperienceNavEvents()
        data class NavigateToChatMessage(val tripId: String) : GuestExperienceNavEvents()
        data class NavigateToRequestServices(val tripId: String) : GuestExperienceNavEvents()
        data class NavigateToAttractions(val tripId: String) : GuestExperienceNavEvents()
        data class NavigateToNUARequest(val tripId: String) : GuestExperienceNavEvents()
        data class NavigateToReservationDetails(val tripId: String) : GuestExperienceNavEvents()
        data class NavigateToModifyBooking(val tripId: String) : GuestExperienceNavEvents()
        data class NavigateToShuttleTracker(val url: String) : GuestExperienceNavEvents()
        data class NavigateToCoBrandWebView(val url: String) : GuestExperienceNavEvents()
        data class NavigateToDialer(val phoneNumber: String) : GuestExperienceNavEvents()
        data class NavigateToCreateWishlist(val propertyCode: String) : GuestExperienceNavEvents()
        data class NavigateToHotelDetails(val propertyCode: String) : GuestExperienceNavEvents()
        data class NavigateToWeb(val url: String, val title: String? = null) :
            GuestExperienceNavEvents()

        data class NavigateToSonderPreArrivalBottomSheet(val confirmationNumber: String) :
            GuestExperienceNavEvents()

        @Deprecated("Cleanup when MRTNewReservationDetailsFeature is removed.")
        data class NavigateToLegacyReservationDetails(val tripId: String) :
            GuestExperienceNavEvents()

        data class NavigateToRoomUpgrade(val tripId: String, val propertyCode: String) :
            GuestExperienceNavEvents()

        data class NavigateToMobileDining(val url: String, val token: String) :
            GuestExperienceNavEvents()

        data class NavigateToCustomizeYourStay(
                val tripId: String,
                val propertyCode: String,
                val brandCode: String
        ) : GuestExperienceNavEvents()

        data class NavigateToCheckIn(
                val tripId: String,
                val pageName: String,
                val isRedesignEnabled: Boolean
        ) : GuestExperienceNavEvents()

        data class NavigateToHotelDining(
                val propertyCode: String,
                val originPageName: String?
        ) : GuestExperienceNavEvents()

        data class NavigateToSharePromotion(
                val text: String,
                val pageName: String
        ) : GuestExperienceNavEvents()

        data class NavigateToMobileKey(
                val tripId: String,
                val shouldTriggerUnlock: Boolean = false
        ) : GuestExperienceNavEvents()

        data class NavigateToShare(
                val shareReservationData: String,
                val pageName: String,
                val emailSubject: String
        ) : GuestExperienceNavEvents()

        data class NavigateToDiningDetails(
                val propertyCode: String,
                val diningId: String,
                val originPageName: String?
        ) : GuestExperienceNavEvents()

        data class NavigateToMap(
                val lat: Double,
                val long: Double,
                val name: String,
                val address: String,
                val countryCode: String
        ) : GuestExperienceNavEvents()
    }
}

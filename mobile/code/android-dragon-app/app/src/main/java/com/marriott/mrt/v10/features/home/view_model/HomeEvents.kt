package com.marriott.mrt.v10.features.home.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.v10.core.location.Location

/**
 * To handle the events related to between HomeFragment and HomeViewModel
 */
sealed class HomeEvents {
    data object NavigateToAccountHub : HomeEvents()
    data class NavigateToLocationInputScreen(
            val isMGPLocationSearchRedesignEnabled: Boolean
    ) : HomeEvents()
    data class LocationResult(val location: Location): HomeEvents()
    data class ShowLocationRationaleDialog(
            val titleRes: Int,
            val contentRes: Int,
            val buttonRes: Int
    ) : HomeEvents()
    data object RequestLocationPermission: HomeEvents()
    data object NavigateToSearchResults: HomeEvents()
    data object NavigateToRoomsAndGuestsInput: HomeEvents()
    data object NavigateToSpecialRatesInputScreen: HomeEvents()
    data class DisplayMessage(@StringRes val msgResId: Int) : HomeEvents()
    data class DisplayErrorMessage(val message: String) : HomeEvents()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : HomeEvents()
    data class NavigateToHotelDetails(val propertyCode: String) : HomeEvents()
    data class NavigateToEventDetails(val eventId: String, val eventType: String) : HomeEvents()
    data class NavigateToOfferDetails(val offerId: String, val pageName: String) : HomeEvents()
    data class NavigateToPromotionDetail(val promotionId: String) : HomeEvents()
    data class NavigateToWeb(val url: String = "", val title: String = "") : HomeEvents()
    data class NavigateToCoBrandWeb(val url: String) : HomeEvents()
    data class NavigateToCheckIn(
            val confirmationId: String,
            val pageName: String,
            val isRedesignEnabled: Boolean,
    ) : HomeEvents()
    data class NavigateToCheckOut(val confirmationId: String) : HomeEvents()
    data class NavigateToMobileKey(val confirmationId: String) : HomeEvents()
    data object NavigateToMobileKeyDebug: HomeEvents()
    data class StartMapNavigation(
            val lat: Double,
            val long: Double,
            val name: String,
            val address: String,
            val countryCode: String
    ) : HomeEvents()

    data class NavigateToShare(val text: String, val analyticsPageName: String) : HomeEvents()
    data class DismissFullScreenLoader(val errorMessage: Int? = null) : HomeEvents()
    data object LoadDefaultHeroContent: HomeEvents()
    data object NavigateToDialogCalendar : HomeEvents()
}

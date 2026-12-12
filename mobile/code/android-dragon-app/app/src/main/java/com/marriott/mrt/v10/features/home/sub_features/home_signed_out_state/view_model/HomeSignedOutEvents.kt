package com.marriott.mrt.v10.features.home.sub_features.home_signed_out_state.view_model

import com.marriott.mrt.v10.core.location.Location

sealed class HomeSignedOutEvents {

    object NavigateToSignIn : HomeSignedOutEvents()
    object NavigateToJoinNow : HomeSignedOutEvents()
    data class NavigateToLocationInputScreen(
        val isMGPLocationSearchRedesignEnabled: Boolean,
        val isSearchBarAnimationEnabled: Boolean
    ) : HomeSignedOutEvents()

    data class DisplayErrorMessage(val message: String) : HomeSignedOutEvents()
    object NavigateToSpecialRatesInputScreen : HomeSignedOutEvents()
    object NavigateToRoomsAndGuestsInput : HomeSignedOutEvents()
    data class LocationResult(val location: Location) : HomeSignedOutEvents()
    data class ShowLocationRationaleDialog(
        val titleRes: Int,
        val contentRes: Int,
        val buttonRes: Int
    ) : HomeSignedOutEvents()

    data object RequestLocationPermission : HomeSignedOutEvents()
    data object NavigateToSearchResults : HomeSignedOutEvents()
    data object NavigateToDialogCalendar : HomeSignedOutEvents()

    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : HomeSignedOutEvents()
    data class NavigateToOfferDetails(val offerId: String, val pageName: String) : HomeSignedOutEvents()
    data class NavigateToWeb(val url: String = "", val title: String = "") : HomeSignedOutEvents()
    data class NavigateToCoBrandWeb(val url: String) : HomeSignedOutEvents()

}

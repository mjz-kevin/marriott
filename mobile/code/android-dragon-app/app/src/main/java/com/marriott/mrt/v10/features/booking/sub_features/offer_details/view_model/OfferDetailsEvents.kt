package com.marriott.mrt.v10.features.booking.sub_features.offer_details.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.R

sealed class OfferDetailsEvents {
    data object NavigateBack : OfferDetailsEvents()
    data class NavigateToSearchLocation(val isMGPLocationSearchRedesignEnabled: Boolean) :
        OfferDetailsEvents()

    data object NavigateToFlexCalendar : OfferDetailsEvents()

    data object NavigateToRoomList : OfferDetailsEvents()
    data class NavigateToCalendar(
            val showOfferNudge: Boolean,
            val isMGPYourSearchEnabled: Boolean
    ) : OfferDetailsEvents()

    data class NavigateToTerms(val terms: String) : OfferDetailsEvents()
    data class DisplayErrorMessage(
            @StringRes val errorResId: Int = R.string.API_ERROR_API_IS_DOWN_MESSAGE
    ) : OfferDetailsEvents()

    data class OnShareClicked(val offerUrl: String?, val pageName: String) : OfferDetailsEvents()

    // This is a workaround until APP-35222 is fixed by platform
    data class NavigateBackThenDisplayErrorMessage(val errorMessage: String) : OfferDetailsEvents()
}

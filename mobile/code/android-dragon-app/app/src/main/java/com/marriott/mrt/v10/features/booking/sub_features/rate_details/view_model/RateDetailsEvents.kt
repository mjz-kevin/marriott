package com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelRoomRateRestrictedType

sealed class RateDetailsEvents {
    data object NavigateBack : RateDetailsEvents()
    data object NavigateToRoomListAndRefreshRates : RateDetailsEvents()
    data object DisplayErrorMessage : RateDetailsEvents()
    data object NavigateToReviewReservation : RateDetailsEvents()
    data object NavigateToCustomizeYourStay : RateDetailsEvents()
    data class NavigateToMemberRate(val isQrvMemberRate: Boolean = false) : RateDetailsEvents()
    data class NavigateToQrvRateVerification(val rateType: HotelRoomRateRestrictedType) : RateDetailsEvents()
    data class ShowSnackBarToWebView(
            val url: String,
            @StringRes val message: Int
    ) : RateDetailsEvents()
}

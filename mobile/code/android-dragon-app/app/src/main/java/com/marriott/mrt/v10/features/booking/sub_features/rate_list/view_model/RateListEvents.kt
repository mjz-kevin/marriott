package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelRoomRateRestrictedType

sealed class RateListEvents {
    data object NavigateBack : RateListEvents()
    data object NavigateToRoomListAndRefreshRates : RateListEvents()
    data object NavigateToRoomDetails : RateListEvents()
    data object NavigateToReviewReservation : RateListEvents()
    data object NavigateToFreeNightAwardsInfo : RateListEvents()
    data object NavigateToRateDetails : RateListEvents()
    data object NavigateToCustomizeYourStay : RateListEvents()
    data class NavigateToMemberRate(val isQrvMemberRate: Boolean = false) : RateListEvents()
    data class NavigateToQrvRateVerification(val rateType: HotelRoomRateRestrictedType) : RateListEvents()
    data class DisplayMessage(val message: String) : RateListEvents()
    data class DisplayErrorMessage(val errorMessage: String, val navigateBack: Boolean = false) : RateListEvents()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : RateListEvents()
    data class NavigateToPhotoFragment(val category: String?, val imageUrl: String) : RateListEvents()
    data class CompleteBookingInBrowser(val url: String) : RateListEvents()
    data class ShowSnackBarToWebView(val url: String, @StringRes val message: Int) : RateListEvents()
}

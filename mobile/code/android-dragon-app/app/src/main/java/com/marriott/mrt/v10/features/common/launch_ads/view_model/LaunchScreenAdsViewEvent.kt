package com.marriott.mrt.v10.features.common.launch_ads.view_model

sealed class LaunchScreenAdsViewEvent {
    data object NavigateBackToApp : LaunchScreenAdsViewEvent()
    data class NavigateToWeb(val destinationUrl: String) : LaunchScreenAdsViewEvent()
    data class NavigateToOfferDetails(val offerId: String, val pageName: String) : LaunchScreenAdsViewEvent()
}

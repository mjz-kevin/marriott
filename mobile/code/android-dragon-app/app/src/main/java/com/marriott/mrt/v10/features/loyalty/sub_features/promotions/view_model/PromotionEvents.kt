package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view_model


/**
 * To handle the events related to between PromotionLandingFragment and PromotionLandingViewModel.kt
 */
sealed class PromotionEvents {
    data class NavigateToNewPromotion(
            val promotionId: String,
            val registerNewPromotion: Boolean = false
    ) : PromotionEvents()

    data class NavigateToRegisteredPromotion(
            val promotionId: String,
            val isRegisteredClicked: Boolean
    ) : PromotionEvents()

    data class NavigateToPastPromotion(val promotionId: String) : PromotionEvents()
    data class NavigateToRegisteredNotInProgressPromotion(val promotionId: String) :
        PromotionEvents()

    data class SharePromotionDetails(
            val promotionTitle: String,
            val promotionId: String,
            val promotionImageUrl: String?,
            val isBypassInterruptEnabled: Boolean,
            val analyticsPageName: String
    ) : PromotionEvents()

    data class CopyOfferDetails(
            val destinationUrl: String?
    ) : PromotionEvents()

    data class NavigateToShare(val text: String, val analyticsPageName: String) : PromotionEvents()

    data class NavigateToOfferDetails(val offerId: String, val pageName: String) : PromotionEvents()

    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : PromotionEvents()

    data class NavigateToWeb(val url: String, val title: String = "") : PromotionEvents()

    data class NavigateToHotelDetails(val propertyCode: String) : PromotionEvents()
    data class NavigateToEventDetails(val eventId: String, val eventType: String) : PromotionEvents()

    data class NavigateToBookAStay(val isMGPLocationSearchRedesignEnabled: Boolean) :
        PromotionEvents()

    data class OnRegisterFailed(val message: String) : PromotionEvents()
    object OnBackClicked : PromotionEvents()
    object OnRegisterSuccess : PromotionEvents()
    object PromotionNotAvailableError :
        PromotionEvents() // Promotion not available event if the promotion id is no longer available which coming from deeplink
}

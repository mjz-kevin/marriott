package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model

sealed class RegisteredPromotionDetailEvents {
    object OnBackClicked : RegisteredPromotionDetailEvents()
    object OnRegisterSuccess : RegisteredPromotionDetailEvents()
    data class OnSharePromotions(
            val promotionTitle: String,
            val promotionId: String,
            val promotionImageUrl: String?,
            val isBypassInterruptEnabled: Boolean,
            val analyticsPageName: String
    ) : RegisteredPromotionDetailEvents()

    data class OnRegisterFailed(val message: String) : RegisteredPromotionDetailEvents()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : RegisteredPromotionDetailEvents()
}

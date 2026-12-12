package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model

sealed class NewPromotionDetailEvents {
    data class OnRegisterFailed(val message: String) : NewPromotionDetailEvents()
    data class OnSharePromotions(
            val promotionTitle: String,
            val promotionId: String,
            val promotionImageUrl: String?,
            val isBypassInterruptEnabled: Boolean,
            val analyticsPageName: String
    ) : NewPromotionDetailEvents()

    object OnBackClicked : NewPromotionDetailEvents()
    object OnRegisterSuccess : NewPromotionDetailEvents()
}

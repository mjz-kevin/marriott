package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model

sealed class RegisteredNotInProgressPromotionEvents {
    object OnBackClicked : RegisteredNotInProgressPromotionEvents()
    data class OnSharePromotions(
            val promotionTitle: String,
            val promotionId: String,
            val promotionImageUrl: String?,
            val isBypassInterruptEnabled: Boolean,
            val analyticsPageName: String
    ) : RegisteredNotInProgressPromotionEvents()
}

package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model

data class NewPromotionDetailState(
        val promotionDetailTitle: String? = null,
        val promotionDetailSubTitle: String? = null,
        val promotionDetailImageUrl: String? = null,
        val promotionDetailImageADA: String? = null,
        val promotionDetailBody: String? = null,
        val promotionDetailSubBody: String? = null,
        val isRegistered: Boolean = false,
        val promotionBaseUrl: String? = null
)

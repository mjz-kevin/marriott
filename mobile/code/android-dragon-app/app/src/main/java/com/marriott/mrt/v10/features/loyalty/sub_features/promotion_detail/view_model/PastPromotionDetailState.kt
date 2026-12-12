package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model

import androidx.annotation.StringRes

data class PastPromotionDetailState(
        val promotionDetailTitle: String? = "",
        val promotionDetailSubTitle: String? = "",
        val promotionDetailImageUrl: String? = "",
        val promotionDetailImageADA: String? = "",
        val promotionDetailBody: String? = "",
        val promotionDetailSubBody: String? = "",
        val promotionDetailEarnedPoints: String? = "",
        @StringRes val promotionDetailEarnedTitle: Int? = null,
)

package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model

import androidx.annotation.StringRes

data class RegisteredNotInProgressPromotionViewState(
        val promotionDetailTitle: String = "",
        val promotionDetailSubTitle: String = "",
        val promotionDetailImageUrl: String = "",
        val promotionDetailImageADA: String = "",
        val promotionDetailBody: String? = "",
        val promotionDetailSubBody: String? = "",
        val promotionDetailEarnedPoints: String? = null,
        val promotionDetailHurdleAchieved: String? = null,
        @StringRes val promotionDetailEarnedPointsTitle: Int? = null,
        val isGlobalPromotion: Boolean = false,
        val isTasteOfGoldPromotion: Boolean = false,
        val promotionBaseUrl: String? = null
)

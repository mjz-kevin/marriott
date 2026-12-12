package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model

import androidx.annotation.StringRes

data class RegisteredPromotionDetailState(
        val promotionDetailTitle: String? = "",
        val promotionDetailSubTitle: String? = "",
        val promotionDetailImageUrl: String? = "",
        val promotionDetailImageADA: String? = "",
        val promotionDetailBody: String? = "",
        val promotionDetailSubBody: String? = "",
        val promotionDetailEarnedPoints: String? = "",
        val promotionDetailHurdleAchieved: Int? = null,
        val promotionDetailHurdleAchievedString: String? = null,
        val rewardLevelType: String? = null,
        val promotionDetailMaxHurdle: Int? = null,
        val promotionNoOfStays: String? = "",
        @StringRes val promotionDetailEarnedPointsTitle: Int? = null,
        val promotionDetailIsProgressTracked: Boolean = false,
        val shouldDisplayPromotionDetailBody: Boolean = false,
        val isGlobalPromotion: Boolean = false,
        val promotionBaseUrl: String? = null
)

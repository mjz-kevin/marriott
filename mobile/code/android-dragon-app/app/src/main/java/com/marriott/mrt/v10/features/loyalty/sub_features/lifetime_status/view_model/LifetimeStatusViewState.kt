package com.marriott.mrt.v10.features.loyalty.sub_features.lifetime_status.view_model

data class LifetimeStatusViewState(
        val screenTitle: String = "",
        val nextTierText: String = "",
        val isNextTierTextVisible: Boolean = true,
        val yearsProgressText: Int? = null,
        val eliteLifetimeCode: String? = null,
        val nightsStayed: Int = 0,
        val totalNights: Int = 0,
        val currentLifeTimeYears: Int = 0,
        val totalYears: Int = 0,
        val silverGoldPlatinumYears: String = "0",
        val goldPlatinumYears: String = "0",
        val platinumYears: String = "0",
        val isYearsLimitTextViewVisible: Boolean = true,
        val isNightsLimitTextViewVisible: Boolean = true,
)

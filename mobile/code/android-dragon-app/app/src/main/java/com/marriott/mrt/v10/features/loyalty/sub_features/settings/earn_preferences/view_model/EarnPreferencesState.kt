package com.marriott.mrt.v10.features.loyalty.sub_features.settings.earn_preferences.view_model

data class EarnPreferencesState(
        val selectedAirline: String? = null,
        val freqFlyNumber: String? = null,
        val displayMilesEntryFields: Boolean = false,
        val milesAirlinesEmptyErrorMsg: String? = null,
        val milesFeqFlyEmptyErrorMsg: String? = null,
        val hpCurrencyLabel: String? = null,
        val miCurrencyLabel: String? = null,
        val isPointsCurrencySelected: Boolean = false,
        val isMilesCurrencySelected: Boolean = false,
        val isSaveButtonLoading: Boolean = false,
        val displaySkeletonLoader: Boolean = true,
        val airLineNameList: List<String>? = null,
)

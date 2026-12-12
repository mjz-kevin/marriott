package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.viewmodel

data class AmbassadorEliteChildrenState(
        val ambassadorEliteChildList: List<AmbassadorEliteChildrenItem> = emptyList(),
        val childAgeOptions: List<String> = emptyList(),
        val areAllInputsValid: Boolean = true,
        val isLoading: Boolean = true
)

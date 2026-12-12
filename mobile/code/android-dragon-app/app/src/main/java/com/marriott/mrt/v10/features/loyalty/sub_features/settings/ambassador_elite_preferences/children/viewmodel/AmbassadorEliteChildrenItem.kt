package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.viewmodel

data class AmbassadorEliteChildrenItem(
        val childNameHint: String,
        val childName: String,
        val childAgeHint: String,
        val selectedAge: Int = -1,
        val errorMessage: Int? = null,
        val enabled: Boolean = false
)

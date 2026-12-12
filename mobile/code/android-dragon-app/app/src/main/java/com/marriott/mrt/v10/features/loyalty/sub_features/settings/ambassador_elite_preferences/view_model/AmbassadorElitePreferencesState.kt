package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view_model

import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesItem

data class AmbassadorElitePreferencesState(
        val preferenceList: List<GPCPreferencesItem> = emptyList(),
        val showSkeletonLoader: Boolean = true
)

package com.marriott.mrt.v10.features.loyalty.account_hub.preferences.view_model

import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesItem

data class AccountHubPreferencesState(
    val preferenceItems: List<GPCPreferencesItem> = emptyList()
)

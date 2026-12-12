package com.marriott.mrt.v10.features.loyalty.account_hub.preferences.view_model

import android.view.View
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesItem

sealed class AccountHubPreferencesEvent {
    data class PreferencesTileClicked(
            val item: GPCPreferencesItem
    ) : AccountHubPreferencesEvent()

    data object OnBackClicked : AccountHubPreferencesEvent()
    data class NavigateToKrPreferences(val navigateTo: String, val labelResId: Int = View.NO_ID) :
        AccountHubPreferencesEvent()
}

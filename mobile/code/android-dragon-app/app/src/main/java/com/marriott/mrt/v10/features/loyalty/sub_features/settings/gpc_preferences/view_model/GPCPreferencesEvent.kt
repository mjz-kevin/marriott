package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model

sealed class GPCPreferencesEvent {
    data object BackEvent : GPCPreferencesEvent()
    data object NavigateToOptOutPersonalizationNudgeDialog : GPCPreferencesEvent()
    data class NavigateToSubScreen(val labelResId: Int) : GPCPreferencesEvent()
    data class ShowErrorEvent(val errorMessage: String?) : GPCPreferencesEvent()
}

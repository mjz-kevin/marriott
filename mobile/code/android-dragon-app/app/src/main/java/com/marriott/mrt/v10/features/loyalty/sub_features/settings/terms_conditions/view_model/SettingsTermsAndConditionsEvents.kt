package com.marriott.mrt.v10.features.loyalty.sub_features.settings.terms_conditions.view_model

sealed class SettingsTermsAndConditionsEvents {
    object NavigateBack : SettingsTermsAndConditionsEvents()
    data class NavigateToTermsAndConditions(val url: String) : SettingsTermsAndConditionsEvents()
}

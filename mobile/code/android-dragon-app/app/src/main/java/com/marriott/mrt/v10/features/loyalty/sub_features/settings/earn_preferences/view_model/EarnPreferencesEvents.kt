package com.marriott.mrt.v10.features.loyalty.sub_features.settings.earn_preferences.view_model

sealed class EarnPreferencesEvents {
    data object NavigateBack : EarnPreferencesEvents()
    data class ShowErrorEvent(val errorMessage: String?) : EarnPreferencesEvents()
    data class ShowSuccessEvent(val successMessage: String?) : EarnPreferencesEvents()

}

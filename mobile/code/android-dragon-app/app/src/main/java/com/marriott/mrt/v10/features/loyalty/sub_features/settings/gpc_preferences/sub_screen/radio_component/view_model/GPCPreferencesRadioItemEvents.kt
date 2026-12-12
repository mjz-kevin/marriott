package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.radio_component.view_model

sealed class GPCPreferencesRadioItemEvents {
    data object BackEvent : GPCPreferencesRadioItemEvents()
    data class SelectedRadioTileEvents(val radioTile: String) : GPCPreferencesRadioItemEvents()
    data class ShowErrorEvent(val errorMessage: String?) : GPCPreferencesRadioItemEvents()
    data class ShowSuccessEvent(val successMessage: String?) : GPCPreferencesRadioItemEvents()
}

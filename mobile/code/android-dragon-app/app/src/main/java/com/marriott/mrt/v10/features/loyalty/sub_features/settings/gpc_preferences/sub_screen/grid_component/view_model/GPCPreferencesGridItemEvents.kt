package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.grid_component.view_model

sealed class GPCPreferencesGridItemEvents {
    data object BackEvents : GPCPreferencesGridItemEvents()
    data class GridTileListEvents(val gridTileList: List<String> = emptyList()) : GPCPreferencesGridItemEvents()
    data class ShowErrorEvent(val errorMessage: String?) : GPCPreferencesGridItemEvents()
    data class ShowSuccessEvent(val successMessage: String?) : GPCPreferencesGridItemEvents()
}

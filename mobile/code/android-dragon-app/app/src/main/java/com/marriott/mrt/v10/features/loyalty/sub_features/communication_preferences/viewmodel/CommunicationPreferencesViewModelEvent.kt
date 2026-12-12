package com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel

sealed class CommunicationPreferencesViewModelEvent {
    data object NavigateBack : CommunicationPreferencesViewModelEvent()
    data object PreferencesSavedSuccessfully : CommunicationPreferencesViewModelEvent()
    data class DisplayError(val errorMsg: String) : CommunicationPreferencesViewModelEvent()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : CommunicationPreferencesViewModelEvent()
    data object RequestNotificationPermission : CommunicationPreferencesViewModelEvent()
}

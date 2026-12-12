package com.marriott.mrt.v10.features.loyalty.sub_features.kr_preference_consent.view_model

/**
 * To handle the events related to between sealed class Fragment and
 *sealed class ViewModel
 */
sealed class KrPreferenceConsentEvent {
    data object CloseEvent : KrPreferenceConsentEvent()
    data class ViewTermsEvent(val termsUrl: String) : KrPreferenceConsentEvent()
    data class ShowErrorEvent(val errorMessage: String?) : KrPreferenceConsentEvent()
    data object NavigateToCommunicationPreferencesEvent : KrPreferenceConsentEvent()
    data class NavigateToGPCPreferencesEvent(val labelResId: Int) : KrPreferenceConsentEvent()
    data object ScrollToTopEvent : KrPreferenceConsentEvent()
}

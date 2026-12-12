package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view_model

/**
 * [AmbassadorElitePreferencesEvent] sealed class is responsible to send
 * the multiple of events for respective functionality
 *
 */
sealed class AmbassadorElitePreferencesEvent {
    data object BackEvent : AmbassadorElitePreferencesEvent()
    data object NavigateToAmbassadorElitePersonalInfoPreferences : AmbassadorElitePreferencesEvent()
    data object NavigateToAmbassadorEliteAmbassadorServicesPreferences : AmbassadorElitePreferencesEvent()
    data object NavigateToAmbassadorEliteExperiencesPreferences : AmbassadorElitePreferencesEvent()
    data object NavigateToOptOutPersonalizationNudgeDialog : AmbassadorElitePreferencesEvent()
}

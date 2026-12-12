package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.ambassador_service.view_model

/**
 * [AmbassadorEliteServicePageEvent] sealed class is responsible to send
 * the multiple of events for respective functionality
 *
 */
sealed class AmbassadorEliteServicePageEvent {
    data object BackEvent : AmbassadorEliteServicePageEvent()
    data object ShowSuccessEvent : AmbassadorEliteServicePageEvent()
    data class ShowErrorEvent(val errorMessage: String) : AmbassadorEliteServicePageEvent()
}

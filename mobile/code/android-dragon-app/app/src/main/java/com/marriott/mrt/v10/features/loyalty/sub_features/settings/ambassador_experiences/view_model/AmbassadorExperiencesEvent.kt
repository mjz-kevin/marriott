package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_experiences.view_model

/**
 * To handle the events related to between AmbassadorExperiencesFragment and AmbassadorExperiencesViewModel
 */

sealed class AmbassadorExperiencesEvent {
    data object NavigateBackEvent : AmbassadorExperiencesEvent()
    data object ShowSuccessEvent : AmbassadorExperiencesEvent()
    data class ShowErrorEvent(val errorMessage: String) : AmbassadorExperiencesEvent()
    data object NavigateBackWhenNoPrefsSelectedEvent : AmbassadorExperiencesEvent()
}

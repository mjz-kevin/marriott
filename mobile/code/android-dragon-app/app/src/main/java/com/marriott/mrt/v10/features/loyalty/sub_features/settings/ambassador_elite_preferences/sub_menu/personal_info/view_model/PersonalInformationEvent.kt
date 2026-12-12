package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.personal_info.view_model

import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel

/**
 * Event class for Ambassador Personal Information Fragment
 */
sealed class PersonalInformationEvent {
    data object NavigateBackEvent : PersonalInformationEvent()
    data class NavigateToAmbassadorChildrenFragment(
            val ambassadorChildren: List<AmbassadorPersonalInfoModel.Children>?
    ) : PersonalInformationEvent()

    data class NavigateToAmbassadorPetsFragment(
            val ambassadorPets: List<AmbassadorPersonalInfoModel.Pet>?
    ) : PersonalInformationEvent()

    data object ShowSuccessEvent : PersonalInformationEvent()
    data class DisplayErrorEvent(val errorMessage: String) : PersonalInformationEvent()
}

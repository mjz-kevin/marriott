package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.viewmodel

import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel

/**
 * [AmbassadorElitePetsEvent] sealed class is responsible to send
 * the multiple of events for respective functionality
 *
 */
sealed class AmbassadorElitePetsEvent {
    data object NavigateBack : AmbassadorElitePetsEvent()
    data class ApiFailureEvent(val errorMessage: String) : AmbassadorElitePetsEvent()
    data class SavePetsEvent(val ambassadorPets: List<AmbassadorPersonalInfoModel.Pet>) :
        AmbassadorElitePetsEvent()
}

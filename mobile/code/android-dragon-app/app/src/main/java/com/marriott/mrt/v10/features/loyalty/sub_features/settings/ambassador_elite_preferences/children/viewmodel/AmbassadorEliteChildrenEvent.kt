package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.viewmodel

import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel

/**
 * [AmbassadorEliteChildrenEvent] sealed class is responsible to send
 * the multiple of events for respective functionality
 *
 */
sealed class AmbassadorEliteChildrenEvent {
    object NavigateBack : AmbassadorEliteChildrenEvent()
    data class ApiFailureEvent(val errorMessage: String) : AmbassadorEliteChildrenEvent()
    data class SavedChildrenEvent(
            val ambassadorChildren: List<AmbassadorPersonalInfoModel.Children>
    ) : AmbassadorEliteChildrenEvent()
}

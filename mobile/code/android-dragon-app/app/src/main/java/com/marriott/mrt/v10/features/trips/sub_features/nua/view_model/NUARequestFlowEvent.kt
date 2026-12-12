package com.marriott.mrt.v10.features.trips.sub_features.nua.view_model

import androidx.annotation.StringRes

sealed class NUARequestFlowEvent {
    object BackPressed : NUARequestFlowEvent()
    object NavigateNUAInfo : NUARequestFlowEvent()
    object Success : NUARequestFlowEvent()
    data class Error(@StringRes val message: Int) : NUARequestFlowEvent()
    data class NavigateToTripRoomDetails(val tripId: String) : NUARequestFlowEvent()
    data class NavigateToRoomDetails(val propertyCode: String, val roomTypeId: String) : NUARequestFlowEvent()
}

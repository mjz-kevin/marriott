package com.marriott.mrt.v10.features.booking.sub_features.room_details.view_model

sealed class RoomDetailsIntent {
    data object NavigateBack : RoomDetailsIntent()
    data class ToggleFeatureExpanded(val featureId: String) : RoomDetailsIntent()
}

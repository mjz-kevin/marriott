package com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.edit_room_preferences.view_model

sealed class EditSettingsRoomPreferencesEvents {
    data class NavigateBackWithAddOn(val labelResId: Int, val selectedAddOn: String?) :
            EditSettingsRoomPreferencesEvents()
}

package com.marriott.mrt.v10.features.booking.sub_features.room_sub_preferences.view_model.adapter_model

/**
 * This tile item is a row item that displays label and radio button within the Room Sub Preferences Screen.
 */
data class RoomSubPreferencesRadioTileItem(
        val addOnId: String?,
        val label: String,
        val selected: Boolean = false,
        val isEnabled: Boolean = true,
        val onTileSelected: () -> Unit
)
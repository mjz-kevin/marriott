package com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.utils

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class RoomSubPreferencesModel(
        val code: String,
        val label: String? = null,
        val description: String?,
        val categoryCode: String?
) : Parcelable

package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.room_preferences

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
sealed class RoomPreferenceUiItem : Parcelable {
    @Parcelize
    data class SubHeader(val text: String) : RoomPreferenceUiItem()

    @Parcelize
    data class Preference(
        val text: String,
        val subheading: String,
    ) : RoomPreferenceUiItem() {
        val contentDescription: String get() = "$text $subheading"
    }
}

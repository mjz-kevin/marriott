package com.marriott.mrt.v10.features.booking.sub_features.studio_res.view_model

import com.marriott.mrt.v10.features.booking.adapter_model.BookingFeatureBulletTileItem

/**
 * StudioRes State
 */
data class StudioResState(
        val headerText: Int,
        val bulletItems: List<BookingFeatureBulletTileItem> = emptyList(),
        val isChecked: Boolean
)

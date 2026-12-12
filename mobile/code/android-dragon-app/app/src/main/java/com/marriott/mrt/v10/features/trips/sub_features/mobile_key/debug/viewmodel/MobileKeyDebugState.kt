package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.debug.viewmodel

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem

/**
 * @property title the title for the dialog
 * @property tileItems the tiles to display in the dialog rv
 */
data class MobileKeyDebugState(
        @StringRes val title: Int,
        val tileItems: List<GenericItem> = listOf()
)

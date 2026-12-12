package com.marriott.mrt.v10.features.trips.sub_features.housekeeping

import androidx.annotation.StringRes
import com.marriott.mrt.R

data class HousekeepingState(
        @StringRes
        val housekeepingText: Int = R.string.PROPERTY_DETAILS_HOUSEKEEPING_DESCRIPTION_DAILY
)

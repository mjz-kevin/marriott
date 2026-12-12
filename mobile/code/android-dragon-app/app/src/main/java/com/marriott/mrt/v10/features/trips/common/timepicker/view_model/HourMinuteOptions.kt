package com.marriott.mrt.v10.features.trips.common.timepicker.view_model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * The hour and minute options available for time selection.
 *
 * @param hourOptions the available hour options.
 * @param minuteOptions the available minute options.
 */
@Parcelize
data class HourMinuteOptions(
        val hourOptions: List<String>,
        val minuteOptions: List<String>
) : Parcelable

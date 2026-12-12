package com.marriott.mrt.v10.features.trips.common.timepicker.view_model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Specifies the time options available for a given date.
 *
 * @param dateString the date as a string.
 * @param am the AM hour / minute options available.
 * @param pm the PM hour / minute options available.
 */
@Parcelize
data class DateTimeOptions(
        val dateString: String,
        val am: HourMinuteOptions,
        val pm: HourMinuteOptions
) : Parcelable {

    fun getOptionsByMode(mode: TimeMode) = if (mode == TimeMode.AM) {
        am
    } else {
        pm
    }
}

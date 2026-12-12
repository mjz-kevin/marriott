package com.marriott.mrt.v10.features.trips.common.timepicker.view_model

import java.util.Calendar

/**
 * Events used by [TimePickerViewModel].
 */
sealed class TimePickerEvents {
    object CancelEvent : TimePickerEvents()
    data class TimeSelectedEvent(
            val selectedDateTime: Calendar
    ) : TimePickerEvents()
}

package com.marriott.mrt.v10.features.trips.common.timepicker.view_model

/**
 * The view state used for [TimePickerViewModel].
 */
data class TimePickerState(
        val title: String = "",
        val formattedStartDate: String = "",
        val formattedNextDay: String? = null,
        val hourOptions: List<String> = emptyList(),
        val minuteOptions: List<String> = emptyList(),
        val mode: TimeMode = TimeMode.AM,
        val isWakeUpCallTimePicker: Boolean = false,
        val showSingleDatePicker: Boolean = false
)

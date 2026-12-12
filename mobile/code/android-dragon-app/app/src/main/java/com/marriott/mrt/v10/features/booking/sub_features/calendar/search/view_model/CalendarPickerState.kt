package com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.v10.core.util.DateUtils
import java.util.Calendar

data class CalendarPickerState(
    val dayOfWeekLabels: List<String> = emptyList<String>(),
    val selectedStartDate: Calendar? = null,
    val selectedEndDate: Calendar? = null,
    val scrollToPosition: Int? = null,
    val firstDisplayedDay: Calendar = DateUtils.getTodayCalendar(),
    val lastDisplayedDay: Calendar = DateUtils.getKDate(),
    val dateItems: List<GenericItem> = emptyList<GenericItem>(),
    val calendarReady: Boolean = false,
    val firstAvailableDay: Calendar = firstDisplayedDay,
    val lastAvailableDay: Calendar = lastDisplayedDay
)

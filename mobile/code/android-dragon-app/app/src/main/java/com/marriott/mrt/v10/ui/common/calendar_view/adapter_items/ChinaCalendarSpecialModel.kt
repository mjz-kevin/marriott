package com.marriott.mrt.v10.ui.common.calendar_view.adapter_items

import com.google.gson.annotations.SerializedName

/***
 * This class is used to store data for parsing holiday json
 */
data class CalendarHolidayModel(
        @SerializedName("calendarSpecialDays_cn")
        val chinaCalendarHolidayDays: List<CalendarHolidayYearModel>
)

data class CalendarHolidayYearModel(
        @SerializedName("year")
        val year: String,
        @SerializedName("holidays")
        val holidays: HashMap<String, CalendarHolidayDayModel>
)

data class CalendarHolidayDayModel(
        @SerializedName("isHoliday")
        val isHoliday: Boolean,
        @SerializedName("description")
        val description: String
)

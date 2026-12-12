package com.marriott.mrt.v10.ui.common.calendar_view
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.util.ResourceUtils
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarHolidayModel
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarHolidayYearModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Class used to get special calendar data from local json file
 */
object CalendarHolidayDateBuilder {

    /***
     * Load the local chinaCalendarSpecialDays json file
     */
    suspend fun build(): List<CalendarHolidayYearModel> =
            withContext(Dispatchers.IO) {
                val result = mutableListOf<CalendarHolidayYearModel>()
                ResourceUtils.readJsonResourceFile(
                        MainApplication.getInstance().applicationContext,
                        R.raw.calendar_special_days,
                        CalendarHolidayModel::class.java
                )?.let { model ->
                    result.addAll(model.chinaCalendarHolidayDays)
                }
                result
            }

}

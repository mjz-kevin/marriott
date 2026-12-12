package com.marriott.mrt.v10.ui.common.calendar_view.adapter_items

import com.marriott.components.generic_adapter.GenericItemActionCallback
import java.util.Calendar

interface CalendarDayItemSelectedActions : GenericItemActionCallback {
    /**
     * Callback to the Calendar's ViewModel for processing after a date is selected.
     * The ViewModel will do the work to indicate whether this is a start date or end date.
     */
    fun dateSelected(dateSelected: Calendar)
}

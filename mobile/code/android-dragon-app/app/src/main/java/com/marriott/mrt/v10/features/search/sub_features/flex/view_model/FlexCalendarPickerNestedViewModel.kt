package com.marriott.mrt.v10.features.search.sub_features.flex.view_model

import androidx.lifecycle.LiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottNestedViewModel
import com.marriott.mrt.core.vm.NestedVMProvider
import com.marriott.mrt.v10.core.util.DateIterator
import com.marriott.mrt.v10.core.util.DateUtils.firstDayOfMonth
import com.marriott.mrt.v10.core.util.DateUtils.getDayOfWeek
import com.marriott.mrt.v10.core.util.DateUtils.getMonth
import com.marriott.mrt.v10.core.util.DateUtils.getYear
import com.marriott.mrt.v10.core.util.DateUtils.isDateBetween
import com.marriott.mrt.v10.core.util.DateUtils.isFirstDayOfMonth
import com.marriott.mrt.v10.core.util.DateUtils.isSameDayAs
import com.marriott.mrt.v10.core.util.DateUtils.lastDayOfMonth
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatCal
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model.CalendarPickerState
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model.CalendarPickerViewModel
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model.CalendarSpacerItem
import com.marriott.mrt.v10.ui.common.calendar_view.CalendarDay
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarDayItem
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarDayItemSelectedActions
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarHolidayDayModel
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarHolidayYearModel
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarMonthItem
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarMonthTileActions
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarMonthTitleItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Calendar
import java.util.Locale
import kotlin.collections.forEach

/**
 * Nested view model to handle the calendar picker view for a FlexCalendar
 * Extends CalendarPickerViewModel to allow [CalendarPickarView] to initialize
 * and observe its viewState.
 *
 * Logic is a modified variation of legacy [com.marriott.mrt.v10.ui.common.calendar_view.CalendarDialogView]
 *
 * @param dateResolver: used for formatting date items
 * @param actions: nested view model actions for interacting with Parent VM
 *
 */
class FlexCalendarPickerNestedViewModel(
    private val dateResolver: MRTDateResolver,
    private val actions: FlexCalendarPickerActions
) : CalendarDayItemSelectedActions, CalendarPickerViewModel, MarriottNestedViewModel<CalendarPickerState>(actions) {

    override fun getCalendarPickerState(): LiveData<CalendarPickerState> {
        return viewState
    }

    override fun buildInitialCalendarPickerState(): CalendarPickerState {
        return buildInitialState()
    }

    private var builderJob: Job? = null

    //Date Formatters for the Month & Content Description for Day Item
    val monthTitleFormatter by lazy {
        dateResolver.getDateFormatter(R.string.DATE_MONTH_YEAR_LONG)
    }
    val selectedDateFormat by lazy {
        dateResolver.getDateFormatter(R.string.DATE_DAY_WEEK_MONTH_DAY_SHORT)
    }
    val calendarHolidayDateFormat by lazy {
        dateResolver.getDateFormatter(R.string.MONTH_DATE_SHORT)
    }

    init {
        buildDayOfWeekTitles()
        buildCalendar()
    }

    override fun buildInitialState(): CalendarPickerState {
        return CalendarPickerState()
    }

    private fun buildDayOfWeekTitles() {
        val calendar = Calendar.getInstance()
        val locale = Locale.getDefault()
        var days = mutableListOf<String>()
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        days.add(
            calendar.getDisplayName(
                Calendar.DAY_OF_WEEK,
                Calendar.NARROW_FORMAT,
                locale
            ) ?: ""
        )
        for (i in 1..6) {
            calendar.add(Calendar.DAY_OF_WEEK, 1)
            days.add(
                calendar.getDisplayName(
                    Calendar.DAY_OF_WEEK,
                    Calendar.NARROW_FORMAT,
                    locale
                ) ?: ""
            )
        }
        updateState { copy(dayOfWeekLabels = days) }
    }

    /**
     * Iterate through the date range and setup the month's title and each day item.
     * Months are displayed in their entirety even if the display range does not start
     * at the beginning of the month.
     */
    private fun buildCalendar() {
        updateState { copy(calendarReady = false, dateItems = emptyList()) }
        builderJob = scope.launch(Dispatchers.IO) {

            //iterate and build through all days on Cal.
            val iterator =
                DateIterator(
                    currentState.firstDisplayedDay.firstDayOfMonth(),
                    currentState.lastDisplayedDay.lastDayOfMonth()
                )

            var lastUpdateCount = 0
            val dateItems = mutableListOf<GenericItem>()

            val firstAvailableDay = maxOf(currentState.firstDisplayedDay, currentState.firstAvailableDay)
            val lastAvailableDay = currentState.lastAvailableDay

            while (iterator.hasNext()) {
                val iteratedDate = iterator.next()

                //add the month and any offsets we need for alignment purposes
                addCalendarMonthTitle(iteratedDate, dateItems)

                // Add the day item for the iterated date
                dateItems.add(
                    CalendarDayItem(
                        currentCalendar = iteratedDate,
                        dayContentDescription = selectedDateFormat.formatCal(iteratedDate),
                        isRedesign = true,
                        calendarDayItemCallback = this@FlexCalendarPickerNestedViewModel,
                        isEnabledInitial = iteratedDate.isDateBetween(
                            firstAvailableDay,
                            lastAvailableDay
                        ),
                        isInitialLoading = true,
                        initialSubtext = "", // Needed to get past CalendarDayItem 2nd line logic
                        showHolidayOnSelectedDates = true

                    )
                )
                if ((dateItems.size - lastUpdateCount) >= 60) {
                    lastUpdateCount = dateItems.size
                    postState {
                        copy(dateItems = dateItems)
                    }
                }
            }

            postState {
                copy(dateItems = dateItems, calendarReady = true)
            }
        }
    }

    /**
     * Calculates the gap needed based on the first day of the month.
     */
    private fun addCalendarMonthTitle(iteratedDate: Calendar, dateItems: MutableList<GenericItem>) {
        if (iteratedDate.isFirstDayOfMonth()) {
            // First day of the month, add titles and gaps.
            val firstDayGap = iteratedDate.firstDayOfMonthGap()
            if (firstDayGap > 0 && dateItems.isNotEmpty()) {
                // previous row gaps
                dateItems.add(CalendarMonthItem(7 - firstDayGap, "end_month_gap_$iteratedDate"))
            }

            // Additional spacer
            dateItems.add(CalendarSpacerItem(7, "spacer_$iteratedDate"))

            if (firstDayGap > 2) {
                //Add month title to same row as first date
                dateItems.add(
                    CalendarMonthTitleItem(
                        monthId = iteratedDate.getMonth(),
                        label = monthTitleFormatter.format(iteratedDate.time),
                        isRedesign = true,
                        titleSpan = firstDayGap,
                        action = object : CalendarMonthTileActions {
                            override fun onCalendarMonthTileVisible(month: String) {
                                monthTitleFormatter.parse(month)?.let {
                                    actions.onMonthVisible(it.toCalendar())
                                }
                            }
                        }
                    )
                )
            } else {
                //full row title
                dateItems.add(
                    CalendarMonthTitleItem(
                        monthId = iteratedDate.getMonth(),
                        label = monthTitleFormatter.format(iteratedDate.time),
                        isRedesign = true,
                        titleSpan = 7,
                        action = object : CalendarMonthTileActions {
                            override fun onCalendarMonthTileVisible(month: String) {
                                monthTitleFormatter.parse(month)?.let {
                                    actions.onMonthVisible(it.toCalendar())
                                }
                            }
                        }
                    )
                )
                //first day offset
                if (firstDayGap > 0) {
                    dateItems.add(CalendarMonthItem(firstDayGap, "start_month_gap_$iteratedDate"))
                }
            }
        }
    }

    /**
     * Match the provided [days] with the [CalendarDayItem] and set the
     * subtext and loading state.
     *
     * @param days the days within the current range displayed by the CalendarDialogView to modify.
     */
    fun setCalendarDays(days: List<CalendarDay>) = doWhenCalendarReady {
        val dateItems = currentState.dateItems
        val dayItems = dateItems.filterIsInstance<CalendarDayItem>().toMutableList()
        days.forEach { day ->
            dayItems.firstOrNull { it.currentCalendar.isSameDayAs(day.day) }?.apply {
                setCalendarDay(day)
            }
        }
        updateState {
            copy(dateItems = dateItems)
        }
    }

    /**
     * Utility to update the content description of a Calendar Month section header.
     *
     * Used on Flex Dates Calendar after rates have finished loading to add more information
     * about the lowest available prices for this specific month.
     */
    fun setCalendarMonthContentDescription(monthPriceSummary: Pair<Int, String>?) = doWhenCalendarReady {
        val dateItems = currentState.dateItems
        monthPriceSummary?.let { pair ->
            dateItems.filterIsInstance<CalendarMonthTitleItem>().firstOrNull {
                pair.first == it.monthId
            }?.updateContentDescription(pair.second)
        }
        updateState {
            copy(dateItems = dateItems)
        }
    }

    /**
     * set the holiday data
     */
    fun setCalendarHolidayDays(calendarHolidayDates: List<CalendarHolidayYearModel>) =
        doWhenCalendarReady {
            val dateItems = currentState.dateItems
            val dayItems = dateItems.filterIsInstance<CalendarDayItem>()
            dayItems.forEach { calendarDayItem ->
                val calendarHolidayItem = getCalendarHolidayInfo(
                    calendarHolidayDates,
                    calendarDayItem.currentCalendar
                )
                calendarHolidayItem?.let {
                    calendarDayItem.setCalendarHoliday(it)
                }
            }
            updateState {
                copy(dateItems = dateItems)
            }
        }

    /***
     * get the calendar holiday data for currentDate.
     */
    private fun getCalendarHolidayInfo(
        calendarHolidayDates: List<CalendarHolidayYearModel>,
        currentDate: Calendar
    ): CalendarHolidayDayModel? {
        return calendarHolidayDates.firstOrNull {
            it.year == "${currentDate.getYear()}"
        }?.holidays?.get(calendarHolidayDateFormat.formatCal(currentDate))
    }

    override fun dateSelected(dateSelected: Calendar) {
        updateStartEndDate(dateSelected)
        updateCalendarItems()

        actions.onDatesSelected(
            currentState.selectedStartDate ?: currentState.firstDisplayedDay,
            currentState.selectedEndDate
        )
    }

    /**
     * Logic on determining the start / end date based on previous input and
     * current [dateSelected].
     */
    private fun updateStartEndDate(dateSelected: Calendar) {
        var selectedStartDate = currentState.selectedStartDate
        var selectedEndDate = currentState.selectedEndDate

        if (selectedStartDate == null) {
            selectedStartDate = dateSelected
        } else if (dateSelected isSameDayAs selectedStartDate) {
            // date clicked is already start date, leave start alone but clear end date
            selectedEndDate = null
        } else if (selectedEndDate != null && dateSelected isSameDayAs selectedEndDate) {
            // date clicked is already the end date, making this a new start date and end date null
            selectedStartDate = dateSelected
            selectedEndDate = null
        } else if (selectedEndDate != null &&
            dateSelected.isDateBetween(selectedStartDate, selectedEndDate)
        ) {
            // date clicked is between the already selected dates making this a new end date
            selectedEndDate = dateSelected
        } else if (dateSelected.time.before(selectedStartDate.time)) {
            // date clicked is before the currently selected start date, this is a new start date
            // and the end date should be null
            selectedStartDate = dateSelected
            selectedEndDate = null
        } else if (selectedEndDate == null) {
            // this would be a new end date.
            selectedEndDate = dateSelected
        } else {
            // It must be after all selections which means its a new end date
            selectedStartDate = dateSelected
            selectedEndDate = null
        }

        updateState {
            copy(selectedStartDate = selectedStartDate, selectedEndDate = selectedEndDate)
        }
    }

    private fun updateCalendarItems() = doWhenCalendarReady {
        val dateItems = currentState.dateItems
        val startDate = currentState.selectedStartDate
        val endDate = currentState.selectedEndDate

        dateItems.forEach {
            (it as? CalendarDayItem)?.setStartEndDate(startDate, endDate)
        }
        updateState {
            copy(dateItems = dateItems)
        }
    }

    private fun updateAvailableCalendarItems() {
        doWhenCalendarReady {
            val dateItems = currentState.dateItems
            val firstAvailableDay = maxOf(currentState.firstDisplayedDay, currentState.firstAvailableDay)
            val lastAvailableDay = currentState.lastAvailableDay
            dateItems.forEach {
                (it as? CalendarDayItem)?.apply {
                    setEnabled(it.currentCalendar.isDateBetween(firstAvailableDay, lastAvailableDay))
                }
            }
        }
    }

    fun setAvailableDates(startAvailableDate: Calendar, endAvailableDate: Calendar) {
        updateState {
            copy(firstAvailableDay = startAvailableDate, lastAvailableDay = endAvailableDate)
        }
        updateAvailableCalendarItems()
    }

    /**
     * Set the start and end of the selected days.
     * Update to the calendar items and scroll to endDate if non-null otherwise startDate
     * If provided, endDate must be after startDate
     *
     * @param startDate the start of the displayed calendar range.
     * @param endDate the end of the displayed calendar range.
     * @param scrollToDates scrolls to the [endDate] if provided else [startDate]
     * @return boolean if selected date range was applied.
     *
     */
    fun setSelectedDates(startDate: Calendar, endDate: Calendar?, scrollToDates: Boolean = true) =
        doWhenCalendarReady {
            if (endDate == null || endDate.after(startDate)) {
                updateState {
                    copy(selectedStartDate = startDate, selectedEndDate = endDate)
                }
                if (currentState.dateItems.isNotEmpty()) {
                    updateCalendarItems()
                }
                if (scrollToDates) {
                    scrollToCalendar(endDate ?: startDate)
                }
            }
        }

    /**
     * Scroll to a day within the range shown in the calendar.
     * If not found, scroll to the beginning (first item)
     */
    fun scrollToCalendar(calendar: Calendar) = doWhenCalendarReady {
        val position =
            currentState.dateItems.filterIsInstance<CalendarDayItem>().firstOrNull { item ->
                item.currentCalendar.isSameDayAs(calendar)
            }?.let {
                currentState.dateItems.indexOf(it)
            } ?: 0

        updateState {
            copy(scrollToPosition = position)
        }
    }

    /**
     * Utility to handle waiting for the calendar job to not be running before we start making
     * changes to the calendar items themselves. If this times out (shouldn't happen) the function
     * provided will not be called.
     *
     * @param postCalJob - function to run when calendar is ready.
     */
    fun doWhenCalendarReady(postCalJob: () -> Unit) = scope.launch {
        if (currentState.calendarReady) {
            postCalJob()
        } else {
            withTimeoutOrNull(1000) {
                while (!currentState.calendarReady && (builderJob == null || builderJob?.isActive == true)) {
                    delay(50)
                }
                postCalJob()
            }
        }
    }

    /**
     * Utility to help determine span size for gaps in calendar
     */
    private fun Calendar.firstDayOfMonthGap() = ((getDayOfWeek() - Calendar.SUNDAY) + 7) % 7
}

interface FlexCalendarPickerActions : NestedVMProvider<FlexBookingCalendarEvent> {
    fun onDatesSelected(startDate: Calendar, endDate: Calendar?)
    fun onMonthVisible(month: Calendar)
}

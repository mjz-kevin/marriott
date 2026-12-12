package com.marriott.mrt.v10.ui.common.calendar_view

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.Parcelable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import androidx.core.view.doOnAttach
import androidx.core.view.doOnLayout
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.marriott.components.generic_adapter.GenericAdapter
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.view_extensions.setGenericAdapter
import com.marriott.mrt.R
import com.marriott.mrt.databinding.CalendarDialogViewLayout10Binding
import com.marriott.mrt.v10.core.util.DateIterator
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.firstDayOfMonth
import com.marriott.mrt.v10.core.util.DateUtils.getDayOfWeek
import com.marriott.mrt.v10.core.util.DateUtils.getMonth
import com.marriott.mrt.v10.core.util.DateUtils.getYear
import com.marriott.mrt.v10.core.util.DateUtils.isDateBetween
import com.marriott.mrt.v10.core.util.DateUtils.isFirstDayOfMonth
import com.marriott.mrt.v10.core.util.DateUtils.isSameDayAs
import com.marriott.mrt.v10.core.util.DateUtils.isSameMonthAs
import com.marriott.mrt.v10.core.util.DateUtils.lastDayOfMonth
import com.marriott.mrt.v10.core.util.DateUtils.month
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl
import com.marriott.mrt.v10.core.util.date.formatCal
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarDayItem
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarDayItemSelectedActions
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarHolidayDayModel
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarHolidayYearModel
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarMonthItem
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarMonthTileActions
import com.marriott.mrt.v10.ui.common.calendar_view.adapter_items.CalendarMonthTitleItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.parcelize.Parcelize
import java.util.Calendar
import java.util.Locale

/**
 * A CalendarView that shows a configurable range of months. (Default: 1 Year from current Month)
 * The days are selectable that can be observed through the [calendarSelectedDates] StateFlow.
 * Allows subtext and loading state to be configured for each day.
 *
 * CalendarDialogView is for the MGP Search Redesigned UI of the Calendar Dialog
 * MRTMGPRedesignSearchModalsFeature -  MGP Search Redesign Feature Flag needs to be ON to see the CalendarDialogView
 *
 * Confluence - https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329624057/Refinement+for+Search+Input+Screens
 * Invision - https://marriott.invisionapp.com/console/N.App-Redesign---Commerce-ckqn0bo5n9qh201xeb70kxw6v/cllmo05ku9nyf018pcus2hy09/play
 *
 * To use CalendarDialogView, add [com.marriott.mrt.v10.ui.common.calendar_view.CalendarDialogView] to XML layout.
 * Example: fragment_booking_calendar_dialog_layout_10.xml
 */
@DelicateCoroutinesApi
class CalendarDialogView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr),
        LifecycleObserver,
        CalendarDayItemSelectedActions,
        CalendarMonthTileActions {

    val binding: CalendarDialogViewLayout10Binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.calendar_dialog_view_layout_10,
            this,
            true
    )

    private var builderJob: Job? = null
    private var calendarReady = false
    private val cvScope: CoroutineScope
        get() {
            return findViewTreeLifecycleOwner()?.lifecycleScope ?: GlobalScope
        }
    private var dateItems = mutableListOf<GenericItem>()
    private lateinit var adapter: GenericAdapter

    //Selection Dates
    private var selectedStartDate: Calendar? = null
    private var selectedEndDate: Calendar? = null

    //Calendar Range
    private var firstDisplayedDay = DateUtils.getTodayCalendar()
    private var lastDisplayedDay = DateUtils.getKDate()

    //Date Formatters for the Month & Content Description for Day Item
    private val monthTitleFormatter by lazy {
        MRTDateResolverImpl(context).getDateFormatter(R.string.DATE_MONTH_YEAR_LONG)
    }
    private val selectedDateFormat by lazy {
        MRTDateResolverImpl(context).getDateFormatter(R.string.DATE_DAY_WEEK_MONTH_DAY_SHORT)
    }
    private val calendarHolidayDateFormat by lazy {
        MRTDateResolverImpl(context).getDateFormatter(R.string.MONTH_DATE_SHORT)
    }

    //Observable on Selected Date Changes
    private val _calendarSelectedDates = MutableStateFlow(Pair(selectedStartDate, selectedEndDate))
    val calendarSelectedDates: StateFlow<Pair<Calendar?, Calendar?>> = _calendarSelectedDates

    private val _calendarMonthVisible = MutableStateFlow(firstDisplayedDay.month())
    val calendarMonthVisible: StateFlow<Calendar> = _calendarMonthVisible

    init {
        doOnAttach {
            findViewTreeLifecycleOwner()?.lifecycle?.addObserver(this)
            initCalendar()
        }
    }

    override fun onSaveInstanceState(): Parcelable {
        return CalendarDialogViewState(
                super.onSaveInstanceState(),
                selectedStartDate?.timeInMillis,
                selectedEndDate?.timeInMillis
        )
    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state is CalendarDialogViewState) {
            super.onRestoreInstanceState(state.superParcel)
            state.selectedStartDate?.let {
                val startCal = Calendar.getInstance().apply { timeInMillis = it }
                val endCal = state.selectedEndDate?.let { Calendar.getInstance().apply { timeInMillis = it } }

                setSelectedDates(startCal, endCal, true)
            }
        } else {
            super.onRestoreInstanceState(state)
        }
    }

    /**
     * When a CalendarDayItem is selected, update the start/end date and tiles.
     *
     * Update the stateflow to be received by the observers (ViewModel)
     */
    override fun dateSelected(dateSelected: Calendar) {
        updateStartEndDate(dateSelected)
        updateCalendarItems()

        _calendarSelectedDates.value = Pair(selectedStartDate, selectedEndDate)
    }

    /**
     * Scroll to a day within the range shown in the calendar.
     * If not found, scroll to the beginning (first item)
     */
    fun scrollToCalendar(calendar: Calendar) = doWhenCalendarReady {
        val position = dateItems.filterIsInstance<CalendarDayItem>().firstOrNull { item ->
            item.currentCalendar.isSameDayAs(calendar)
        }?.let {
            dateItems.indexOf(it)
        } ?: 0
        //TODO Fix scrolling issue in https://marriottcloud.atlassian.net/browse/APP-19572
        binding.calendarRecyclerView.doOnLayout {
            binding.calendarRecyclerView.layoutManager?.scrollToPosition(position)
        }
    }

    /**
     * Match the provided [days] with the [CalendarDayItem] and set the
     * subtext and loading state.
     *
     * @param days the days within the current range displayed by the CalendarDialogView to modify.
     */
    fun setCalendarDays(days: List<CalendarDay>) = doWhenCalendarReady {
        val dayItems = dateItems.filterIsInstance<CalendarDayItem>()
        days.forEach { day ->
            dayItems.firstOrNull { it.currentCalendar.isSameDayAs(day.day) }?.apply {
                setCalendarDay(day)
            }
        }
    }

    /**
     * Set the skeleton loader for the entire month provided in [month]
     *
     * @param month - the month to modify the loading state
     * @param isLoading - if all the days in the provided month is loading.
     */
    fun setLoadingStateForMonth(month: Calendar, isLoading: Boolean) = doWhenCalendarReady {
        dateItems.filterIsInstance<CalendarDayItem>().filter {
            it.currentCalendar.isSameMonthAs(month)
        }.forEach { it.setLoading(isLoading) }
    }

    /**
     * Set a custom range for the calendar instead of the default (Today + 1 year)
     * If the current selectedStartDate is not within the range, default to firstDisplayedDay
     * If the current selectedEndDate is not within the range, set to null
     *
     * @param firstDay the start of calendar
     * @param lastDay the end of the calendar
     * @return boolean if date ranges was applied
     */
    fun setCalendarDisplayRange(firstDay: Calendar, lastDay: Calendar) = doWhenCalendarReady {
        if (firstDay.before(lastDay)) {
            firstDisplayedDay = firstDay
            lastDisplayedDay = lastDay

            if (selectedStartDate?.isDateBetween(firstDay, lastDay) == false) {
                selectedStartDate = firstDisplayedDay
            }
            if (selectedEndDate?.isDateBetween(firstDay, lastDay) == false) {
                selectedEndDate = null
            }

            buildCalendar()
        } else {
            throw InvalidDates("lastDay ${lastDay.timeInMillis} cannot be before firstDay: ${firstDay.timeInMillis}")
        }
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
    fun setSelectedDates(startDate: Calendar, endDate: Calendar?, scrollToDates: Boolean = true) = doWhenCalendarReady {
        if (endDate == null || endDate.after(startDate)) {
            selectedStartDate = startDate
            selectedEndDate = endDate
            if (dateItems.isNotEmpty()) {
                updateCalendarItems() //we don't need to update them if its currently empty
            }
            if (scrollToDates) {
                scrollToCalendar(endDate ?: startDate)
            }
        } else {
            throw InvalidDates("endDate ${endDate.timeInMillis} must be after startDate: ${startDate.timeInMillis}")
        }
    }

    /**
     * Initialize the CalendarView
     */
    private fun initCalendar() {
        setupWeekTitleBar()
        adapter = setupRecyclerView()
        buildCalendar()
    }

    /**
     * set the holiday data
     */
    fun setCalendarHolidayDays(calendarHolidayDates: List<CalendarHolidayYearModel>) = doWhenCalendarReady {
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
    }

    /**
     * Setup the title bar for days of the week.
     */
    private fun setupWeekTitleBar() {
        binding.calendarWeekTitleBar.apply {
            calendarFirstDayTitleTextView.text = getDayOfWeekTitle(0)
            calendarSecondDayTitleTextView.text = getDayOfWeekTitle(1)
            calendarThirdDayTitleTextView.text = getDayOfWeekTitle(2)
            calendarFourthDayTitleTextView.text = getDayOfWeekTitle(3)
            calendarFifthDayTitleTextView.text = getDayOfWeekTitle(4)
            calendarSixthDayTitleTextView.text = getDayOfWeekTitle(5)
            calendarSeventhDayTitleTextView.text = getDayOfWeekTitle(6)
        }
    }

    /**
     * Setup the recyclerview used to build the CalendarDialogView
     */
    private fun setupRecyclerView(): GenericAdapter {
        val adapter = GenericAdapter()
        adapter.setHasStableIds(true)
        val layoutManager = GridLayoutManager(context, 7)
        adapter.stateRestorationPolicy = RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
        layoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                return (adapter.currentList[position] as? CalendarMonthItem)?.getSpanSize() ?: 1
            }
        }
        binding.calendarRecyclerView.layoutManager = layoutManager
        binding.calendarRecyclerView.setGenericAdapter(adapter)
        binding.calendarRecyclerView.setItemViewCacheSize(33)//one full month off screen
        return adapter
    }

    /**
     * Iterate through the date range and setup the month's title and each day item.
     * Months are displayed in their entirety even if the display range does not start
     * at the beginning of the month.
     */
    private fun buildCalendar() {
        binding.calendarRecyclerView.visibility = View.INVISIBLE
        binding.loadingProgressIndicator.visibility = View.VISIBLE
        calendarReady = false
        builderJob = cvScope.launch(Dispatchers.IO) {
            dateItems.clear()

            //iterate and build through all days on Cal.
            val iterator =
                    DateIterator(firstDisplayedDay.firstDayOfMonth(), lastDisplayedDay.lastDayOfMonth())

            var lastUpdateCount = 0
            while (iterator.hasNext()) {
                val iteratedDate = iterator.next()

                //add the month and any offsets we need for alignment purposes
                addCalendarMonthTitle(iteratedDate)
                // Add the day item for the iterated date
                dateItems.add(
                        CalendarDayItem(
                                currentCalendar = iteratedDate,
                                dayContentDescription = selectedDateFormat.formatCal(iteratedDate),
                                isRedesign = true,
                                calendarDayItemCallback = this@CalendarDialogView,
                                isEnabledInitial = iteratedDate.isDateBetween(
                                        firstDisplayedDay,
                                        lastDisplayedDay
                                )
                        )
                )
                if ((dateItems.size - lastUpdateCount) >= 60) {
                    lastUpdateCount = dateItems.size
                    //using handler instead of coroutine to switch to main as it was slightly faster
                    Handler(Looper.getMainLooper()).post {
                        adapter.submitList(dateItems)
                    }
                }
            }
            //set the visibility of the views and finally set the full list in case its not there.
            //using handler instead of coroutine to switch to main as it was slightly faster
            Handler(Looper.getMainLooper()).post {
                adapter.submitList(dateItems) {
                    binding.calendarRecyclerView.visibility = View.VISIBLE
                    binding.loadingProgressIndicator.visibility = View.GONE
                    calendarReady = true
                }
            }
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

    /**
     * Iterate through day items with the selected start and end dates to determine
     * the behavior/display of the CalendarDayItem.dateItems
     */
    private fun updateCalendarItems() = doWhenCalendarReady {
        dateItems.forEach {
            (it as? CalendarDayItem)?.setStartEndDate(selectedStartDate, selectedEndDate)
        }
    }

    /**
     * Logic on determining the start / end date based on previous input and
     * current [dateSelected].
     */
    private fun updateStartEndDate(dateSelected: Calendar) =
            if (selectedStartDate == null) {
                selectedStartDate = dateSelected
            } else if (dateSelected isSameDayAs selectedStartDate!!) {
                // date clicked is already start date, leave start alone but clear end date
                selectedEndDate = null

            } else if (selectedEndDate != null && dateSelected isSameDayAs selectedEndDate!!) {
                // date clicked is already the end date, making this a new start date and end date null
                selectedStartDate = dateSelected
                selectedEndDate = null

            } else if (selectedEndDate != null &&
                    dateSelected.isDateBetween(selectedStartDate!!, selectedEndDate!!)
            ) {
                // date clicked is between the already selected dates making this a new end date
                selectedEndDate = dateSelected

            } else if (dateSelected.time.before(selectedStartDate!!.time)) {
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

    /**
     * Get the day of the week title - 0 for first day of the week.
     */
    private fun getDayOfWeekTitle(dayOfWeek: Int): String {
        val calendar = Calendar.getInstance()

        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        calendar.add(Calendar.DAY_OF_WEEK, dayOfWeek)

        return calendar.getDisplayName(
                Calendar.DAY_OF_WEEK,
                Calendar.NARROW_FORMAT,
                Locale.getDefault()
        ) ?: ""
    }

    /**
     * Calculates the gap needed based on the first day of the month.
     */
    private fun addCalendarMonthTitle(iteratedDate: Calendar) {
        if (iteratedDate.isFirstDayOfMonth()) {
            // First day of the month, let's add the titles and gaps we need.
            val firstDayGap = iteratedDate.firstDayOfMonthGap()
            if (firstDayGap > 0 && dateItems.isNotEmpty()) {
                // finish off the previous month row, by adding the gap.
                dateItems.add(CalendarMonthItem(7 - firstDayGap))
            }

            if (firstDayGap > 2) {
                //title on same row as first day
                dateItems.add(
                        CalendarMonthTitleItem(
                                monthId = iteratedDate.getMonth(),
                                label = monthTitleFormatter.format(iteratedDate.time),
                                isRedesign = true,
                                titleSpan = firstDayGap,
                                action = this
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
                                action = this
                        )
                )
                //first day offset
                if (firstDayGap > 0) {
                    dateItems.add(CalendarMonthItem(firstDayGap))
                }

            }
        }
    }

    /**
     * Utility to help determine span size for gaps in calendar
     */
    private fun Calendar.firstDayOfMonthGap() = ((getDayOfWeek() - firstDayOfWeek) + 7) % 7

    override fun onCalendarMonthTileVisible(month: String) {
        monthTitleFormatter.parse(month)?.let {
            _calendarMonthVisible.value = it.toCalendar()
        }
    }

    /**
     * Utility to update the content description of a Calendar Month section header.
     *
     * Used on Flex Dates Calendar after rates have finished loading to add more information
     * about the lowest available prices for this specific month.
     */
    fun setCalendarMonthContentDescription(monthPriceSummary: Pair<Int, String>?) = doWhenCalendarReady {
        monthPriceSummary?.let { pair ->
            dateItems.filterIsInstance<CalendarMonthTitleItem>().firstOrNull {
                pair.first == it.monthId
            }?.updateContentDescription(pair.second)
        }
    }

    /**
     * Utility to handle waiting for the calendar job to not be running before we start making
     * changes to the calendar items themselves. If this times out (shouldn't happen) the function
     * provided will not be called.
     *
     * @param postCalJob - function to run when calendar is ready.
     */
    fun doWhenCalendarReady(postCalJob: () -> Unit) = cvScope.launch {
        if (calendarReady) {
            postCalJob()
        } else {
            withTimeoutOrNull(1000) {
                while (!calendarReady && (builderJob == null || builderJob?.isActive == true)) {
                    delay(50)
                }
                postCalJob()
            }
        }
    }

    @Parcelize
    private class CalendarDialogViewState(
            val superParcel: Parcelable?,
            val selectedStartDate: Long?,
            val selectedEndDate: Long?,
    ) : Parcelable
}

@BindingAdapter("onDatesSelected")
fun CalendarDialogView.onDatesSelected(callback: (Calendar, Calendar?) -> Unit) {
    findViewTreeLifecycleOwner()?.lifecycle
            ?.coroutineScope?.launchWhenStarted {
                calendarSelectedDates.collect {
                    it.first?.let { startDate ->
                        callback.invoke(startDate, it.second)
                    }
                }
            }
}

@BindingAdapter("onMonthVisible")
fun CalendarDialogView.onMonthVisible(callback: (Calendar) -> Unit) {
    findViewTreeLifecycleOwner()?.lifecycle
            ?.coroutineScope?.launchWhenStarted {
                calendarMonthVisible.collect {
                    callback.invoke(it)
                }
            }
}

package com.marriott.mrt.v10.features.trips.common.timepicker.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.util.DateUtils.isSameDayAs
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import javax.inject.Inject

/**
 *
 * Conditions for Wake-Up Call Time Picker
 *
 * If the Check-In date is in the future, then we show the Check-In date on the first date picker
 * and the next day on the second date picker. Else, if the current date falls under stay duration
 * then we show the same date on the first date picker and the next day on the second date picker.
 *
 * If the date selected is the same as today, then the default time shown will be 30mins from the
 * current time. Otherwise, it will be 6 AM.
 *
 * On the day of the Check-Out date the user will be shown only a single date picker and he can
 * select anytime till 4 PM on the time picker.
 */
@HiltViewModel
class TimePickerViewModel @Inject constructor(
        private val dateResolver: MRTDateResolver,
) : MarriottBaseViewModel<TimePickerState, TimePickerEvents>() {

    companion object {
        private val DEFAULT_MINUTE_OPTIONS = listOf("00", "15", "30", "45")
        private const val DEFAULT_HOUR_OPTION_FOR_NEXT_DAY_WAKE_UP_CALL_TIME = 6
    }

    private val selectedDateFormat by lazy {
        dateResolver.getDateFormatter(R.string.DATE_DAY_WEEK_MONTH_DAY_SHORT)
    }

    // The time zone used to format start date and next day dates.
    private var timeZone: TimeZone? = null

    // The trip's start date/ today's date.
    private lateinit var startDate: Calendar

    // The earliest time that may be selected.
    private lateinit var lowerBoundTime: Calendar

    // The latest time that may be selected.
    private lateinit var upperBoundTime: Calendar

    // Whether the start date should be selected
    private val _isStartDateSelected = MutableLiveData(true)
    val isStartDateSelected: LiveData<Boolean> = _isStartDateSelected

    // Whether the AM/PM toggle is enabled
    private val _toggleEnabled = MutableLiveData(true)
    val toggleEnabled: LiveData<Boolean> = _toggleEnabled

    // Whether the user can toggle between start date and next day (ie. after midnight) dates.
    // This would be disabled when the property time is after midnight.
    private val _dateToggleEnabled = MutableLiveData(true)
    val dateToggleEnabled: LiveData<Boolean> = _dateToggleEnabled

    private val _selectedHourPos = MutableLiveData(0)
    val selectedHourPos: LiveData<Int> = _selectedHourPos

    val isTimeMode24H = dateResolver.isDeviceSettings24Hours()

    // public for two-way data binding
    val selectedMinutePos = MutableLiveData(0)

    // Display first day toggle pair
    private val _getFirstDayToggleButtons = MutableLiveData(true)
    val getFirstDayToggleButtons: LiveData<Boolean> = _getFirstDayToggleButtons

    //Display second day toggle pair
    private val _getSecondDayToggleButtons = MutableLiveData(false)
    val getSecondDayToggleButtons: LiveData<Boolean> = _getSecondDayToggleButtons

    /**
     * The selected 'Hour' as string value.
     */
    private val selectedHourString: String
        get() {
            val hourOptions = currentState.hourOptions
            val hourPos = _selectedHourPos.value ?: 0
            return hourOptions.getOrNull(hourPos).orEmpty()
        }

    /**
     * The selected 'Hour' as Int value.
     */
    private val selectedHourInt: Int
        get() {
            val hourOptions = currentState.hourOptions
            val hourPos = _selectedHourPos.value ?: 0
            val hourInt = hourOptions.getOrNull(hourPos)?.toInt()
                    ?: Calendar.getInstance().get(Calendar.HOUR)
            return if (isTimeMode24H) {
                hourInt
            } else {
                // The hour options list has 12 as the first option in the list.
                if (hourInt == 12) 0 else hourInt
            }
        }

    /**
     * The selected 'Minute' as string value.
     */
    private val selectedMinuteString: String
        get() {
            val minuteOptions = currentState.minuteOptions
            val minutePosition = selectedMinutePos.value ?: 0
            return minuteOptions.getOrNull(minutePosition).orEmpty()
        }

    /**
     * The selected 'Minute' as Int value.
     */
    private val selectedMinuteInt: Int
        get() {
            val minuteOptions = currentState.minuteOptions
            val minutePosition = selectedMinutePos.value ?: 0
            return minuteOptions.getOrNull(minutePosition)?.toInt()
                    ?: Calendar.getInstance().get(Calendar.MINUTE)
        }

    /**
     * The selected 'Hour' as [Calendar.HOUR_OF_DAY].
     */
    private val selectedHourOfDay: Int?
        get() {
            // map string 'Hour' to 24-hour clock value.
            return selectedHourString.toIntOrNull()
        }

    override fun buildInitialState() = TimePickerState()

    /**
     * Initializes the Arrival/Wake-Up Call time picker.
     *
     * @param title the title to be displayed on the dialog
     * @param startDate the trip's start date.
     * @param lowerBound the earliest time that may be selected.
     * @param upperBound the latest time that may be selected.
     * @param defaultTime the default selected time.
     * @param timeZone optional time zone to be used to format the selected date.
     * @param isWakeUpCallTimePicker whether the time picker used for WakeUp Call Time
     * @param showSingleDatePicker whether the next day picker should be shown or not
     */
    fun init(
            title: String = currentState.title,
            startDate: Calendar = this.startDate,
            lowerBound: Calendar = lowerBoundTime,
            upperBound: Calendar = upperBoundTime,
            defaultTime: Calendar,
            timeZone: TimeZone?,
            isWakeUpCallTimePicker: Boolean = currentState.isWakeUpCallTimePicker,
            showSingleDatePicker: Boolean = currentState.showSingleDatePicker
    ) {
        this.startDate = startDate
        this.lowerBoundTime = lowerBound
        this.upperBoundTime = upperBound
        this.timeZone = timeZone

        if (timeZone != null) {
            selectedDateFormat.timeZone = timeZone
        }

        val isStartDateSelected = defaultTime.isSameDayAs(startDate)

        val formattedStartDate = selectedDateFormat.format(lowerBoundTime.time)
        val formattedNextDay = selectedDateFormat.format(upperBoundTime.time)

        // Get initial state
        val timeMode = if (isWakeUpCallTimePicker) {
            getTimeModeForWakeUpCallTime(isStartDateSelected, defaultTime[Calendar.AM_PM])
        } else {
            getTimeModeForArrivalTime(defaultTime[Calendar.AM_PM])
        }

        val hourOptions = if (isStartDateSelected) {
            // the default arrival time is the same day as the start date
            getStartDateHourOptions(timeMode, showSingleDatePicker)
        } else {
            getNextDayHourOptions(timeMode, isWakeUpCallTimePicker)
        }

        val selectedMinute = defaultTime[Calendar.MINUTE]
        //Default time for Wake-Up Call time picker for next day should be 6AM.
        val selectedHourOfDay = if (isWakeUpCallTimePicker && !isStartDateSelected) {
            DEFAULT_HOUR_OPTION_FOR_NEXT_DAY_WAKE_UP_CALL_TIME
        } else {
            if (isTimeMode24H) {
                defaultTime[Calendar.HOUR_OF_DAY]
            } else {
                val hour = defaultTime[Calendar.HOUR]
                if (hour == 0) 12 else hour
            }
        }

        val minuteOptions = if (!showSingleDatePicker && isStartDateSelected) {
            getStartDateMinuteOptionsForTime(selectedHourOfDay)
        } else {
            getNextDayMinuteOptions(selectedHourOfDay, timeMode, isWakeUpCallTimePicker)
        }

        val minuteValue = when {
            selectedMinute == 0 -> DEFAULT_MINUTE_OPTIONS.first()
            selectedMinute <= 15 -> DEFAULT_MINUTE_OPTIONS[1]
            selectedMinute <= 30 -> DEFAULT_MINUTE_OPTIONS[2]
            selectedMinute <= 45 -> DEFAULT_MINUTE_OPTIONS[3]
            else -> DEFAULT_MINUTE_OPTIONS.first()
        }
        val selectedMinutePosition = minuteOptions.indexOf(minuteValue)

        updateState {
            copy(
                    title = title,
                    formattedStartDate = formattedStartDate,
                    formattedNextDay = formattedNextDay.orEmpty(),
                    mode = timeMode,
                    hourOptions = hourOptions,
                    minuteOptions = minuteOptions,
                    isWakeUpCallTimePicker = isWakeUpCallTimePicker,
                    showSingleDatePicker = showSingleDatePicker
            )
        }

        _toggleEnabled.value = if (isStartDateSelected) {
            val oppositeMode = if (timeMode == TimeMode.AM) TimeMode.PM else TimeMode.AM
            getStartDateHourOptions(oppositeMode, showSingleDatePicker).isNotEmpty()
        } else {
            isWakeUpCallTimePicker
        }
        _dateToggleEnabled.value = lowerBoundTime.isSameDayAs(startDate)
        _isStartDateSelected.value = isStartDateSelected
        selectedMinutePos.value = selectedMinutePosition
        _selectedHourPos.value = if (hourOptions.indexOf(selectedHourOfDay.toString()) == -1 && hourOptions.isNotEmpty()) {
            0
        } else {
            hourOptions.indexOf(selectedHourOfDay.toString())
        }

        if (formattedStartDate == formattedNextDay) {
            // if same day hide both pairs of toggles
            _getFirstDayToggleButtons.value = false
            _getSecondDayToggleButtons.value = false
        } else {
            // Toggle between day 1 and 2 as selected
            _getFirstDayToggleButtons.value = isStartDateSelected
            _getSecondDayToggleButtons.value = !isStartDateSelected
        }
    }

    fun toggleArrivalDate() {
        if (_dateToggleEnabled.value != true) {
            return
        }

        // Get the available hour and minute options for the selected date.
        val previousState = _isStartDateSelected.value != false
        init(defaultTime = if (previousState) upperBoundTime else lowerBoundTime, timeZone = timeZone)
    }

    /**
     * Callback when the user selects from 'Hour' drop down.
     */
    fun onHourPositionChanged(position: Int) {
        if (position == _selectedHourPos.value) {
            return
        }

        val displayValue = currentState.hourOptions.getOrNull(position) ?: return
        val calendarValue = displayValue.toInt()
        val minuteOptions = if (!currentState.showSingleDatePicker &&
                _isStartDateSelected.value != false
        ) {
            getStartDateMinuteOptionsForTime(hourOfDay = calendarValue)
        } else {
            getNextDayMinuteOptions(
                    hourOfDay = calendarValue,
                    isWakeUpCallTimePicker = currentState.isWakeUpCallTimePicker
            )
        }

        val minutePos = if (minuteOptions.contains(selectedMinuteString)) {
            // Persist the previous selected 'Minute' value.
            minuteOptions.indexOf(selectedMinuteString)
        } else {
            // Default to first position.
            0
        }

        if (minuteOptions != currentState.minuteOptions) {
            // Update minute options and minute pos
            updateState {
                copy(
                        minuteOptions = minuteOptions
                )
            }
            selectedMinutePos.value = minutePos
        }
        _selectedHourPos.value = position
    }

    /**
     * Callback when time mode is selected, e.g. AM to PM
     *
     * When the time mode changes, we need to update the 'Hour' and 'Minute'
     * options that are displayed in the drop downs since they may no longer
     * be valid options. If the previously selected 'Hour' and 'Minute' are
     * still valid within the updated time mode we persist those selections.
     */
    fun onModeSelected() {
        val timeMode = if (currentState.mode == TimeMode.AM) {
            TimeMode.PM
        } else {
            TimeMode.AM
        }
        // Get the updated 'Hour' options available for selected time mode.
        val hourOptions = if (_isStartDateSelected.value == true) {
            getStartDateHourOptions(timeMode, currentState.showSingleDatePicker)
        } else {
            getNextDayHourOptions(timeMode, currentState.isWakeUpCallTimePicker)
        }

        if (hourOptions.isEmpty()) {
            // This should never happen since we disable AM/PM toggle
            // when both AM and PM are not available for the selected date.
            return
        }

        // Maintain the previous selected 'Hour' if it's still valid,
        // otherwise default to the first position.
        var hourPos = 0
        val defaultHourOfDay = hourOptions[hourPos].toInt()
        var hourOfDay = defaultHourOfDay
        if (hourOptions.contains(selectedHourString)) {
            // Persist the previous selected 'Hour' value.
            hourOfDay = selectedHourOfDay ?: defaultHourOfDay
            hourPos = hourOptions.indexOf(selectedHourString)
        }

        // Get the updated 'Minute' options available for selected time mode.
        val minuteOptions = if (!currentState.showSingleDatePicker &&
                _isStartDateSelected.value != false
        ) {
            getStartDateMinuteOptionsForTime(hourOfDay)
        } else {
            getNextDayMinuteOptions(hourOfDay, timeMode, currentState.isWakeUpCallTimePicker)
        }

        val minutePos = if (minuteOptions.contains(selectedMinuteString)) {
            // Persist the previous selected 'Minute' value.
            minuteOptions.indexOf(selectedMinuteString)
        } else {
            // Default to first position.
            0
        }

        updateState {
            copy(
                    hourOptions = hourOptions,
                    minuteOptions = minuteOptions,
                    mode = timeMode
            )
        }

        selectedMinutePos.value = minutePos
        _selectedHourPos.value = hourPos
    }

    /**
     * Callback when user taps 'Okay'.
     */
    fun onOkayClicked() {
        //Getting the selectedDate in the EEE, MMM d format (Ex.Mon, Jul 9)
        val selectedDate = if (_isStartDateSelected.value == true) {
            currentState.formattedStartDate
        } else {
            currentState.formattedNextDay
        }
        //If today is the last day of the year, then the year value of the next day should be
        // changed appropriately
        val selectedYear = if (_isStartDateSelected.value == true) {
            lowerBoundTime.get(Calendar.YEAR)
        } else {
            upperBoundTime.get(Calendar.YEAR)
        }
        selectedDate?.let {
            sendEvent(
                    TimePickerEvents.TimeSelectedEvent(
                            selectedDateTime = Calendar.getInstance().apply {
                                (selectedDateFormat.parse(it) ?: Date()).also { time = it }
                                set(Calendar.YEAR, selectedYear)
                                if (isTimeMode24H) {
                                    set(Calendar.HOUR_OF_DAY, selectedHourInt)
                                } else {
                                    set(Calendar.HOUR, selectedHourInt)
                                    set(Calendar.AM_PM, currentState.mode.ordinal)
                                }
                                set(Calendar.MINUTE, selectedMinuteInt)
                            },
                    )
            )
        }
    }

    /**
     * Callback when user taps 'Cancel'.
     */
    fun onCancelClicked() {
        sendEvent(TimePickerEvents.CancelEvent)
    }

    /**
     * This function returns the 12 or 24H value for the hour
     * value to be returned to the drop down list
     */
    private fun getHourFromList(hour: Int): String {
        return if (isTimeMode24H) {
            hour.toString()
        } else {
            hour.to12HourClock()
        }
    }

    /**
     * Returns the 'Hour' drop down options for a given time mode on the start date.
     */
    private fun getStartDateHourOptions(
            mode: TimeMode,
            showSingleDatePicker: Boolean
    ): List<String> {
        val minimumHour = lowerBoundTime[Calendar.HOUR_OF_DAY]

        val maximumHour = if (showSingleDatePicker) {
            // We have only one date picker, so we consider the maximum hour option from upperBoundTime
            upperBoundTime[Calendar.HOUR_OF_DAY]
        } else {
            // Max
            23
        }

        if (isTimeMode24H) {
            return (minimumHour..maximumHour).map { getHourFromList(it) }.toList()
        } else {
            return when (mode) {
                TimeMode.AM -> if (minimumHour < 12) {
                    (minimumHour..11).map { getHourFromList(it) }.toList()
                } else {
                    emptyList()
                }

                TimeMode.PM -> {
                    val minimumAllowableHour = if (minimumHour >= 12) {
                        // the minimum allowable 'Hour' is 12pm or later
                        minimumHour
                    } else {
                        // all PM hour's are selectable, ie. 12pm-11pm
                        12
                    }

                    (minimumAllowableHour..maximumHour).map {
                        getHourFromList(it)
                    }.toList()
                }
            }
        }
    }

    /**
     * Returns the 'Hour' drop down options for the next day
     */
    private fun getNextDayHourOptions(
            timeMode: TimeMode,
            isWakeUpCallTimePicker: Boolean
    ) = if (isWakeUpCallTimePicker) {
        getNextDayHourOptionsForWakeUpCallTime(timeMode)
    } else {
        getNextDayHourOptionsForArrivalTime()
    }

    /**
     * Returns the 'Hour' drop down options for the next day check-in.
     * default arrival time is after midnight
     *
     */
    private fun getNextDayHourOptionsForArrivalTime(): List<String> {
        val minHourOfDay = upperBoundTime[Calendar.HOUR_OF_DAY]
        return if (minHourOfDay <= 4) {
            (0..minHourOfDay).map { hourOfDay -> getHourFromList(hourOfDay) }.toList()
        } else {
            emptyList()
        }
    }

    /**
     * Returns the 'Hour' drop-down options for the next day for WakeUp Call Time. Maximum hour
     * will be 16 if its for the Check-Out day else 23.
     */
    private fun getNextDayHourOptionsForWakeUpCallTime(timeMode: TimeMode): List<String> {
        val maximumHour = upperBoundTime[Calendar.HOUR_OF_DAY]
        return if (isTimeMode24H) {
            (0..maximumHour).map { getHourFromList(it) }.toList()
        } else {
            val hourOptions = if (timeMode == TimeMode.AM) (0..11) else (12..maximumHour)
            return hourOptions.map { getHourFromList(it) }.toList()
        }
    }

    /**
     * Get next day minute options
     */
    private fun getNextDayMinuteOptions(
            hourOfDay: Int,
            selectedTimeMode: TimeMode? = null,
            isWakeUpCallTimePicker: Boolean
    ) = if (isWakeUpCallTimePicker) {
        getNextDayMinuteOptionsForWakeUpCallTime(hourOfDay, selectedTimeMode)
    } else {
        getNextDayMinuteOptionsForArrivalTime(hourOfDay)
    }

    /**
     * Returns the 'Minute' drop down options when the next day is selected as the wakeup call time
     * Support till 4PM on the next day
     * @param hourOfDay the hour of day (24-hour clock) these minute options apply to
     * @see Calendar.HOUR_OF_DAY
     *
     * @param selectedTimeMode If the selected time mode is AM and value shown for @param hourOfDay
     * is 16, then we should show all minute options. This value is only passed when there is any change in
     * time mode selection.
     */
    private fun getNextDayMinuteOptionsForWakeUpCallTime(
            hourOfDay: Int,
            selectedTimeMode: TimeMode?
    ): List<String> {
        return if (hourOfDay == 16) {
            if (selectedTimeMode != null && selectedTimeMode == TimeMode.AM) {
                DEFAULT_MINUTE_OPTIONS
            } else {
                listOf("00")
            }
        } else if (hourOfDay == 4) {
            if (selectedTimeMode != null && selectedTimeMode == TimeMode.PM) {
                listOf("00")
            } else {
                DEFAULT_MINUTE_OPTIONS
            }
        } else {
            DEFAULT_MINUTE_OPTIONS
        }
    }

    /**
     * Returns the 'Minute' drop down options when the next day is the selected arrival
     * time (ie. after midnight check-in).
     *
     * @param hourOfDay the hour of day (24-hour clock) these minute options apply to.
     * @see Calendar.HOUR_OF_DAY
     */
    private fun getNextDayMinuteOptionsForArrivalTime(hourOfDay: Int): List<String> {
        return when {
            // This would occur if the current time is already passed midnight
            lowerBoundTime.isSameDayAs(upperBoundTime) -> getLowerBoundMinuteOptions()
            hourOfDay == upperBoundTime[Calendar.HOUR_OF_DAY] -> listOf("00") // 4:00 AM is upper bound
            else -> DEFAULT_MINUTE_OPTIONS
        }
    }

    private fun getTimeModeForArrivalTime(defaultTimeMode: Int) =
            if (defaultTimeMode == Calendar.AM) {
                TimeMode.AM
            } else {
                TimeMode.PM
            }

    private fun getTimeModeForWakeUpCallTime(
            isStartDateSelected: Boolean,
            defaultTimeMode: Int
    ) =
            if (isStartDateSelected) {
                if (defaultTimeMode == Calendar.AM) {
                    TimeMode.AM
                } else {
                    TimeMode.PM
                }
            } else {
                //for the next day we can consider the time from morning
                TimeMode.AM
            }

    /**
     * Returns the 'Minute' drop down options when the start date is the selected arrival time.
     *
     * @param hourOfDay the hour of day (24-hour clock) these minute options apply to.
     * @see Calendar.HOUR_OF_DAY
     */
    private fun getStartDateMinuteOptionsForTime(hourOfDay: Int): List<String> {
        return when (hourOfDay) {
            lowerBoundTime[Calendar.HOUR_OF_DAY] -> getLowerBoundMinuteOptions()
            else -> DEFAULT_MINUTE_OPTIONS
        }
    }

    /**
     * The 'Minute' options when the lower bound 'Hour' and time mode are selected.
     *
     * For example, if the lower bound is 10:15AM (ie. earliest selectable time) and the
     * user selects 10 from 'Hour' and 'AM' for time mode then [15, 30, 45] are only
     * available 'Minute' options until another 'Hour', time mode, or date is selected.
     *
     * @return a list of 'Minute' options for the lower bound.
     */
    private fun getLowerBoundMinuteOptions(): List<String> {
        val minute = lowerBoundTime[Calendar.MINUTE]
        return when {
            minute == 0 -> DEFAULT_MINUTE_OPTIONS
            minute <= 15 -> listOf("15", "30", "45")
            minute <= 30 -> listOf("30", "45")
            minute <= 45 -> listOf("45")
            else -> emptyList() // Should never happen.
        }
    }

    /**
     * Converts a 24-hour click Hour value to readable 12-hour clock string value.
     */
    private fun Int.to12HourClock(): String {
        return when (this) {
            0 -> "12"
            in 1..12 -> this.toString()
            else -> (this - 12).toString() // 22 hour = 10 (PM)
        }
    }
}

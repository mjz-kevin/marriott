package com.marriott.mrt.v10.ui.common.calendar_view.adapter_items

import android.text.TextUtils
import androidx.annotation.ColorRes
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.android_components.MarriottStateGenericItem
import com.marriott.mrt.v10.core.util.DateUtils.getDayOfWeek
import com.marriott.mrt.v10.core.util.DateUtils.isDateBetween
import com.marriott.mrt.v10.core.util.DateUtils.isSameDayAs
import com.marriott.mrt.v10.core.util.DeviceUtils.dp
import com.marriott.mrt.v10.ui.common.calendar_view.CalendarDay
import java.util.Calendar

/**
 * Generic Recycler Item representation of a singular day in the calendar.
 *
 * @param currentCalendar - the calendar for the given day
 * @param calendarDayItemCallback - the callback for clicks
 * @param isEnabledInitial - whether this field is initially active or not
 */
data class CalendarDayItem(
    val currentCalendar: Calendar,
    val isRedesign: Boolean = false,
    private val dayContentDescription: String,
    private val calendarDayItemCallback: CalendarDayItemSelectedActions,
    private val isEnabledInitial: Boolean,
    private val isInitialLoading: Boolean = false,
    private val initialSubtext: String? = null,
    private val showHolidayOnSelectedDates: Boolean = false
) : MarriottStateGenericItem<CalendarDayItem.CalendarDayState>() {

    @ColorRes val shadowColor = if (isRedesign) R.color.action_tertiary else R.color.action_secondary
    val padding = if (isRedesign) 6.dp() else 8.dp()
    override fun buildInitialState() = CalendarDayState(
            isSaturday = currentCalendar.getDayOfWeek() == Calendar.SATURDAY,
            isSunday = currentCalendar.getDayOfWeek() == Calendar.SUNDAY,
            dayLabel = currentCalendar.get(Calendar.DAY_OF_MONTH).toString(),
            enabled = isEnabledInitial,
            isLoading = isInitialLoading,
            subText = initialSubtext,
            contentDescription = dayContentDescription,
            dateTextColor = getDateTextColor(
                    isHoliday = false,
                    dateTextColor = isEnabledInitial.getDayColor(),
                    holidayLabel = null,
                    showDaySelectedCircle = false,
                    holidayTextColor = getHolidayTextColor(null)
            ),
    )

    private var selectedStartDate: Calendar? = null
    private var selectedEndDate: Calendar? = null
    private var subTextColorRes: Int = R.color.action_disabled_alternate

    override fun getLayoutId() = R.layout.calendar_day_item_10
    override fun getItemActionCallback(): GenericItemActionCallback = calendarDayItemCallback
    override fun getItemId() = currentCalendar.hashCode()

    /**
     * Newly selected start and end date. Start Date cannot be null
     * but the End Date CAN be null as end dates are cleared when new start dates are selected
     */
    fun setStartEndDate(newStartDate: Calendar?, newEndDate: Calendar?) {
        selectedStartDate = newStartDate
        selectedEndDate = newEndDate
        processStartAndEndDates()
    }

    fun setEnabled(enabled: Boolean) {
        updateState {
            copy(
                enabled = enabled,
                shouldShowHolidayWhenOnlyDisplayingDate = enabled,
                shouldShowHolidayWhenDisplayingDateAndPrice = enabled,
                dateTextColor = if (enabled) getDateTextColor() else false.getDayColor()
            )
        }
    }

    fun setLoading(loading: Boolean) = updateState {
        val subText = if (loading) {
            null
        } else {
            currentState.subText
        }
        copy(
                isLoading = loading,
                subText = subText,
                showDateOnly = shouldShowDateOnly(subText = subText, isLoading = loading),
                shouldShowHolidayWhenOnlyDisplayingDate = showHolidayWhenOnlyDisplayingDate(
                    showDateOnly = shouldShowDateOnly(subText = subText, isLoading = loading),
                ),
                shouldShowHolidayWhenDisplayingDateAndPrice = showHolidayWhenDisplayingDateAndPrice(
                        currentState.showDaySelectedCircle,
                        currentState.showStartSelectedShadow,
                        currentState.showEndSelectedShadow,
                        showDateOnly = shouldShowDateOnly(subText = subText, isLoading = loading)
                )
        )
    }

    /**
     * set the holiday data
     */
    fun setCalendarHoliday(calendarHolidayDayModel: CalendarHolidayDayModel) {
        if (!currentState.enabled) {
            return
        }
        updateState {
            copy(
                    isHoliday = calendarHolidayDayModel.isHoliday,
                    holidayLabel = calendarHolidayDayModel.description,
                    holidayTextColor = getHolidayTextColor(calendarHolidayDayModel.isHoliday),
                    dateTextColor = getDateTextColor(
                            isHoliday = calendarHolidayDayModel.isHoliday,
                            holidayLabel = calendarHolidayDayModel.description,
                            holidayTextColor = getHolidayTextColor(calendarHolidayDayModel.isHoliday)
                    ),
                    shouldShowHolidayWhenOnlyDisplayingDate = showHolidayWhenOnlyDisplayingDate(
                            holidayLabel = calendarHolidayDayModel.description
                    ),
                    shouldShowHolidayWhenDisplayingDateAndPrice = showHolidayWhenDisplayingDateAndPrice(
                            currentState.showDaySelectedCircle,
                            currentState.showStartSelectedShadow,
                            currentState.showEndSelectedShadow,
                            holidayLabel = holidayLabel
                    )
            )
        }
    }

    fun setCalendarDay(day: CalendarDay) {
        day.subTextColorRes?.let {
            subTextColorRes = it
        }
        val mEnabled = day.enabled ?: currentState.enabled
        val mIsLoading = day.loading == true
        val mSubText = day.subText.orEmpty()

        val mDayCD = day.subTextContentDescription?.let {
            listOf(dayContentDescription, it).joinToString()
        } ?: currentState.contentDescription

        updateState {
            copy(
                    subText = mSubText,
                    subTextColor = subTextColorRes,
                    contentDescription = mDayCD,
                    isLoading = mIsLoading,
                    enabled = mEnabled,
                    showDateOnly = shouldShowDateOnly(mEnabled, mSubText, mIsLoading),
                    shouldShowHolidayWhenOnlyDisplayingDate = showHolidayWhenOnlyDisplayingDate(
                            showDateOnly = shouldShowDateOnly(mEnabled, mSubText, mIsLoading),
                    ),
                    shouldShowHolidayWhenDisplayingDateAndPrice = showHolidayWhenDisplayingDateAndPrice(
                            currentState.showDaySelectedCircle,
                            currentState.showStartSelectedShadow,
                            currentState.showEndSelectedShadow,
                            showDateOnly = shouldShowDateOnly(mEnabled, mSubText, mIsLoading)
                    )
            )
        }

        processStartAndEndDates()
    }

    /***
     * return whether to display the holiday label when the UI state is set to display only the date.
     */
    private fun showHolidayWhenOnlyDisplayingDate(
            holidayLabel: String? = currentState.holidayLabel,
            showDaySelectedCircle: Boolean = currentState.showDaySelectedCircle,
            showDateOnly: Boolean = currentState.showDateOnly,
            showStartSelectedShadow: Boolean = currentState.showStartSelectedShadow,
            showEndSelectedShadow: Boolean = currentState.showEndSelectedShadow
    ): Boolean {
        return !TextUtils.isEmpty(holidayLabel) && showDateOnly &&
                ((!showDaySelectedCircle && !showStartSelectedShadow &&
                !showEndSelectedShadow) || showHolidayOnSelectedDates)
    }

    /***
     * return whether to display the holiday label when the UI state is set to display the date and price.
     */
    private fun showHolidayWhenDisplayingDateAndPrice(
            showDaySelectedCircle: Boolean,
            showStartSelectedShadow: Boolean,
            showEndSelectedShadow: Boolean,
            showDateOnly: Boolean = currentState.showDateOnly,
            holidayLabel: String? = currentState.holidayLabel
    ): Boolean {
        return holidayLabel?.isNotEmpty() == true && !showDateOnly && ((!showDaySelectedCircle && !showStartSelectedShadow && !showEndSelectedShadow) || this.showHolidayOnSelectedDates)
    }

    /***
     * If the date is a holiday, then it returns the holiday text color (typically a red/orange).
     * Otherwise returns the standard date color (typically black/white).
     */
    private fun getDateTextColor(
            isHoliday: Boolean? = currentState.isHoliday,
            dateTextColor: Int = currentState.dateTextColor,
            holidayLabel: String? = currentState.holidayLabel,
            showDaySelectedCircle: Boolean = currentState.showDaySelectedCircle,
            holidayTextColor: Int = currentState.holidayTextColor,
    ): Int {
        if (holidayLabel != null &&
                isHoliday == true &&
                !showDaySelectedCircle
        ) {
            return holidayTextColor
        }
        return dateTextColor
    }

    /***
     * return the text color of holiday label.
     */
    private fun getHolidayTextColor(isHoliday: Boolean?) = when (isHoliday) {
            true -> R.color.date_picker_holiday_text
            false -> R.color.default_text
            else -> android.R.color.transparent
    }

    private fun Boolean?.getDayColor(): Int =
            if (this == true) R.color.action_background else R.color.action_disabled

    private fun shouldShowDateOnly(
            enabled: Boolean = currentState.enabled,
            subText: String? = currentState.subText,
            isLoading: Boolean = currentState.isLoading
    ) = !enabled || (enabled && subText == null && !isLoading)

    /**
     * Function that takes the start and end dates provided and updates the UI of the day item to
     * adhere to what is selected. Primarily hides and shows views and updates colors.
     */
    private fun processStartAndEndDates() {
        if (selectedStartDate == null) {
            updateToNotSelectedDate()

        } else if (currentCalendar isSameDayAs selectedStartDate!!) {
            // this item is the start date
            updateToStartDate()

        } else if (selectedEndDate != null && currentCalendar isSameDayAs selectedEndDate!!) {
            // this item is the end date
            updateToEndDate()

        } else if (selectedEndDate != null &&
                currentCalendar.isDateBetween(selectedStartDate!!, selectedEndDate!!)
        ) {
            // we are within the range selected.
            updateToSelectedRangeDate()

        } else {
            // remove all colors and shading
            // we are within the range selected.
            updateToNotSelectedDate()
        }
    }

    /***
     * update to the selected range status
     */
    private fun updateToSelectedRangeDate() {
        updateState {
            copy(
                    showStartSelectedShadow = true,
                    showEndSelectedShadow = true,
                    showDaySelectedCircle = false,
                    dateTextColor = getDateTextColor(
                            dateTextColor = R.color.action_background,
                            showDaySelectedCircle = false
                    ),
                    shouldShowHolidayWhenOnlyDisplayingDate = showHolidayWhenOnlyDisplayingDate(
                            showDaySelectedCircle = false,
                            showStartSelectedShadow = true,
                            showEndSelectedShadow = true
                    ),
                    shouldShowHolidayWhenDisplayingDateAndPrice = showHolidayWhenDisplayingDateAndPrice(
                            showDaySelectedCircle = false,
                            showStartSelectedShadow = true,
                            showEndSelectedShadow = true
                    ),
            )
        }
    }

    /***
     * update to the selected end status
     */
    private fun updateToEndDate() {
        updateState {
            copy(
                    showStartSelectedShadow = true,
                    showEndSelectedShadow = false,
                    showDaySelectedCircle = true,
                    subTextColor = R.color.brand_action_reverse,
                    dateTextColor = getDateTextColor(
                            dateTextColor = R.color.brand_action_reverse,
                            showDaySelectedCircle = true
                    ),
                    shouldShowHolidayWhenOnlyDisplayingDate = showHolidayWhenOnlyDisplayingDate(
                            showDaySelectedCircle = true,
                            showStartSelectedShadow = true,
                            showEndSelectedShadow = false
                    ),
                    shouldShowHolidayWhenDisplayingDateAndPrice = showHolidayWhenDisplayingDateAndPrice(
                            showDaySelectedCircle = true,
                            showStartSelectedShadow = true,
                            showEndSelectedShadow = false
                    ),
            )
        }
    }

    /***
     * update to the selected start status
     */
    private fun updateToStartDate() {
        updateState {
            copy(
                    showStartSelectedShadow = false,
                    showEndSelectedShadow = selectedEndDate != null,
                    showDaySelectedCircle = true,
                    subTextColor = R.color.brand_action_reverse,
                    dateTextColor = getDateTextColor(
                            dateTextColor = R.color.brand_action_reverse,
                            showDaySelectedCircle = true
                    ),
                    shouldShowHolidayWhenOnlyDisplayingDate = showHolidayWhenOnlyDisplayingDate(
                            showDaySelectedCircle = true,
                            showStartSelectedShadow = false,
                            showEndSelectedShadow = selectedEndDate != null
                    ),
                    shouldShowHolidayWhenDisplayingDateAndPrice = showHolidayWhenDisplayingDateAndPrice(
                            showDaySelectedCircle = true,
                            showStartSelectedShadow = false,
                            showEndSelectedShadow = selectedEndDate != null
                    ),
            )
        }
    }

    /***
     * update to not selected status
     */
    private fun updateToNotSelectedDate() {
        updateState {
            copy(
                    showStartSelectedShadow = false,
                    showEndSelectedShadow = false,
                    showDaySelectedCircle = false,
                    subTextColor = subTextColorRes,
                    dateTextColor = getDateTextColor(
                            dateTextColor = enabled.getDayColor(),
                            showDaySelectedCircle = false
                    ),
                    shouldShowHolidayWhenOnlyDisplayingDate = showHolidayWhenOnlyDisplayingDate(
                            showDaySelectedCircle = false,
                            showStartSelectedShadow = false,
                            showEndSelectedShadow = false
                    ),
                    shouldShowHolidayWhenDisplayingDateAndPrice = showHolidayWhenDisplayingDateAndPrice(
                            showDaySelectedCircle = false,
                            showStartSelectedShadow = false,
                            showEndSelectedShadow = false
                    ),
            )
        }
    }

    /**
     * Data Class used to represent the state of the Calendar items.
     * Combining them into one state object makes them easier to manage and keep into sync.
     */
    data class CalendarDayState(
            val isSaturday: Boolean,
            val isSunday: Boolean,
            val dayLabel: String,
            val enabled: Boolean,
            val contentDescription: String,
            val dateTextColor: Int,
            val showStartSelectedShadow: Boolean = false,
            val showEndSelectedShadow: Boolean = false,
            val showDaySelectedCircle: Boolean = false,
            val subTextColor: Int = R.color.action_disabled_alternate,
            val isLoading: Boolean = false,
            val showDateOnly: Boolean = true,
            val subText: String? = null,
            val isHoliday: Boolean? = null,
            // control whether the holiday label is displayed when the ui state is that only displaying date.
            val shouldShowHolidayWhenOnlyDisplayingDate: Boolean = false,
            // control whether the holiday label is displayed when the ui state is that displaying date and price.
            val shouldShowHolidayWhenDisplayingDateAndPrice: Boolean = false,
            // holiday label text.
            val holidayLabel: String? = null,
            // holiday label textColor
            val holidayTextColor: Int = android.R.color.transparent,
    )
}

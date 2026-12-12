package com.marriott.mrt.v10.core.util

import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.IntegerConstants
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.util.DateUtils.formatOrNull
import org.apache.commons.lang3.time.DateUtils
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.regex.Pattern
import kotlin.math.abs

/**
 * Items, functions, etc in this class should be extensions on Date, Calendar, etc.
 * Formatting dates with formatters should be placed in MRTDateResolver
 */
object DateUtils {
    const val MAGLEV_DATE_TIME_ZONE_FORMAT = "yyyy-MM-dd HH:mm:ss.SSS"
    const val DATE_REGEX = "[0-9]{4}-[0-9]{2}-[0-9]{2}"
    const val MINUTES_IN_HOUR = 60
    const val MILLISECONDS_IN_SECOND = 1000
    private const val NUMBER_OF_WEEK_NIGHTS = 5
    private const val THREE_DAYS = 3

    /**
     * Utility that checks to see if the provided TimeStamp is within 1 year of the current date.
     */
    fun Long.isWithinOneYear(): Boolean {
        val oneYearCal = Calendar.getInstance().apply {
            add(Calendar.YEAR, 1)

            set(Calendar.HOUR_OF_DAY, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
        }

        return this < oneYearCal.timeInMillis
    }

    /**
     * Extension function to check if the provided calendar is within one minute
     * of the other calendar.
     */
    fun Calendar.isWithinOneMinute(otherTime: Calendar): Boolean {
        return abs(timeInMillis - otherTime.timeInMillis) <= 60000
    }

    /**
     * Extension function to check if the provided calendar is within the [threshold]
     * of the other calendar.
     *
     * @param otherTime - the other calendar to compare against
     * @param threshold - the time in milliseconds between the two calendars
     */
    fun Calendar.isWithin(otherTime: Calendar, threshold: Long): Boolean {
        return abs(timeInMillis - otherTime.timeInMillis) <= threshold
    }

    /**
     * Extension function to check if the provided calendar day is the same month(based on date)
     * as the other date provided.
     */
    infix fun Calendar.isSameMonthAs(otherCal: Calendar): Boolean {
        return this[Calendar.ERA] == otherCal[Calendar.ERA] &&
                this[Calendar.YEAR] == otherCal[Calendar.YEAR] &&
                this[Calendar.MONTH] == otherCal[Calendar.MONTH]
    }

    /**
     * Extension function to check if the provided calendar day is the same day(based on date)
     * as the other date provided.
     */
    infix fun Calendar.isSameDayAs(otherCal: Calendar): Boolean {
        return this[Calendar.ERA] == otherCal[Calendar.ERA] &&
                this[Calendar.YEAR] == otherCal[Calendar.YEAR] &&
                this[Calendar.DAY_OF_YEAR] == otherCal[Calendar.DAY_OF_YEAR]
    }

    /**
     * Extension function to check if the provided date is between a provided start and end date
     * This is inclusive of the start and the end date.
     */
    fun Calendar.isDateBetween(startCal: Calendar, endCal: Calendar) =
            this.time.isDateBetween(startCal.time, endCal.time)

    /**
     * Extension function to check if the provided date is between a provided start and end date
     * This is inclusive of the start and the end date.
     */
    fun Date.isDateBetween(startDate: Date, endDate: Date): Boolean {
        return (this.before(endDate) && this.after(startDate)) ||
                DateUtils.isSameDay(this, startDate) ||
                DateUtils.isSameDay(this, endDate)
    }

    /**
     * Sets the date to the last day of the month at 11:59:59.999 PM from a Date object.
     */
    fun Date.setToLastDayOfMonth(): Date = toCalendar().setToLastDayOfMonth().time

    /**
     * Sets the date to the last day of the month at 11:59:59.999 PM from a Calendar object.
     */
    fun Calendar.setToLastDayOfMonth() = apply {
        val lastDayOfTheMonth = getActualMaximum(Calendar.DAY_OF_MONTH)
        set(Calendar.DAY_OF_MONTH, lastDayOfTheMonth)
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }

    /**
     * Returns true if this date is in the future (after the current datetime).
     */
    fun Date.isInFuture() = this >= Date()

    /**
     * Returns true if this date is in the future of start Date.
     */
    fun Date.isInFutureFromDate(startDate: Date) = this >= startDate

    /**
     * Utility to check if the provided date is the same day as today.
     */
    fun Date.isToday(): Boolean {
        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.DST_OFFSET, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
        }

        val startCal = Calendar.getInstance().apply {
            timeInMillis = this@isToday.time
        }

        return startCal isSameDayAs todayCal
    }

    /**
     * Utility to check if the provided date is yesterday.
     */
    fun Date.isYesterday(): Boolean {
        val dateCal = Calendar.getInstance().apply {
            timeInMillis = this@isYesterday.time
        }

        return dateCal.isYesterday()
    }

    /**
     * utility to check if the provided Calendar is set to the same day as today.
     */
    fun Calendar.isToday(): Boolean {
        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.DST_OFFSET, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
        }

        return this isSameDayAs todayCal
    }

    /**
     * utility to check if the provided Calendar is set to the same day as yesterday.
     */
    fun Calendar.isYesterday(): Boolean {
        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.DST_OFFSET, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
            add(Calendar.DAY_OF_YEAR, -1)
        }

        return this isSameDayAs todayCal
    }

    /**
     * Returns true if the date represented by Long is within [number] of days.
     */
    fun Long.isWithinXDays(number: Int): Boolean {
        val today = getTodayCalendar(adjustForDST = false)
        val future = Calendar.getInstance()
        future.add(Calendar.DATE, number)
        return this in today.timeInMillis..future.timeInMillis
    }

    /**
     * Returns true if this date was [numberOfDays] ago or more from today.
     *
     * Given 30 days, if this date is 2023.01.01 and today is 2023.02.06, return true.
     * Given 100 days, if this date is 2023.01.01 and today is 2023.02.06, return false.
     *
     * @param numberOfDays the number of days ago
     */
    fun Long.hasElapsedNDaysToToday(numberOfDays: Int): Boolean {
        val today = ZonedDateTime.now().plusDays((-numberOfDays).toLong())
        return this < today.toInstant().toEpochMilli()
    }

    /**
     * Extension function that calculates the number of nights between two calendars.
     *
     * @param defaultNights the number of nights returned when [endDate] is null or the same as today.
     */
    fun Calendar.calculateNumberOfNights(endDate: Calendar?, defaultNights: Int = 1): Int {
        if (endDate == null || this.isSameDayAs(endDate)) {
            return defaultNights
        }

        val start = this.clone() as Calendar
        //ensure the time is 0
        start.set(Calendar.HOUR_OF_DAY, 0)
        start.set(Calendar.DST_OFFSET, 0)
        start.clear(Calendar.MINUTE)
        start.clear(Calendar.SECOND)
        start.clear(Calendar.MILLISECOND)

        val end = endDate.clone() as Calendar
        //ensure the time is 0
        end.set(Calendar.HOUR_OF_DAY, 0)
        end.set(Calendar.DST_OFFSET, 0)
        end.clear(Calendar.MINUTE)
        end.clear(Calendar.SECOND)
        end.clear(Calendar.MILLISECOND)

        val msPerDay = 1000 * 60 * 60 * 24
        return ((end.timeInMillis - start.timeInMillis) / msPerDay).toInt()

    }

    /**
     * Extension function that calculates the number of nights between two Dates.
     *
     * @param defaultNights the number of nights returned when [endDate] is null or the same as today.
     */
    fun Date.calculateNumberOfNights(endDate: Date?, defaultNights: Int = 1): Int {
        return toCalendar().calculateNumberOfNights(endDate?.toCalendar(), defaultNights)
    }

    /**
     * Extension function to check if the date is the first date of the month
     */
    fun Calendar.isFirstDayOfMonth() =
            getActualMinimum(Calendar.DAY_OF_MONTH) == get(Calendar.DAY_OF_MONTH)

    /**
     * Returns the first day to appear in current month of the calendar
     */
    fun Calendar.firstDayOfMonth(): Calendar {
        return (this.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.DST_OFFSET, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
            set(Calendar.DAY_OF_MONTH, getActualMinimum(Calendar.DAY_OF_MONTH))
        }
    }

    /**
     * Returns the last day to appear in current month of the calendar
     */
    fun Calendar.lastDayOfMonth(): Calendar {
        return (this.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.DST_OFFSET, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)

            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
        }
    }

    /**
     * Gets the Integer representation for the month. ex. January -> 1
     */
    fun Calendar.getMonth(): Int = get(Calendar.MONTH) + 1

    /**
     * Gets the Integer representation for the day of the month. ex. December 19 -> 19
     */
    fun Calendar.getDayOfMonth(): Int = get(Calendar.DAY_OF_MONTH)

    /**
     * Gets the day of the week for the provided date. Integer representing Mon-Sun
     */
    fun Calendar.getDayOfWeek() = get(Calendar.DAY_OF_WEEK)

    /**
     * Gets the year for the provided date. ex. 2021
     */
    fun Calendar.getYear() = get(Calendar.YEAR)

    /**
     * Gets the month.
     */
    fun Calendar.month(): Calendar {
        return (this.clone() as Calendar).apply {
            clear(Calendar.DAY_OF_YEAR)
            set(Calendar.HOUR_OF_DAY, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
        }
    }

    /**
     * Gets the day.
     */
    fun Calendar.day(): Calendar {
        return (this.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.DST_OFFSET, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
        }
    }

    /**
     * Returns the calendar representing today at a time of 0.
     *
     * @param adjustForDST - will adjust for DST if true
     *
     */
    fun getTodayCalendar(adjustForDST: Boolean = true): Calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        if (adjustForDST) {
            set(Calendar.DST_OFFSET, 0)
        }
        clear(Calendar.MINUTE)
        clear(Calendar.SECOND)
        clear(Calendar.MILLISECOND)
    }

    /**
     * Returns the calendar representing tomorrow at a time of 0.
     */
    fun getTomorrowCalendar(): Calendar = getDayFromToday(1)

    /**
     * Returns the calendar representing the number of days from today.
     */
    fun getDayFromToday(days: Int): Calendar = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, days)

        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.DST_OFFSET, 0)
        clear(Calendar.MINUTE)
        clear(Calendar.SECOND)
        clear(Calendar.MILLISECOND)
    }

    /**
     * Returns the calendar representing the next day
     */
    fun getNextCalendarDay(startDate: Calendar): Calendar = Calendar.getInstance().apply {
        time = startDate.time
        clear(Calendar.MINUTE)
        clear(Calendar.SECOND)
        clear(Calendar.MILLISECOND)
        clear(Calendar.HOUR_OF_DAY)
        add(Calendar.DAY_OF_MONTH, 1)
    }

    /**
     * Utility to get Calendar Instance from Date object.
     *
     * @return Calendar representation of Date
     */
    fun Date.toCalendar(): Calendar {
        return Calendar.getInstance().apply {
            time = this@toCalendar
        }
    }

    /**
     * Utility to get Calendar Instance from a Long.
     *
     * @return Calendar representation of this Long
     */
    fun Long.toCalendar(): Calendar {
        return Calendar.getInstance().apply {
            timeInMillis = this@toCalendar
        }
    }

    /**
     * Utility to format date or return null if formatting fails
     *
     * @return String representation of the date passed in.
     */
    fun SimpleDateFormat.formatOrNull(date: Long): String? =
            try {
                this.format(date)
            } catch (error: Exception) {
                CrashReporter.logWarning(
                        title = "Date Format Exception",
                        message = "Failed to format Long into Date",
                        properties = mapOf(
                                "date" to date.toString()
                        ),
                        throwable = error
                )
                null
            }

    /**
     * Utility to check whether Date is with in 72 Hours
     */
    fun Date.isWithin72Hours(timeZone: TimeZone = TimeZone.getDefault()) =
            isWithinDaysFromNow(THREE_DAYS, timeZone)

    /**
     * Check if the Date falls within the number of [days] from now in the future.
     */
    fun Date.isWithinDaysFromNow(days: Int, timeZone: TimeZone = TimeZone.getDefault()): Boolean {
        val now = Calendar.getInstance(timeZone, Locale.getDefault())
        val daysFromNow = Calendar.getInstance(timeZone, Locale.getDefault())
        daysFromNow.add(Calendar.DAY_OF_YEAR, days)
        return this.toCalendar().isDateBetween(now, daysFromNow)
    }

    /**
     * Searches the date or time in a string and formats it according given date format
     *  @return formatted date in a text
     *
     *  Example
     *  If String Provided has the following body: "Your content with 10-19-21:00:00:00" The output would find
     *  the date in the text and replace it with a human readable one based on the date formatter provided.
     */
    fun searchAndFormatDateTime(
            content: String,
            simpleDateFormat: SimpleDateFormat,
            regex: String,
            sourceFormat: String,
            targetFormat: String
    ): String? {
        var formattedContent: String? = null
        val previousPattern = simpleDateFormat.toPattern()
        try {
            val matcher = Pattern.compile(regex).matcher(content)
            if (matcher.find()) {
                val firstMatch = matcher.group()
                simpleDateFormat.applyPattern(sourceFormat)
                val startDate = simpleDateFormat.parse(firstMatch)
                simpleDateFormat.applyLocalizedPattern(targetFormat)
                val format = startDate?.let { date ->
                    simpleDateFormat.format(date)
                }
                formattedContent = format?.let {
                    content.replace(firstMatch, it)
                }
            }
        } finally {
            simpleDateFormat.applyPattern(previousPattern)
        }
        return formattedContent
    }

    /**
     * @returns if the stay is weekend, weekday or both
     */
    fun getWeekdayOrWeekendStayText(startDate: Calendar, endDate: Calendar): String {
        val noOfDates = startDate.calculateNumberOfNights(endDate)
        return if (noOfDates > NUMBER_OF_WEEK_NIGHTS) {
             StringConstants.WEEKDAY_AND_WEEKEND_STAY
        } else {
            var containsWeekEnd = false
            var containsWeekDay = false
            val dateIterator = DateIterator(startDate, endDate)
            while (dateIterator.hasNext()) {
                if (dateIterator.next().isWeekend()) {
                    containsWeekEnd = true
                } else {
                    containsWeekDay = true
                }
                if (containsWeekDay && containsWeekEnd) {
                    return StringConstants.WEEKDAY_AND_WEEKEND_STAY
                }
            }

            if (containsWeekDay) {
                StringConstants.WEEKDAYS_ONLY
            } else {
                StringConstants.WEEKEND_ONLY
            }
        }
    }

    fun getDayOfWeekText(date: Date): String = SimpleDateFormat("EEEE", Locale.US).format(date)

    /**
     * Calculate the K Date, the last day allowed to be queried by the eAPI
     */
    fun getKDate(): Calendar = getTodayCalendar().apply {
        add(Calendar.DAY_OF_YEAR, (356 - Calendar.getInstance().getDayOfWeek()))
    }

    private fun Calendar.isWeekend() =
            getDayOfWeek().run {
                this == Calendar.SATURDAY || this == Calendar.SUNDAY
            }

    /**
     * Method takes [java.util.Date] object and check the year.
     *
     * @param date
     * - date object to check the current year.
     *
     * @return
     */
    fun isCurrentYear(date: Date?): Boolean {
        if (date == null) {
            return false
        }
        val currentCalendar = Calendar.getInstance(Locale.getDefault())
        val apiCalendar = Calendar.getInstance()
        apiCalendar.time = date
        return currentCalendar[Calendar.YEAR] == apiCalendar[Calendar.YEAR]
    }

    /**
     * Method takes date format and returns Date String
     * @param pattern - Date format
     *
     * @return Current date in String format
     */
    fun getCurrentDate(pattern: String?): String {
        return SimpleDateFormat(pattern, Locale.US).format(Date())
    }

    /**
     * Converts the DateTime received from Freedom Pay (ex:2019-10-01T17:37:52.2812802Z) to
     * Milliseconds
     *
     * @param dateTime - dateTime String
     *
     * @return convertedTime in millisec
     */
    fun convertFPDateTimeToMilliSeconds(dateTime: String?): Long {
        var dateTimeStr = dateTime
        var millis = IntegerConstants.ZERO_SECOND.toLong()
        val date: Date?
        try {
            dateTimeStr = dateTimeStr?.replace('T', StringConstants.SPACE_CHAR)
            dateTimeStr = dateTimeStr?.replace("Z", StringConstants.EMPTY_STRING)
            val stringToDate: DateFormat = SimpleDateFormat(MAGLEV_DATE_TIME_ZONE_FORMAT, Locale.US)
            date = stringToDate.parse(dateTimeStr.toString())
            if (date != null) {
                millis = date.time
            }
        } catch (ex: Exception) {
            TLogger.e(DateUtils::class.simpleName, ex.message)
        }

        return millis
    }

    /**
     * Check if the start and end dates for a Trip make it an "active" trip.
     *
     * @param startDate the start date of the Trip
     * @param endDate the end date of the Trip
     *
     * @return true if the start date is within 72 hours or today is within the start and end dates.
     */
    fun isActiveTrip(startDate: Date?, endDate: Date?): Boolean {
        if (startDate == null || endDate == null) {
            return false
        }
        val currentDateWithoutTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.DST_OFFSET, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
        }.time
        return startDate.isWithin72Hours() || currentDateWithoutTime.isDateBetween(
                startDate, endDate
        )
    }

    /**
     *
     * @return the current date in Chinese Timezone - GMT + 8
     */
    fun getCurrentDateTimeInChineseTimezone(): String? {
        val fromTimeZone = "GMT+8"
        val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val date = Date()
        format.timeZone = TimeZone.getTimeZone(fromTimeZone)
        return format.format(date)
    }

    /**
     * Utility to get Date Instance from Long object.
     */
    @Deprecated("using LocalDate or LocalDateTime instead of Date")
    fun Long.toDate(): Date = Calendar.getInstance().apply { timeInMillis = this@toDate }.time

    fun Long.toLocalDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

    /**
     * Helper to get Y:years, M:months, D:days between 2 dates. If endDate not passed will calculate between
     * startDate and currentDate
     */
    fun getYMDBetweenDates(startDate: String, endDate: String? = null): Period? {
        val startLocalDate = LocalDate.parse(startDate)
        val endLocalDate = if (endDate.isNullOrEmpty()) {
            LocalDate.now()
        } else {
            LocalDate.parse(endDate)
        }

        return Period.between(startLocalDate, endLocalDate)
    }

    /**
     * Helper to return the Boolean value is After Or Equal Date or not
     * @param startDate
     * @param endDate
     * @param pattern
     * @return
     */
    fun isEqualOrAfterDate(startDate: String, endDate: String, pattern: String): Boolean {
        val format = DateTimeFormatter.ofPattern(pattern)
        val startLocalDate = LocalDate.parse(startDate, format)
        val endLocalDate = LocalDate.parse(endDate, format)
        return startLocalDate.isAfter(endLocalDate) || startLocalDate.isEqual(endLocalDate)
    }

    /**
     * Helper to check if the startDateTime is After Or Equal to endDateTime. This should be used when
     * the dates have a time component to them and no timezone.
     * @param startDateTime
     * @param endDateTime
     * @param pattern
     * @return true if startDateTime is after or equal to endDateTime
     */
    fun isEqualOrAfterDateTime(
            startDateTime: String,
        endDateTime: String,
        pattern: String
    ): Boolean {
        val format = DateTimeFormatter.ofPattern(pattern)
        val startLocalDate = LocalDateTime.parse(startDateTime, format)
        val endLocalDate = LocalDateTime.parse(endDateTime, format)
        return startLocalDate.isAfter(endLocalDate) || startLocalDate.isEqual(endLocalDate)
    }

    /**
     * Calculate the number of days from now to future
     * @param future the date in the future
     * @return Return the count of days
     */
    fun getDaysFromNowToFuture(future: Date?): Int {
        val now = getTodayCalendar().time
        return now.calculateNumberOfNights(future)
    }

    /**
     * Returns the time offset between the device's current time and UTC in +/- minutes
     */
    fun calculateTimeOffsetInMinutes(): Int {
        val timeZone = TimeZone.getDefault()
        val offsetInMilli = timeZone.getOffset(System.currentTimeMillis())
        return (offsetInMilli / MILLISECONDS_IN_SECOND / MINUTES_IN_HOUR)
    }

    /**
     * Method to check if the date is already expired
     * @param date String
     * @return true if the date was in the past
     */
    fun isPastDate(date: String): Boolean {
        try {
            val parsedDate = LocalDate.parse(date)
            val today = LocalDate.now()
            val daysRemaining = ChronoUnit.DAYS.between(today, parsedDate)
            return daysRemaining < 0
        } catch (_: Exception) {
            return false
        }
    }
}

/**
 * Returns a formatted datestring based on this [SimpleDateFormat].
 * If there is an issue with parsing / formatting the date then will return the [Long] data available.
 * If there is NO date data available will return "null" string.
 * Analytics team has requested this handling in error / edge case scenarios.
 *
 * @param dateToFormat the check-in / check-out date for the reservation to format
 */
fun SimpleDateFormat.getFormattedDate(dateToFormat: Long?): String =
        dateToFormat?.let {
            this.formatOrNull(it)
        } ?: dateToFormat.toString()

/**
 * Utility class for iterating through two dates one day at a time.
 */
class DateIterator(val startDate: Calendar, private val endDateInclusive: Calendar) :
    Iterator<Calendar> {
    private var currentDate = startDate.clone() as Calendar

    override fun hasNext() = currentDate <= endDateInclusive

    override fun next(): Calendar {
        val next = currentDate.clone() as Calendar
        currentDate.apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.DST_OFFSET, 0)
        }
        return next
    }
}

package com.marriott.mrt.v10.core.util.date

import androidx.annotation.StringRes
import com.marriott.mrt.R
import java.text.SimpleDateFormat
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

interface MRTDateResolver {

    /**
     * Parse String dates from the API in this format: "yyyy-MM-dd"
     *
     * @param date String to parse.
     * @return parsed Date, null if something went wrong.
     */
    fun genericDateParse(date: String): Date?

    /**
     * Parse String time from the API in this format: "HH:mm:ss"
     *
     * @param date String to parse.
     * @return parsed Date, null if something went wrong.
     */
    fun genericTimeParse(time: String): Date?

    /**
     * Parse String dates and times from the API in this format: "yyyy-MM-dd hh:mm:ss"
     *
     * @param date String to parse.
     * @param time String to parse.
     * @return parsed Date, null if something went wrong.
     */
    fun genericDateTimeParse(date: String, time: String): Date?

    /**
     * Parse String dates and times with specified time zone
     * from the API in this format: "yyyy-MM-dd hh:mm:ss"
     *
     * @param date String to parse.
     * @param time String to parse.
     * @param timeZone the timezone of the date / time
     * @return parsed Date, null if something went wrong.
     */
    fun genericDateTimeParse(date: String, time: String, timeZone: TimeZone): Date?

    /**
     * Parse String dates from deep links in this format: "MMddyyyy"
     *
     * @param date String to parse.
     * @return parsed Date, null if something went wrong.
     */
    fun genericDeepLinkDateParse(date: String): Date?

    /**
     * Parse dates to string using format provided
     * @param date - String to parse.
     * @param formatResolver -- provide date format such as "yyyy-MM-dd"
     * @return parsed String, null if something went wrong.
     */
    fun dateToString(
            date: Date = Date(),
            @StringRes formatResolver: Int = R.string.API_DEFAULT_FORMAT
    ): String?

    /**
     * Parse datestring to Date using format provided
     * @param dateString - String to parse to date
     * @param formatResolver -- provide date format such as "yyyy-MM-dd"
     * @param timeZone - provide time zone if the date time has to be parsed w.r.t device time zone
     * @return parsed String, null if something went wrong.
     */
    fun stringToCalendar(
            dateString: String,
            @StringRes formatResolver: Int = R.string.API_DEFAULT_FORMAT,
            timeZone: TimeZone? = null
    ): Calendar?

    /**
     * Change the date string format to the new Date format. Parse date string to Date and then
     * convert it to the Date format provided.
     *
     * @param inputDateString - String to parse to date
     * @param inputFormatResolver -- provide date format such as "yyyy-MM-dd"
     * @param outputFormatResolver -- provide date format such as "yyyy-MM-dd"
     * @param timeZone - provide time zone if the date time has to be parsed w.r.t device time zone
     * @return parsed String with new date format, null if something went wrong.
     */
    fun changeDateStringFormat(
            inputDateString: String,
            @StringRes inputFormatResolver: Int,
            @StringRes outputFormatResolver: Int = R.string.API_DEFAULT_FORMAT,
            timeZone: TimeZone? = null
    ): String?

    /**
     * Returns hh:mm a when 12h and H:mm when 24H
     * If user passes (false) to useDeviceSettingsForTimeFormat, this function will return 12h format always.
     *
     * @param date  Accepts date
     * @param useDeviceSettingsForTime
     */
    fun getStandardTimeFromDate(date: Date, useDeviceSettingsForTime: Boolean = true): String

    /**
     * Gets the time format (HH:mm) if 24h and (h:mm a) if 12h
     *
     * @param useDeviceSettingsForTimeFormatter set to false to force 12h rather than switching by user settings
     */
    fun getStandardTimeFormatter(useDeviceSettingsForTimeFormatter: Boolean = true): SimpleDateFormat

    /**
     * Generic Function to load your date pattern, for custom handling
     */
    fun getDateFormatter(@StringRes stringResId: Int): SimpleDateFormat

    /**
     * Generic Function to load your date pattern for given time zone, for custom handling
     */
    fun getDateFormatterWithTimeZone(@StringRes stringResId: Int, timeZone: String): SimpleDateFormat

    /**
     * Returns a thread-safe [DateTimeFormatter] for the given date pattern.
     */
    fun getDateTimeFormatter(@StringRes stringResId: Int): DateTimeFormatter

    /**
     * Function that formats the API [time] string to 12HR Format, truncates seconds.
     *
     * scenario 1 -- "08:00:15" is "8:00 AM"
     * scenario 2 -- "14:00:00" is "2:00 PM"
     * @param time -- String with the time to parse.
     */
    fun timeFormatter(time: String): String?

    /**
     * Function that formats the date and time based on the date and time parameters
     * as listed below:
     * scenario 1 -- "2021-06-05" and "15:00:00" is "Mon, Jun 5, 3:00 PM"
     * scenario 2 -- If the date is today, the display "Today, 3:00 PM"
     * scenario 3 -- If an endDate parameter is passed, and if the years are different between the two dates, display "Mon, Jun 5, 2021, 3:00 PM"
     * @param date - String with the date to parse.
     * @param time -- String with the time to parse.
     * @param displayToday - Determines whether we substitute the date with the "Today" string
     * @param endDate -- String to be parsed to determine whether the result should include the year if it doesn't match the year from the first parameter
     */
    fun dateTimeFormatter(date: String, time: String, displayToday: Boolean = true, endDate: String? = null): String?

    /**
     * Function that formats the date based on the date passed as listed below:
     * scenario 1 -- "2021-06-05" is "Mon, Jun 5"
     * scenario 2 -- If the date is today, then display "Today"
     * scenario 3 -- If an endDate parameter is passed, and if the years are different between the two dates, display "Mon, Jun 5, 2021"
     * @param date - String with the date to parse.
     * @param displayToday - Determines whether we substitute the date with the "Today" string
     * @param endDate -- String to be parsed to determine whether the result should include the year if it doesn't match the year from the first parameter
     */
    fun dateFormatter(date: String, displayToday: Boolean = true, endDate: String? = null): String?

    /**
     * Formats a date range into a readable string.
     *
     * The resulting string connects the start and end dates with a hyphen and spaces (` - `).
     * - When both dates fall within the same calendar year, the year is omitted:
     *   `Month Day - Month Day` (e.g., `Jan 10 - Oct 1`).
     * - When the dates span different years, the full year is included for both:
     *   `Year Month Day - Year Month Day` (e.g., `2025 Jan 10 - 2026 Oct 1`).
     *
     * @param startDate The start date as a Unix timestamp in milliseconds.
     * @param endDate   The end date as a Unix timestamp in milliseconds.
     * @return A formatted string representing the specified date range.
     */
    fun dateRangeFormatter(startDate: Long, endDate: Long): String

    /**
     * Function that formats the date based on the start and end date parameters
     * represented by Long [timeInMillis].
     *
     * NOTE: If the years differ between the start and end date, they will ALWAYS be shown
     * given the way the current library works.
     */
    fun stayDateFormatter(
            startDate: Long,
            endDate: Long,
            useShortFormat: Boolean = true,
            showYear: Boolean = true,
            alwaysShowYear: Boolean = false
    ): String

    /**
     * Function that formats the date based on the start and end date parameters
     * as listed below:
     * scenario 1 -- "Jan 11, 2008" to "Jan 18,. 2008" is "Jan 11-18
     * scenario 2 -- "Jan 11, 2008" to "Feb 15,. 2008" is "Jan 11-Feb 15
     * scenario 3 -- Dec 11, 2008" to "Jan 18,. 2009" is "Dec 11 2008-Jan 18 2009
     * scenario 4 -- "Jan 11, 2008" to "Feb 15,. 2008" is "Jan 11-Feb 15 2008" (alwaysShowYear = true)
     *
     * @param useShortFormat is used to differentiate between long and short date formats
     * @param showYear is used to show year in the start and end date if their years are different
     * @param alwaysShowYear is used to show the user the year regardless if the start and end date years are the same
     *
     * NOTE: If the years differ between the start and end date, they will ALWAYS be shown
     * given the way the current library works.
     */
    fun stayDateFormatter(
            startDate: String,
            endDate: String,
            useShortFormat: Boolean = true,
            showYear: Boolean = true,
            alwaysShowYear: Boolean = false
    ): String

    /**
     * Function that format the date based on the start and end date parameters
     * as listed below:
     * scenario 1 -- "Jul 13, 2018" to "Aug 14, 2019" is "Tuesday, 13 July 2018 to Wednesday, 14 August 2019"
     * scenario 2 -- "Jul 13, 2019" to "Aug 14, 2019" is "Tuesday, 13 July to Wednesday, 14 August 2019"
     * scenario 3 -- "Aug 13, 2019" to "Aug 14. 2019" is "Tuesday, 13 to Wednesday, 14 August 2019"
     */
    fun periodOfStayFormatter(startDate: String, endDate: String): String

    /**
     * This function determines if the device is in 24h mode
     */
    fun isDeviceSettings24Hours(): Boolean

}

/**
 * SimpleDateFormat extension that allows nullables and returns null.
 */
fun SimpleDateFormat.formatNullableMs(date: Long?) = date?.let {
    format(Date(it))
}

/**
 * SimpleDateFormat extension that allows nullables and returns empty string if one is
 * given rather than crashing.
 */
fun SimpleDateFormat.formatMs(date: Long?) = date?.let {
    format(Date(it))
}.orEmpty()

/**
 * SimpleDateFormat extension that allows nullables and returns returns empty string if one is
 * given rather than crashing.
 */
fun SimpleDateFormat.formatDate(date: Date?): String = date?.let {
    format(it)
}.orEmpty()

/**
 * SimpleDateFormat extension that allows nullables and handles calendars
 * and returns empty string if calendar is null is given rather than crashing.
 */
fun SimpleDateFormat.formatCal(date: Calendar?): String = date?.let {
    format(it.time)
}.orEmpty()

/**
 * DateTimeFormatter extension that handles calendars and returns empty string if calendar is null
 * rather than crashing.
 */
fun DateTimeFormatter.formatCalendar(date: Calendar?): String = date?.let {
    it.toInstant().atZone(it.timeZone.toZoneId()).toLocalDate().format(this)
}.orEmpty()

package com.marriott.mrt.v10.core.util.date

import android.content.Context
import android.text.format.DateFormat
import android.text.format.DateUtils
import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.util.DateUtils.isSameDayAs
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class MRTDateResolverImpl(private val context: Context) : MRTDateResolver {

    private val TAG by lazy { MRTDateResolverImpl::class.simpleName }

    companion object {
        // patterns here are non-translatable
        const val API_DATE_FORMAT = "yyyy-MM-dd"
        private const val API_TIME_FORMAT = "HH:mm"
        private const val DEFAULT_CARD_EXPIRY = "MM/yy"
        private const val DEEP_LINK_DATE_FORMAT = "MMddyyyy"

        val CARD_EXPIRY_FORMATTER by lazy {
            SimpleDateFormat(DEFAULT_CARD_EXPIRY, Locale.getDefault())
        }
    }

    private val genericFormatter by lazy {
        SimpleDateFormat(API_DATE_FORMAT, Locale.getDefault())
    }

    private val genericTimeFormatter by lazy {
        SimpleDateFormat(API_TIME_FORMAT, Locale.getDefault())
    }

    private val genericDateTimeFormatter by lazy {
        SimpleDateFormat("$API_DATE_FORMAT $API_TIME_FORMAT", Locale.getDefault())
    }

    private val genericDeepLinkDateFormatter by lazy {
        SimpleDateFormat(DEEP_LINK_DATE_FORMAT, Locale.getDefault())
    }

    override fun genericDateParse(date: String): Date? {
        return try {
            genericFormatter.parse(date)
        } catch (e: Exception) {
            TLogger.e(TAG, "Exception parsing date: $date", e)
            null
        }
    }

    override fun genericTimeParse(time: String): Date? {
        return try {
            genericTimeFormatter.parse(time)
        } catch (e: Exception) {
            TLogger.e(TAG, "Exception parsing time: $time", e)
            null
        }
    }

    override fun genericDateTimeParse(date: String, time: String): Date? {
        return try {
            genericDateTimeFormatter.parse("$date $time")
        } catch (e: Exception) {
            TLogger.e(TAG, "Exception parsing date: $date and time: $time", e)
            null
        }
    }

    override fun genericDateTimeParse(date: String, time: String, timeZone: TimeZone): Date? {
        return try {
            val dateTimeFormatter = SimpleDateFormat("$API_DATE_FORMAT $API_TIME_FORMAT", Locale.getDefault()).apply {
                this.timeZone = timeZone
            }
            dateTimeFormatter.parse("$date $time")
        } catch (e: Exception) {
            TLogger.e(TAG, "Exception parsing date: $date and time: $time for timezone: $timeZone", e)
            null
        }
    }

    override fun genericDeepLinkDateParse(date: String): Date? {
        return try {
            genericDeepLinkDateFormatter.parse(date)
        } catch (e: Exception) {
            TLogger.e(TAG, "Exception parsing date: $date", e)
            null
        }
    }

    override fun dateToString(date: Date, @StringRes formatResolver: Int): String? {
        return try {
            getDateFormatter(formatResolver).format(date)
        } catch (e: Exception) {
            TLogger.e(TAG, "Exception parsing date: $date", e)
            null
        }
    }

    override fun stringToCalendar(
            dateString: String,
            @StringRes formatResolver: Int,
            timeZone: TimeZone?
    ): Calendar? {
        return try {
            getDateFormatter(formatResolver).apply {
                this.timeZone = timeZone ?: this.timeZone
            }.parse(dateString)?.toCalendar()
        } catch (e: Exception) {
            TLogger.e(TAG, "Exception parsing date from dateString: $dateString", e)
            null
        }
    }

    override fun changeDateStringFormat(
            inputDateString: String,
            @StringRes inputFormatResolver: Int,
            @StringRes outputFormatResolver: Int,
            timeZone: TimeZone?
    ): String? {
        return try {
            stringToCalendar(
                    dateString = inputDateString,
                    formatResolver = inputFormatResolver,
                    timeZone = timeZone
            )?.time?.let { dateToString(it, outputFormatResolver) }
        } catch (e: Exception) {
            TLogger.e(TAG, "Exception parsing date from inputDateString: $inputDateString", e)
            null
        }
    }

    override fun getDateFormatter(@StringRes stringResId: Int): SimpleDateFormat =
            SimpleDateFormat(context.getString(stringResId), Locale.getDefault())

    override fun getDateFormatterWithTimeZone(stringResId: Int, timeZone: String): SimpleDateFormat =
            SimpleDateFormat(context.getString(stringResId), Locale.getDefault()).apply {
                this.timeZone = TimeZone.getTimeZone(timeZone)
            }

    override fun getDateTimeFormatter(@StringRes stringResId: Int): DateTimeFormatter =
            DateTimeFormatter.ofPattern(context.getString(stringResId), Locale.getDefault())

    override fun timeFormatter(time: String): String? {
        val timeFormatter = getStandardTimeFormatter()
        return genericTimeParse(time)?.let {
            timeFormatter.format(it)
        }
    }

    override fun dateTimeFormatter(date: String, time: String, displayToday: Boolean, endDate: String?): String? {
        val formatterDateDayMonth: SimpleDateFormat = getShortMonthTimeFormat()
        val formatterDateDayMonthFull: SimpleDateFormat = getFullMonthTimeFormat()

        var formattedDateTime: String? = null
        var includeYear = false

        val firstDate = genericDateTimeParse(date, time)
        if (endDate != null) {
            val secondDate = genericDateParse(endDate)
            val localeStartDate = firstDate?.toInstant()?.atZone(ZoneId.systemDefault())?.toLocalDate()
            val localeEndDate = secondDate?.toInstant()?.atZone(ZoneId.systemDefault())?.toLocalDate()
            if (localeStartDate?.year != localeEndDate?.year) {
                includeYear = true
            }
        }

        firstDate?.let { firstDate ->
            formattedDateTime = when {
                Calendar.getInstance() isSameDayAs firstDate.toCalendar() && displayToday ->
                    context.getString(
                            R.string.STAY_TODAY_TITLE,
                            getStandardTimeFormatter().format(firstDate)
                    )

                includeYear -> formatterDateDayMonthFull.format(firstDate)
                else -> formatterDateDayMonth.format(firstDate)
            }
        }

        formattedDateTime = formattedDateTime?.let { reformatDayOfWeekIfGerman(it) }

        return formattedDateTime
    }

    override fun dateFormatter(date: String, displayToday: Boolean, endDate: String?): String? {
        val formatterDateDayMonth: SimpleDateFormat = getDateFormatter(R.string.DATE_DAY_WEEK_MONTH_DAY_SHORT)
        val formatterDateDayMonthFull: SimpleDateFormat = getDateFormatter(R.string.DATE_DAY_WEEK_MONTH_YEAR_SHORT)

        var formattedDateTime: String? = null
        val firstDate = genericDateParse(date)
        val includeYear = shouldIncludeYear(firstDate, endDate)

        firstDate?.let { firstDate ->
            formattedDateTime = when {
                Calendar.getInstance() isSameDayAs firstDate.toCalendar() && displayToday ->
                    context.getString(
                            R.string.GENERAL_TODAY_LABEL
                    )

                includeYear -> formatterDateDayMonthFull.format(firstDate)
                else -> formatterDateDayMonth.format(firstDate)
            }
        }

        formattedDateTime = formattedDateTime?.let { reformatDayOfWeekIfGerman(it) }

        return formattedDateTime
    }

    override fun dateRangeFormatter(startDate: Long, endDate: Long): String {
        val zone = ZoneId.systemDefault()
        val localeStartDate = Instant.ofEpochMilli(startDate).atZone(zone).toLocalDate()
        val localeEndDate = Instant.ofEpochMilli(endDate).atZone(zone).toLocalDate()
        val shouldShowYear = localeStartDate.year != localeEndDate.year
        val fmt = if (shouldShowYear) {
            getDateFormatter(R.string.DATE_MONTH_DAY_YEAR_SHORT)
        } else {
            getDateFormatter(R.string.DATE_MONTH_DAY)
        }
        return "${fmt.format(startDate)} - ${fmt.format(endDate)}"
    }

    override fun stayDateFormatter(startDate: Long, endDate: Long, useShortFormat: Boolean, showYear: Boolean, alwaysShowYear: Boolean): String {
        val localeStartDate = Date(startDate).toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
        val localeEndDate = Date(endDate).toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
        val shouldShowYear = alwaysShowYear || (showYear && localeStartDate.year != localeEndDate.year)

        val flags = if (useShortFormat && shouldShowYear) {
            DateUtils.FORMAT_ABBREV_MONTH or DateUtils.FORMAT_SHOW_YEAR
        } else if (useShortFormat) {
            DateUtils.FORMAT_ABBREV_MONTH or DateUtils.FORMAT_NO_YEAR
        } else if (shouldShowYear) {
            DateUtils.FORMAT_SHOW_YEAR
        } else {
            0
        }

        //DateUtils.formatDateRange has an inclusive start date and exclusive end date, thus adding 1ms to end date to include it.
        return DateUtils.formatDateRange(context, startDate, endDate + 1, flags)
    }

    override fun stayDateFormatter(startDate: String, endDate: String, useShortFormat: Boolean, showYear: Boolean, alwaysShowYear: Boolean): String {
        val firstDate = genericDateParse(startDate)
        val secondDate = genericDateParse(endDate)

        return stayDateFormatter(
                firstDate?.time.getOrDefault(),
                secondDate?.time.getOrDefault(),
                useShortFormat,
                showYear
        )
    }

    override fun getStandardTimeFromDate(date: Date, useDeviceSettingsForTime: Boolean): String {
        val formatter = getStandardTimeFormatter(useDeviceSettingsForTime)
        return formatter.format(date)
    }

    override fun periodOfStayFormatter(startDate: String, endDate: String): String {
        val formatterDateDayMonthYearFull = getDateFormatter(R.string.DATE_DAY_WEEK_DAY_MONTH_YEAR_FULL)
        val formatterDateDayMonthFull = getDateFormatter(R.string.DATE_DAY_WEEK_DAY_MONTH_FULL)
        val formatterDateDayFull = getDateFormatter(R.string.DATE_DAY_WEEK_DAY_FULL)

        val firstDate = genericDateParse(startDate)
        val secondDate = genericDateParse(endDate)

        val localeStartDate = firstDate?.toInstant()?.atZone(ZoneId.systemDefault())?.toLocalDate()
        val localeEndDate = secondDate?.toInstant()?.atZone(ZoneId.systemDefault())?.toLocalDate()
        var formattedPeriodOfStay = ""

        firstDate?.let { fDate ->
            secondDate?.let { sDate ->
                formattedPeriodOfStay = when {
                    //scenario 1 -- "Jul 13, 2018" to "Aug 14, 2019" is "Tuesday, 13 July 2018 to Wednesday, 14 August 2019"
                    localeStartDate?.year != localeEndDate?.year ->
                        "${formatterDateDayMonthYearFull.format(fDate)} ${context.getString(R.string.RESERVATION_SHARE_TEXT_TO)} ${
                            formatterDateDayMonthYearFull.format(sDate)
                        }"

                    //scenario 2 -- "Jul 13, 2019" to "Aug 14, 2019" is "Tuesday, 13 July to Wednesday, 14 August 2019"
                    localeStartDate?.month != (localeEndDate?.month) ->
                        "${formatterDateDayMonthFull.format(fDate)} ${context.getString(R.string.RESERVATION_SHARE_TEXT_TO)} ${
                            formatterDateDayMonthYearFull.format(sDate)
                        }"

                    //scenario 3 -- "Aug 13, 2019" to "Aug 14. 2019" is "Tuesday, 13 to Wednesday, 14 August 2019"
                    else -> "${formatterDateDayFull.format(fDate)} ${context.getString(R.string.RESERVATION_SHARE_TEXT_TO)} ${
                        formatterDateDayMonthYearFull.format(sDate)
                    }"
                }
            }
        }

        formattedPeriodOfStay = reformatDayOfWeekIfGerman(formattedPeriodOfStay)

        return formattedPeriodOfStay
    }

    override fun getStandardTimeFormatter(useDeviceSettingsForTimeFormatter: Boolean): SimpleDateFormat {
        return if (useDeviceSettingsForTimeFormatter && isDeviceSettings24Hours()) {
            // If 24 hour we need to parse/format by hh:mm
            get24HrTimeFormatter()
        } else {
            // in 12 hour we need to parse/format by hh:mm a
            get12HrTimeFormatter()
        }
    }

    private fun getShortMonthTimeFormat(): SimpleDateFormat {
        return if (isDeviceSettings24Hours()) {
            getDateFormatter(R.string.DATE_DAY_WEEK_MONTH_DAY_TIME_SHORT_24H)
        } else {
            getDateFormatter(R.string.DATE_DAY_WEEK_MONTH_DAY_TIME_SHORT)
        }
    }

    private fun getFullMonthTimeFormat(): SimpleDateFormat {
        return if (isDeviceSettings24Hours()) {
            getDateFormatter(R.string.DATE_DAY_WEEK_MONTH_YEAR_DAY_TIME_SHORT_24H)
        } else {
            getDateFormatter(R.string.DATE_DAY_WEEK_MONTH_YEAR_DAY_TIME_SHORT)
        }
    }

    private fun get12HrTimeFormatter(): SimpleDateFormat {
        return getDateFormatter(R.string.TIME_HOURS_MINUTES_AND_TIME_MODE)
    }

    private fun get24HrTimeFormatter(): SimpleDateFormat {
        return getDateFormatter(R.string.TIME_24H_FORMAT_HOURS_AND_MINUTES)
    }

    /**
     * Compares the two dates and return true if the dates are not from the same year.
     */
    private fun shouldIncludeYear(firstDate: Date?, endDate: String?): Boolean {
        return endDate?.let {
            val secondDate = genericDateParse(it)
            val localeStartDate = firstDate?.toInstant()?.atZone(ZoneId.systemDefault())?.toLocalDate()
            val localeEndDate = secondDate?.toInstant()?.atZone(ZoneId.systemDefault())?.toLocalDate()
            return@let localeStartDate?.year != localeEndDate?.year
        } ?: false
    }

    /**
     * Reformats the returned day of the week in german to remove an unnecessary period
     *
     * In Java 9+, the date formatter returns German day of the week abbreviations with a period
     * (ex. Mo., Di.)
     */
    private fun reformatDayOfWeekIfGerman(formattedDateTime: String): String {
        val locale = Locale.getDefault()
        val stringBuilder = StringBuilder(formattedDateTime)
        return if (locale.language == Locale.GERMAN.language && formattedDateTime[2] == '.') {
            stringBuilder.deleteAt(2).toString()
        } else {
            formattedDateTime
        }
    }

    /**
     * This function identifies if the user's settings is set to 12 or 24 hr.
     */
    override fun isDeviceSettings24Hours(): Boolean {
        return DateFormat.is24HourFormat(context)
    }
}

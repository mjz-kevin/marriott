package com.marriott.mrt.v10.core.util

import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.util.DateUtils.MAGLEV_DATE_TIME_ZONE_FORMAT
import com.marriott.mrt.v10.core.util.DateUtils.MILLISECONDS_IN_SECOND
import com.marriott.mrt.v10.core.util.DateUtils.MINUTES_IN_HOUR
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.DateUtils.firstDayOfMonth
import com.marriott.mrt.v10.core.util.DateUtils.hasElapsedNDaysToToday
import com.marriott.mrt.v10.core.util.DateUtils.isDateBetween
import com.marriott.mrt.v10.core.util.DateUtils.isFirstDayOfMonth
import com.marriott.mrt.v10.core.util.DateUtils.isInFuture
import com.marriott.mrt.v10.core.util.DateUtils.isInFutureFromDate
import com.marriott.mrt.v10.core.util.DateUtils.isSameDayAs
import com.marriott.mrt.v10.core.util.DateUtils.isSameMonthAs
import com.marriott.mrt.v10.core.util.DateUtils.isToday
import com.marriott.mrt.v10.core.util.DateUtils.isWithin
import com.marriott.mrt.v10.core.util.DateUtils.isWithinOneMinute
import com.marriott.mrt.v10.core.util.DateUtils.isWithinOneYear
import com.marriott.mrt.v10.core.util.DateUtils.isWithinXDays
import com.marriott.mrt.v10.core.util.DateUtils.isYesterday
import com.marriott.mrt.v10.core.util.DateUtils.lastDayOfMonth
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.junit.Test
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

class DateUtilsTest : MarriottBaseTest() {

    @Test
    fun `isWithinOne Year - true`() {
        val add10Months = Calendar.getInstance().apply {
            add(Calendar.MONTH, 10)
        }.timeInMillis

        add10Months.isWithinOneYear().isTrue()
    }

    @Test
    fun `isWithinOne Year - false`() {
        val add10Months = Calendar.getInstance().apply {
            add(Calendar.MONTH, 13)
        }.timeInMillis

        add10Months.isWithinOneYear().isFalse()
    }

    @Test
    fun `isWithinOne Minute - true`() {
        val add55Seconds = Calendar.getInstance().apply {
            add(Calendar.SECOND, 55)
        }

        Calendar.getInstance().isWithinOneMinute(add55Seconds).isTrue()
    }

    @Test
    fun `isWithin 2 min of other - true`() {
        val add55Seconds = Calendar.getInstance().apply {
            add(Calendar.SECOND, 110)
        }

        Calendar.getInstance().isWithin(add55Seconds, 120 * 1000).isTrue()
    }

    @Test
    fun `isSameMonth - true`() {
        Calendar.getInstance().isSameMonthAs(Calendar.getInstance()).isTrue()
    }

    @Test
    fun `isSameMonth - false`() {
        val add12Months = Calendar.getInstance().apply {
            add(Calendar.MONTH, 12)
        }

        Calendar.getInstance().isSameMonthAs(add12Months).isFalse()
    }

    @Test
    fun `isSameDay - true`() {
        Calendar.getInstance().isSameDayAs(Calendar.getInstance()).isTrue()
    }

    @Test
    fun `isSameDay - false`() {
        val add12Months = Calendar.getInstance().apply {
            add(Calendar.MONTH, 12)
        }

        Calendar.getInstance().isSameDayAs(add12Months).isFalse()
    }

    @Test
    fun `isDateBetween - true`() {
        val add6Months = Calendar.getInstance().apply {
            add(Calendar.MONTH, 6)
        }

        val add12Months = Calendar.getInstance().apply {
            add(Calendar.MONTH, 12)
        }

        add6Months.isDateBetween(Calendar.getInstance(), add12Months).isTrue()
    }

    @Test
    fun `isDateBetween - false`() {
        val add6Months = Calendar.getInstance().apply {
            add(Calendar.MONTH, 6)
        }

        val add12Months = Calendar.getInstance().apply {
            add(Calendar.MONTH, 12)
        }

        Calendar.getInstance().isDateBetween(add6Months, add12Months).isFalse()
    }

    @Test
    fun `isDateInFuture - true`() {
        val add6Months = Calendar.getInstance().apply {
            add(Calendar.MONTH, 6)
        }.time
        add6Months.isInFuture().isTrue()
    }

    @Test
    fun `isDateInFuture - false`() {
        val add6Months = Calendar.getInstance().apply {
            add(Calendar.MONTH, -6)
        }.time
        add6Months.isInFuture().isFalse()
    }

    @Test
    fun `isDateInFuture from date - true`() {
        val add6Months = Calendar.getInstance().apply {
            add(Calendar.MONTH, 6)
        }.time

        add6Months.isInFutureFromDate(Calendar.getInstance().time).isTrue()
    }

    @Test
    fun `isDateInFuture from date - false`() {
        val add6Months = Calendar.getInstance().apply {
            add(Calendar.MONTH, -6)
        }.time

        add6Months.isInFutureFromDate(Calendar.getInstance().time).isFalse()
    }

    @Test
    fun `isToday - true`() {
        Date().isToday().isTrue()
    }

    @Test
    fun `isToday - false`() {
        val add1Month = Calendar.getInstance().apply {
            add(Calendar.MONTH, 1)
        }.time

        add1Month.isToday().isFalse()
    }

    @Test
    fun `isYesterday - true`() {
        val yesterday = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_WEEK, -1)
        }.time

        yesterday.isYesterday().isTrue()
    }

    @Test
    fun `isYesterday - false`() {
        Date().isYesterday().isFalse()
    }

    @Test
    fun `isToday cal - true`() {
        Calendar.getInstance().isToday().isTrue()
    }

    @Test
    fun `isToday cal - false`() {
        val add1Month = Calendar.getInstance().apply {
            add(Calendar.MONTH, 1)
        }

        add1Month.isToday().isFalse()
    }

    @Test
    fun `isYesterday cal - true`() {
        val yesterday = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_WEEK, -1)
        }

        yesterday.isYesterday().isTrue()
    }

    @Test
    fun `isYesterday cal  - false`() {
        Calendar.getInstance().isYesterday().isFalse()
    }

    @Test
    fun `isWithinXDays - true`() {
        val add6Days = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_WEEK, 6)
        }.timeInMillis

        add6Days.isWithinXDays(7).isTrue()
    }

    @Test
    fun `isWithinXDays - false`() {
        val add6Days = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_WEEK, 6)
        }.timeInMillis

        add6Days.isWithinXDays(5).isFalse()
    }

    @Test
    fun `hasElapsedNDaysToToday - false`() {
        val add6Days = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_WEEK, 6)
        }.timeInMillis

        add6Days.hasElapsedNDaysToToday(5).isFalse()
    }

    @Test
    fun `hasElapsedNDaysToToday - true`() {
        val add6Days = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_WEEK, 6)
        }.timeInMillis

        add6Days.isWithinXDays(8).isTrue()
    }

    @Test
    fun `calculateNumberOfNights - same day`() {
        Calendar.getInstance().calculateNumberOfNights(Calendar.getInstance()) isEqualTo 1
    }

    @Test
    fun `calculateNumberOfNights - 2 nights`() {
        val startDate = Calendar.getInstance()
        val endDate = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_WEEK, 2)
        }

        startDate.calculateNumberOfNights(endDate) isEqualTo 2
    }

    @Test
    fun `calculateNumberOfNights - 2 nights Date`() {
        val startDate = Calendar.getInstance().time
        val endDate = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_WEEK, 2)
        }.time

        startDate.calculateNumberOfNights(endDate) isEqualTo 2
    }

    @Test
    fun `isFirstDay of Month and get First Day of Month`() {
        Calendar.getInstance()
                .firstDayOfMonth()
                .isFirstDayOfMonth()
                .isTrue()
    }

    @Test
    fun `isFirstDay of Month and get lastDay of Month`() {
        Calendar.getInstance()
                .lastDayOfMonth()
                .isFirstDayOfMonth()
                .isFalse()
    }

    @Test
    fun `is current year - true`() {
        DateUtils.isCurrentYear(Date()).isTrue()
    }

    @Test
    fun `is current year - false`() {
        val add13Months = Calendar.getInstance().apply {
            add(Calendar.MONTH, 13)
        }.time

        DateUtils.isCurrentYear(add13Months).isFalse()
    }

    @Test
    fun `get current date`() {
        DateUtils.getCurrentDate(MAGLEV_DATE_TIME_ZONE_FORMAT) isNotEqualTo null
    }

    @Test
    fun `given 5 days and 1 second ago when elapsed 5 days to today then true`() {
        val pastDays = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_WEEK, -5)
            add(Calendar.SECOND, -1)
        }.timeInMillis

        pastDays.hasElapsedNDaysToToday(5).isTrue()
    }

    @Test
    fun `given 4 days 23 hours 59 minutes 59 seconds ago when elapsed 5 days to today then true`() {
        val pastDays = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_WEEK, -5)
            add(Calendar.SECOND, 1)
        }.timeInMillis

        pastDays.hasElapsedNDaysToToday(5).isFalse()
    }

    @Test
    fun `given 5 days ago when elapsed 6 days to today then false`() {
        val pastDays = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_WEEK, -5)
        }.timeInMillis

        pastDays.hasElapsedNDaysToToday(6).isFalse()
    }

    @Test
    fun `given 5 days ago when elapsed 4 days to today then true`() {
        val pastDays = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_WEEK, -5)
        }.timeInMillis

        pastDays.hasElapsedNDaysToToday(4).isTrue()
    }

    @Test
    fun `verify timezone offset`() {
        val gmt = TimeZone.getTimeZone("GMT")
        mockkStatic(TimeZone::class)
        every { TimeZone.getDefault() } returns gmt
        val currentTime = System.currentTimeMillis()
        val result = DateUtils.calculateTimeOffsetInMinutes()

        result isEqualTo (gmt.getOffset(currentTime) / MILLISECONDS_IN_SECOND / MINUTES_IN_HOUR)
        unmockkStatic(TimeZone::class)
    }
}

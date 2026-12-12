package com.marriott.mrt.v10.features.booking.sub_features.calendar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARRepository
import com.marriott.mrt.v10.core.repositories.rooms_rates.RoomRateRepository
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import com.marriott.mrt.v10.features.search.sub_features.flex.view_model.FlexBookingCalendarAnalytics
import com.marriott.mrt.v10.features.search.sub_features.flex.view_model.FlexBookingCalendarEvent
import com.marriott.mrt.v10.features.search.sub_features.flex.view_model.FlexBookingCalendarState
import com.marriott.mrt.v10.features.search.sub_features.flex.view_model.FlexBookingCalendarViewModel
import com.marriott.mrt.v10.ui.common.calendar_view.CalendarHolidayDateBuilder
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class FlexBookingCalendarViewModelTest :
        MarriottBaseViewModelTest<FlexBookingCalendarState, FlexBookingCalendarEvent, FlexBookingCalendarViewModel>() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val larRepository: LARRepository = mockk(relaxed = true)
    private val roomRateRepository: RoomRateRepository = mockk(relaxed = true)
    private val exchangeRateRepository: ExchangeRateRepository = mockk(relaxed = true)
    private val mrtDateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val analytics: FlexBookingCalendarAnalytics = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val dttBookingUtils: DTTBookingUtils = mockk(relaxed = true)
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()

    private lateinit var selectedDateFormat: SimpleDateFormat
    private lateinit var footerMonthDayFormat: SimpleDateFormat
    private lateinit var dayOnlyFormat: SimpleDateFormat

    override fun viewModelProvider(): FlexBookingCalendarViewModel = FlexBookingCalendarViewModel(
            bookingRepository,
            mrtDateResolver,
            contentResolver,
            larRepository,
            roomRateRepository,
            exchangeRateRepository,
            featureFlagRepository,
            dttBookingUtils,
            analytics,
            savedStateHandle
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setUp() {
        Locale.setDefault(Locale.US)
        selectedDateFormat = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
        footerMonthDayFormat = SimpleDateFormat("MMM d", Locale.getDefault())
        dayOnlyFormat = SimpleDateFormat("d", Locale.getDefault())

        val instanceField = MainApplication::class.java.getDeclaredField("instance")
        instanceField.isAccessible = true
        instanceField.set(null, mockk<MainApplication>(relaxed = true))

        mockkObject(CalendarHolidayDateBuilder)
        coEvery { CalendarHolidayDateBuilder.build() } returns emptyList()

        every { mrtDateResolver.getDateFormatter(R.string.DATE_DAY_WEEK_MONTH_DAY_SHORT) } returns selectedDateFormat
        every { mrtDateResolver.getDateFormatter(R.string.DATE_MONTH_DAY) } returns footerMonthDayFormat
        every { mrtDateResolver.getDateFormatter(R.string.DATE_DAY_ONLY) } returns dayOnlyFormat

        every { contentResolver.getString(any()) } returns "testString"
        every { contentResolver.getString(any(), any()) } returns "testString"
        every { contentResolver.getString(any(), any(), any()) } returns "testString"
        every { contentResolver.getString(any(), any(), any(), any()) } returns "testString"
        every {
            contentResolver.getString(R.string.FLEXIBLE_DATES_NUM_NIGHTS_FORMAT, any())
        } returns " (4 nights)"

        coEvery {
            larRepository.findLowestRateForPropertyId(any(), any())
        } returns LoadingState.Success(listOf(FakeModels.larItem()))

        Dispatchers.setMain(Dispatchers.Unconfined)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    override fun tearDown() {
        try {
            viewModel.viewModelScope.cancel()
        } catch (_: UninitializedPropertyAccessException) {
            // no viewModel created in this test
        }
        super.tearDown()
        unmockkAll()
        Dispatchers.resetMain()
    }

    private fun expectedFormattedStartEndDate(startDate: Calendar, endDate: Calendar): String {
        val startStr = footerMonthDayFormat.format(Date(startDate.timeInMillis))
        val endStr = dayOnlyFormat.format(Date(endDate.timeInMillis))
        val nightsString = contentResolver.getString(
                R.string.FLEXIBLE_DATES_NUM_NIGHTS_FORMAT,
                startDate.calculateNumberOfNights(endDate)
        )
        return startStr.plus("-").plus(endStr).plus(nightsString)
    }

    @Test
    fun `verify on date selected`() {
        val previousStartDate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
            set(Calendar.MONTH, 0)
            set(Calendar.DAY_OF_YEAR, 15)
        }
        val previousEndDate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
            set(Calendar.MONTH, 0)
            set(Calendar.DAY_OF_YEAR, 19)
        }

        val newStartDate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
            set(Calendar.MONTH, 0)
            set(Calendar.DAY_OF_YEAR, 25)
        }
        val newEndDate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            clear(Calendar.MINUTE)
            clear(Calendar.SECOND)
            clear(Calendar.MILLISECOND)
            set(Calendar.MONTH, 0)
            set(Calendar.DAY_OF_YEAR, 29)
        }

        val model = BookingModel()
        every { bookingRepository.booking() } returns flowOf(model)
        coEvery { bookingRepository.updateBooking { model } } returns Unit
        setupViewModel()
        viewModel.onDatesSelected(previousStartDate, previousEndDate)
        expectedFormattedStartEndDate(previousStartDate, previousEndDate) isEqualTo currentState.formattedStartEndDate
        viewModel.onDatesSelected(newStartDate, newEndDate)
        expectedFormattedStartEndDate(newStartDate, newEndDate) isEqualTo currentState.formattedStartEndDate
    }
}

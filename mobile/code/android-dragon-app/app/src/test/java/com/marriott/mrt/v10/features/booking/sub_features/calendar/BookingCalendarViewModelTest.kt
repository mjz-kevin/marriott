package com.marriott.mrt.v10.features.booking.sub_features.calendar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatCal
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model.BookingCalendarAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model.BookingCalendarEvent
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model.BookingCalendarState
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model.BookingCalendarViewModel
import com.marriott.mrt.v10.ui.common.calendar_view.CalendarHolidayDateBuilder
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.slot
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class BookingCalendarViewModelTest :
        MarriottBaseViewModelTest<BookingCalendarState, BookingCalendarEvent, BookingCalendarViewModel>() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val mrtDateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val analytics: BookingCalendarAnalytics = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private var navigateToLocationEvent: BookingCalendarEvent = mockk(relaxed = true)
    private var savedStateHandle: SavedStateHandle = SavedStateHandle()

    private lateinit var dayFormat: SimpleDateFormat

    override fun viewModelProvider(): BookingCalendarViewModel = BookingCalendarViewModel(
            bookingRepository,
            contentResolver,
            mrtDateResolver,
            featureFlagRepository,
            analytics,
            savedStateHandle
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setUp() {
        Locale.setDefault(Locale.US)
        dayFormat = SimpleDateFormat("EEE, MMM d", Locale.getDefault())

        val applicationMock = mockk<MainApplication>(relaxed = true)

        // Also set the real instance field so MainApplication.getInstance() keeps working if
        // the companion's original implementation is ever invoked (e.g. mockk instrumentation
        // removed by unmockkAll while background coroutines are still finishing).
        val instanceField = MainApplication::class.java.getDeclaredField("instance")
        instanceField.isAccessible = true
        instanceField.set(null, applicationMock)

        // Stub the companion directly. Other test classes mock the companion with mockkObject
        // and after unmockkAll() the companion can remain instrumented with no stubs
        // registered. In that state any MainApplication.getInstance() call is intercepted by
        // mockk and fails with "can't find stub Companion". Registering our own stubs makes
        // this test class independent of whatever ran before it in the same JVM.
        mockkObject(MainApplication)
        every { MainApplication.instance } returns applicationMock
        every { MainApplication.getInstance() } returns applicationMock

        mockkObject(CalendarHolidayDateBuilder)
        coEvery { CalendarHolidayDateBuilder.build() } returns emptyList()

        every { mrtDateResolver.getDateFormatter(R.string.DATE_DAY_MONTH_DAY_WEEK_SHORT) } returns dayFormat

        coEvery { bookingRepository.saveToDisk(any()) } just Runs

        Dispatchers.setMain(Dispatchers.Unconfined)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    override fun tearDown() {
        try {
            // Cancel the viewModelScope and wait for in-flight coroutines (e.g. the calendar
            // builder running on Dispatchers.IO) to actually finish BEFORE removing mocks.
            // Cancellation is cooperative, so without joining they can keep running after
            // unmockkAll() and crash when calling mocked methods on background threads, which
            // gets reported as a failure on whatever test happens to be running at that moment.
            runBlocking { viewModel.viewModelScope.coroutineContext.job.cancelAndJoin() }
        } catch (_: UninitializedPropertyAccessException) {
            // no viewModel created in this test
        }
        super.tearDown()
        unmockkAll()
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state check`() {
        every {
            contentResolver.getString(R.string.BOOK_FOR_TONIGHT)
        } returns "ABC"
        val today = getCalendarDate(0)
        val tomorrow = getCalendarDate(1)

        every { bookingRepository.booking() } returns flowOf(BookingModel())
        setupViewModel()
        currentState.formattedStartDate isEqualTo dayFormat.formatCal(today)
        currentState.formattedEndDate isEqualTo dayFormat.formatCal(tomorrow)
        currentState.numberOfNights isEqualTo 1

        currentState.buttonLabel isEqualTo "ABC"
        currentState.buttonContentDescription isEqualTo "ABC"

        navigateToLocationEvent = BookingCalendarEvent.NavigateToLocation

    }

    @Test
    fun `verify basic events`() {
        val model = BookingModel()
        every { bookingRepository.booking() } returns flowOf(model)
        coEvery { bookingRepository.updateBooking { model } } returns Unit
        setupViewModel()
        viewModel.cancel()
        viewModel.continueSelected()

        verifyEvents(
                BookingCalendarEvent.CancelSearch,
                BookingCalendarEvent.NavigateToLocation
        )
    }

    @Test
    fun `property selected and in edit mode verify exit edit mode event`() {
        val selectedProperty = SelectedPropertyModel("ABC", "ABC Hotel")
        val model = BookingModel(search = SearchModel(area = AreaModel(property = selectedProperty)))
        every { bookingRepository.booking() } returns flowOf(model)
        coEvery { bookingRepository.updateBooking { model } } returns Unit
        setupViewModel()
        viewModel.editMode = true
        viewModel.continueSelected()

        verifyEvents(
                BookingCalendarEvent.NavigateUp
        )
    }

    @Test
    fun `location is present and in edit mode verify exit edit mode event`() {
        val locationModel = LocationModel("ABC", "ABC Hotel", 80.0, 80.0, 10.0)
        val model = BookingModel(search = SearchModel(area = AreaModel(location = locationModel)))
        every { bookingRepository.booking() } returns flowOf(model)
        coEvery { bookingRepository.updateBooking { model } } returns Unit
        setupViewModel()
        viewModel.editMode = true
        viewModel.continueSelected()

        verifyEvents(
                BookingCalendarEvent.NavigateUp
        )
    }

    @Test
    fun `property selected verify navigation to room list event`() {
        val selectedProperty = SelectedPropertyModel("ABC", "ABC Hotel")
        val model = BookingModel(search = SearchModel(area = AreaModel(property = selectedProperty)))
        every { bookingRepository.booking() } returns flowOf(model)
        coEvery { bookingRepository.updateBooking { model } } returns Unit
        setupViewModel()
        viewModel.moveToNextAfterApplying = true
        viewModel.continueSelected()

        verifyEvents(
            BookingCalendarEvent.NavigateToRoomList
        )
    }

    @Test
    fun `given hotel details offer flow, when dates are applied, then hotel details offer criteria is set before room list`() {
        val offer = FakeModels.offerModel(
                id = "OFF-123",
                stayEndDate = 0,
                stayStartDate = 100,
                minimumStay = 0,
        )
        val selectedProperty = SelectedPropertyModel("ABC", "ABC Hotel")
        val model = BookingModel(
                search = SearchModel(
                        area = AreaModel(
                                property = selectedProperty,
                                offer = offer,
                        ),
                        startDate = 25,
                        endDate = 50,
                )
        )
        savedStateHandle = SavedStateHandle(mapOf("isFromHotelDetailsOffer" to true))
        every { bookingRepository.booking() } returns flowOf(model)
        coEvery { bookingRepository.updateBooking { model } } returns Unit
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns true
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN) } returns false
        every { contentResolver.getString(R.string.SEARCH_RATE_LOWEST_REGULAR) } returns "Lowest Regular Rate"
        coEvery { bookingRepository.updateStaging(shouldSave = true, update = any()) } just Runs
        setupViewModel()
        viewModel.moveToNextAfterApplying = true
        viewModel.continueSelected()

        coVerify { bookingRepository.updateStaging(shouldSave = true, update = any()) }
        verifyEvents(BookingCalendarEvent.NavigateToRoomList)
    }

    @Test
    fun `location is present verify navigation to search options event`() {
        val locationModel = LocationModel("ABC", "ABC Hotel", 80.0, 80.0, 10.0)
        val model = BookingModel(search = SearchModel(area = AreaModel(location = locationModel)))
        every { bookingRepository.booking() } returns flowOf(model)
        coEvery { bookingRepository.updateBooking { model } } returns Unit
        setupViewModel()
        viewModel.moveToNextAfterApplying = true
        viewModel.continueSelected()

        verifyEvents(
                BookingCalendarEvent.NavigateToSearchResults
        )
    }

    @Test
    fun `booking dates already selected verify new state`() {
        val previousStartDate = getCalendarDate(10)
        val previousEndDate = getCalendarDate(17)

        val model = BookingModel(
                search = SearchModel(
                        startDate = previousStartDate.timeInMillis,
                        endDate = previousEndDate.timeInMillis
                )
        )
        every { bookingRepository.booking() } returns flowOf(model)
        setupViewModel()
        currentState.formattedStartDate isEqualTo dayFormat.formatCal(previousStartDate)
        currentState.formattedEndDate isEqualTo dayFormat.formatCal(previousEndDate)
        currentState.numberOfNights isEqualTo 7
    }

    @Test
    fun `verify continueSelected when only start date is selected`() {
        val lambdaCapture = slot<SearchModel.() -> SearchModel>()

        val startDate = getCalendarDate(10)
        val endDate = getCalendarDate(11)

        every { bookingRepository.booking() } returns flowOf(BookingModel())

        coEvery {
            bookingRepository.updateStaging(any<Boolean>(), capture(lambdaCapture))
        } just Runs

        setupViewModel()

        viewModel.onDatesSelected(startDate, null)
        viewModel.continueSelected()

        coVerify {
            bookingRepository.updateStaging(any<Boolean>(), update = capture(lambdaCapture))
        }

        startDate.timeInMillis isEqualTo lambdaCapture.captured.invoke(SearchModel()).startDate
        endDate.timeInMillis isEqualTo lambdaCapture.captured.invoke(SearchModel()).endDate
    }

    @Test
    fun `verify on flexible date clicked continue button is updated`() {
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        val buttonLabel = "Continue With Flexible Dates"
        every {
            contentResolver.getString(R.string.FLEXIBLE_DATES_CONTINUE_WITH_FLEXIBLE_DATES)
        } returns buttonLabel

        setupViewModel()

        viewModel.onFlexDateClicked()

        currentState.flexibleDate isEqualTo true
        currentState.buttonLabel isEqualTo buttonLabel
        currentState.buttonContentDescription isEqualTo buttonLabel
    }

    @Test
    fun `verify offer snack bar is displayed if dates are not valid`() {
        val startDate = getCalendarDate(10)
        val endDate = getCalendarDate(13)

        val offerStartDate = getCalendarDate(1)
        val offerEndDate = getCalendarDate(29)

        every {
            contentResolver.getString(R.string.CALENDAR_OFFER_DATE_CONDITION_UNMET)
        } returns "testString"

        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns true

        val bookingModelFlow = flowOf(
                BookingModel(
                        search = SearchModel(
                                area = AreaModel(
                                        offer = FakeModels.offerModel(
                                                participatingProperties = listOf("MIAPG"),
                                                applicablePropertiesCount = 1,
                                                stayStartDate = offerStartDate.timeInMillis,
                                                stayEndDate = offerEndDate.timeInMillis,
                                                minimumStay = 5
                                        )
                                )
                        )
                )
        )

        every { bookingRepository.booking() } returns bookingModelFlow

        setupViewModel()

        viewModel.onDatesSelected(startDate, endDate)
        viewModel.continueSelected()

        verifyEvents(BookingCalendarEvent.DisplayErrorMessage("testString"))
    }

    @Test
    fun `verify flex calendar event if offer and date is valid`() {
        val selectedProperty = SelectedPropertyModel("MIAPG", "MIAPG Hotel")
        val startDate = getCalendarDate(10)
        val endDate = getCalendarDate(13)

        val offerStartDate = getCalendarDate(1)
        val offerEndDate = getCalendarDate(29)

        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns true

        val bookingModelFlow = flowOf(
                BookingModel(
                        search = SearchModel(
                                flexibleDate = true,
                                area = AreaModel(
                                        property = selectedProperty,
                                        offer = FakeModels.offerModel(
                                                participatingProperties = listOf("MIAPG"),
                                                applicablePropertiesCount = 1,
                                                stayStartDate = offerStartDate.timeInMillis,
                                                stayEndDate = offerEndDate.timeInMillis,
                                                minimumStay = 2
                                        )
                                )
                        )
                )
        )

        every { bookingRepository.booking() } returns bookingModelFlow

        setupViewModel()

        viewModel.onDatesSelected(startDate, endDate)
        viewModel.continueSelected()

        verifyEvents(BookingCalendarEvent.NavigateToFlexCalendar)
    }

    @Test
    fun `property selected and in edit mode verify navigate to flex calendar event`() {
        val selectedProperty = SelectedPropertyModel("ABC", "ABC Hotel")
        val model = BookingModel(
                search = SearchModel(
                        flexibleDate = true,
                        area = AreaModel(property = selectedProperty)
                )
        )
        every { bookingRepository.booking() } returns flowOf(model)
        setupViewModel()
        viewModel.editMode = true
        viewModel.continueSelected()

        verifyEvents(
                BookingCalendarEvent.NavigateToFlexCalendar
        )
    }

    @Test
    fun `location is present and in edit mode verify navigate to flex calendar event`() {
        val locationModel = LocationModel("ABC", "ABC Hotel", 80.0, 80.0, 10.0)
        val model = BookingModel(
                search = SearchModel(
                        flexibleDate = true,
                        area = AreaModel(location = locationModel)
                )
        )
        every { bookingRepository.booking() } returns flowOf(model)
        setupViewModel()
        viewModel.editMode = true
        viewModel.continueSelected()

        verifyEvents(
                BookingCalendarEvent.NavigateToFlexCalendar
        )
    }

    @Test
    fun `verify if selected date is tonight continue button is updated`() {
        every {
            contentResolver.getString(R.string.BOOK_FOR_TONIGHT)
        } returns "ABC"

        every {
            contentResolver.getString(R.string.YOUR_SEARCH_TONIGHT_BOOKING)
        } returns "ABC"

        every {
            contentResolver.getQuantityString(R.plurals.CAPITAL_NIGHTS_PLURAL, any(), any())
        } returns "ABC"

        val today = getCalendarDate(0)
        val tomorrow = getCalendarDate(1)

        every { bookingRepository.booking() } returns flowOf(BookingModel())
        setupViewModel()
        viewModel.onDatesSelected(today, tomorrow)

        currentState.formattedStartDate isEqualTo dayFormat.formatCal(today)
        currentState.formattedEndDate isEqualTo dayFormat.formatCal(tomorrow)
        currentState.numberOfNights isEqualTo 1
        currentState.buttonLabel isEqualTo "ABC"
        currentState.buttonContentDescription isEqualTo "ABC"
    }

    private fun getCalendarDate(day: Int) = DateUtils.getTodayCalendar().apply {
        add(Calendar.DAY_OF_YEAR, day)
    }
}

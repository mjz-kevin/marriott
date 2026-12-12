package com.marriott.mrt.v10.features.booking.sub_features.rate_details

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import com.marriott.mrt.v10.features.booking.common.RoomRateUtils
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsEvents
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsViewModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import org.junit.Test
import java.text.SimpleDateFormat

class RateDetailsViewModelTest : MarriottBaseTest() {

    private val tripsRepo: TripsRepository = mockk(relaxed = true)
    private val propertyRepo: PropertyRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val productsRepository: ProductsRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val roomRateUtils: RoomRateUtils = mockk(relaxed = true)
    private val dttBookingUtils: DTTBookingUtils = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)

    private val tripsModelState: MRTCustomerModelState<TripsModel> = mockk(relaxed = true)
    private val tripDetailsState: MRTCustomerModelState<TripDetailsModel> = mockk(relaxed = true)
    private val propertyInfoState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)

    private var confirmationNumber: String = "11111111"
    private var isRateListScreen: Boolean = false
    private var propertyCode: String = "PCODE"
    private var startDate: String = "2021-01-02"
    private var endDate: String = "2021-01-09"
    private var itemId: String = "2021-01-09"
    private var cancellationNumber: String = ""
    private var tripsRateDetailsModel = FakeModels.tripsRateDetailsModel()[0]

    private lateinit var viewModel: RateDetailsViewModel
    private val eventObserver: (RateDetailsEvents) -> Unit = mockk(relaxed = true)

    private fun viewModelProvider(): RateDetailsViewModel = RateDetailsViewModel(
        tripsRepository = tripsRepo,
        propertyRepository = propertyRepo,
        bookingRepository = bookingRepository,
        productsRepository = productsRepository,
        contentResolver = contentResolver,
        dateResolver = dateResolver,
        roomRateUtils = roomRateUtils,
        dttBookingUtils = dttBookingUtils,
        authManager = authManager,
    )

    private fun setupViewModel() {
        viewModel = viewModelProvider()
        testScope.launch {
            viewModel.events.collect { eventObserver(it) }
        }
    }

    @Test
    fun `initial state check`() {
        setupViewModel()
        val initialState = viewModel.buildInitialState()
        initialState.isLoading isEqualTo false
        initialState.header isEqualTo null
        initialState.infoSections.isEmpty() isEqualTo true
    }

    @Test
    fun `verify basic data loading from trips`() {
        setupModelStateForTrips()
        setupViewModel()
        viewModel.initRateDetails(false, confirmationNumber, isRateListScreen)
        val viewState = viewModel.viewState.value
        viewState.infoSections.isNotEmpty() isEqualTo true
        (viewState.header != null) isEqualTo true
        viewState.isLoading isEqualTo false
    }

    @Test
    fun `verify basic events`() {
        setupViewModel()
        viewModel.onBackClicked()

        verify {
            eventObserver.invoke(RateDetailsEvents.NavigateBack)
        }
    }

    private fun setupModelStateForTrips() {
        val trip = Trip(
            confirmationNumber = confirmationNumber,
            propertyCode = propertyCode,
            itemId = itemId,
            startDate = startDate,
            endDate = endDate,
            cancellationNumber = cancellationNumber,
        )
        every { tripsModelState.observeTrips() } returns flowOf(
            LoadingState.Success(
                FakeModels.tripsModel(
                    status = TripStatus.ACTIVE,
                    trips = listOf(trip),
                ),
            ),
        )
        coEvery { tripsRepo.getTrips(TripStatus.ACTIVE) } returns tripsModelState

        every { tripDetailsState.observeTripDetails() } returns flowOf(
            LoadingState.Success(
                FakeModels.tripDetailsMock(
                    confirmationNumber = confirmationNumber,
                    productDetails = listOf(tripsRateDetailsModel),
                ),
            ),
        )
        coEvery { tripsRepo.getTripDetails(confirmationNumber) } returns tripDetailsState

        every { propertyInfoState.observe(any(), any()) } returns flowOf(
            LoadingState.Success(FakeModels.propertyInfoModel()),
        )
        coEvery {
            propertyRepo.getPropertyInformation(
                propertyCode = propertyCode,
            )
        } returns propertyInfoState

        every { contentResolver.getString(any()) } returns "Test"

        every {
            dateResolver.getDateFormatter(
                R.string.DATE_MONTH_DAY_YEAR_SHORT,
            )
        } returns SimpleDateFormat("MMM dd, yyyy")
    }
}

package com.marriott.mrt.v10.features.booking.sub_features.room_details

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.room_details.RoomDetailsRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.features.booking.sub_features.room_details.view_model.RoomDetailsEvents
import com.marriott.mrt.v10.features.booking.sub_features.room_details.view_model.RoomDetailsIntent
import com.marriott.mrt.v10.features.booking.sub_features.room_details.view_model.RoomDetailsState
import com.marriott.mrt.v10.features.booking.sub_features.room_details.view_model.RoomDetailsUiItem
import com.marriott.mrt.v10.features.booking.sub_features.room_details.view_model.RoomDetailsViewModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verifyOrder
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import org.junit.Test

class RoomDetailsViewModelTest : MarriottBaseTest() {

    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val roomDetailsRepository: RoomDetailsRepository = mockk(relaxed = true)
    private val productsRepository: ProductsRepository = mockk(relaxed = true)

    private val roomProductDetailsModelState: MRTModelState<RoomProductDetailsModel> =
            mockk(relaxed = true)
    private val tripsModelState: MRTCustomerModelState<TripsModel> = mockk(relaxed = true)
    private val tripDetailsState: MRTCustomerModelState<TripDetailsModel> = mockk(relaxed = true)
    private val propertyInfoState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)

    // trips data for testing trips flow
    private var confirmationNumber: String = "11111111"
    private lateinit var viewModel: RoomDetailsViewModel
    private val eventObserver: (RoomDetailsEvents) -> Unit = mockk(relaxed = true)
    private val currentState: RoomDetailsState
        get() = viewModel.currentState

    private fun viewModelProvider(): RoomDetailsViewModel = RoomDetailsViewModel(
            tripsRepository,
            propertyRepository,
            bookingRepository,
            roomDetailsRepository,
            productsRepository
    )

    override fun setup() {
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        every { roomProductDetailsModelState.observeProducts() } returns flowOf(
                LoadingState.Success(FakeModels.roomProductDetailsModel())
        )
        every {
            productsRepository.getRoomProductDetails(any(), any())
        } returns roomProductDetailsModelState
    }

    private fun setupViewModel() {
        viewModel = viewModelProvider()
        testScope.launch {
            viewModel.events.collect {
                eventObserver(it)
            }
        }
    }

    private fun verifyEvents(vararg events: RoomDetailsEvents) {
        verifyOrder {
            events.forEach {
                eventObserver.invoke(it)
            }
        }
    }

    @Test
    fun `initial state check`() {
        setupViewModel()
        val list = viewModel.buildInitialState().roomDetailsItems
        list.size isEqualTo 1
        list.firstOrNull() isInstanceOf RoomDetailsUiItem.Skeleton::class.java
    }

    @Test
    fun `verify basic events`() {
        setupViewModel()
        viewModel.onBackClicked()

        verifyEvents(RoomDetailsEvents.NavigateBack)
    }

    @Test
    fun `verify feature expanded state toggles`() {
        setupViewModel()
        viewModel.updateState(
                RoomDetailsState(
                        roomDetailsItems = listOf(
                                RoomDetailsUiItem.Feature(
                                        id = "feature-1",
                                        title = "Room Overview",
                                        details = listOf("Phones: 2")
                                )
                        )
                )
        )

        viewModel.processIntent(RoomDetailsIntent.ToggleFeatureExpanded("feature-1"))

        val feature = currentState.roomDetailsItems.first() as RoomDetailsUiItem.Feature
        feature.isExpanded isEqualTo true
    }

    /*
    @Test
    fun `verify page loads from booking`() {
        setupViewModel()
        viewModel.initRoomDetails(tripId = null, propertyCode = null, roomTypeId = null)
        launch {
            val skeletonItems = currentState.roomDetailsItems.filterIsInstance(RoomDetailsUiItem.Skeleton::class.java)
            assert(skeletonItems.isEmpty()) { "List is still in initial state. Has skeleton item." }
            assert(currentState.roomDetailsItems.isNotEmpty())
        }
    }
     */

    @Test
    fun `verify page loads from trips`() {
        setupModelStateForTrips()
        setupViewModel()
        viewModel.initRoomDetails(
                tripId = confirmationNumber,
                propertyCode = null,
                roomTypeId = null
        )
        val skeletonItems =
                currentState.roomDetailsItems.filterIsInstance<RoomDetailsUiItem.Skeleton>()
        assert(skeletonItems.isEmpty()) { "List is still in initial state. Has skeleton item." }
        assert(currentState.roomDetailsItems.isNotEmpty())
    }

    private fun setupModelStateForTrips() {
        val propertyCode = "PCODE"

        // trips model mock
        val trip = Trip(
                confirmationNumber = confirmationNumber,
                propertyCode = propertyCode,
                itemId = "123456789",
                startDate = "2021-01-09",
                endDate = "2021-01-09",
                cancellationNumber = ""
        )
        every { tripsModelState.observeTrips() } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripsModel(
                                status = TripStatus.ACTIVE,
                                trips = listOf(trip)
                        )
                )
        )
        coEvery { tripsRepository.getTrips(TripStatus.ACTIVE) } returns tripsModelState

        // trip details mock
        every { tripDetailsState.observeTripDetails() } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripDetailsMock(confirmationNumber = confirmationNumber)
                )
        )
        coEvery { tripsRepository.getTripDetails(confirmationNumber) } returns tripDetailsState

        // property info mock
        every { propertyInfoState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(FakeModels.propertyInfoModel())
        )
        coEvery {
            propertyRepository.getPropertyInformation(
                    propertyCode = propertyCode
            )
        } returns propertyInfoState
    }
}

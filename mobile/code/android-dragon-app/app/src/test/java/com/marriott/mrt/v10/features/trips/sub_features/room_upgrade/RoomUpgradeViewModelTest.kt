package com.marriott.mrt.v10.features.trips.sub_features.room_upgrade

import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomRateModel
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductRateDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsRoomDetailsModel
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeModel
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeOptionsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.upsell.RoomUpgradeRepository
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.RoomUpgradeAnalytics
import com.marriott.mrt.v10.features.common.header_tile.HeaderTileItem
import com.marriott.mrt.v10.features.trips.sub_features.room_upgrade.adapter.RoomUpgradeCurrentRoomItem
import com.marriott.mrt.v10.features.trips.sub_features.room_upgrade.view_model.RoomUpgradeEvents
import com.marriott.mrt.v10.features.trips.sub_features.room_upgrade.view_model.RoomUpgradeState
import com.marriott.mrt.v10.features.trips.sub_features.room_upgrade.view_model.RoomUpgradeViewModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.runs
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

class RoomUpgradeViewModelTest :
    MarriottBaseViewModelTest<RoomUpgradeState, RoomUpgradeEvents, RoomUpgradeViewModel>() {

    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val roomUpgradeAnalytics: RoomUpgradeAnalytics = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val productsRepository: ProductsRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val roomUpgradeRepository: RoomUpgradeRepository = mockk(relaxed = true)
    private val tripsDetailsModelState: MRTCustomerModelState<TripDetailsModel> =
            mockk(relaxed = true)
    private val tripsModelState: MRTCustomerModelState<TripsModel> = mockk(relaxed = true)
    private val roomUpgradeModelState: MRTModelState<RoomUpgradeOptionsModel> = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val tripId = "999999999"
    private val propertyName = "propertyName"
    private val imageUrl = "imageUrl"
    private val roomType = "roomType"
    private val propertyCode = "BOSLO"

    override fun viewModelProvider(): RoomUpgradeViewModel =
            RoomUpgradeViewModel(
                    tripsRepo = tripsRepository,
                    propertyRepo = propertyRepository,
                    roomUpgradeRepo = roomUpgradeRepository,
                    contentResolver = contentResolver,
                    roomUpgradeAnalytics = roomUpgradeAnalytics,
                    bookingRepository = bookingRepository,
                    productsRepository = productsRepository
            )

    @After
    override fun tearDown() {
        clearAllMocks()
        unmockkAll()
        super.tearDown()
    }

    @Before
    fun setUp() {
        super.setup()
        clearAllMocks()
        unmockkAll()
        registerDefaultValue(
                HousekeepingSelection::class,
                HousekeepingSelection.NONE
        )
        mockObjects()
    }

    @Test
    fun `given viewModel is initialized when building initial state then initial state is built correctly`() {
        setupViewModel()
        viewModel.buildInitialState()
        val viewState = viewModel.viewState.value
        assert(currentState.roomUpgradeList.isNotEmpty())
        viewState?.isRefreshLoaderVisible isEqualTo false
    }

    @Test
    fun `given viewModel setTripInfo method is called then verify event for LoadRoomUpgradeOptions`() {
        registerDefaultValueForStatusAndStayStatus()
        mockPropertyMedia()
        mockPropertyInformation()
        mockTripDetails()
        setupViewModel()
        viewModel.setTripInfo(tripId, propertyCode)

        verifyEvent(RoomUpgradeEvents.LoadRoomUpgradeOptions)
    }

    @Test
    fun `given viewModel setTripInfo method is called when getRoomUpgrade is error then verify event`() = runTest {
        registerDefaultValueForStatusAndStayStatus()
        mockRoomUpgrade(isSuccessful = false)
        mockPropertyMedia()
        mockPropertyInformation()
        mockTripDetails()

        every {
            contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
        } returns "API_ERROR_API_IS_DOWN_MESSAGE"

        setupViewModel()
        viewModel.setTripInfo(tripId, propertyCode)
        viewModel.loadRoomUpgradeOptions()
        coVerify(exactly = 1) {
            roomUpgradeRepository.getRoomUpgradeOptionsForTrip(tripId, true)
        }
        verifyEvent(
            RoomUpgradeEvents.DisplayError("API_ERROR_API_IS_DOWN_MESSAGE")
        )
    }

    @Test
    fun `given viewModel setTripInfo called when getRoomUpgrade is Success then verify list`() =
            runTest {
        registerDefaultValueForStatusAndStayStatus()
        mockRoomUpgrade(isSuccessful = true)
        mockPropertyMedia()
        mockPropertyInformation()
        mockTripDetails()

        setupViewModel()
        viewModel.setTripInfo(tripId, propertyCode)
                viewModel.loadRoomUpgradeOptions()

        currentState.roomUpgradeList.size isNotEqualTo 0
        (currentState.roomUpgradeList[0] as RoomUpgradeCurrentRoomItem).roomName isEqualTo "roomName"

        (currentState.roomUpgradeList[1] as HeaderTileItem).titleRes isEqualTo R.string.SNA_REQUEST_OPTIONS_HEADER
        (currentState.roomUpgradeList[1] as HeaderTileItem).isViewAllVisible isEqualTo false
        (currentState.roomUpgradeList[1] as HeaderTileItem).isTopDividerVisible isEqualTo false
        (currentState.roomUpgradeList[1] as HeaderTileItem).isBottomDividerVisible isEqualTo false

    }

    @Test
    fun `given onRefresh called when getRoomUpgrade is Success then verify forceUpdate`() = runTest {
        registerDefaultValueForStatusAndStayStatus()
        mockRoomUpgrade(isSuccessful = true)
        mockPropertyMedia()
        mockPropertyInformation()
        mockTripDetails()

        setupViewModel()
        viewModel.setTripInfo(tripId, propertyCode)
        viewModel.loadRoomUpgradeOptions()
        viewModel.onRefresh()

        verify(exactly = 1) {
            roomUpgradeModelState.forceUpdate()
        }
    }

    @Test
    fun `given viewModel onRoomUpgradeButtonClicked when Room Upgrade got product details then verify event`() {
        mockBooking()
        coEvery { bookingRepository.updateBooking(any()) } returns Unit
        coEvery { bookingRepository.saveToDisk(any()) } returns Unit
        coEvery { bookingRepository.createDeepLinkBookingModelFromTrip(any()) } returns
                flowOf(LoadingState.Success(defaultData<BookingModel>()))

        mockProductRateDetails(isSuccessful = true)

        setupViewModel()
        viewModel.onRoomUpgradeButtonClicked(defaultData<RoomUpgradeModel>(), 1)

        verifyEvent(RoomUpgradeEvents.NavigateToReviewReservation)

    }

    @Test
    fun `given viewModel onRoomUpgradeButtonClicked when product details is error then verify event`() {
        mockBooking()
        mockProductRateDetails(isSuccessful = false)

        every {
            contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
        } returns "API_ERROR_API_IS_DOWN_MESSAGE"

        setupViewModel()
        viewModel.onRoomUpgradeButtonClicked(defaultData<RoomUpgradeModel>(), 1)

        verifyEvent(
                RoomUpgradeEvents.DisplayError(
                        "API_ERROR_API_IS_DOWN_MESSAGE"
                )
        )
    }

    @Test
    fun `given viewModel onRoomUpgradeButtonClicked when product details is Success and DeepLinkBookingModel is error then verify event`() {
        mockBooking()

        coEvery { bookingRepository.createDeepLinkBookingModelFromTrip(any()) } returns
                flowOf(LoadingState.Error())

        mockProductRateDetails(isSuccessful = true)

        every {
            contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
        } returns "API_ERROR_API_IS_DOWN_MESSAGE"

        setupViewModel()
        viewModel.onRoomUpgradeButtonClicked(defaultData<RoomUpgradeModel>(), 1)

        verifyEvent(
                RoomUpgradeEvents.DisplayError(
                        "API_ERROR_API_IS_DOWN_MESSAGE"
                )
        )

    }

    @Test
    fun `when onRoomDetailsClicked, onRoomUpgradeImageClicked, onRoomUpgradeDetailsClicked, onBackPressed is clicked then verify events`() {
        registerDefaultValueForStatusAndStayStatus()
        mockPropertyMedia()
        mockPropertyInformation()
        mockTripDetails()

        setupViewModel()
        viewModel.setTripInfo(tripId, propertyCode)
        viewModel.onRoomDetailsClicked()
        viewModel.onRoomUpgradeImageClicked(roomType, imageUrl, propertyCode, propertyName)
        viewModel.onRoomUpgradeDetailsClicked(propertyCode, roomType)
        viewModel.onBackPressed()

        verifyEvents(
                RoomUpgradeEvents.NavigateToRoomDetails(tripId),
                RoomUpgradeEvents.NavigateToPhotoFragment(
                        roomType = roomType,
                        imageUrl = imageUrl,
                        propertyCode = propertyCode,
                        propertyName = propertyName
                ),
                RoomUpgradeEvents.NavigateToRoomDetails(
                        propertyCode = propertyCode,
                        roomType = roomType
                ),
                RoomUpgradeEvents.BackPressed
        )

    }

    private fun mockPropertyInformation() {
        every {
            propertyRepository.getPropertyInformation(
                    propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyInfoModel>()
        )
    }

    private fun mockPropertyMedia() {
        every {
            propertyRepository.getMedia(
                    propertyCode = propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = propertyCode,
                )
        )
    }

    private fun mockObjects() {
        mockkObject(MainApplication)
        every { MainApplication.instance } returns mainApplication

        mockkObject(CrashReporter)
        every { CrashReporter.startTrace(any(), any()) } just runs
        every { CrashReporter.stopTrace(any(), any(), any()) } just runs
        every { CrashReporter.startTransactionTimerProperty(any(), any(), any(), any()) } just runs
        every {
            CrashReporter.endTransactionTimerProperty(any(), any(), any())
        } just runs
    }

    private fun registerDefaultValueForStatusAndStayStatus() {
        registerDefaultValue(
                Status::class,
                Status.BOOKED
        )
        registerDefaultValue(
                StayStatus::class,
                StayStatus.NONE
        )
    }

    private fun mockBooking() {
        coEvery { bookingRepository.booking() } returns flowOf(
                defaultData<BookingModel>().copy(
                        roomRate = defaultData<RoomRateModel>().copy(
                                uxlMigrationStatusHeader = "uxlMigrationStatusHeader"
                        )
                )
        )
    }

    private fun mockRoomUpgrade(isSuccessful: Boolean) {
        every { authManager.customerIdOrEmpty } returns "authed"
        every { roomUpgradeModelState.observe(any(), any()) } returns
                if (isSuccessful) {
                    flowOf(
                            LoadingState.Success(
                                    defaultData<RoomUpgradeOptionsModel>().copy(
                                            tripId = tripId,
                                            listOf(defaultData<RoomUpgradeModel>())
                                    )
                            )
                    )
                } else {
                    flowOf(LoadingState.Error())
                }
        coEvery {
            roomUpgradeRepository.getRoomUpgradeOptionsForTrip(
                    tripId, true
            )
        } returns roomUpgradeModelState
    }

    private fun mockProductRateDetails(isSuccessful: Boolean) {
        val loadingStateOutput = if (isSuccessful) {
            LoadingState.Success(
                    defaultData<ProductRateDetailsModel>()
            )

        } else {
            LoadingState.Error()
        }

        coEvery {
            productsRepository.getProductRateDetails(any()).observeProducts()
        } returns flowOf(loadingStateOutput)
    }

    private fun mockTripDetails() {
        every { tripsDetailsModelState.observeTripDetails() } returns flowOf(
                LoadingState.Success(
                        defaultData<TripDetailsModel>().copy(
                                status = Status.CHECK_IN_ELIGIBLE,
                                roomDetails = defaultData<TripsRoomDetailsModel>().copy(
                                        roomName = "roomName"
                                )
                        )
                )
        )
        every { tripsRepository.getTripDetails(tripId) } returns tripsDetailsModelState
        every { tripsModelState.observeTrips() } returns flowOf(
                LoadingState.Success(defaultData())
        )
        every { tripsRepository.getTrips(any()) } returns tripsModelState
    }
}

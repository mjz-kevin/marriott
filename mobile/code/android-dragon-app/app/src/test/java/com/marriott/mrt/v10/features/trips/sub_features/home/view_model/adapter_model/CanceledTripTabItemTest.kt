package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model

import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsTabEvents
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsViewModel
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.TripDependencyProvider
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import com.marriott.mrt.v10.utils.FakeModels
import com.marriott.mrt.v10.utils.MarriottStateGenericItemTest
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CanceledTripTabItemTest :
    MarriottStateGenericItemTest<TripsTabState, CanceledTripsTabItem>() {

    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val dependencies: TripDependencyProvider = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val tripsModelState: MRTCustomerModelState<TripsModel> = mockk(relaxed = true)

    private var propertyCode = "CODE"
    private val tripId = "999999999"
    private val startDate = "2024-01-02"
    private val endDate = "2024-01-09"
    private var itemId: String = "456"
    private var cancellationNumber: String = "123456"

    override fun genericItemProvider(): CanceledTripsTabItem {
        return CanceledTripsTabItem(
                dependencies = dependencies
        )
    }

    @Before
    fun setUp() {
        super.setup()
        clearAllMocks()
        unmockkAll()
        registerDefaultValues()
        setupMocks()
    }

    @After
    override fun tearDown() {
        clearAllMocks()
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given viewModel is initialized when building initial state then check initial state is built correctly`() {
        setupGenericItem()

        genericItem.viewState.value?.tripsList?.size isNotEqualTo 0

        val lazyCanceledTripItem = (currentState.tripsList[0] as LazyCanceledTripItem)

        lazyCanceledTripItem.viewState.value?.propertyCode isEqualTo propertyCode
        lazyCanceledTripItem.viewState.value?.confirmationNumber isEqualTo tripId
        lazyCanceledTripItem.viewState.value?.cancellationNumber isEqualTo cancellationNumber
    }

    @Test
    fun `when setting up generic item and calling buildInitialState then verify the state object returned`() {
        setupGenericItem()

        genericItem.buildInitialState() isEqualTo TripsTabState(
                tripsList = List(2) {
                    SkeletonLoaderItem(
                            screenLayoutId = R.layout.trips_item_trips_canceled_skeleton_view_item_10
                    )
                }
        )
    }

    @Test
    fun `given getTrips calls success and there are no cancel trips list when calling onItemCreated then verify EmptyTripsItem `() =
            runTest {
                coEvery { tripsModelState.observeTrips() } returns flowOf(
                        LoadingState.Success(defaultData<TripsModel>())
                )
                every { tripsRepository.getTrips(TripStatus.CANCELLED) } returns tripsModelState
                setupGenericItem()

                val events = mutableListOf<TripsTabEvents>()
                val job = launch {
                    genericItem.tripsTabEvents.collect { event ->
                        events.add(event)
                    }
                }

                genericItem.onItemCreated()

                advanceUntilIdle()
                job.cancel()
                events.size isEqualTo 2
                events[0] isEqualTo TripsTabEvents.OnUpdateComplete

                val emptyTripsItem = (currentState.tripsList[0] as EmptyTripsItem)

                emptyTripsItem.tripsTabPosition isEqualTo TripsViewModel.CANCELED_TAB_POSITION
                emptyTripsItem.mainTextResourceId isEqualTo R.string.NO_CANCELED_TRIPS_LABEL
            }

    @Test
    fun `given getTrips calls success and there are is cancel trips when calling onItemCreated then verify event OnUpdateComplete`() =
            runTest {
                setupGenericItem()

                val events = mutableListOf<TripsTabEvents>()
                val job = launch {
                    genericItem.tripsTabEvents.collect { event ->
                        events.add(event)
                    }
                }

                genericItem.onItemCreated()

                advanceUntilIdle()
                job.cancel()
                events.size isEqualTo 2
                events[1] isEqualTo TripsTabEvents.OnUpdateComplete

            }

    @Test
    fun `given getTrips calls error when calling onItemCreated then verify event OnErrorEncountered`() =
            runTest {
                coEvery { tripsModelState.observeTrips() } returns flowOf(
                        LoadingState.Error()
                )
                every { tripsRepository.getTrips(TripStatus.CANCELLED) } returns tripsModelState

                every {
                    contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                } returns "API_ERROR_API_IS_DOWN_MESSAGE"

                setupGenericItem()

                val events = mutableListOf<TripsTabEvents>()
                val job = launch {
                    genericItem.tripsTabEvents.collect { event ->
                        events.add(event)
                    }
                }

                genericItem.onItemCreated()

                advanceUntilIdle()
                job.cancel()
                events.size isEqualTo 2
                events[1] isEqualTo TripsTabEvents.OnErrorEncountered(
                        "API_ERROR_API_IS_DOWN_MESSAGE"
                )

            }

    @Test
    fun `given there is a TripsModel when calling refresh then verify forceUpdate`() {
        setupGenericItem()

        genericItem.refresh()

        verify(exactly = 1) {
            tripsModelState.forceUpdate()
        }
    }

    @Test
    fun `when onBookAgainClicked is invoked then verify event`() = runTest {
        coEvery { tripsModelState.observeTrips() } returns flowOf(
                LoadingState.Success(defaultData<TripsModel>())
        )
        every { tripsRepository.getTrips(TripStatus.CANCELLED) } returns tripsModelState

        setupGenericItem()

        val events = mutableListOf<TripsTabEvents>()
        val job = launch {
            genericItem.tripsTabEvents.collect { event ->
                events.add(event)
            }
        }

        genericItem.onBookAgainClicked(propertyCode)

        advanceUntilIdle()

        job.cancel()

        events.size isEqualTo 2
        events[0] isEqualTo TripsTabEvents.OnUpdateComplete
        events[1] isEqualTo TripsTabEvents.OnBookAgainClicked(propertyCode)
    }

    private fun registerDefaultValues() {
        registerDefaultValue(
                TripStatus::class,
                TripStatus.ACTIVE
        )
    }

    private fun mockDependencyProvider() {
        every { dependencies.contentResolver } returns contentResolver
        every { dependencies.tripsRepository } returns tripsRepository
    }

    private fun setupMocks() {
        mockkObject(MainApplication)
        every { MainApplication.instance } returns mainApplication
        mockkObject(DeviceUtils)
        mockDependencyProvider()
        mockGetTripsCall()
    }

    private fun mockGetTripsCall() {
        val trip = Trip(
                confirmationNumber = tripId,
                propertyCode = propertyCode,
                itemId = itemId,
                startDate = startDate,
                endDate = endDate,
                cancellationNumber = cancellationNumber
        )
        coEvery { tripsModelState.observeTrips() } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripsModel(
                                status = TripStatus.CANCELLED,
                                trips = listOf(trip)
                        )
                )
        )
        every { tripsRepository.getTrips(TripStatus.CANCELLED) } returns tripsModelState
    }

}

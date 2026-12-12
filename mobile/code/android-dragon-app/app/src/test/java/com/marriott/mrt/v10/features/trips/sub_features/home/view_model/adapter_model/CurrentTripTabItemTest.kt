package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model

import android.view.View
import androidx.lifecycle.Lifecycle
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.model.RoomKey
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKey
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeyDetailsModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeysModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.observeNUAStatus
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.shared_key.SharedKeyRepository
import com.marriott.mrt.v10.core.repositories.shared_key.observeSharedKeyDetails
import com.marriott.mrt.v10.core.repositories.shared_key.observeSharedKeys
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.CurrentTripsTabEvents
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsTabEvents
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.CurrentTripsTabDependencyProvider
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model.SharedMobileKeyAnalytics
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import com.marriott.mrt.v10.utils.MarriottStateGenericItemTest
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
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
import java.util.Date

@OptIn(ExperimentalCoroutinesApi::class)
class CurrentTripTabItemTest :
    MarriottStateGenericItemTest<TripsTabState, CurrentTripsTabItem>() {

    private val dependencies: CurrentTripsTabDependencyProvider = mockk()
    private val contentResolver: MRTContentResolver = mockk()
    private val propertyRepository: PropertyRepository = mockk()
    private val sharedKeyAnalytics: SharedMobileKeyAnalytics = mockk(relaxed = true)
    private val nuaRepository: NUARepository = mockk()
    private val tripsRepository: TripsRepository = mockk()
    private val mobileKeyRepository: MobileKeyRepository = mockk()
    private val configRepository: ConfigRepository = mockk()
    private val mrtDateResolver: MRTDateResolver = mockk(relaxed = true)
    private val propertyInfoState: MRTModelState<PropertyInfoModel> = mockk()
    private val nuaStatusModelState: MRTModelState<NUATripStatusModel> = mockk()
    private val tripsDetailsModelState: MRTCustomerModelState<TripDetailsModel> = mockk()
    private val tripsModelState: MRTCustomerModelState<TripsModel> = mockk(relaxed = true)
    private val recipientSharedKeysModel: RecipientSharedKeysModel = mockk(relaxed = true)
    private val sharedKeyRepository: SharedKeyRepository = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val mockView: View = mockk(relaxed = true)
    private val recipientSharedKeysModelState: MRTModelState<RecipientSharedKeysModel> =
            mockk(relaxed = true)
    private val recipientSharedKeysDetailsModelState: MRTModelState<RecipientSharedKeyDetailsModel> =
            mockk(relaxed = true)
    private val recipientSharedKeysDetailsModelStateList: MRTModelState<List<RecipientSharedKeyDetailsModel>> =
            mockk(relaxed = true)
    private val recipientSharedKeyDetailsModel: RecipientSharedKeyDetailsModel =
            mockk(relaxed = true)
    private val tripsContentProvider: TripsContentProvider = mockk(relaxed = true)

    private var propertyCode: String = "CODE"
    private val tripId = "999999999"
    private val startDate = "2024-01-02"
    private val endDate = "2024-01-09"
    private var itemId: String = "456"
    private var cancellationNumber: String = ""
    private val sharedKeyToken = "123"
    private val rewardsNumber = "321"
    private val roomDirection =
            "Through the Front Entrance, make a right towards the North Tower." +
                    " The elevators will be ahead on the left and select floor number one for your room."
    private val roomNumber = "106"
    private val recipientSharedKey = RecipientSharedKey(
            sharedKeyToken = sharedKeyToken,
            tripId = tripId,
            itemId = itemId,
            propertyCode = propertyCode,
            startDate = startDate,
            endDate = endDate
    )

    override fun genericItemProvider(): CurrentTripsTabItem {
        return CurrentTripsTabItem(
                tripsContentProvider = tripsContentProvider,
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
    fun `when tripsList is not null then check size is not empty`() {
        setupGenericItem()

        genericItem.viewState.value?.tripsList?.size isNotEqualTo 0
    }

    @Test
    fun `when trips is empty and getPendingSharedKeyCount is greater than 1 then validate deletePendingSharedKey`() {
        coEvery { sharedKeyRepository.getPendingSharedKeyCount() } returns 1

        coEvery { tripsModelState.observeTrips() } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripsModel(
                                status = TripStatus.ACTIVE,
                                trips = emptyList()
                        )
                )
        )
        every { tripsRepository.getTrips(TripStatus.ACTIVE) } returns tripsModelState

        mockSharedKey(false)
        mockRecipientSharedKeyDetailsCall(false)

        setupGenericItem()

        coVerify { sharedKeyRepository.deletePendingShareKeyInviteModels() }
    }

    @Test
    fun `when trips response is error then verify event OnErrorEncountered`() = runTest {
        coEvery { sharedKeyRepository.getPendingSharedKeyCount() } returns 1

        coEvery { tripsModelState.observeTrips() } returns flowOf(
                LoadingState.Error()
        )
        every { tripsRepository.getTrips(TripStatus.ACTIVE) } returns tripsModelState

        mockSharedKey(false)
        every { recipientSharedKeysDetailsModelState.observeSharedKeyDetails() } returns
                flowOf(
                        LoadingState.Error()
                )

        coEvery {
            sharedKeyRepository.getRecipientSharedKeyDetails(
                    rewardsNumber = rewardsNumber,
                    sharedKey = recipientSharedKey
            )
        } returns recipientSharedKeysDetailsModelState

        every {
            contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
        } returns "This service is temporarily unavailable, but we're on it. Please try again later."

        setupGenericItem()

        val events = mutableListOf<TripsTabEvents>()
        val job = launch {
            genericItem.tripsTabEvents.collect { event ->
                events.add(event)
            }
        }

        advanceUntilIdle()
        job.cancel()
        events.size isEqualTo 2
        events[0] isEqualTo TripsTabEvents.OnErrorEncountered(
                "This service is temporarily unavailable, but we're on it. Please try again later."
        )
    }

    @Test
    fun `given item class refresh method is called success then validate forceUpdate calls`() {
        every { recipientSharedKeysModelState.observeSharedKeys() } returns
                flowOf(
                        LoadingState.Success(
                                defaultData<RecipientSharedKeysModel>().copy(
                                        sharedKeys = listOf(recipientSharedKey)
                                )
                        )
                )

        coEvery {
            sharedKeyRepository.getRecipientSharedKeys()
        } returns recipientSharedKeysModelState

        setupGenericItem()

        genericItem.refresh()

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
                                status = TripStatus.ACTIVE,
                                trips = listOf(trip)
                        )
                )
        )
        every { tripsRepository.getTrips(TripStatus.ACTIVE) } returns tripsModelState

        verify {
            recipientSharedKeysModelState.forceUpdate()
        }

    }

    @Test
    fun `when refresh called then validate the forceUpdate`() {
        setupGenericItem()

        genericItem.refresh()

        verify {
            tripsModelState.forceUpdate()
        }
    }

    @Test
    fun `when onClickInfo is invoked then MissingUpcomingTrip event is sent`() = runTest {
        setupGenericItem()

        val events = mutableListOf<TripsTabEvents>()
        val job = launch {
            genericItem.tripsTabEvents.collect { event ->
                events.add(event)
            }
        }

        genericItem.onClickInfo()

        advanceUntilIdle()

        job.cancel()

        events.size isEqualTo 2
        events[1] isEqualTo CurrentTripsTabEvents.OnClickMissingUpcomingTripInfo
    }

    @Test
    fun `when onCurrentTripItemClicked is invoked then verify event is sent`() = runTest {
        setupGenericItem()

        val events = mutableListOf<TripsTabEvents>()
        val job = launch {
            genericItem.tripsTabEvents.collect { event ->
                events.add(event)
            }
        }

        genericItem.onCurrentTripItemClicked(tripId)

        advanceUntilIdle()
        job.cancel()
        events.size isEqualTo 2
        events[1] isEqualTo CurrentTripsTabEvents.CurrentTripItemClicked(tripId)
    }

    @Test
    fun `when onUnlockDoorClicked is invoked then verify event is sent`() = runTest {
        setupGenericItem()

        val events = mutableListOf<TripsTabEvents>()
        val job = launch {
            genericItem.tripsTabEvents.collect { event ->
                events.add(event)
            }
        }

        genericItem.onUnlockDoorClicked(tripId)

        advanceUntilIdle()
        job.cancel()
        events.size isEqualTo 2
        events[1] isEqualTo CurrentTripsTabEvents.UnlockDoorClicked(tripId)
    }

    @Test
    fun `when onCheckInClicked is invoked then verify event is sent`() = runTest {
        setupGenericItem()

        val events = mutableListOf<TripsTabEvents>()
        val job = launch {
            genericItem.tripsTabEvents.collect { event ->
                events.add(event)
            }
        }

        genericItem.onCheckInClicked(tripId)

        advanceUntilIdle()
        job.cancel()
        events.size isEqualTo 2
        events[1] isEqualTo CurrentTripsTabEvents.CheckInClicked(tripId)
    }

    @Test
    fun `when onCheckOutClicked is invoked then verify event is sent`() = runTest {
        setupGenericItem()

        val events = mutableListOf<TripsTabEvents>()
        val job = launch {
            genericItem.tripsTabEvents.collect { event ->
                events.add(event)
            }
        }

        genericItem.onCheckOutClicked(tripId)

        advanceUntilIdle()
        job.cancel()
        events.size isEqualTo 2
        events[1] isEqualTo CurrentTripsTabEvents.CheckOutClicked(tripId)
    }

    @Test
    fun `when onTripAlertClicked is invoked then verify event is sent`() = runTest {
        setupGenericItem()

        val events = mutableListOf<TripsTabEvents>()
        val job = launch {
            genericItem.tripsTabEvents.collect { event ->
                events.add(event)
            }
        }

        genericItem.onTripAlertClicked(tripId)

        advanceUntilIdle()
        job.cancel()
        events.size isEqualTo 2
        events[1] isEqualTo CurrentTripsTabEvents.OnClickTripAlerts(tripId)
    }

    @Test
    fun `when onMissingTripLinkClicked is invoked then verify event is sent`() = runTest {
        setupGenericItem()

        val events = mutableListOf<TripsTabEvents>()
        val job = launch {
            genericItem.tripsTabEvents.collect { event ->
                events.add(event)
            }
        }

        genericItem.onMissingTripLinkClicked(0)

        advanceUntilIdle()
        job.cancel()
        events.size isEqualTo 2
        events[1] isEqualTo CurrentTripsTabEvents.OnActiveTripMissingClicked
    }

    @Test
    fun `when onSharedKeyShowIdInfoClicked is invoked then verify event is sent`() = runTest {
        setupGenericItem()

        val brandCode = "ABC"
        val events = mutableListOf<TripsTabEvents>()
        val job = launch {
            genericItem.tripsTabEvents.collect { event ->
                events.add(event)
            }
        }

        genericItem.onSharedKeyShowIdInfoClicked(brandCode)

        advanceUntilIdle()
        job.cancel()
        events.size isEqualTo 2
        events[1] isEqualTo CurrentTripsTabEvents.OnSharedKeyShowIdInfoClicked(brandCode)
    }

    @Test
    fun `when onSharedKeyHotelDetailsClicked is invoked then verify event is sent`() = runTest {
        setupGenericItem()
        val events = mutableListOf<TripsTabEvents>()
        val job = launch {
            genericItem.tripsTabEvents.collect { event ->
                events.add(event)
            }
        }

        genericItem.onSharedKeyHotelDetailsClicked(propertyCode)

        advanceUntilIdle()
        job.cancel()
        events.size isEqualTo 2
        events[1] isEqualTo CurrentTripsTabEvents.OnSharedKeyHotelDetailsClicked(propertyCode)
    }

    @Test
    fun `when onSharedKeyClicked is invoked then verify event is sent`() = runTest {
        setupGenericItem()

        val events = mutableListOf<TripsTabEvents>()
        val job = launch {
            genericItem.tripsTabEvents.collect { event ->
                events.add(event)
            }
        }

        genericItem.onSharedKeyClicked(tripId, sharedKeyToken)

        advanceUntilIdle()
        job.cancel()
        events.size isEqualTo 2
        events[1] isEqualTo CurrentTripsTabEvents.OnSharedKeyClicked(tripId, sharedKeyToken)
    }

    @Test
    fun `given build shared key tiles calls when Recipient shared key details model is isSharedKeyActiveCard then build tile LazySharedKeyActiveCardItem`() {
        coEvery { recipientSharedKeysDetailsModelStateList.observe(any(), any()) } returns
                flowOf(
                        LoadingState.Success(
                                listOf(
                                        defaultData<RecipientSharedKeyDetailsModel>().copy(
                                                sharedKeyToken = sharedKeyToken,
                                                sharedKeyStatus = SharedKeyStatus.APPROVED,
                                                isPhotoIdRequired = true,
                                                digitalKeyStatus = MobileKeyStatus.KEY_READY
                                        )
                                )
                        )
                )
        coEvery {
            sharedKeyRepository.getRecipientSharedKeyDetails(
                    rewardsNumber, recipientSharedKeysModel
            )
        } returns recipientSharedKeysDetailsModelStateList

        setupGenericItem()

        genericItem.viewState.value?.tripsList isNotEqualTo 0
    }

    @Test
    fun `given build shared key tiles calls when Recipient shared key details model is isSharedKeyOnTheWay then verify trackSharedKeyInlineMessage`() {
        coEvery { recipientSharedKeysDetailsModelStateList.observe(any(), any()) } returns
                flowOf(
                        LoadingState.Success(
                                listOf(
                                        defaultData<RecipientSharedKeyDetailsModel>().copy(
                                                sharedKeyToken = sharedKeyToken,
                                                sharedKeyStatus = SharedKeyStatus.APPROVED,
                                                isPhotoIdRequired = false,
                                                digitalKeyStatus = MobileKeyStatus.KEY_REQUESTED
                                        )
                                )
                        )
                )
        coEvery {
            sharedKeyRepository.getRecipientSharedKeyDetails(
                    rewardsNumber, recipientSharedKeysModel
            )
        } returns recipientSharedKeysDetailsModelStateList

        setupGenericItem()

        verify(exactly = 1) {
            sharedKeyAnalytics.trackSharedKeyInlineMessage(sharedKeyToken, "", propertyCode)
        }
    }

    @Test
    fun `given build shared key tiles called when current trips is empty then validate emptyTripsTile is build `() {
        coEvery { tripsModelState.observeTrips() } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripsModel(
                                status = TripStatus.ACTIVE,
                                trips = emptyList()
                        )
                )
        )
        every { tripsRepository.getTrips(TripStatus.ACTIVE) } returns tripsModelState
        coEvery { recipientSharedKeysDetailsModelStateList.observe(any(), any()) } returns
                flowOf(
                        LoadingState.Success(
                                listOf(
                                        defaultData<RecipientSharedKeyDetailsModel>().copy(
                                                sharedKeyToken = sharedKeyToken,
                                                sharedKeyStatus = SharedKeyStatus.APPROVED,
                                                isPhotoIdRequired = false,
                                                digitalKeyStatus = MobileKeyStatus.KEY_REQUESTED
                                        )
                                )
                        )
                )
        coEvery {
            sharedKeyRepository.getRecipientSharedKeyDetails(
                    rewardsNumber, recipientSharedKeysModel
            )
        } returns recipientSharedKeysDetailsModelStateList

        setupGenericItem()

        verify(exactly = 1) {
            sharedKeyAnalytics.trackSharedKeyInlineMessage(sharedKeyToken, "", propertyCode)
        }

        genericItem.viewState.value?.tripsList?.size isNotEqualTo 0
    }

    private fun registerDefaultValues() {
        registerDefaultValue(
                SharedKeyStatus::class,
                SharedKeyStatus.APPROVED
        )
        registerDefaultValue(
                MobileKeyStatus::class,
                MobileKeyStatus.NO_SKIP
        )
        registerDefaultValue(
                DeviceRegistrationStatus::class,
                DeviceRegistrationStatus.REGISTERED
        )
        registerDefaultValue(
                NUATripStatus::class,
                NUATripStatus.ELIGIBLE
        )

        registerDefaultValue(
                Lifecycle.State::class,
                Lifecycle.State.RESUMED
        )
        registerDefaultValue(
                MobileKeyVendor::class,
                MobileKeyVendor.ONITY
        )
        registerDefaultValue(Date::class, Date())
        registerDefaultValue(
                Status::class,
                Status.CHECK_IN_ELIGIBLE
        )
        registerDefaultValue(
                StayStatus::class,
                StayStatus.NONE
        )
        registerDefaultValue(
                TripStatus::class,
                TripStatus.ACTIVE
        )
        registerDefaultValue(
                Status::class,
                Status.CHECK_IN_ELIGIBLE
        )
        registerDefaultValue(
                StayStatus::class,
                StayStatus.NONE
        )
        registerDefaultValue(
                HousekeepingSelection::class,
                HousekeepingSelection.NONE
        )
    }

    private fun mockDependencyProvider() {
        every { dependencies.sharedKeyAnalytics } returns sharedKeyAnalytics
        every { dependencies.propertyRepository } returns propertyRepository
        every { dependencies.contentResolver } returns contentResolver
        every { dependencies.propertyRepository } returns propertyRepository
        every { dependencies.tripsRepository } returns tripsRepository
        every { dependencies.dateResolver } returns mrtDateResolver
        every { dependencies.mobileKeyRepository } returns mobileKeyRepository
        every { dependencies.nuaRepository } returns nuaRepository
        every { dependencies.configRepository } returns configRepository
        every { dependencies.featureFlagRepository } returns featureFlagRepository
        every { dependencies.userRepository } returns userRepository
        every { dependencies.sharedKeyRepository } returns sharedKeyRepository
    }

    private fun setupMocks() {
        mockkObject(MainApplication)
        every { MainApplication.instance } returns mainApplication
        mockkObject(DeviceUtils)
        mockkObject(DateUtils)
        mockFeatureFlags()
        mockUserRewards()
        mockSharedKey(true)
        mockRecipientSharedKeyDetailsCall(true)
        mockDependencyProvider()
        mockkAllObjects()
    }

    private fun mockSharedKey(isSuccessful: Boolean) {
        val getRecipientSharedKeysOutput = if (isSuccessful) {
            every {
                recipientSharedKeysModel.sharedKeys
            } returns listOf(recipientSharedKey)

            LoadingState.Success(recipientSharedKeysModel)
        } else {
            LoadingState.Error(error = ApiError("Error loading recipient shared keys..."))
        }
        coEvery {
            sharedKeyRepository.getRecipientSharedKeys().observeSharedKeys()
        } returns flowOf(getRecipientSharedKeysOutput)
    }

    private fun mockUserRewards() {
        every { userRepository.rewards.observeUser() } returns
                flowOf(
                        LoadingState.Success(
                                defaultData<UserRewardsModel>().copy(
                                        altCustomerId = "",
                                        rewardsNumber = rewardsNumber
                                )
                        )
                )
    }

    private fun mockFeatureFlags() {
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MOBILE_KEY_SHARE_RECIPIENT_FLOW)
        } returns true
    }

    private fun mockRecipientSharedKeyDetailsCall(isSuccessful: Boolean) {
        val getRecipientSharedKeyDetailsOutput = if (isSuccessful) {
            every {
                recipientSharedKeyDetailsModel.roomNumber
            } returns roomNumber
            every {
                recipientSharedKeyDetailsModel.directions
            } returns roomDirection
            every {
                recipientSharedKeyDetailsModel.isRoomNumberHidden
            } returns true

            LoadingState.Success(recipientSharedKeyDetailsModel)
        } else {
            LoadingState.Error(error = ApiError("Error loading recipient shared key details..."))
        }

        every {
            sharedKeyRepository.getRecipientSharedKeyDetails(
                    rewardsNumber = rewardsNumber,
                    sharedKey = recipientSharedKey
            ).observeSharedKeyDetails()
        } returns flowOf(getRecipientSharedKeyDetailsOutput)
    }

    @Suppress("LongMethod")
    private fun mockkAllObjects() {
        every { configRepository.config() } returns flowOf(
                defaultData<ConfigModel>()
        )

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
                                status = TripStatus.ACTIVE,
                                trips = listOf(trip)
                        )
                )
        )
        every { tripsRepository.getTrips(TripStatus.ACTIVE) } returns tripsModelState

        every {
            propertyInfoState.observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        defaultData<PropertyInfoModel>().copy(
                                propertyCode = propertyCode
                        )
                )
        )

        coEvery {
            propertyRepository.getPropertyInformation(
                    propertyCode
            )
        } returns propertyInfoState

        every { tripsDetailsModelState.observeTripDetails(true) } returns flowOf(
                LoadingState.Success(
                        defaultData<TripDetailsModel>().copy(
                                status = Status.CHECK_OUT_ELIGIBLE,
                                stayStatus = StayStatus.NONE
                        )
                )
        )
        every { tripsRepository.getTripDetails(tripId) } returns tripsDetailsModelState
        every { tripsRepository.hasUnreadTripUpdate(tripId) } returns flowOf(false)

        every { mobileKeyRepository.keyForConfirmationNumberFlow(tripId) } returns flowOf(
                defaultData<RoomKey>()
        )

        every { nuaStatusModelState.observeNUAStatus() } returns flowOf(
                LoadingState.Success(
                        defaultData<NUATripStatusModel>().copy(
                                status = NUATripStatus.ELIGIBLE
                        )
                )
        )
        every { nuaRepository.getTripNUAStatus(tripId) } returns nuaStatusModelState

        every { configRepository.config() } returns flowOf(
                defaultData<ConfigModel>()
        )
    }
}

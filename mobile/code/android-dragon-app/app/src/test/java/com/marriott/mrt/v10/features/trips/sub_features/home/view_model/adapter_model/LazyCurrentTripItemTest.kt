package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model

import androidx.lifecycle.Lifecycle
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.model.RoomKey
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.separateEachCharacter
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.observeNUAStatus
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.TripDependencyProvider
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.MarriottStateGenericItemTest
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.runs
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.util.Date

class LazyCurrentTripItemTest :
    MarriottStateGenericItemTest<CurrentTripState, LazyCurrentTripItem>() {

    private val dependencies: TripDependencyProvider = mockk(relaxed = true)
    private val actions: CurrentTripItemActions = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk()
    private val propertyRepository: PropertyRepository = mockk()
    private val nuaRepository: NUARepository = mockk()
    private val tripsRepository: TripsRepository = mockk()
    private val mobileKeyRepository: MobileKeyRepository = mockk()
    private val configRepository: ConfigRepository = mockk()
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val mrtDateResolver: MRTDateResolver = mockk(relaxed = true)
    private val propertyInfoState: MRTModelState<PropertyInfoModel> = mockk()
    private val nuaStatusModelState: MRTModelState<NUATripStatusModel> = mockk()
    private val tripsDetailsModelState: MRTCustomerModelState<TripDetailsModel> = mockk()

    private var startDateS: String = ""
    private var endDateS: String = ""
    private var propertyCode: String = "CODE"
    private val tripId = "999999999"

    override fun genericItemProvider(): LazyCurrentTripItem {
        return LazyCurrentTripItem(
                confirmationNumber = tripId,
                tripStartDate = startDateS,
                tripEndDate = endDateS,
                initialForceRefresh = false,
                propertyCode = propertyCode,
                dependencies = dependencies,
                actions = actions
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
    fun `when layout id is not null and header not present then check initial state`() {
        setupGenericItem()

        genericItem.getLayoutId() isEqualTo R.layout.trips_item_lazy_current_trip_10
        genericItem.getHeaderLayoutId() isEqualTo null
    }

    @Test
    fun `when status is CHECK_OUT_ELIGIBLE and stayStatus is NONE then validate isCheckOutVisible is true`() {
        every { DateUtils.isActiveTrip(any(), any()) } returns true

        every { tripsDetailsModelState.forceUpdate() } just runs
        every { nuaStatusModelState.forceUpdate() } just runs

        setupGenericItem()

        genericItem.forceUpdate()

        genericItem.viewState.value?.isCheckInVisible isEqualTo false
        genericItem.viewState.value?.isUnlockDoorVisible isEqualTo true
        genericItem.viewState.value?.isCheckOutVisible isEqualTo true

    }

    @Test
    fun `when status is CHECK_IN_ELIGIBLE and stayStatus is NONE then validate checkInVisibility is true`() {
        every { DateUtils.isActiveTrip(any(), any()) } returns true

        every { tripsDetailsModelState.observeTripDetails() } returns flowOf(
                LoadingState.Success(
                        defaultData<TripDetailsModel>().copy(
                                status = Status.CHECK_IN_ELIGIBLE,
                                stayStatus = StayStatus.NONE
                        )
                )
        )
        every { tripsRepository.getTripDetails(tripId) } returns tripsDetailsModelState

        setupGenericItem()

        genericItem.viewState.value?.isCheckInVisible isEqualTo true
        genericItem.viewState.value?.isUnlockDoorVisible isEqualTo true
        genericItem.viewState.value?.isCheckOutVisible isEqualTo false

    }

    @Test
    fun `when hasUnreadTripUpdate is false then validate hasUnreadTripUpdate is state false`() {
        every { DateUtils.isActiveTrip(any(), any()) } returns true

        every { tripsDetailsModelState.observeTripDetails() } returns flowOf(
                LoadingState.Success(
                        defaultData<TripDetailsModel>().copy(
                                status = Status.CHECK_IN_ELIGIBLE,
                                stayStatus = StayStatus.NONE
                        )
                )
        )
        every { tripsRepository.getTripDetails(tripId) } returns tripsDetailsModelState

        every { tripsRepository.hasUnreadTripUpdate(tripId) } returns flowOf(
                false
        )

        setupGenericItem()
        genericItem.viewState.value?.hasTripUpdate isEqualTo false

    }

    private fun registerDefaultValues() {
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
                HousekeepingSelection::class,
                HousekeepingSelection.NONE
        )
    }

    private fun mockDependencyProvider() {
        every { dependencies.propertyRepository } returns propertyRepository
        every { dependencies.contentResolver } returns contentResolver
        every { dependencies.propertyRepository } returns propertyRepository
        every { dependencies.tripsRepository } returns tripsRepository
        every { dependencies.dateResolver } returns mrtDateResolver
        every { dependencies.mobileKeyRepository } returns mobileKeyRepository
        every { dependencies.nuaRepository } returns nuaRepository
        every { dependencies.configRepository } returns configRepository
        every { dependencies.featureFlagRepository } returns featureFlagRepository
    }

    private fun setupMocks() {
        mockkObject(DateUtils)
        mockDependencyProvider()
        mockkAllObjects()
    }

    private fun mockkAllObjects() {
        every {
            contentResolver.getString(
                    R.string.RESERVATION_NUMBER_SHORT_FORMAT,
                    tripId.separateEachCharacter()
            )
        } returns "Confirmation: 999999999"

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

        every { tripsDetailsModelState.observeTripDetails() } returns flowOf(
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

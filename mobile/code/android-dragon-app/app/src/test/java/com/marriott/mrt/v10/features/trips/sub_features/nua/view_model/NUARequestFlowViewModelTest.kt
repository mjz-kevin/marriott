package com.marriott.mrt.v10.features.trips.sub_features.nua.view_model

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.UpgradeOption
import com.marriott.mrt.v10.core.persistence.models.room_details.RoomTypeDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsRoomDetailsModel
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.room_details.RoomDetailsRepository
import com.marriott.mrt.v10.core.repositories.room_details.observeRoomTypeDetails
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.features.trips.sub_features.nua.adapter.NUACurrentRoomItem
import com.marriott.mrt.v10.features.trips.sub_features.nua.adapter.NUARequestInfoItem
import com.marriott.mrt.v10.features.trips.sub_features.nua.adapter.NUAUpgradeItem
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.utils.FakeModels
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Before
import org.junit.Test

class NUARequestFlowViewModelTest :
    MarriottBaseViewModelTest<NUARequestFlowState, NUARequestFlowEvent, NUARequestFlowViewModel>() {
    private val nuaRepository: NUARepository = mockk(relaxed = true)
    private val roomDetailsRepository: RoomDetailsRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)

    override fun viewModelProvider(): NUARequestFlowViewModel = NUARequestFlowViewModel(
            nuaRepository = nuaRepository,
            applicationScope = testScope,
            roomDetailsRepo = roomDetailsRepository,
            propertyRepo = propertyRepository,
            tripsRepo = tripsRepository
    )

    private val roomId = "roomId"
    private val itemId = "itemId"
    private val confirmationNumber = "confirmationNumber"
    private val propertyCode = "propertyCode"
    private val startDate = "startDate"
    private val endDate = "endDate"
    private val cancellationNumber = "cancellationNumber"
    private val roomName = "roomName"
    private val roomDescription = "roomDescription"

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
        registerDefaults()
        setupInitialMocks()
    }

    @Test
    fun `verify initial state`() {
        //given
        @StringRes val headerTitle: Int = R.string.SNA_REQUEST_HEADER

        //when
        setupViewModel()
        viewModel.buildInitialState()

        //then
        currentState.headerTitle isEqualTo headerTitle
        currentState.upgradeItems isEqualTo emptyList<GenericItem>()
        currentState.isLoading isEqualTo false
    }

    @Test
    fun `verify basic events`() {
        //when
        setupViewModel()
        viewModel.setNUATripInfo(
                tripId = confirmationNumber,
                isEdit = true
        )
        viewModel.viewUpgradeRoomDetails(roomTypeId = roomId)
        viewModel.viewCurrentRoomDetails()
        viewModel.nuaInfo()
        viewModel.onBackPressed()

        //then
        verifyEvents(
                NUARequestFlowEvent.NavigateToRoomDetails(
                        propertyCode = propertyCode,
                        roomTypeId = roomId
                ),
                NUARequestFlowEvent.NavigateToTripRoomDetails(tripId = confirmationNumber),
                NUARequestFlowEvent.NavigateNUAInfo,
                NUARequestFlowEvent.BackPressed
        )
    }

    @Test
    fun `given isEdit is true and nuaOptions is empty when calling setNUATripInfo then verify state`() {
        //given
        coEvery {
            nuaRepository.getNUAStatusFromDao(tripId = confirmationNumber)
        } returns null

        //when
        setupViewModel()
        viewModel.setNUATripInfo(
                tripId = confirmationNumber,
                isEdit = true
        )

        //then
        verifyEvent(
                NUARequestFlowEvent.BackPressed
        )

        currentState.headerTitle isEqualTo R.string.SNA_STATUS_BUTTON_PENDING
        currentState.upgradeItems[0] isInstanceOf NUACurrentRoomItem::class.java
        currentState.upgradeItems[1] isInstanceOf NUARequestInfoItem::class.java
        (currentState.upgradeItems[1] as NUARequestInfoItem).nuaInfoTitle isEqualTo R.string.SNA_REQUEST_OPTIONS_HEADER_EDIT
    }

    @Test
    fun `given isEdit is false and nuaOptions is empty when calling setNUATripInfo then verify state`() {
        //given
        coEvery {
            nuaRepository.getNUAStatusFromDao(tripId = confirmationNumber)
        } returns null

        //when
        setupViewModel()
        viewModel.setNUATripInfo(
                tripId = confirmationNumber,
                isEdit = false
        )

        //then
        verifyEvent(
                NUARequestFlowEvent.BackPressed
        )

        currentState.headerTitle isEqualTo R.string.SNA_REQUEST_HEADER
        currentState.upgradeItems[0] isInstanceOf NUACurrentRoomItem::class.java
        currentState.upgradeItems[1] isInstanceOf NUARequestInfoItem::class.java
        (currentState.upgradeItems[1] as NUARequestInfoItem).nuaInfoTitle isEqualTo R.string.SNA_REQUEST_OPTIONS_HEADER
    }

    @Test
    fun `given isEdit is true and nuaOptions is not empty when calling setNUATripInfo then verify state`() {
        //when
        setupViewModel()
        viewModel.setNUATripInfo(
                tripId = confirmationNumber,
                isEdit = true
        )

        //then
        val nuaRequestInfoItem = currentState.upgradeItems[1] as NUARequestInfoItem
        val nuaUpgradeItem = currentState.upgradeItems[2] as NUAUpgradeItem

        nuaRequestInfoItem.nuaInfoTitle isEqualTo R.string.SNA_REQUEST_OPTIONS_HEADER_EDIT

        currentState.headerTitle isEqualTo R.string.SNA_STATUS_BUTTON_PENDING
        nuaUpgradeItem.roomTypeId isEqualTo roomId
        nuaUpgradeItem.nuaRequestAction isInstanceOf NUARequestFlowViewModel::class.java
        nuaUpgradeItem.initialIsSelected isEqualTo false
    }

    @Test
    fun `given isEdit is false and nuaOptions is not empty when calling setNUATripInfo then verify state`() {
        //when
        setupViewModel()
        viewModel.setNUATripInfo(
                tripId = confirmationNumber,
                isEdit = false
        )

        //then
        val nuaRequestInfoItem = currentState.upgradeItems[1] as NUARequestInfoItem
        val nuaUpgradeItem = currentState.upgradeItems[2] as NUAUpgradeItem

        nuaRequestInfoItem.nuaInfoTitle isEqualTo R.string.SNA_REQUEST_OPTIONS_HEADER

        currentState.headerTitle isEqualTo R.string.SNA_REQUEST_HEADER
        nuaUpgradeItem.roomTypeId isEqualTo roomId
        nuaUpgradeItem.nuaRequestAction isInstanceOf NUARequestFlowViewModel::class.java
        nuaUpgradeItem.initialIsSelected isEqualTo false
    }

    @Test
    fun `given selectedOptions is empty when calling onSubmitPressed then verify event`() {
        //when
        setupViewModel()
        viewModel.setNUATripInfo(
                tripId = confirmationNumber,
                isEdit = true
        )
        viewModel.onSubmitPressed()

        //then
        verifyEvent(
                NUARequestFlowEvent.Error(R.string.SNA_REQUEST_OPTIONS_ERROR)
        )
    }

    @Test
    fun `given selectedOptions is not empty, editedOptions is empty and isEdit is true when calling onSubmitPressed then verify event`() {
        //given
        coEvery {
            nuaRepository.getNUAStatusFromDao(tripId = confirmationNumber)
        } returns defaultData<NUATripStatusModel>().copy(
                upgradeOptions = listOf(
                        defaultData<UpgradeOption>().copy(
                                previouslyRequested = true
                        )
                )
        )

        //when
        setupViewModel()
        viewModel.setNUATripInfo(
                tripId = confirmationNumber,
                isEdit = true
        )
        viewModel.onSubmitPressed()

        //then
        verifyEvent(
                NUARequestFlowEvent.Error(R.string.SNA_REQUEST_OPTIONS_EDIT_ERROR)
        )
    }

    @Test
    fun `given selectedOptions is not empty and editedOptions is not empty and submitResponse is success when calling onSubmitPressed then verify event`() {
        //given
        coEvery {
            nuaRepository.submitNUARequest(
                    tripId = confirmationNumber,
                    propertyId = propertyCode,
                    selectedUpgrades = any(),
                    isUpdateRequest = true
            )
        } returns LoadingState.Success(Unit)

        justRun {
            nuaRepository.getTripNUAStatus(
                    confirmationNumber
            ).forceUpdate()
        }

        //when
        setupViewModel()
        viewModel.setNUATripInfo(
                tripId = confirmationNumber,
                isEdit = true
        )
        (currentState.upgradeItems[2] as NUAUpgradeItem).toggleSelection()
        viewModel.onSubmitPressed()

        //then
        currentState.isLoading isEqualTo false

        verify(exactly = 1) {
            nuaRepository.getTripNUAStatus(
                    confirmationNumber
            ).forceUpdate()
        }
    }

    @Test
    fun `given selectedOptions is not empty and editedOptions is not empty and submitResponse is error when calling onSubmitPressed then verify event`() {
        //given
        coEvery {
            nuaRepository.submitNUARequest(
                    tripId = confirmationNumber,
                    propertyId = propertyCode,
                    selectedUpgrades = any(),
                    isUpdateRequest = true
            )
        } returns LoadingState.Error()

        //when
        setupViewModel()
        viewModel.setNUATripInfo(
                tripId = confirmationNumber,
                isEdit = true
        )
        (currentState.upgradeItems[2] as NUAUpgradeItem).toggleSelection()
        viewModel.onSubmitPressed()

        //then
        verifyEvent(
                NUARequestFlowEvent.Error(R.string.SNA_REQUEST_ERROR)
        )

        currentState.isLoading isEqualTo false
    }

    @Suppress("LongMethod")
    private fun registerDefaults() {
        registerDefaultValue(
                UpgradeOption::class,
                defaultData<UpgradeOption>().copy(
                        roomId = roomId,
                        previouslyRequested = false
                )
        )

        registerDefaultValue(
                NUATripStatusModel::class,
                FakeModels.snaStatus().copy(
                        tripId = confirmationNumber,
                        status = NUATripStatus.ELIGIBLE,
                        upgradeOptions = listOf(defaultData<UpgradeOption>()),
                        hideNUAStatus = false
                )
        )

        registerDefaultValue(
                Trip::class,
                FakeModels.tripModel().copy(
                        itemId = itemId,
                        confirmationNumber = confirmationNumber,
                        propertyCode = propertyCode,
                        startDate = startDate,
                        endDate = endDate,
                        cancellationNumber = cancellationNumber
                )
        )

        registerDefaultValue(
                TripsModel::class,
                FakeModels.tripsModel().copy(
                        status = TripStatus.ACTIVE,
                        trips = listOf(defaultData<Trip>())
                )
        )

        registerDefaultValue(
                PropertyInfoModel::class,
                defaultData<PropertyInfoModel>().copy(
                        propertyCode = propertyCode
                )
        )

        registerDefaultValue(
                PropertyMediaModel::class,
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = propertyCode
                )
        )

        registerDefaultValue(
                TripsRoomDetailsModel::class,
                defaultData<TripsRoomDetailsModel>().copy(
                        roomName = roomName,
                        roomDescription = roomDescription,
                        roomType = roomId
                )
        )

        registerDefaultValue(
                TripDetailsModel::class,
                FakeModels.tripDetailsMock().copy(
                        roomDetails = defaultData<TripsRoomDetailsModel>()
                )
        )

        registerDefaultValue(
                RoomTypeDetailsModel::class,
                defaultData<RoomTypeDetailsModel>().copy(
                        propertyCode = propertyCode,
                        description = roomDescription
                )
        )
    }

    private fun setupInitialMocks() {
        coEvery {
            nuaRepository.getNUAStatusFromDao(tripId = confirmationNumber)
        } returns defaultData<NUATripStatusModel>()

        every {
            tripsRepository.getTrips(
                    status = TripStatus.ACTIVE
            )
        } returns mockCustomerModelStateSuccess(defaultData<TripsModel>())

        every {
            propertyRepository.getPropertyInformation(propertyCode)
        } returns mockModelStateSuccess(defaultData<PropertyInfoModel>())

        every {
            propertyRepository.getMedia(propertyCode)
        } returns mockModelStateSuccess(defaultData<PropertyMediaModel>())

        every {
            tripsRepository.getTripDetails(confirmationNumber)
        } returns mockCustomerModelStateSuccess(defaultData<TripDetailsModel>())

        every {
            roomDetailsRepository.getRoomTypeDetails(propertyCode, roomId).observeRoomTypeDetails()
        } returns flowOf(LoadingState.Success(defaultData<RoomTypeDetailsModel>()))

        every {
            nuaRepository.getTripNUAStatus(confirmationNumber)
        } returns mockModelStateSuccess(defaultData<NUATripStatusModel>())
    }
}

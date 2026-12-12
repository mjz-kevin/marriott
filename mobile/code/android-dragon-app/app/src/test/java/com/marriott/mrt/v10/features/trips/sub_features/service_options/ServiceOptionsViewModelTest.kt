package com.marriott.mrt.v10.features.trips.sub_features.service_options

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.v10.core.persistence.models.trips.GuestServiceModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.chat.ChatRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.ServiceOptionsAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.ServiceOptionsEvents
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.ServiceOptionsState
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.ServiceOptionsViewModel
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model.ServiceOptionsCommentBoxListItem
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model.ServiceOptionsSectionHeaderItem
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model.ServiceOptionsStepperListItem
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.adapter_model.ServiceOptionsWakeUpCallListItem
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale

class ServiceOptionsViewModelTest :
        MarriottBaseViewModelTest<ServiceOptionsState, ServiceOptionsEvents, ServiceOptionsViewModel>() {

    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val chatRepository: ChatRepository = mockk(relaxed = true)
    private val mrtDateResolver: MRTDateResolver = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val serviceOptionsAnalytics: ServiceOptionsAnalytics = mockk(relaxed = true)
    private val tripsDetailsModelState: MRTCustomerModelState<TripDetailsModel> = mockk(relaxed = true)
    private val tripsModelState: MRTCustomerModelState<TripsModel> = mockk(relaxed = true)
    private val propertyInfoModelState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)
    private val defaultPropertyCode = "WASBT"
    private val defaultConfirmationNumber = "123456"
    private val defaultCategoryId = "1.TOW"
    private lateinit var timeHoursMinutesFormatter: SimpleDateFormat

    override fun viewModelProvider(): ServiceOptionsViewModel = ServiceOptionsViewModel(
            applicationScope = testScope,
            tripsRepository = tripsRepository,
            propertyRepository = propertyRepository,
            chatRepository = chatRepository,
            mrtDateResolver = mrtDateResolver,
            mrtContentResolver = mrtContentResolver,
            analytics = serviceOptionsAnalytics
    )

    @Before
    fun setUp() {
        timeHoursMinutesFormatter = SimpleDateFormat("h:mm a", Locale.getDefault())

        every { mrtDateResolver.getDateFormatter(R.string.TIME_HOURS_MINUTES_AND_TIME_MODE) } returns timeHoursMinutesFormatter
        every {
            mrtContentResolver.getString(R.string.STAY_SERVICES_WAKE_UP_CALL_HINT_MESSAGE)
        } returns "When should we give you a call?"
    }

    @Test
    fun `initial state check`() {
        setupViewModel()
        viewModel.buildInitialState() isEqualTo ServiceOptionsState()
    }

    @Test
    fun `verify basic events`() {
        setupViewModel()
        setupTripModel(
            tripModel = FakeModels.tripsModel().copy(
                status = TripStatus.ACTIVE,
                trips = listOf(
                    FakeModels.tripModel().copy(
                        confirmationNumber = defaultConfirmationNumber,
                        propertyCode = defaultPropertyCode
                )
                )
        )
        )
        setupTripDetailsModel()
        setupPropertyInfoModel()

        viewModel.init(defaultConfirmationNumber, defaultCategoryId)

        viewModel.navigateBack()
        viewModel.onSubmitButtonClick()

        verifyEvents(
                ServiceOptionsEvents.NavigateBack,
                ServiceOptionsEvents.DisplayNoSelectionInfoMessage,
        )
    }

    @Test
    fun `verify guest services are empty`() {
        setupViewModel()
        setupTripModel(
            tripModel = FakeModels.tripsModel().copy(
                status = TripStatus.ACTIVE,
                trips = listOf(
                    FakeModels.tripModel().copy(
                        confirmationNumber = defaultConfirmationNumber,
                        propertyCode = defaultPropertyCode
                )
                )
        )
        )
        setupTripDetailsModel(
            FakeModels.tripDetailsMock().copy(
                guestServices = emptyList()
        )
        )

        viewModel.init(defaultConfirmationNumber, defaultCategoryId)

        currentState.serviceOptionItems.size isEqualTo 0
    }

    @Test
    fun `verify property code is empty`() {
        setupViewModel()
        setupTripModel(
            tripModel = FakeModels.tripsModel().copy(
                status = TripStatus.ACTIVE,
                trips = listOf(
                    FakeModels.tripModel().copy(
                        confirmationNumber = defaultConfirmationNumber,
                        propertyCode = ""
                )
                )
        )
        )
        setupTripDetailsModel()
        setupPropertyInfoModel()

        viewModel.init(defaultConfirmationNumber, defaultCategoryId)

        currentState.serviceOptionItems.size isEqualTo 0
    }

    @Test
    fun `verify brand code is empty`() {
        setupViewModel()
        setupTripModel(
            tripModel = FakeModels.tripsModel().copy(
                status = TripStatus.ACTIVE,
                trips = listOf(
                    FakeModels.tripModel().copy(
                        confirmationNumber = defaultConfirmationNumber,
                        propertyCode = defaultPropertyCode
                )
                )
        )
        )
        setupTripDetailsModel()
        setupPropertyInfoModel()

        viewModel.init(defaultConfirmationNumber, defaultCategoryId)

        currentState.serviceOptionItems.size isEqualTo 1
    }

    @Test
    fun `verify if user selected a category type from Request Services`() {
        setupViewModel()
        setupTripModel(
            tripModel = FakeModels.tripsModel().copy(
                status = TripStatus.ACTIVE,
                trips = listOf(
                    FakeModels.tripModel().copy(
                        confirmationNumber = defaultConfirmationNumber,
                        propertyCode = defaultPropertyCode
                )
                )
        )
        )
        setupTripDetailsModel()
        setupPropertyInfoModel(
            FakeModels.propertyInfoModel().copy(
                brandCode = "CY"
        )
        )

        viewModel.init(defaultConfirmationNumber, "1.LUA")

        currentState.serviceOptionItems.size isEqualTo 1
        currentState.serviceOptionItems.firstOrNull() isInstanceOf ServiceOptionsSectionHeaderItem::class.java
        currentState.serviceOptionItems.filterIsInstance<ServiceOptionsCommentBoxListItem>().size isEqualTo 0
        viewModel.isValetServiceRequestCategory() isEqualTo false
    }

    @Test
    fun `verify if user selected Valet category type`() {
        setupViewModel()
        setupTripModel(
            tripModel = FakeModels.tripsModel().copy(
                status = TripStatus.ACTIVE,
                trips = listOf(
                    FakeModels.tripModel().copy(
                        confirmationNumber = defaultConfirmationNumber,
                        propertyCode = defaultPropertyCode
                )
                )
        )
        )
        setupTripDetailsModel()
        setupPropertyInfoModel(
            FakeModels.propertyInfoModel().copy(
                brandCode = "CY"
        )
        )

        viewModel.init(defaultConfirmationNumber, "1.VAL")

        currentState.serviceOptionItems.size isEqualTo 2
        currentState.serviceOptionItems.firstOrNull() isInstanceOf ServiceOptionsSectionHeaderItem::class.java
        currentState.serviceOptionItems.filterIsInstance<ServiceOptionsCommentBoxListItem>().size isEqualTo 1
        viewModel.isValetServiceRequestCategory() isEqualTo true
    }

    @Test
    fun `verify if user selected Wake-Up Call category type`() {
        setupViewModel()
        setupTripModel(
            tripModel = FakeModels.tripsModel().copy(
                status = TripStatus.ACTIVE,
                trips = listOf(
                    FakeModels.tripModel().copy(
                        confirmationNumber = defaultConfirmationNumber,
                        propertyCode = defaultPropertyCode
                )
                )
        )
        )
        setupTripDetailsModel()
        setupPropertyInfoModel(
            FakeModels.propertyInfoModel().copy(
                brandCode = "CY"
        )
        )

        viewModel.init(defaultConfirmationNumber, "1.WUC")

        currentState.serviceOptionItems.size isEqualTo 2
        currentState.serviceOptionItems.firstOrNull() isInstanceOf ServiceOptionsSectionHeaderItem::class.java
        currentState.serviceOptionItems.filterIsInstance<ServiceOptionsWakeUpCallListItem>().size isEqualTo 1
        currentState.serviceOptionItems.filterIsInstance<ServiceOptionsCommentBoxListItem>().size isEqualTo 0
    }

    @Test
    fun `verify if user selected a category type from Request Additional`() {
        setupViewModel()
        setupTripModel(
            tripModel = FakeModels.tripsModel().copy(
                status = TripStatus.ACTIVE,
                trips = listOf(
                    FakeModels.tripModel().copy(
                        confirmationNumber = defaultConfirmationNumber,
                        propertyCode = defaultPropertyCode
                )
                )
        )
        )
        setupTripDetailsModel(
            FakeModels.tripDetailsMock().copy(
                guestServices = listOf(
                    GuestServiceModel(
                        id = "2.BAT",
                        description = "Bath Towel",
                        guestVisible = true,
                        categoryCode = "1.TOW",
                        categoryDescription = "Towels",
                        dueDateAllowed = false,
                        commentRequired = false,
                        minCount = 1,
                        maxCount = 3,
                )
                )
        )
        )
        setupPropertyInfoModel(
            FakeModels.propertyInfoModel().copy(
                brandCode = "CY"
        )
        )

        viewModel.init(defaultConfirmationNumber, defaultCategoryId)

        currentState.serviceOptionItems.size isEqualTo 1
        currentState.serviceOptionItems.firstOrNull() isInstanceOf ServiceOptionsStepperListItem::class.java
        currentState.serviceOptionItems.filterIsInstance<ServiceOptionsStepperListItem>().size isEqualTo 1
        currentState.serviceOptionItems.filterIsInstance<ServiceOptionsCommentBoxListItem>().size isEqualTo 0
        viewModel.isValetServiceRequestCategory() isEqualTo false
    }

    /*
    @Test
    fun `verify submit button clicked with empty comments with selection when API is successful`() {
        setupViewModel()
        setupTripModel(tripModel = FakeModels.tripsModel().copy(
                status = TripStatus.ACTIVE,
                trips = listOf(FakeModels.tripModel().copy(
                        confirmationNumber = defaultConfirmationNumber,
                        propertyCode = defaultPropertyCode
                ))
        ))
        setupTripDetailsModel()
        setupPropertyInfoModel()

        viewModel.init(defaultConfirmationNumber, defaultCategoryId)

        (currentState.serviceOptionItems.first() as ServiceOptionsStepperListItem).onPlusClick()

        coEvery {
            tripsRepository.createOrderServiceRequest(any(), any(), any())
        } returns flowOf(LoadingState.Success(Unit))

        viewModel.onSubmitButtonClick()

        verifyEvents(
                ServiceOptionsEvents.DisplayServiceRequestSubmissionSuccessMessage
        )
    }

    @Test
    fun `verify submit button clicked with empty comments and no selection`() {
        setupViewModel()
        setupTripModel(tripModel = FakeModels.tripsModel().copy(
                status = TripStatus.ACTIVE,
                trips = listOf(FakeModels.tripModel().copy(
                        confirmationNumber = defaultConfirmationNumber,
                        propertyCode = defaultPropertyCode
                ))
        ))
        setupTripDetailsModel()
        setupPropertyInfoModel()

        viewModel.init(defaultConfirmationNumber, defaultCategoryId)

        coEvery {
            tripsRepository.createOrderServiceRequest(anyString(), anyString(), anyList())
        } returns flowOf(LoadingState.Success(Unit))

        viewModel.onSubmitButtonClick()

        verifyEvents(
                ServiceOptionsEvents.DisplayNoSelectionInfoMessage
        )
    }
     */

    private fun setupTripModel(tripModel: TripsModel? = null) {
        every { tripsModelState.observeTrips() } returns flowOf(
                LoadingState.Success(tripModel ?: FakeModels.tripsModel())
        )
        coEvery { tripsRepository.getTrips(status = TripStatus.ACTIVE) } returns tripsModelState
    }

    private fun setupTripDetailsModel(tripDetailsModel: TripDetailsModel? = null) {
        every { tripsDetailsModelState.observeTripDetails() } returns flowOf(
                LoadingState.Success(tripDetailsModel ?: FakeModels.tripDetailsMock())
        )
        every { tripsRepository.getTripDetails(defaultConfirmationNumber) } returns tripsDetailsModelState
    }

    private fun setupPropertyInfoModel(propertyInfoModel: PropertyInfoModel? = null) {
        coEvery { propertyInfoModelState.observe(any(), any()) } returns
                flowOf(LoadingState.Success(propertyInfoModel ?: FakeModels.propertyInfoModel()))
        every { propertyRepository.getPropertyInformation(defaultPropertyCode) } returns propertyInfoModelState
    }
}

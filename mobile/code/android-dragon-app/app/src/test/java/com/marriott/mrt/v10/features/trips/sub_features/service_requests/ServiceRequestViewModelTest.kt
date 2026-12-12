package com.marriott.mrt.v10.features.trips.sub_features.service_requests

import com.marriott.mrt.bonvoy_api.network.LoadingState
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
import com.marriott.mrt.v10.features.trips.common.adapter_model.MenuListItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestSkeletonLoaderItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestsHeaderTileItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestsMainServiceTileItem
import com.marriott.mrt.v10.features.trips.sub_features.service_requests.view_model.ServiceRequestEvents
import com.marriott.mrt.v10.features.trips.sub_features.service_requests.view_model.ServiceRequestState
import com.marriott.mrt.v10.features.trips.sub_features.service_requests.view_model.ServiceRequestsAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.service_requests.view_model.ServiceRequestsViewModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import org.mockito.ArgumentMatchers.anyString

class ServiceRequestViewModelTest :
        MarriottBaseViewModelTest<ServiceRequestState, ServiceRequestEvents, ServiceRequestsViewModel>() {

    private val serviceRequestsServiceTileItem: MenuListItem = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val chatRepository: ChatRepository = mockk(relaxed = true)
    private val serviceRequestsAnalytics: ServiceRequestsAnalytics = mockk(relaxed = true)
    private val tripsDetailsModelState: MRTCustomerModelState<TripDetailsModel> = mockk(relaxed = true)
    private val tripsModelState: MRTCustomerModelState<TripsModel> = mockk(relaxed = true)
    private val propertyInfoModelState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)
    private val defaultPropertyCode = "WASBT"
    private val defaultConfirmationNumber = "123456"
    override fun viewModelProvider(): ServiceRequestsViewModel = ServiceRequestsViewModel(
            tripsRepository = tripsRepository,
            propertyRepository = propertyRepository,
            analytics = serviceRequestsAnalytics,
            chatRepository = chatRepository
    )

    @Test
    fun `initial state check`() {
        setupViewModel()
        val list = viewModel.buildInitialState().serviceRequestItems
        list.size isEqualTo 1
        list.firstOrNull() isInstanceOf ServiceRequestSkeletonLoaderItem::class.java
    }

    @Test
    fun `verify basic events`() {
        setupViewModel()

        val id = "1.SHS"
        every { serviceRequestsServiceTileItem.id } returns id

        viewModel.navigateBack()
        viewModel.sendEvent(ServiceRequestEvents.NavigateToServiceOptions(serviceRequestsServiceTileItem.id))
        viewModel.sendEvent(ServiceRequestEvents.NavigateToMyRequests)

        verifyEvents(
                ServiceRequestEvents.NavigateBack,
                ServiceRequestEvents.NavigateToServiceOptions(id),
                ServiceRequestEvents.NavigateToMyRequests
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

        viewModel.getTripDetails(anyString())

        currentState.serviceRequestItems.size isEqualTo 1
        currentState.serviceRequestItems.firstOrNull() isInstanceOf ServiceRequestSkeletonLoaderItem::class.java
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

        viewModel.getTripDetails(anyString())

        currentState.serviceRequestItems.size isEqualTo 1
        currentState.serviceRequestItems.firstOrNull() isInstanceOf ServiceRequestSkeletonLoaderItem::class.java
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

        viewModel.getTripDetails(anyString())

        currentState.serviceRequestItems.size isEqualTo 1
        currentState.serviceRequestItems.firstOrNull() isInstanceOf ServiceRequestSkeletonLoaderItem::class.java
    }

    @Test
    fun `verify guest services have services under Request Additional and Request Services`() {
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

        viewModel.getTripDetails(defaultConfirmationNumber)

        currentState.serviceRequestItems.size isEqualTo 4
        currentState.serviceRequestItems.firstOrNull() isInstanceOf ServiceRequestsHeaderTileItem::class.java
        currentState.serviceRequestItems.filterIsInstance<ServiceRequestsHeaderTileItem>().size isEqualTo 2
        currentState.serviceRequestItems.filterIsInstance<MenuListItem>().size isEqualTo 2
    }

    @Test
    fun `verify guest services have services only under Request Additional`() {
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

        viewModel.getTripDetails(defaultConfirmationNumber)

        currentState.serviceRequestItems.size isEqualTo 2
        currentState.serviceRequestItems.firstOrNull() isInstanceOf ServiceRequestsHeaderTileItem::class.java
        currentState.serviceRequestItems.filterIsInstance<ServiceRequestsHeaderTileItem>().size isEqualTo 1
        currentState.serviceRequestItems.filterIsInstance<MenuListItem>().size isEqualTo 1
    }

    @Test
    fun `verify guest services have services under Request Additional and Request Services and Property phone number is not empty`() {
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
                brandCode = "CY",
                phones = listOf("123456")
        )
        )

        viewModel.getTripDetails(defaultConfirmationNumber)

        currentState.serviceRequestItems.size isEqualTo 4
        currentState.serviceRequestItems.firstOrNull() isInstanceOf ServiceRequestsHeaderTileItem::class.java
        currentState.serviceRequestItems.filterIsInstance<ServiceRequestsMainServiceTileItem>().size isEqualTo 0
        currentState.serviceRequestItems.filterIsInstance<ServiceRequestsHeaderTileItem>().size isEqualTo 2
        currentState.serviceRequestItems.filterIsInstance<MenuListItem>().size isEqualTo 2
    }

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

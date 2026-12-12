package com.marriott.mrt.v10.features.trips.sub_features.my_requests

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestsMainServiceTileItem
import com.marriott.mrt.v10.features.trips.sub_features.my_requests.view_model.MyRequestsAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.my_requests.view_model.MyRequestsEvents
import com.marriott.mrt.v10.features.trips.sub_features.my_requests.view_model.MyRequestsState
import com.marriott.mrt.v10.features.trips.sub_features.my_requests.view_model.MyRequestsViewModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import org.mockito.ArgumentMatchers

class MyRequestsViewModelTest :
        MarriottBaseViewModelTest<MyRequestsState, MyRequestsEvents, MyRequestsViewModel>() {

    private val serviceRequestsServiceTileItem: ServiceRequestsMainServiceTileItem = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val mrtDateResolver: MRTDateResolver = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val myRequestsAnalytics: MyRequestsAnalytics = mockk(relaxed = true)
    private val tripsModelState: MRTCustomerModelState<TripsModel> = mockk(relaxed = true)
    private val propertyInfoModelState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)
    private val tripsDetailsModelState: MRTCustomerModelState<TripDetailsModel> = mockk(relaxed = true)

    private val defaultPropertyCode = "WASBT"
    private val defaultConfirmationNumber = "123456"

    override fun viewModelProvider(): MyRequestsViewModel = MyRequestsViewModel(
            tripsRepository = tripsRepository,
            propertyRepository = propertyRepository,
            mrtDateResolver = mrtDateResolver,
            mrtContentResolver = mrtContentResolver,
            analytics = myRequestsAnalytics
    )

    @Test
    fun `initial state check`() {
        setupViewModel()
        val list = viewModel.buildInitialState().myRequestsItem
        list.size isEqualTo 0
    }

    @Test
    fun `verify basic events`() {
        setupViewModel()

        viewModel.getTripDetails(defaultConfirmationNumber)
        viewModel.navigateBack()
        viewModel.sendEvent(MyRequestsEvents.NavigateToChat(defaultConfirmationNumber))

        verifyEvents(
                MyRequestsEvents.NavigateBack,
                MyRequestsEvents.NavigateToChat(defaultConfirmationNumber)
        )
    }

    @Test
    fun `verify service requests are empty`() {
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
                serviceRequests = emptyList()
        )
        )

        viewModel.getTripDetails(ArgumentMatchers.anyString())

        currentState.myRequestsItem.size isEqualTo 0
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

        viewModel.getTripDetails(ArgumentMatchers.anyString())

        currentState.myRequestsItem.size isEqualTo 0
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

        viewModel.getTripDetails(ArgumentMatchers.anyString())

        currentState.myRequestsItem.size isEqualTo 0
    }

/*
    @Test
    fun `verify service requests have services under On Its Way and Completed`() {
        setupViewModel()
        setupTripModel(tripModel = FakeModels.tripsModel().copy(
                status = TripStatus.ACTIVE,
                trips = listOf(FakeModels.tripModel().copy(
                        confirmationNumber = defaultConfirmationNumber,
                        propertyCode = defaultPropertyCode
                ))
        ))
        setupTripDetailsModel()
        setupPropertyInfoModel(FakeModels.propertyInfoModel().copy(
                brandCode = "CY"
        ))

        viewModel.getTripDetails(defaultConfirmationNumber)

        currentState.myRequestsItem.size isEqualTo 6
        currentState.myRequestsItem.firstOrNull() isInstanceOf ServiceRequestsMainServiceTileItem::class.java
        currentState.myRequestsItem.filterIsInstance<MyRequestServiceRequestTileItem>().size isEqualTo 3
        currentState.myRequestsItem.filterIsInstance<ServiceRequestsHeaderTileItem>().size isEqualTo 2
    }

    @Test
    fun `verify service requests have services only under On Its way`() {
        setupViewModel()
        setupTripModel(tripModel = FakeModels.tripsModel().copy(
                status = TripStatus.ACTIVE,
                trips = listOf(FakeModels.tripModel().copy(
                        confirmationNumber = defaultConfirmationNumber,
                        propertyCode = defaultPropertyCode
                ))
        ))
        setupTripDetailsModel(FakeModels.tripDetailsMock().copy(
                serviceRequests = listOf(ServiceRequestModel(
                        id = "447189",
                        status = ServiceRequestStatus.OPEN,
                        statusDescription = "Open",
                        destination = "Not Defined",
                        issueDate = "2022-03-10T10:03:04Z",
                        dueDate = "",
                        maxWaitTime = 14,
                        quantity = 2,
                        serviceId = "2.BTA",
                        serviceDescription = "Bath Robe",
                        categoryCode = "1.ROA",
                        categoryDescription = "Bath Amenities"
                ))
        ))
        setupPropertyInfoModel(FakeModels.propertyInfoModel().copy(
                brandCode = "CY"
        ))

        viewModel.getTripDetails(defaultConfirmationNumber)

        currentState.myRequestsItem.size isEqualTo 3
        currentState.myRequestsItem.firstOrNull() isInstanceOf ServiceRequestsMainServiceTileItem::class.java
        currentState.myRequestsItem.filterIsInstance<ServiceRequestsMainServiceTileItem>().size isEqualTo 1
        currentState.myRequestsItem.filterIsInstance<MyRequestServiceRequestTileItem>().size isEqualTo 1
        currentState.myRequestsItem.filterIsInstance<ServiceRequestsHeaderTileItem>().size isEqualTo 1
    }

    @Test
    fun `verify service requests have services only under Completed`() {
        setupViewModel()
        setupTripModel(tripModel = FakeModels.tripsModel().copy(
                status = TripStatus.ACTIVE,
                trips = listOf(FakeModels.tripModel().copy(
                        confirmationNumber = defaultConfirmationNumber,
                        propertyCode = defaultPropertyCode
                ))
        ))
        setupTripDetailsModel(FakeModels.tripDetailsMock().copy(
                serviceRequests = listOf(ServiceRequestModel(
                        id = "447189",
                        status = ServiceRequestStatus.CLOSED,
                        statusDescription = "Open",
                        destination = "Not Defined",
                        issueDate = "2022-03-10T10:03:04Z",
                        dueDate = "",
                        maxWaitTime = 14,
                        quantity = 2,
                        serviceId = "2.BTA",
                        serviceDescription = "Bath Robe",
                        categoryCode = "1.ROA",
                        categoryDescription = "Bath Amenities"
                ))
        ))
        setupPropertyInfoModel(FakeModels.propertyInfoModel().copy(
                brandCode = "CY"
        ))

        viewModel.getTripDetails(defaultConfirmationNumber)

        currentState.myRequestsItem.size isEqualTo 3
        currentState.myRequestsItem.firstOrNull() isInstanceOf ServiceRequestsMainServiceTileItem::class.java
        currentState.myRequestsItem.filterIsInstance<ServiceRequestsMainServiceTileItem>().size isEqualTo 1
        currentState.myRequestsItem.filterIsInstance<MyRequestServiceRequestTileItem>().size isEqualTo 1
        currentState.myRequestsItem.filterIsInstance<ServiceRequestsHeaderTileItem>().size isEqualTo 1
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
        coEvery { propertyInfoModelState.observeProperty() } returns
                flowOf(LoadingState.Success(propertyInfoModel ?: FakeModels.propertyInfoModel()))
        every { propertyRepository.getPropertyInformation(defaultPropertyCode) } returns propertyInfoModelState
    }
}

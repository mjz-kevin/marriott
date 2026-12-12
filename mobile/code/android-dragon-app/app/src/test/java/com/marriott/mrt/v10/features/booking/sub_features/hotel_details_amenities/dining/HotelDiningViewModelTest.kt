package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesEvents
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view_model.HotelDiningAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view_model.HotelDiningState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view_model.HotelDiningViewModel
import com.marriott.mrt.v10.model.property.PropertyDiningModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class HotelDiningViewModelTest : MarriottBaseViewModelTest<HotelDiningState, HotelAmenitiesEvents, HotelDiningViewModel>() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val propertyModelState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)
    private val diningModelState: MRTModelState<PropertyDiningModel> = mockk(relaxed = true)
    private val analytics: HotelDiningAnalytics = mockk(relaxed = true)

    override fun viewModelProvider(): HotelDiningViewModel = HotelDiningViewModel(
            bookingRepository = bookingRepository,
            tripsRepository = tripsRepository,
            propertyRepository = propertyRepository,
            contentResolver = contentResolver,
            hotelDiningAnalytics = analytics
    )

    /*
        @Test
        fun `initial state check`() {
            setupViewModel()
            val state = viewModel.buildInitialState()
            1 isEqualTo state.infoSections.size
            state.infoSections.firstOrNull() isInstanceOf HotelAmenitiesCardTileSkeleton::class.java

            R.string.STAY_DINING_PLACES_TO_DINE isEqualTo state.title

            currentState.infoSections.filterIsInstance<HotelAmenitiesCardTileItem>()
                    .isNotNull()
        }
     */
    @Test
    fun `verify back event`() {
        val propertyCode = "NXR"

        setupInitFlow(propertyCode)
        setupViewModel()

        viewModel.onBackClicked()

        verifyEvents(HotelAmenitiesEvents.NavigateBack)
    }

    /*
    @Test
    fun `verify action website event`() {
        val propertyCode = "TST"
        val propertyName = "TEST RESTAURANT"
        val url = "www.marriott.com"

        every { diningModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyDiningModel(propertyCode, listOf(PropertyDining(name = propertyName, url = url)))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        viewModel.onAmenityActionClicked(R.string.RESTAURANT_VISIT_WEBSITE, propertyName)
        verifyEvents(HotelAmenitiesEvents.NavigateToWebView(url))
    }

    @Test
    fun `verify action call event`() {
        val propertyCode = "TST"
        val propertyName = "TEST RESTAURANT"
        val phoneNumber = "12345678"

        every { diningModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyDiningModel(propertyCode, listOf(PropertyDining(name = propertyName, phones = listOf(phoneNumber))))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        viewModel.onAmenityActionClicked(R.string.CALL_RESTAURANT_LABEL, propertyName)
        verifyEvents(HotelAmenitiesEvents.NavigateToDialer(phoneNumber))
    }

    @Test
    fun `verify action make reservation event`() {
        val propertyCode = "TST"
        val propertyName = "TEST RESTAURANT"
        val url = "www.reservation.marriott.com"

        every { diningModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyDiningModel(propertyCode, listOf(PropertyDining(name = propertyName, reservationURL = url)))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        viewModel.onAmenityActionClicked(R.string.STAY_MOBILE_DINING_MAKE_RESERVATION, propertyName)
        verifyEvents(HotelAmenitiesEvents.NavigateToWebView(url))
    }

    @Test
    fun `verify dining list`() {
        val propertyCode = "TST"
        val propertyName = "TEST RESTAURANT"
        val propertyName2 = "TEST RESTAURANT2"

        every { diningModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyDiningModel(propertyCode,
                                listOf(PropertyDining(name = propertyName),
                                        PropertyDining(name = propertyName2)))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        1 isEqualTo currentState.infoSections.size
    }


    @Test
    fun `verify subheader for on property restaurants`() {
        val propertyCode = "TST"
        val propertyName = "TEST RESTAURANT"
        val distance = 1234.0
        val cuisine = "American"

        every { diningModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyDiningModel(propertyCode,
                                listOf(PropertyDining(name = propertyName,
                                        cuisine = cuisine,
                                        onProperty = true,
                                        distance = distance)))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        cuisine isEqualTo (currentState.infoSections.first() as HotelAmenitiesCardTileItem).subtitle
    }

    @Test
    fun `verify subheader not on property restaurants`() {
        val propertyCode = "TST"
        val propertyName = "TEST RESTAURANT"
        val distance = 1234.0
        val cuisine = "American"

        every { diningModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyDiningModel(propertyCode,
                                listOf(PropertyDining(name = propertyName,
                                        cuisine = cuisine,
                                        onProperty = false,
                                        distance = distance)))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        "$cuisine, 0.8 mi" isEqualTo (currentState.infoSections.first() as HotelAmenitiesCardTileItem).subtitle
    }

    @Test
    fun `verify dining order list`() {
        val propertyCode = "TST"
        val offSiteRestaurantName = "OFF SITE RESTAURANT"
        val onSiteRestaurantName = "ON SITE RESTAURANT"
        val offProperty = PropertyDining(name = offSiteRestaurantName, onProperty = false)
        val onProperty = PropertyDining(name = onSiteRestaurantName, onProperty = true)

        every { diningModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyDiningModel(propertyCode,
                                listOf(offProperty, onProperty, offProperty.copy()))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        3 isEqualTo currentState.infoSections.size
        onSiteRestaurantName isEqualTo (currentState.infoSections.first() as HotelAmenitiesCardTileItem).title
        offSiteRestaurantName isEqualTo (currentState.infoSections[1] as HotelAmenitiesCardTileItem).title
        offSiteRestaurantName isEqualTo (currentState.infoSections[2] as HotelAmenitiesCardTileItem).title
    }

    @Test
    fun `verify dining off site ordering`() {
        val propertyCode = "TST"
        val offProperty = PropertyDining(name = "OFF SITE RESTAURANT", onProperty = false)

        every { diningModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyDiningModel(propertyCode,
                                listOf(offProperty.copy(name = "50", distance = 50.0),
                                        offProperty.copy(name = "15", distance = 15.0),
                                        offProperty.copy(name = "25", distance = 25.0),
                                        offProperty.copy(name = "5", distance = 5.0),
                                        offProperty.copy(name = "40", distance = 40.0)))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        5 isEqualTo currentState.infoSections.size
        "5" isEqualTo (currentState.infoSections.first() as HotelAmenitiesCardTileItem).title
        "15" isEqualTo (currentState.infoSections[1] as HotelAmenitiesCardTileItem).title
        "25" isEqualTo (currentState.infoSections[2] as HotelAmenitiesCardTileItem).title
        "40" isEqualTo (currentState.infoSections[3] as HotelAmenitiesCardTileItem).title
        "50" isEqualTo (currentState.infoSections[4] as HotelAmenitiesCardTileItem).title
    }
     */

    private fun setupInitFlow(
            propertyCode: String
    ) {
        val propertyName = "TEST PROPERTY"

        every { bookingRepository.booking() } returns flowOf(
                BookingModel()
        )
        every { propertyModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        FakeModels.propertyInfoModel().copy(
                                propertyCode = propertyCode,
                                propertyName = propertyName,
                                brandCode = "TST"
                        )
                )
        )

        every {
            contentResolver.getString(any())
        } returns "mi"

        every { propertyRepository.getPropertyInformation(propertyCode) } returns propertyModelState
        every { propertyRepository.getDining(propertyCode) } returns diningModelState
    }
}

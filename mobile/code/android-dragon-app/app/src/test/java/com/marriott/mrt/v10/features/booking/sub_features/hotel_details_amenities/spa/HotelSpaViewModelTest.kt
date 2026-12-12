package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.spa

import android.telephony.PhoneNumberUtils
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesEvents
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.spa.view_model.HotelSpaAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.spa.view_model.HotelSpaState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.spa.view_model.HotelSpaViewModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertySpa
import com.marriott.mrt.v10.model.property.PropertySpaModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class HotelSpaViewModelTest : MarriottBaseViewModelTest<HotelSpaState, HotelAmenitiesEvents, HotelSpaViewModel>() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val spaModelState: MRTModelState<PropertySpaModel> = mockk(relaxed = true)
    private val propertyModelState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)
    private val analytics: HotelSpaAnalytics = mockk(relaxed = true)

    override fun viewModelProvider(): HotelSpaViewModel = HotelSpaViewModel(
            bookingRepository = bookingRepository,
            propertyRepository = propertyRepository,
            analytics = analytics,
            tripsRepository = tripsRepository
    )

    @Test
    fun `initial state check`() {
        setupViewModel()
        val state = viewModel.buildInitialState()
        state.headerToTileItemMap isEqualTo null
    }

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
        val propertyName = "TEST SPA LOCATION"
        val url = "www.marriott-spa.com"

        every { spaModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertySpaModel(propertyCode, listOf(PropertySpa(name = propertyName, url = url)))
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
        val propertyName = "TEST SPA LOCATION"
        val phoneNumber = "12345678"

        every { spaModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertySpaModel(propertyCode, listOf(PropertySpa(name = propertyName, phones = listOf(phoneNumber))))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        viewModel.onAmenityActionClicked(R.string.CALL_SPA, propertyName)
        verifyEvents(HotelAmenitiesEvents.NavigateToDialer(phoneNumber))
    }
     */

    @Test
    fun `verify spa list`() {
        val propertyCode = "TST"
        val propertyName = "TEST SPA LOCATION"
        val propertyName2 = "TEST SPA LOCATION 2"

        every { spaModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertySpaModel(
                            propertyCode,
                                listOf(
                                    PropertySpa(name = propertyName),
                                        PropertySpa(name = propertyName2)
                                )
                        )
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()
    }

    /*
    @Test
    fun `verify spa order list`() {
        val propertyCode = "TST"
        val offSiteSpa = "OFF SITE SPA"
        val onSiteSpa = "ON SITE SPA"
        val offProperty = PropertySpa(name = offSiteSpa, onProperty = false)
        val onProperty = PropertySpa(name = onSiteSpa, onProperty = true)

        every { spaModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertySpaModel(propertyCode,
                                listOf(offProperty, onProperty, offProperty.copy()))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        3 isEqualTo currentState.infoSections.size
        onSiteSpa isEqualTo (currentState.infoSections.first() as HotelAmenitiesCardTileItem).title
        offSiteSpa isEqualTo (currentState.infoSections[1] as HotelAmenitiesCardTileItem).title
        offSiteSpa isEqualTo (currentState.infoSections[2] as HotelAmenitiesCardTileItem).title
    }

    @Test
    fun `verify spa off site ordering`() {
        val propertyCode = "TST"
        val offProperty = PropertySpa(name = "OFF SITE SPA", onProperty = false)

        every { spaModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertySpaModel(propertyCode,
                                listOf(offProperty.copy(name = "50", distanceDetailsValue = 50.0f),
                                        offProperty.copy(name = "15", distanceDetailsValue = 15.0f),
                                        offProperty.copy(name = "25", distanceDetailsValue = 25.0f),
                                        offProperty.copy(name = "5", distanceDetailsValue = 5.0f),
                                        offProperty.copy(name = "40", distanceDetailsValue = 40.0f)))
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
        mockkStatic(PhoneNumberUtils::class)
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

        every { propertyRepository.getPropertyInformation(propertyCode) } returns propertyModelState
        every { propertyRepository.getSpas(propertyCode) } returns spaModelState
    }
}

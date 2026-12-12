package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.fitness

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
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.fitness.view_model.HotelFitnessAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.fitness.view_model.HotelFitnessState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.fitness.view_model.HotelFitnessViewModel
import com.marriott.mrt.v10.model.property.PropertyFitnessModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class HotelFitnessViewModelTest : MarriottBaseViewModelTest<HotelFitnessState, HotelAmenitiesEvents, HotelFitnessViewModel>() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val fitnessModelState: MRTModelState<PropertyFitnessModel> = mockk(relaxed = true)
    private val propertyModelState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)
    private val analytics: HotelFitnessAnalytics = mockk(relaxed = true)

    override fun viewModelProvider(): HotelFitnessViewModel = HotelFitnessViewModel(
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
        val propertyName = "TEST FITNESS LOCATION"
        val url = "www.marriott-fitness.com"

        every { fitnessModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyFitnessModel(propertyCode, listOf(PropertyFitness(name = propertyName, url = url)))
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
        val propertyName = "TEST FITNESS LOCATION"
        val phoneNumber = "12345678"

        every { fitnessModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyFitnessModel(propertyCode, listOf(PropertyFitness(name = propertyName, phones = listOf(phoneNumber))))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        viewModel.onAmenityActionClicked(R.string.CALL_FITNESS_CENTER, propertyName)
        verifyEvents(HotelAmenitiesEvents.NavigateToDialer(phoneNumber))
    }

    @Test
    fun `verify fitness list`() {
        val propertyCode = "TST"
        val propertyName = "TEST FITNESS LOCATION"
        val propertyName2 = "TEST FITNESS LOCATION 2"

        every { fitnessModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyFitnessModel(propertyCode,
                                listOf(PropertyFitness(name = propertyName),
                                        PropertyFitness(name = propertyName2)))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        2 isEqualTo currentState.infoSections.size
    }

    @Test
    fun `verify fitness order list`() {
        val propertyCode = "TST"
        val offSiteFitness = "OFF SITE FITNESS"
        val onSiteFitness = "ON SITE FITNESS"
        val offProperty = PropertyFitness(name = offSiteFitness, onProperty = false)
        val onProperty = PropertyFitness(name = onSiteFitness, onProperty = true)

        every { fitnessModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyFitnessModel(propertyCode,
                                listOf(offProperty, onProperty, offProperty.copy()))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        3 isEqualTo currentState.infoSections.size
        onSiteFitness isEqualTo (currentState.infoSections.first() as HotelAmenitiesCardTileItem).title
        offSiteFitness isEqualTo (currentState.infoSections[1] as HotelAmenitiesCardTileItem).title
        offSiteFitness isEqualTo (currentState.infoSections[2] as HotelAmenitiesCardTileItem).title
    }

    @Test
    fun `verify fitness off site ordering`() {
        val propertyCode = "TST"
        val offProperty = PropertyFitness(name = "OFF SITE FITNESS", onProperty = false)

        every { fitnessModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyFitnessModel(propertyCode,
                                listOf(offProperty.copy(name = "50", distanceValue = 50.0f),
                                        offProperty.copy(name = "15", distanceValue = 15.0f),
                                        offProperty.copy(name = "25", distanceValue = 25.0f),
                                        offProperty.copy(name = "5", distanceValue = 5.0f),
                                        offProperty.copy(name = "40", distanceValue = 40.0f)))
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
            propertyCode: String,
    ) {
        val propertyName = "TEST FITNESS PLACE"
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
        every { propertyRepository.getFitness(propertyCode) } returns fitnessModelState
    }
}

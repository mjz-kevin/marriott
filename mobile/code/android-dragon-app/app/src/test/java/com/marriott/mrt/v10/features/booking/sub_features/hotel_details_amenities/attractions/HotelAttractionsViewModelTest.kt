package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.attractions

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.attractions.view_model.HotelAttractionsAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.attractions.view_model.HotelAttractionsState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.attractions.view_model.HotelAttractionsViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesEvents
import com.marriott.mrt.v10.model.property.PropertyAttractionsModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class HotelAttractionsViewModelTest : MarriottBaseViewModelTest<HotelAttractionsState, HotelAmenitiesEvents, HotelAttractionsViewModel>() {
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val attractionsModelState: MRTModelState<PropertyAttractionsModel> = mockk(relaxed = true)
    private val propertyModelState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val analytics: HotelAttractionsAnalytics = mockk(relaxed = true)

    override fun viewModelProvider(): HotelAttractionsViewModel = HotelAttractionsViewModel(
            bookingRepository = bookingRepository,
            propertyRepository = propertyRepository,
            analytics = analytics,
            tripsRepository = tripsRepository
    )

    @Test
    fun `initial state check`() {
        setupViewModel()
        val state = viewModel.buildInitialState()
        state.expandableItems isEqualTo null
    }

    @Test
    fun `verify basic events`() {
        setupViewModel()
        viewModel.onBackClicked()

        verifyEvents(HotelAmenitiesEvents.NavigateBack)
    }

    /*
    @Test
    fun `verify attractions tiles`() {
        val propertyCode = "TST"

        val group1 = "Group 1"
        val group2 = "Group 2"
        val name1 = "Name1"
        val name2 = "Name2"
        val name3 = "Name2"
        every { attractionsModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyAttractionsModel(propertyCode, listOf(PropertyAttraction(description = group1, name = name1),
                                PropertyAttraction(description = group2, name = name2),
                                PropertyAttraction(description = group2, name = name3)))
                )
        )

        setupInitFlow(propertyCode = propertyCode)
        setupViewModel()

        1 isEqualTo currentState.infoSections.size
        val firstTile = currentState.infoSections.first() as BookingFeatureExpandableTileItem

        group1 isEqualTo firstTile.featureTitleText
        1 isEqualTo firstTile.featureList.size
        name1 isEqualTo (firstTile.featureList.first() as HotelAttractionRowItem).title

        val secondTile = currentState.infoSections[1] as BookingFeatureExpandableTileItem
        group2 isEqualTo secondTile.featureTitleText
        2 isEqualTo secondTile.featureList.size
        name2 isEqualTo (secondTile.featureList.first() as HotelAttractionRowItem).title
        name3 isEqualTo (secondTile.featureList[1] as HotelAttractionRowItem).title
    }

    @Test
    fun `verify attractions phone tile`() {
        val propertyCode = "TST"

        val phone = "12345678"
        val title = "phone tile"
        every { attractionsModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyAttractionsModel(propertyCode, listOf(PropertyAttraction(description = "desc", name = title, phones = listOf(phone))))
                )
        )

        setupInitFlow(propertyCode = propertyCode)
        setupViewModel()

        val firstTile = currentState.infoSections.first() as BookingFeatureExpandableTileItem
        1 isEqualTo firstTile.featureList.size
        phone isEqualTo (firstTile.featureList.first() as HotelAttractionRowItem).phoneNumber

        viewModel.onPhoneNumberClicked(title)

        verifyEvents(HotelAmenitiesEvents.NavigateToDialer(phone))
    }


    @Test
    fun `verify no event if no phone number provided`() {
        val propertyCode = "TST"
        val title = "no phone tile"

        every { attractionsModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyAttractionsModel(propertyCode, listOf(PropertyAttraction(description = "desc", name = title)))
                )
        )

        setupInitFlow(propertyCode = propertyCode)
        setupViewModel()

        val firstTile = currentState.infoSections.first() as BookingFeatureExpandableTileItem
        1 isEqualTo firstTile.featureList.size

        viewModel.onPhoneNumberClicked(title)

        assertThrows(AssertionError::class.java) {
            verifyEvents(HotelAmenitiesEvents.NavigateToDialer(""))
        }
    }



    @Test
    fun `verify navigate to webview event if url provided`() {
        val propertyCode = "TST"
        val title = "no phone tile"
        val url = "www.marriot-attraction.com"
        every { attractionsModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyAttractionsModel(propertyCode, listOf(PropertyAttraction(description = "desc", name = title, url = url)))
                )
        )

        setupInitFlow(propertyCode = propertyCode)
        setupViewModel()

        val firstTile = currentState.infoSections.first() as BookingFeatureExpandableTileItem
        1 isEqualTo firstTile.featureList.size

        viewModel.onVisitWebsiteClicked(title)

        verifyEvents(HotelAmenitiesEvents.NavigateToWebView(url))
    }


    @Test
    fun `verify no event if no url provided`() {
        val propertyCode = "TST"
        val title = "no phone tile"
        every { attractionsModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyAttractionsModel(propertyCode, listOf(PropertyAttraction(description = "desc", name = title)))
                )
        )

        setupInitFlow(propertyCode = propertyCode)
        setupViewModel()

        val firstTile = currentState.infoSections.first() as BookingFeatureExpandableTileItem
        1 isEqualTo firstTile.featureList.size

        viewModel.onVisitWebsiteClicked(title)

        assertThrows(AssertionError::class.java) {
            verifyEvents(HotelAmenitiesEvents.NavigateToWebView(""))
        }
    }

     */

    private fun setupInitFlow(
            propertyName: String = "TEST PROPERTY",
            propertyCode: String = "TPR"
    ) {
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
        every { propertyRepository.getAttractions(any()) } returns attractionsModelState
    }
}

package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.transit

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesEvents
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.transit.view_model.HotelTransitAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.transit.view_model.HotelTransitState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.transit.view_model.HotelTransitViewModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyTransportationModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class HotelTransitViewModelTest : MarriottBaseViewModelTest<HotelTransitState, HotelAmenitiesEvents, HotelTransitViewModel>() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val transitModelState: MRTModelState<PropertyTransportationModel> = mockk(relaxed = true)
    private val propertyModelState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)
    private val analytics: HotelTransitAnalytics = mockk(relaxed = true)

    override fun viewModelProvider(): HotelTransitViewModel = HotelTransitViewModel(
            bookingRepository = bookingRepository,
            propertyRepository = propertyRepository,
            contentResolver = contentResolver,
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
    fun `verify action website event`() {
        val transitName = "TEST TRANSIT"
        val propertyCode = "TST"
        val url = "www.marriott-transit.com"

        every { transitModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyTransportationModel(propertyCode, listOf(PropertyTransportation(name = transitName, url = url)))
                )
        )

        setupInitFlow(propertyCode = propertyCode)
        setupViewModel()

        viewModel.onTransitTextItemClicked(transitName)
        verifyEvents(HotelAmenitiesEvents.NavigateToWebView(url))
    }

    @Test
    fun `verify transit subheader ordering`() {
        val propertyCode = "TST"
        val typeCode = "Airplane"

        every { transitModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyTransportationModel(propertyCode,
                                listOf(PropertyTransportation(name = "Foxtrot", typeCode = typeCode),
                                        PropertyTransportation(name = "Omega", typeCode = typeCode),
                                        PropertyTransportation(name = "Alpha", typeCode = typeCode),
                                        PropertyTransportation(name = "Zeta", typeCode = typeCode),
                                        PropertyTransportation(name = "Beta", typeCode = typeCode)))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        1 isEqualTo currentState.infoSections.size
        val transportTile = currentState.infoSections.first() as BookingFeatureExpandableTileItem
        typeCode isEqualTo (transportTile.featureTitleText)
        5 isEqualTo transportTile.featureList.size

        "Alpha" isEqualTo (transportTile.featureList[0] as HotelTransitAirportSubHeader).title
        "Beta" isEqualTo (transportTile.featureList[1] as HotelTransitAirportSubHeader).title
        "Foxtrot" isEqualTo (transportTile.featureList[2] as HotelTransitAirportSubHeader).title
        "Omega" isEqualTo (transportTile.featureList[3] as HotelTransitAirportSubHeader).title
        "Zeta" isEqualTo (transportTile.featureList[4] as HotelTransitAirportSubHeader).title
    }

    @Test
    fun `verify transit header ordering`() {
        val propertyCode = "TST"
        val name = "Name"

        every { transitModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyTransportationModel(propertyCode,
                                listOf(PropertyTransportation(typeCode = "Foxtrot", name = name),
                                        PropertyTransportation(typeCode = "Omega", name = name),
                                        PropertyTransportation(typeCode = "Alpha", name = name),
                                        PropertyTransportation(typeCode = "Zeta", name = name),
                                        PropertyTransportation(typeCode = "Beta", name = name)))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        5 isEqualTo currentState.infoSections.size
        "Alpha" isEqualTo (currentState.infoSections[0] as BookingFeatureExpandableTileItem).featureTitleText
        "Beta" isEqualTo (currentState.infoSections[1] as BookingFeatureExpandableTileItem).featureTitleText
        "Foxtrot" isEqualTo (currentState.infoSections[2] as BookingFeatureExpandableTileItem).featureTitleText
        "Omega" isEqualTo (currentState.infoSections[3] as BookingFeatureExpandableTileItem).featureTitleText
        "Zeta" isEqualTo (currentState.infoSections[4] as BookingFeatureExpandableTileItem).featureTitleText
    }

    @Test
    fun `verify no subheader when name is null`() {
        val propertyCode = "TST"
        val typeCode = "type"
        val description = "some description"

        every { transitModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyTransportationModel(propertyCode,
                                listOf(PropertyTransportation(typeCode = typeCode, description = description)))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        val expandableTile = currentState.infoSections[0] as BookingFeatureExpandableTileItem
        1 isEqualTo expandableTile.featureList.size
        description isEqualTo (expandableTile.featureList[0] as HotelTransitAirportTextTileItem).title
    }

    @Test
    fun `verify subheader and bullet when name is present`() {
        val propertyCode = "TST"
        val typeCode = "type"
        val description = "some description"
        val name = "name"

        every { transitModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyTransportationModel(propertyCode,
                                listOf(PropertyTransportation(name = name, typeCode = typeCode, description = description)))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        val expandableTile = currentState.infoSections[0] as BookingFeatureExpandableTileItem

        2 isEqualTo expandableTile.featureList.size
        name isEqualTo (expandableTile.featureList[0] as HotelTransitAirportSubHeader).title
        description isEqualTo (expandableTile.featureList[1] as BookingFeatureBulletTileItem).featureBulletDetailText
    }

    @Test
    fun `verify bullets from description`() {
        val propertyCode = "TST"
        val typeCode = "type"
        val description = "Point One;Point Two;Point Three; Point Four"
        val name = "name"

        every { transitModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyTransportationModel(propertyCode,
                                listOf(PropertyTransportation(name = name, typeCode = typeCode, description = description)))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        val expandableTile = currentState.infoSections[0] as BookingFeatureExpandableTileItem

        5 isEqualTo expandableTile.featureList.size
        name isEqualTo (expandableTile.featureList[0] as HotelTransitAirportSubHeader).title
        "Point One" isEqualTo (expandableTile.featureList[1] as BookingFeatureBulletTileItem).featureBulletDetailText
        "Point Two" isEqualTo (expandableTile.featureList[2] as BookingFeatureBulletTileItem).featureBulletDetailText
        "Point Three" isEqualTo (expandableTile.featureList[3] as BookingFeatureBulletTileItem).featureBulletDetailText
        "Point Four" isEqualTo (expandableTile.featureList[4] as BookingFeatureBulletTileItem).featureBulletDetailText
    }

    @Test
    fun `verify website button when url is present`() {
        val propertyCode = "TST"
        val typeCode = "type"
        val name = "some name"
        val url = "www.marriott-transit.com"

        every { transitModelState.observeProperty() } returns flowOf(
                LoadingState.Success(
                        PropertyTransportationModel(propertyCode,
                                listOf(PropertyTransportation(typeCode = typeCode, name = name, url = url)))
                )
        )

        setupInitFlow(propertyCode)
        setupViewModel()

        val expandableTile = currentState.infoSections[0] as BookingFeatureExpandableTileItem

        2 isEqualTo expandableTile.featureList.size
        name isEqualTo (expandableTile.featureList[0] as HotelTransitAirportSubHeader).title
        "Website" isEqualTo (expandableTile.featureList[1] as HotelTransitAirportTextTileItem).title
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
        every {
            contentResolver.getString(any())
        } returns "Website"

        every { propertyRepository.getPropertyInformation(propertyCode) } returns propertyModelState
        every { propertyRepository.getTransportation(propertyCode) } returns transitModelState
    }
}

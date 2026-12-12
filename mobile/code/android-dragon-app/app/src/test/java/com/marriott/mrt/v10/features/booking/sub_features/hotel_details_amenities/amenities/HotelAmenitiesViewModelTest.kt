package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.amenities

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
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.amenities.view_model.HotelAmenitiesAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.amenities.view_model.HotelAmenitiesState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.amenities.view_model.HotelAmenitiesViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesEvents
import com.marriott.mrt.v10.model.property.PropertyAmenitiesModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class HotelAmenitiesViewModelTest : MarriottBaseViewModelTest<HotelAmenitiesState, HotelAmenitiesEvents, HotelAmenitiesViewModel>() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val amenitiesModelState: MRTModelState<List<PropertyAmenitiesModel>> = mockk(relaxed = true)
    private val propertyModelState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)
    private val analytics: HotelAmenitiesAnalytics = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)

    override fun viewModelProvider(): HotelAmenitiesViewModel = HotelAmenitiesViewModel(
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

    /*
    @Test
    fun `verify basic events`() {
        setupViewModel()
        viewModel.onBackClicked()

        verifyEvents(HotelAmenitiesEvents.NavigateBack)
    }

    @Test
    fun `verify amenities tiles`() {
        val propertyCode = "TST"

        val header1 = "Header"
        val header2 = "Header 2"
        val descA1 = "Group A - Desc 1"
        val descB1 = "Group B - Desc 1"
        val descB2 = "Group B - Desc 2"

        every {
            amenitiesModelState.observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        listOf(FakeModels.propertyAmenitiesModel(attributeCategory = "Category 1",
                                amenityHeader = header1, description = descA1, propertyCode = propertyCode),
                                FakeModels.propertyAmenitiesModel(attributeCategory = "Category 2",
                                        amenityHeader = header2, description = descB1, propertyCode = propertyCode),
                                FakeModels.propertyAmenitiesModel(attributeCategory = "Category 3",
                                        amenityHeader = header2, description = descB2, propertyCode = propertyCode))
                )
        )

        setupInitFlow(propertyCode = propertyCode)
        setupViewModel()

        2 isEqualTo currentState.infoSections.size
        val firstTile = currentState.infoSections.first() as BookingFeatureExpandableTileItem

        header1 isEqualTo firstTile.featureTitleText
        1 isEqualTo firstTile.featureList.size
        descA1 isEqualTo (firstTile.featureList.first() as BookingFeatureBulletTileItem).featureBulletDetailText

        val secondTile = currentState.infoSections[1] as BookingFeatureExpandableTileItem
        header2 isEqualTo secondTile.featureTitleText
        2 isEqualTo secondTile.featureList.size
        descB1 isEqualTo (secondTile.featureList.first() as BookingFeatureBulletTileItem).featureBulletDetailText
        descB2 isEqualTo (secondTile.featureList[1] as BookingFeatureBulletTileItem).featureBulletDetailText
    }

    @Test
    fun `verify accessibility amenities are not shown`() {
        val propertyCode = "TST"
        val descA1 = "Group A - Desc 1"

        every {
            amenitiesModelState.observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        listOf(FakeModels.propertyAmenitiesModel(attributeCategory = ACCESSIBILITY_ATTRIBUTE_CATEGORY,
                                amenityHeader = "Header", description = "Accessibility", propertyCode = propertyCode),
                                FakeModels.propertyAmenitiesModel(attributeCategory = "facility",
                                        amenityHeader = "Header", description = descA1, propertyCode = propertyCode)
                        ))
        )

        setupInitFlow(propertyCode = propertyCode)
        setupViewModel()

        val firstTile = currentState.infoSections.first() as BookingFeatureExpandableTileItem
        1 isEqualTo firstTile.featureList.size
        descA1 isEqualTo (firstTile.featureList.first() as BookingFeatureBulletTileItem).featureBulletDetailText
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
        every { propertyRepository.getAmenitiesInformation(any()) } returns amenitiesModelState
    }
}

package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.accessibility

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.accessibility.view_model.HotelAccessibilityAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.accessibility.view_model.HotelAccessibilityState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.accessibility.view_model.HotelAccessibilityViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesEvents
import com.marriott.mrt.v10.model.property.PropertyAmenitiesModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class HotelAccessibilityViewModelTest : MarriottBaseViewModelTest<HotelAccessibilityState, HotelAmenitiesEvents, HotelAccessibilityViewModel>() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val accessibilityModelState: MRTModelState<List<PropertyAmenitiesModel>> = mockk(relaxed = true)
    private val propertyModelState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val analytics: HotelAccessibilityAnalytics = mockk(relaxed = true)

    override fun viewModelProvider(): HotelAccessibilityViewModel = HotelAccessibilityViewModel(
            bookingRepository = bookingRepository,
            propertyRepository = propertyRepository,
            analytics = analytics,
            tripsRepository = tripsRepository
    )

    @Test
    fun `initial state check`() {
        every { bookingRepository.booking() } returns flowOf(BookingModel())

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
    fun `verify accessibility tiles`() {
        val propertyCode = "TST"

        val descA1 = "Group A - Desc 1"
        val descB1 = "Group B - Desc 1"
        val descB2 = "Group B - Desc 2"

        every {
            accessibilityModelState.observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        listOf(FakeModels.propertyAmenitiesModel(attributeCategory = ACCESSIBILITY_ATTRIBUTE_CATEGORY,
                                amenityHeader = "Header",
                                description = descA1, propertyCode = propertyCode),
                                FakeModels.propertyAmenitiesModel(attributeCategory = ACCESSIBILITY_ATTRIBUTE_CATEGORY,
                                        amenityHeader = "Header 2",
                                        description = descB1, propertyCode = propertyCode),
                                FakeModels.propertyAmenitiesModel(attributeCategory = ACCESSIBILITY_ATTRIBUTE_CATEGORY,
                                        amenityHeader = "Header 2",
                                        description = descB2, propertyCode = propertyCode))
                )
        )

        setupInitFlow(propertyCode = propertyCode)
        setupViewModel()

        3 isEqualTo currentState.infoSections.size
        val firstTile = currentState.infoSections.first() as BookingFeatureExpandableTileItem
        1 isEqualTo firstTile.featureList.size
        descA1 isEqualTo (firstTile.featureList.first() as BookingFeatureBulletTileItem).featureBulletDetailText

        val secondTile = currentState.infoSections[1] as BookingFeatureExpandableTileItem
        2 isEqualTo secondTile.featureList.size
        descB1 isEqualTo (secondTile.featureList.first() as BookingFeatureBulletTileItem).featureBulletDetailText
        descB2 isEqualTo (secondTile.featureList[1] as BookingFeatureBulletTileItem).featureBulletDetailText
    }

    @Test
    fun `verify accessibility footer`() {
        val propertyCode = "TST"
        val descA1 = "Group A - Desc 1"

        every {
            accessibilityModelState.observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        listOf(FakeModels.propertyAmenitiesModel(attributeCategory = ACCESSIBILITY_ATTRIBUTE_CATEGORY,
                                amenityHeader = "Header", description = descA1, propertyCode = propertyCode)
                        ))
        )

        setupInitFlow(propertyCode = propertyCode)
        setupViewModel()

        2 isEqualTo currentState.infoSections.size
        currentState.infoSections[1] isInstanceOf HotelAccessibilityDisclaimerTileItem::class.java
    }

    @Test
    fun `verify only accessibility amenities are shown`() {
        val propertyCode = "TST"
        val descA1 = "Group A - Desc 1"

        every {
            accessibilityModelState.observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        listOf(FakeModels.propertyAmenitiesModel(attributeCategory = ACCESSIBILITY_ATTRIBUTE_CATEGORY,
                                amenityHeader = "Header", description = descA1, propertyCode = propertyCode),
                                FakeModels.propertyAmenitiesModel(attributeCategory = "facility",
                                        amenityHeader = "Header", description = descA1, propertyCode = propertyCode)
                        ))
        )

        setupInitFlow(propertyCode = propertyCode)
        setupViewModel()

        val firstTile = currentState.infoSections.first() as BookingFeatureExpandableTileItem
        1 isEqualTo firstTile.featureList.size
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
                                brandCode = "TST",
                                phones = listOf("3051112222")
                        )
                )
        )

        every { propertyRepository.getPropertyInformation(propertyCode) } returns propertyModelState
        every { propertyRepository.getAmenitiesInformation(any()) } returns accessibilityModelState
    }
}

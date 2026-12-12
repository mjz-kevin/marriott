package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model

import com.google.gson.internal.LinkedTreeMap
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseNestedViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.analytics.GuestExperienceAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceCategory
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceSharedData
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.DiningAndActivitiesNestedViewModel
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.DiningAndActivitiesState
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.GuestExperienceDiningAndActivitiesActions
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceDiningCardItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceDiningListItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceDiningNearbyCardItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceHotelInfoLinksItemTypes
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceHotelInfoLinksListItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceWhileYourHereListItem
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.model.property.PropertyAttraction
import com.marriott.mrt.v10.model.property.PropertyAttractionsModel
import com.marriott.mrt.v10.model.property.PropertyDining
import com.marriott.mrt.v10.model.property.PropertyDiningModel
import com.marriott.mrt.v10.model.property.PropertyFeatureImagesModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.model.property.PropertyMediaType
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SquareQuickActionCard
import com.marriott.mrt.v10.ui.common.views.ImageTextStackCardType
import com.marriott.mrt.v10.ui.common.views.MImageTextStackCard
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Test
import org.mockito.kotlin.any

class DiningAndActivitiesNestedViewModelTest :
    MarriottBaseNestedViewModelTest<DiningAndActivitiesState, DiningAndActivitiesNestedViewModel>() {
    private val dependencyProvider: GuestExperienceDependencyProvider = mockk(relaxed = true)
    private val actions: GuestExperienceDiningAndActivitiesActions = mockk(relaxed = true)
    private val guestExperienceAnalytics: GuestExperienceAnalytics = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val brandInfo: BrandInfo = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)

    private val testString: String = "test"

    override fun viewModelProvider(): DiningAndActivitiesNestedViewModel {
        every {
            actions.nestedScope
        } returns testScope

        return DiningAndActivitiesNestedViewModel(
                dependencyProvider = dependencyProvider,
                actions = actions
        )
    }

    @Test
    fun `given viewModel is initialized when building initial state then initial state is built correctly`() {
        // given

        setupViewModel()

        // when
        val diningAndActivitiesState = viewModel.buildInitialState()

        // then
        diningAndActivitiesState.diningListItem isEqualTo SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_guest_experience_dining_skeleton_10,
                sectionMatcher = GuestExperienceCategory.DINING_AND_ACTIVITIES.ordinal,
                headerLayoutId = R.layout.platform_item_divider_section_header_10,
                itemId = GuestExperienceDiningListItem.ITEM_ID
        )
        diningAndActivitiesState.whileYourHereItem isEqualTo SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_guest_experience_while_your_here_skeleton_10,
                sectionMatcher = GuestExperienceCategory.DINING_AND_ACTIVITIES.ordinal,
                itemId = GuestExperienceWhileYourHereListItem.ITEM_ID
        )
        diningAndActivitiesState.hotelInfoLinksItem isEqualTo null
    }

    @Test
    fun `given onViewAllClicked() is called with a propertyCode when tracking analytics and sending an event then track dining view all analytics clicked and navigate to hotel dining`() {
        // given

        justRun {
            guestExperienceAnalytics.trackGuestExperienceAction(
                    GuestExperienceAnalytics.GuestExperienceActions.DINING_VIEW_ALL
            )
        }

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>()
                        .copy(
                                trip = defaultData<Trip>()
                                        .copy(propertyCode = "propertyCode")
                        )
        )

        setupViewModel()

        // when
        viewModel.onViewAllClicked()

        // then
        verify(exactly = 1) {
            guestExperienceAnalytics.trackGuestExperienceAction(
                    GuestExperienceAnalytics.GuestExperienceActions.DINING_VIEW_ALL
            )
        }

        verify(exactly = 1) {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToHotelDining(
                            propertyCode = "propertyCode",
                            guestExperienceAnalytics.pageName()
                    )
            )
        }
    }

    @Test
    fun `given onNearbyDiningOptionsClicked() is called when tracking analytics and sending an event then track near by card click and navigate to hotel dining`() {
        //given

        val nearByCount = "test"

        justRun { guestExperienceAnalytics.trackNearByCardClick(nearByCount) }

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>()
                        .copy(
                                trip = defaultData<Trip>()
                                        .copy(propertyCode = "propertyCode")
                        )
        )

        setupViewModel()

        // when
        viewModel.onNearbyDiningOptionsClicked(nearByCount)

        // then

        verify(exactly = 1) {
            guestExperienceAnalytics.trackNearByCardClick(
                    nearByCount
            )
        }

        verify(exactly = 1) {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToHotelDining(
                            propertyCode = "propertyCode",
                            guestExperienceAnalytics.pageName()
                    )
            )
        }
    }

    @Test
    fun `given there is a trip and propertyCode when onHotelInfoListLinkClicked() is called then event sent and analytics tracked for WHILE_HERE_LINK_HOTEL_DETAILS`() {
        //given

        justRun {
            guestExperienceAnalytics.trackWhileHereListLinkClick(
                    GuestExperienceAnalytics.WHILE_HERE_LINK_HOTEL_DETAILS
            )
        }

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>()
                        .copy(
                                trip = defaultData<Trip>()
                                        .copy(propertyCode = "propertyCode")
                        )
        )

        setupViewModel()

        // when

        viewModel.onHotelInfoListLinkClicked(GuestExperienceHotelInfoLinksItemTypes.HOTEL_DETAILS)

        // then

        verify(exactly = 1) {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToHotelDetails(
                            propertyCode = "propertyCode",
                    )
            )
        }

        verify(exactly = 1) {
            guestExperienceAnalytics.trackWhileHereListLinkClick(
                    GuestExperienceAnalytics.WHILE_HERE_LINK_HOTEL_DETAILS
            )
        }
    }

    @Test
    fun `given there is no trip and a propertyCode when onHotelInfoListLinkClicked() is called then event sent and analytics tracked for WHILE_HERE_LINK_HOTEL_DETAILS`() {
        //given

        justRun {
            guestExperienceAnalytics.trackWhileHereListLinkClick(
                    GuestExperienceAnalytics.WHILE_HERE_LINK_HOTEL_DETAILS
            )
        }

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>()
                        .copy(
                                trip = null
                        )
        )

        setupViewModel()

        // when

        viewModel.onHotelInfoListLinkClicked(GuestExperienceHotelInfoLinksItemTypes.HOTEL_DETAILS)

        // then

        verify(exactly = 0) {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToHotelDetails(
                            propertyCode = "propertyCode",
                    )
            )
        }

        verify(exactly = 0) {
            guestExperienceAnalytics.trackWhileHereListLinkClick(
                    GuestExperienceAnalytics.WHILE_HERE_LINK_HOTEL_DETAILS
            )
        }
    }

    @Test
    fun `given onHotelInfoListLinkClicked() is called then event sent and analytics tracked for WHILE_HERE_LINK_PARKING_AND_TRANSIT`() {
        //given

        justRun {
            guestExperienceAnalytics.trackWhileHereListLinkClick(
                    GuestExperienceAnalytics.WHILE_HERE_LINK_PARKING_AND_TRANSIT
            )
        }

        setupInitialMockks()

        setupViewModel()

        // when

        viewModel.onHotelInfoListLinkClicked(
                GuestExperienceHotelInfoLinksItemTypes.PARKING_AND_TRANSIT
        )
        // then

        verify(exactly = 1) {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToTransit(
                            dependencyProvider.tripId
                    )
            )
        }

        verify(exactly = 1) {
            guestExperienceAnalytics.trackWhileHereListLinkClick(
                    GuestExperienceAnalytics.WHILE_HERE_LINK_PARKING_AND_TRANSIT
            )
        }

    }

    @Test
    fun `given onHotelInfoListLinkClicked() is called then event sent and analytics tracked for WHILE_HERE_LINK_PLAN_YOUR_STAY`() {
        //given

        justRun {
            guestExperienceAnalytics.trackWhileHereListLinkClick(
                    GuestExperienceAnalytics.WHILE_HERE_LINK_PLAN_YOUR_STAY
            )
        }

        setupInitialMockks()

        setupViewModel()

        // when

        viewModel.onHotelInfoListLinkClicked(GuestExperienceHotelInfoLinksItemTypes.PLAN_YOUR_STAY)

        // then

        verify(exactly = 1) {
            actions.handleWhatToExpectLinkClick()
        }

        verify(exactly = 1) {
            guestExperienceAnalytics.trackWhileHereListLinkClick(
                    GuestExperienceAnalytics.WHILE_HERE_LINK_PLAN_YOUR_STAY
            )
        }
    }

    @Test
    fun `given GuestExperienceSharedData propertyInfoModel equals null when observing shared data then build nothing`() {
        // given

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = null,
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then
        currentState.diningListItem isEqualTo SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_guest_experience_dining_skeleton_10,
                sectionMatcher = GuestExperienceCategory.DINING_AND_ACTIVITIES.ordinal,
                headerLayoutId = R.layout.platform_item_divider_section_header_10,
                itemId = GuestExperienceDiningListItem.ITEM_ID
        )
        currentState.whileYourHereItem isEqualTo SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_guest_experience_while_your_here_skeleton_10,
                sectionMatcher = GuestExperienceCategory.DINING_AND_ACTIVITIES.ordinal,
                itemId = GuestExperienceWhileYourHereListItem.ITEM_ID
        )
        currentState.hotelInfoLinksItem isEqualTo null

    }

    @Test
    fun `given GuestExperienceSharedData has no nulls and many onProperty restaurants when observing shared data then build dining list`() {
        // given

        defaultPropertyRepositoryMockks(testString)

        mockkManyDining(true)

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = testString,
                                brandCode = testString,
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val diningListItemFirst =
                (currentState.diningListItem as GuestExperienceDiningListItem).diningItems[0] as GuestExperienceDiningCardItem
        val diningListItemSecond =
                (currentState.diningListItem as GuestExperienceDiningListItem).diningItems[1] as GuestExperienceDiningCardItem
        val diningListItemThird =
                (currentState.diningListItem as GuestExperienceDiningListItem).diningItems[2] as GuestExperienceDiningCardItem

        diningListItemFirst.title isEqualTo "first"
        diningListItemFirst.imageUrl isEqualTo "firstImage"
        diningListItemFirst.defaultImageRes isEqualTo 1

        diningListItemSecond.title isEqualTo "second"
        diningListItemSecond.imageUrl isEqualTo "secondImage"
        diningListItemSecond.defaultImageRes isEqualTo 2

        diningListItemThird.title isEqualTo "third"
        diningListItemThird.imageUrl isEqualTo "thirdImage"
        diningListItemThird.defaultImageRes isEqualTo 3
    }

    @Test
    fun `given GuestExperienceSharedData has no nulls and one onProperty restaurant when observing shared data then build while you're here list`() {
        // given

        defaultPropertyRepositoryMockks(testString)

        every {
            propertyRepository.getDining(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyDiningModel>().copy(
                        propertyCode = testString,
                        diningList = listOf(
                                defaultData<PropertyDining>().copy(
                                        name = "first",
                                        onProperty = true,
                                        images = listOf(
                                                defaultData<ImageModel>().copy(
                                                        imageUrl = "firstImage"
                                                )
                                        ),
                                        defaultImage = 1
                                ),
                        ),
                        total = 1
                )
        )

        every { contentResolver.getString(R.string.STAY_DINING_PLACES_TO_DINE) } returns testString

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = testString,
                                brandCode = testString,
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItem =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as MImageTextStackCard

        whileYourHereListItem.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItem.imageUrl isEqualTo "firstImage"
        whileYourHereListItem.defaultImageRes isEqualTo 1
        whileYourHereListItem.title isEqualTo testString
    }

    @Test
    fun `given GuestExperienceSharedData has no nulls and many on property and off property restaurants when observing shared data then build dining list`() {
        // given

        defaultPropertyRepositoryMockks(testString)

        mockkManyOnPropertyAndOffPropertyDining()

        every { contentResolver.getString(R.string.STAY_DINING_PLACES_TO_DINE) } returns testString

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = testString,
                                brandCode = testString,
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val diningListItemFirst =
                (currentState.diningListItem as GuestExperienceDiningListItem).diningItems[0] as GuestExperienceDiningCardItem
        val diningListItemSecond =
                (currentState.diningListItem as GuestExperienceDiningListItem).diningItems[1] as GuestExperienceDiningCardItem
        val diningListItemThird =
                (currentState.diningListItem as GuestExperienceDiningListItem).diningItems[2] as GuestExperienceDiningCardItem
        val diningListItemFourth =
                (currentState.diningListItem as GuestExperienceDiningListItem).diningItems[3] as GuestExperienceDiningNearbyCardItem

        diningListItemFirst.title isEqualTo "first"
        diningListItemFirst.imageUrl isEqualTo "firstImage"
        diningListItemFirst.defaultImageRes isEqualTo 1

        diningListItemSecond.title isEqualTo "second"
        diningListItemSecond.imageUrl isEqualTo "secondImage"
        diningListItemSecond.defaultImageRes isEqualTo 2

        diningListItemThird.title isEqualTo "third"
        diningListItemThird.imageUrl isEqualTo "thirdImage"
        diningListItemThird.defaultImageRes isEqualTo 3

        diningListItemFourth.nearByDining isEqualTo "3"
        diningListItemFourth.brandCode isEqualTo testString
    }

    @Test
    fun `given GuestExperienceSharedData has no nulls and many only off property restaurants when observing shared data then build while you're here list`() {
        // given

        defaultPropertyRepositoryMockks(testString)

        mockkManyDining(false)

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = testString,
                                brandCode = testString,
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemFirst =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as SquareQuickActionCard

        whileYourHereListItemFirst.titleRes isEqualTo R.string.STAY_DINING_PLACES_TO_DINE
        whileYourHereListItemFirst.featureImageRes isEqualTo R.drawable.ic_dining_10
        whileYourHereListItemFirst.brandCode isEqualTo testString
    }

    @Test
    fun `given GuestExperienceSharedData has no nulls and has spa and media model when observing shared data then build while you're here list`() {
        // given

        defaultPropertyRepositoryMockks(testString)

        every {
            propertyRepository.getMedia(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = testString,
                        mediaMap = mapOf(
                                Pair(
                                        PropertyMediaType.SPA,
                                        defaultData<PropertyFeatureImagesModel>().copy(
                                                imageModel = listOf(
                                                        defaultData<ImageModel>().copy(
                                                                imageUrl = "testImage"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )

        every { contentResolver.getString(R.string.SPA_AMENITY_FILTER_LABEL) } returns testString

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = testString,
                                brandCode = testString,
                                hasSpa = true
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemSpa =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as MImageTextStackCard

        whileYourHereListItemSpa.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemSpa.imageUrl isEqualTo "testImage"
        whileYourHereListItemSpa.defaultImageRes isEqualTo null
        whileYourHereListItemSpa.title isEqualTo testString
    }

    @Test
    fun `given GuestExperienceSharedData has no nulls and has spa and no media model when observing shared data then build while you're here list`() {
        // given

        defaultPropertyRepositoryMockks(testString)

        // returning empty MediaModel
        every {
            propertyRepository.getMedia(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = testString,
                )
        )

        every { contentResolver.getString(R.string.STAY_DINING_PLACES_TO_DINE) } returns testString

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = testString,
                                brandCode = testString,
                                hasSpa = true
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemSpa =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as SquareQuickActionCard

        whileYourHereListItemSpa.titleRes isEqualTo R.string.SPA_AMENITY_FILTER_LABEL
        whileYourHereListItemSpa.featureImageRes isEqualTo R.drawable.ic_spa_10
        whileYourHereListItemSpa.brandCode isEqualTo testString
    }

    @Test
    fun `given GuestExperienceSharedData has no nulls, has no spa and no media model when observing shared data then don't build while you're here list`() {
        // given

        defaultPropertyRepositoryMockks(testString)

        // returning empty MediaModel
        every {
            propertyRepository.getMedia(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = testString,
                )
        )

        every { contentResolver.getString(R.string.STAY_DINING_PLACES_TO_DINE) } returns testString

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = testString,
                                brandCode = testString,
                                hasSpa = false
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        currentState.whileYourHereItem isEqualTo null
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with spa and media model when observing data then build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_SPA + "_segment_" + testString] = "segment"

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        every { contentResolver.getString(R.string.SPA_AMENITY_FILTER_LABEL) } returns testString

        every {
            propertyRepository.getMedia(
                    propertyCode = "BCNRZ"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = "BCNRZ",
                        mediaMap = mapOf(
                                Pair(
                                        PropertyMediaType.SPA,
                                        defaultData<PropertyFeatureImagesModel>().copy(
                                                imageModel = listOf(
                                                        defaultData<ImageModel>().copy(
                                                                imageUrl = "testImage"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                                hasSpa = true,
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemSpa =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as MImageTextStackCard

        whileYourHereListItemSpa.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemSpa.imageUrl isEqualTo "testImage"
        whileYourHereListItemSpa.defaultImageRes isEqualTo null
        whileYourHereListItemSpa.title isEqualTo testString
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with no spa and no media model when observing data then don't build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every {
            propertyRepository.getMedia(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = testString,
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                                hasSpa = false,
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        // card will only display if Ritz has attractions
        val whileYourHereListItem =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as SquareQuickActionCard

        whileYourHereListItem.titleRes isEqualTo R.string.NEARBY_SEGMENT_TITLE_ATTRACTIONS
        whileYourHereListItem.featureImageRes isEqualTo R.drawable.ic_iconic_landmark_10
        whileYourHereListItem.brandCode isEqualTo "RZ"
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with spa and no media model when observing data then build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_SPA + "_segment_" + testString] = "segment"

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every {
            propertyRepository.getMedia(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = testString,
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                                hasSpa = true,
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemSpa =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as SquareQuickActionCard

        whileYourHereListItemSpa.titleRes isEqualTo R.string.SPA_AMENITY_FILTER_LABEL
        whileYourHereListItemSpa.featureImageRes isEqualTo R.drawable.ic_spa_10
        whileYourHereListItemSpa.brandCode isEqualTo "RZ"
    }

    @Test
    fun `given GuestExperienceSharedData has no nulls and has fitness and media model when observing shared data then build while you're here list`() {
        // given

        defaultPropertyRepositoryMockks(testString)

        every {
            propertyRepository.getMedia(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = testString,
                        mediaMap = mapOf(
                                Pair(
                                        PropertyMediaType.RECREATION_FITNESS,
                                        defaultData<PropertyFeatureImagesModel>().copy(
                                                imageModel = listOf(
                                                        defaultData<ImageModel>().copy(
                                                                imageUrl = "testImage"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )

        every { contentResolver.getString(R.string.STAY_FITNESS_RECREATION) } returns testString

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = testString,
                                brandCode = testString,
                                hasFitness = true
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemFitness =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as MImageTextStackCard

        whileYourHereListItemFitness.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemFitness.imageUrl isEqualTo "testImage"
        whileYourHereListItemFitness.defaultImageRes isEqualTo null
        whileYourHereListItemFitness.title isEqualTo testString
    }

    @Test
    fun `given GuestExperienceSharedData has no nulls and has fitness and no media model when observing shared data then build while you're here list`() {
        // given

        defaultPropertyRepositoryMockks(testString)

        every {
            propertyRepository.getMedia(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = testString,
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = testString,
                                brandCode = testString,
                                hasFitness = true
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemFitness =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as SquareQuickActionCard

        whileYourHereListItemFitness.titleRes isEqualTo R.string.STAY_FITNESS_RECREATION
        whileYourHereListItemFitness.featureImageRes isEqualTo R.drawable.ic_fitness_10
        whileYourHereListItemFitness.brandCode isEqualTo testString
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with fitness and media model when observing data then build while you're here list`() {
        // given

        defaultPropertyRepositoryMockks("BCNRZ")

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.STAY_FITNESS_RECREATION) } returns testString

        every {
            propertyRepository.getMedia(
                    propertyCode = "BCNRZ"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = "BCNRZ",
                        mediaMap = mapOf(
                                Pair(
                                        PropertyMediaType.RECREATION_FITNESS,
                                        defaultData<PropertyFeatureImagesModel>().copy(
                                                imageModel = listOf(
                                                        defaultData<ImageModel>().copy(
                                                                imageUrl = "testImage"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                                hasFitness = true,
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemFitness =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as MImageTextStackCard

        whileYourHereListItemFitness.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemFitness.imageUrl isEqualTo "testImage"
        whileYourHereListItemFitness.defaultImageRes isEqualTo null
        whileYourHereListItemFitness.title isEqualTo testString
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with fitness and no media model when observing data then build while you're here list`() {
        // given

        defaultPropertyRepositoryMockks("BCNRZ")

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every {
            propertyRepository.getMedia(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = testString,
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                                hasFitness = true,
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemFitness =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as SquareQuickActionCard

        whileYourHereListItemFitness.titleRes isEqualTo R.string.STAY_FITNESS_RECREATION
        whileYourHereListItemFitness.featureImageRes isEqualTo R.drawable.ic_fitness_10
        whileYourHereListItemFitness.brandCode isEqualTo "RZ"
    }

    @Test
    fun `given GuestExperienceSharedData has no nulls and has spa, has fitness and media model when observing shared data then build while you're here list`() {
        // given

        defaultPropertyRepositoryMockks(testString)

        mockkSpaAndFitnessMediaModel(isRitz = false)

        every { contentResolver.getString(R.string.SPA_AMENITY_FILTER_LABEL) } returns "titleSpa"

        every { contentResolver.getString(R.string.STAY_FITNESS_RECREATION) } returns "titleFitness"

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = testString,
                                brandCode = testString,
                                hasSpa = true,
                                hasFitness = true
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemSpa =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as MImageTextStackCard

        whileYourHereListItemSpa.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemSpa.imageUrl isEqualTo "testImageSpa"
        whileYourHereListItemSpa.defaultImageRes isEqualTo null
        whileYourHereListItemSpa.title isEqualTo "titleSpa"

        val whileYourHereListItemFitness =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[1] as MImageTextStackCard

        whileYourHereListItemFitness.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemFitness.imageUrl isEqualTo "testImageFitness"
        whileYourHereListItemFitness.defaultImageRes isEqualTo null
        whileYourHereListItemFitness.title isEqualTo "titleFitness"
    }

    @Test
    fun `given GuestExperienceSharedData has no nulls and has spa, has fitness and no media model when observing shared data then build while you're here list`() {
        // given

        defaultPropertyRepositoryMockks(testString)

        every {
            propertyRepository.getMedia(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = testString,
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = testString,
                                brandCode = testString,
                                hasSpa = true,
                                hasFitness = true
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemSpa =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as SquareQuickActionCard

        whileYourHereListItemSpa.titleRes isEqualTo R.string.SPA_AMENITY_FILTER_LABEL
        whileYourHereListItemSpa.featureImageRes isEqualTo R.drawable.ic_spa_10
        whileYourHereListItemSpa.brandCode isEqualTo testString

        val whileYourHereListItemFitness =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[1] as SquareQuickActionCard

        whileYourHereListItemFitness.titleRes isEqualTo R.string.STAY_FITNESS_RECREATION
        whileYourHereListItemFitness.featureImageRes isEqualTo R.drawable.ic_fitness_10
        whileYourHereListItemFitness.brandCode isEqualTo testString
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with spa, fitness and media model when observing data then build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_SPA + "_segment_" + testString] = "segment"

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        every { contentResolver.getString(R.string.SPA_AMENITY_FILTER_LABEL) } returns "titleSpa"

        every { contentResolver.getString(R.string.STAY_FITNESS_RECREATION) } returns "titleFitness"

        mockkSpaAndFitnessMediaModel(isRitz = true)

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                                hasSpa = true,
                                hasFitness = true
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemSpa =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as MImageTextStackCard

        whileYourHereListItemSpa.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemSpa.imageUrl isEqualTo "testImageSpa"
        whileYourHereListItemSpa.defaultImageRes isEqualTo null
        whileYourHereListItemSpa.title isEqualTo "titleSpa"

        val whileYourHereListItemFitness =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[1] as MImageTextStackCard

        whileYourHereListItemFitness.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemFitness.imageUrl isEqualTo "testImageFitness"
        whileYourHereListItemFitness.defaultImageRes isEqualTo null
        whileYourHereListItemFitness.title isEqualTo "titleFitness"
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with spa, fitness and no media model when observing data then build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_SPA + "_segment_" + testString] = "segment"

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        every {
            propertyRepository.getMedia(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = testString,
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                                hasSpa = true,
                                hasFitness = true
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemSpa =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as SquareQuickActionCard

        whileYourHereListItemSpa.titleRes isEqualTo R.string.SPA_AMENITY_FILTER_LABEL
        whileYourHereListItemSpa.featureImageRes isEqualTo R.drawable.ic_spa_10
        whileYourHereListItemSpa.brandCode isEqualTo "RZ"

        val whileYourHereListItemFitness =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[1] as SquareQuickActionCard

        whileYourHereListItemFitness.titleRes isEqualTo R.string.STAY_FITNESS_RECREATION
        whileYourHereListItemFitness.featureImageRes isEqualTo R.drawable.ic_fitness_10
        whileYourHereListItemFitness.brandCode isEqualTo "RZ"
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with golf and media model when observing data then build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_GOLF + "_segment_" + testString] = "segment"

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        every { contentResolver.getString(R.string.GOLF_AMENITY_FILTER_LABEL) } returns testString

        every {
            propertyRepository.getMedia(
                    propertyCode = "BCNRZ"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = "BCNRZ",
                        mediaMap = mapOf(
                                Pair(
                                        PropertyMediaType.GOLF,
                                        defaultData<PropertyFeatureImagesModel>().copy(
                                                imageModel = listOf(
                                                        defaultData<ImageModel>().copy(
                                                                imageUrl = "testImage"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                                hasGolf = true,
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemGolf =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as MImageTextStackCard

        whileYourHereListItemGolf.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemGolf.imageUrl isEqualTo "testImage"
        whileYourHereListItemGolf.defaultImageRes isEqualTo null
        whileYourHereListItemGolf.title isEqualTo testString
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with no golf and no media model when observing data then don't build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every {
            propertyRepository.getMedia(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = testString,
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                                hasGolf = false,
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        // card will only display if Ritz has attractions
        val whileYourHereListItem =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as SquareQuickActionCard

        whileYourHereListItem.titleRes isEqualTo R.string.NEARBY_SEGMENT_TITLE_ATTRACTIONS
        whileYourHereListItem.featureImageRes isEqualTo R.drawable.ic_iconic_landmark_10
        whileYourHereListItem.brandCode isEqualTo "RZ"
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with golf and no media model when observing data then build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_GOLF + "_segment_" + testString] = "segment"

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        every {
            propertyRepository.getMedia(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = testString,
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                                hasGolf = true,
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemGolf =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as SquareQuickActionCard

        whileYourHereListItemGolf.titleRes isEqualTo R.string.GOLF_AMENITY_FILTER_LABEL
        whileYourHereListItemGolf.featureImageRes isEqualTo R.drawable.ic_golf_10
        whileYourHereListItemGolf.brandCode isEqualTo "RZ"
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with spa, golf and media model when observing data then build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_SPA + "_segment_" + testString] = "segment"
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_GOLF + "_segment_" + testString] = "segment"

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        every { contentResolver.getString(R.string.SPA_AMENITY_FILTER_LABEL) } returns "titleSpa"

        every { contentResolver.getString(R.string.GOLF_AMENITY_FILTER_LABEL) } returns "titleGolf"

        mockkSpaAndGolfMediaModel()

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                                hasSpa = true,
                                hasGolf = true
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemSpa =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as MImageTextStackCard

        whileYourHereListItemSpa.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemSpa.imageUrl isEqualTo "testImageSpa"
        whileYourHereListItemSpa.defaultImageRes isEqualTo null
        whileYourHereListItemSpa.title isEqualTo "titleSpa"

        val whileYourHereListItemGolf =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[1] as MImageTextStackCard

        whileYourHereListItemGolf.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemGolf.imageUrl isEqualTo "testImageGolf"
        whileYourHereListItemGolf.defaultImageRes isEqualTo null
        whileYourHereListItemGolf.title isEqualTo "titleGolf"
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with spa, golf and no media model when observing data then build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_SPA + "_segment_" + testString] = "segment"
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_GOLF + "_segment_" + testString] = "segment"

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        every {
            propertyRepository.getMedia(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = testString,
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                                hasSpa = true,
                                hasGolf = true
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemSpa =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as SquareQuickActionCard

        whileYourHereListItemSpa.titleRes isEqualTo R.string.SPA_AMENITY_FILTER_LABEL
        whileYourHereListItemSpa.featureImageRes isEqualTo R.drawable.ic_spa_10
        whileYourHereListItemSpa.brandCode isEqualTo "RZ"

        val whileYourHereListItemGolf =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[1] as SquareQuickActionCard

        whileYourHereListItemGolf.titleRes isEqualTo R.string.GOLF_AMENITY_FILTER_LABEL
        whileYourHereListItemGolf.featureImageRes isEqualTo R.drawable.ic_golf_10
        whileYourHereListItemGolf.brandCode isEqualTo "RZ"
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with fitness, golf and media model when observing data then build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_GOLF + "_segment_" + testString] = "segment"

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        every { contentResolver.getString(R.string.STAY_FITNESS_RECREATION) } returns "titleFitness"

        every { contentResolver.getString(R.string.GOLF_AMENITY_FILTER_LABEL) } returns "titleGolf"

        mockkGolfAndFitnessMediaModel()

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                                hasFitness = true,
                                hasGolf = true
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemGolf =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as MImageTextStackCard

        whileYourHereListItemGolf.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemGolf.imageUrl isEqualTo "testImageGolf"
        whileYourHereListItemGolf.defaultImageRes isEqualTo null
        whileYourHereListItemGolf.title isEqualTo "titleGolf"

        val whileYourHereListItemFitness =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[1] as MImageTextStackCard

        whileYourHereListItemFitness.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemFitness.imageUrl isEqualTo "testImageFitness"
        whileYourHereListItemFitness.defaultImageRes isEqualTo null
        whileYourHereListItemFitness.title isEqualTo "titleFitness"
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with fitness, golf and no media model when observing data then build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_GOLF + "_segment_" + testString] = "segment"

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        every {
            propertyRepository.getMedia(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = testString,
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                                hasFitness = true,
                                hasGolf = true
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemGolf =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as SquareQuickActionCard

        whileYourHereListItemGolf.titleRes isEqualTo R.string.GOLF_AMENITY_FILTER_LABEL
        whileYourHereListItemGolf.featureImageRes isEqualTo R.drawable.ic_golf_10
        whileYourHereListItemGolf.brandCode isEqualTo "RZ"

        val whileYourHereListItemFitness =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[1] as SquareQuickActionCard

        whileYourHereListItemFitness.titleRes isEqualTo R.string.STAY_FITNESS_RECREATION
        whileYourHereListItemFitness.featureImageRes isEqualTo R.drawable.ic_fitness_10
        whileYourHereListItemFitness.brandCode isEqualTo "RZ"
    }

    @Suppress("LongMethod")
    @Test
    fun `given the property loaded is a Ritz Carlton with fitness, golf, spa and media model when observing data then build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_GOLF + "_segment_" + testString] = "segment"
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_SPA + "_segment_" + testString] = "segment"

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        every { contentResolver.getString(R.string.STAY_FITNESS_RECREATION) } returns "titleFitness"

        every { contentResolver.getString(R.string.GOLF_AMENITY_FILTER_LABEL) } returns "titleGolf"

        every { contentResolver.getString(R.string.SPA_AMENITY_FILTER_LABEL) } returns "titleSpa"

        mockkSpaGolfAndFitnessMediaModels()

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                                hasFitness = true,
                                hasGolf = true,
                                hasSpa = true
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemSpa =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as MImageTextStackCard

        whileYourHereListItemSpa.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemSpa.imageUrl isEqualTo "testImageSpa"
        whileYourHereListItemSpa.defaultImageRes isEqualTo null
        whileYourHereListItemSpa.title isEqualTo "titleSpa"

        val whileYourHereListItemGolf =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[1] as MImageTextStackCard

        whileYourHereListItemGolf.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemGolf.imageUrl isEqualTo "testImageGolf"
        whileYourHereListItemGolf.defaultImageRes isEqualTo null
        whileYourHereListItemGolf.title isEqualTo "titleGolf"

        val whileYourHereListItemFitness =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[2] as MImageTextStackCard

        whileYourHereListItemFitness.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemFitness.imageUrl isEqualTo "testImageFitness"
        whileYourHereListItemFitness.defaultImageRes isEqualTo null
        whileYourHereListItemFitness.title isEqualTo "titleFitness"
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with fitness, golf, spa and no media model when observing data then build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_GOLF + "_segment_" + testString] = "segment"
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_SPA + "_segment_" + testString] = "segment"

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        every {
            propertyRepository.getMedia(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = testString,
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                                hasFitness = true,
                                hasGolf = true,
                                hasSpa = true,
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemSpa =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as SquareQuickActionCard

        whileYourHereListItemSpa.titleRes isEqualTo R.string.SPA_AMENITY_FILTER_LABEL
        whileYourHereListItemSpa.featureImageRes isEqualTo R.drawable.ic_spa_10
        whileYourHereListItemSpa.brandCode isEqualTo "RZ"

        val whileYourHereListItemGolf =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[1] as SquareQuickActionCard

        whileYourHereListItemGolf.titleRes isEqualTo R.string.GOLF_AMENITY_FILTER_LABEL
        whileYourHereListItemGolf.featureImageRes isEqualTo R.drawable.ic_golf_10
        whileYourHereListItemGolf.brandCode isEqualTo "RZ"

        val whileYourHereListItemFitness =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[2] as SquareQuickActionCard

        whileYourHereListItemFitness.titleRes isEqualTo R.string.STAY_FITNESS_RECREATION
        whileYourHereListItemFitness.featureImageRes isEqualTo R.drawable.ic_fitness_10
        whileYourHereListItemFitness.brandCode isEqualTo "RZ"
    }

    @Suppress("LongMethod")
    @Test
    fun `given the property loaded is a Ritz Carlton with many attractions and media model when observing data then build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        every {
            contentResolver.getString(
                    R.string.NEARBY_SEGMENT_TITLE_ATTRACTIONS
            )
        } returns testString

        every {
            propertyRepository.getMedia(
                    propertyCode = "BCNRZ"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = "BCNRZ",
                        mediaMap = mapOf(
                                Pair(
                                        PropertyMediaType.NEARBY_ATTRACTIONS,
                                        defaultData<PropertyFeatureImagesModel>().copy(
                                                imageModel = listOf(
                                                        defaultData<ImageModel>().copy(
                                                                imageUrl = "testImage"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )

        every {
            propertyRepository.getAttractions(
                    propertyCode = "BCNRZ"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyAttractionsModel>().copy(
                        propertyCode = "BCNRZ",
                        attractionsList = listOf(
                                defaultData<PropertyAttraction>().copy(name = "first"),
                                defaultData<PropertyAttraction>().copy(name = "second"),
                                defaultData<PropertyAttraction>().copy(name = "third"),
                        ),
                        total = 3
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemAttractionFirst =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as MImageTextStackCard

        whileYourHereListItemAttractionFirst.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemAttractionFirst.imageUrl isEqualTo "testImage"
        whileYourHereListItemAttractionFirst.defaultImageRes isEqualTo null
        whileYourHereListItemAttractionFirst.title isEqualTo testString
    }

    @Suppress("LongMethod")
    @Test
    fun `given the property loaded is a Ritz Carlton with one attraction and media model when observing data then build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        every {
            contentResolver.getString(
                    R.string.NEARBY_SEGMENT_TITLE_ATTRACTIONS
            )
        } returns testString

        every {
            propertyRepository.getMedia(
                    propertyCode = "BCNRZ"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = "BCNRZ",
                        mediaMap = mapOf(
                                Pair(
                                        PropertyMediaType.NEARBY_ATTRACTIONS,
                                        defaultData<PropertyFeatureImagesModel>().copy(
                                                imageModel = listOf(
                                                        defaultData<ImageModel>().copy(
                                                                imageUrl = "testImage"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )

        every {
            propertyRepository.getAttractions(
                    propertyCode = "BCNRZ"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyAttractionsModel>().copy(
                        propertyCode = "BCNRZ",
                        attractionsList = listOf(
                                defaultData<PropertyAttraction>().copy(name = "first"),
                        ),
                        total = 1
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemAttractionFirst =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as MImageTextStackCard

        whileYourHereListItemAttractionFirst.cardType isEqualTo ImageTextStackCardType.SQUARE
        whileYourHereListItemAttractionFirst.imageUrl isEqualTo "testImage"
        whileYourHereListItemAttractionFirst.defaultImageRes isEqualTo null
        whileYourHereListItemAttractionFirst.title isEqualTo testString
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with no attraction and media model when observing data then don't build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        every {
            contentResolver.getString(
                    R.string.NEARBY_SEGMENT_TITLE_ATTRACTIONS
            )
        } returns testString

        every {
            propertyRepository.getMedia(
                    propertyCode = "BCNRZ"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = "BCNRZ",
                        mediaMap = mapOf(
                                Pair(
                                        PropertyMediaType.NEARBY_ATTRACTIONS,
                                        defaultData<PropertyFeatureImagesModel>().copy(
                                                imageModel = listOf(
                                                        defaultData<ImageModel>().copy(
                                                                imageUrl = "testImage"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        currentState.whileYourHereItem isEqualTo SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_guest_experience_while_your_here_skeleton_10,
                sectionMatcher = GuestExperienceCategory.DINING_AND_ACTIVITIES.ordinal,
                itemId = GuestExperienceWhileYourHereListItem.ITEM_ID
        )
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with many attractions and no media model when observing data then build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        every {
            propertyRepository.getMedia(
                    propertyCode = "BCNRZ"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = "BCNRZ",
                )
        )

        every {
            propertyRepository.getAttractions(
                    propertyCode = "BCNRZ"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyAttractionsModel>().copy(
                        propertyCode = "BCNRZ",
                        attractionsList = listOf(
                                defaultData<PropertyAttraction>().copy(name = "first"),
                                defaultData<PropertyAttraction>().copy(name = "second"),
                                defaultData<PropertyAttraction>().copy(name = "third"),
                        ),
                        total = 3
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemAttraction =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as SquareQuickActionCard

        whileYourHereListItemAttraction.titleRes isEqualTo R.string.NEARBY_SEGMENT_TITLE_ATTRACTIONS
        whileYourHereListItemAttraction.featureImageRes isEqualTo R.drawable.ic_iconic_landmark_10
        whileYourHereListItemAttraction.brandCode isEqualTo "RZ"
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with one attractions and no media model when observing data then build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString

        defaultPropertyRepositoryMockks("BCNRZ")

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        every {
            propertyRepository.getMedia(
                    propertyCode = "BCNRZ"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = "BCNRZ",
                )
        )

        every {
            propertyRepository.getAttractions(
                    propertyCode = "BCNRZ"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyAttractionsModel>().copy(
                        propertyCode = "BCNRZ",
                        attractionsList = listOf(
                                defaultData<PropertyAttraction>().copy(name = "first"),
                        ),
                        total = 1
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                        ),

                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val whileYourHereListItemAttraction =
                (currentState.whileYourHereItem as GuestExperienceWhileYourHereListItem).gridItem.gridItems[0] as SquareQuickActionCard

        whileYourHereListItemAttraction.titleRes isEqualTo R.string.NEARBY_SEGMENT_TITLE_ATTRACTIONS
        whileYourHereListItemAttraction.featureImageRes isEqualTo R.drawable.ic_iconic_landmark_10
        whileYourHereListItemAttraction.brandCode isEqualTo "RZ"
    }

    @Test
    fun `given the property loaded is a Ritz Carlton with no attractions and no media model when observing data then build while you're here list`() {
        // given

        val linkedTreeMap = LinkedTreeMap<String, String>()
        linkedTreeMap[RCPropertyInfoModel.RC_KEY_PROPPATH] = testString

        coEvery { propertyRepository.getRCPropertyInfo() } returns defaultData<RCPropertyInfoModel>().copy(
                rcPropertyInfoData = hashMapOf(
                        Pair(
                                "BCNRZ", linkedTreeMap
                        )
                )
        )

        every { brandInfo.shouldShowRitzContent("RZ") } returns true

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE) } returns testString

        every { contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL) } returns testString

        every {
            propertyRepository.getMedia(
                    propertyCode = "BCNRZ"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = "BCNRZ",
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = "BCNRZ"),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = "BCNRZ",
                                brandCode = "RZ",
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        currentState.whileYourHereItem isEqualTo SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_guest_experience_while_your_here_skeleton_10,
                sectionMatcher = GuestExperienceCategory.DINING_AND_ACTIVITIES.ordinal,
                itemId = GuestExperienceWhileYourHereListItem.ITEM_ID
        )
    }

    @Test
    fun `given there is no data to load when observing data then don't build while you're here`() {
        // given
        defaultPropertyRepositoryMockks(testString)

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = testString,
                                brandCode = testString,
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        currentState.whileYourHereItem isEqualTo null
    }

    @Test
    fun `given there is a plan your stay url and brand code when observing data then build hotelInfoLinksItem`() {
        // given

        defaultPropertyRepositoryMockks(testString)

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = testString,
                                brandCode = "brandCode",
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val hotelInfoLinksItem =
                currentState.hotelInfoLinksItem as GuestExperienceHotelInfoLinksListItem

        hotelInfoLinksItem.planYourStayVisibility isEqualTo true
        hotelInfoLinksItem.brandCode isEqualTo "brandCode"
    }

    @Test
    fun `given there is a plan your stay url and no brand code when observing data then build hotelInfoLinksItem with empty brand code`() {
        // given

        defaultPropertyRepositoryMockks(testString)

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = testString,
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        val hotelInfoLinksItem =
                currentState.hotelInfoLinksItem as GuestExperienceHotelInfoLinksListItem

        hotelInfoLinksItem.planYourStayVisibility isEqualTo true
        hotelInfoLinksItem.brandCode isEqualTo ""
    }

    @Test
    fun `given there is brand code and no plan your stay url when observing data then build hotelInfoLinksItem with empty brand code`() {
        // given

        defaultPropertyRepositoryMockks(testString)

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = testString,
                                brandCode = "brandCode",
                        ),
                        planYourStayUrl = ""
                )
        )

        // when

        setupViewModel()

        // then

        val hotelInfoLinksItem =
                currentState.hotelInfoLinksItem as GuestExperienceHotelInfoLinksListItem

        hotelInfoLinksItem.planYourStayVisibility isEqualTo false
        hotelInfoLinksItem.brandCode isEqualTo "brandCode"
    }

    @Test
    fun `given there is no brand code and no plan your stay url when observing data then build hotelInfoLinksItem with empty brand code`() {
        // given

        defaultPropertyRepositoryMockks(testString)

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = testString,
                        ),
                        planYourStayUrl = ""
                )
        )

        // when

        setupViewModel()

        // then

        val hotelInfoLinksItem =
                currentState.hotelInfoLinksItem as GuestExperienceHotelInfoLinksListItem

        hotelInfoLinksItem.planYourStayVisibility isEqualTo false
        hotelInfoLinksItem.brandCode isEqualTo ""
    }

    @Test
    fun `given there is no onproperty dining to load when observing data then don't build dining list`() {
        // given

        defaultPropertyRepositoryMockks(testString)

        every {
            propertyRepository.getDining(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyDiningModel>().copy(
                        diningList = listOf(
                                defaultData<PropertyDining>().copy(
                                        name = testString,
                                        onProperty = false
                                )
                        )
                )
        )

        setupInitialMockks(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>().copy(propertyCode = testString),
                        propertyInfoModel = defaultData<PropertyInfoModel>().copy(
                                propertyCode = testString,
                                brandCode = testString,
                        ),
                        planYourStayUrl = testString
                )
        )

        // when

        setupViewModel()

        // then

        currentState.diningListItem isEqualTo null
    }

    private fun setupInitialMockks(
            guestExperienceSharedData: GuestExperienceSharedData = defaultData<GuestExperienceSharedData>(),
    ) {
        registerDefaultValue(
                PropertyMediaModel::class,
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = "propertyCode"
                )
        )
        registerDefaultValue(
                PropertyAttractionsModel::class,
                defaultData<PropertyAttractionsModel>().copy(
                        propertyCode = "propertyCode"
                )
        )
        registerDefaultValue(
                PropertyDiningModel::class,
                defaultData<PropertyDiningModel>().copy(
                        propertyCode = "propertyCode"
                )
        )
        registerDefaultValue(
                ImageModel::class,
                defaultData<ImageModel>().copy(
                        imageUrl = "imageUrl"
                )
        )
        every { dependencyProvider.sharedDataFlow } returns MutableStateFlow(
                guestExperienceSharedData
        )
        every { dependencyProvider.guestExperienceAnalytics } returns guestExperienceAnalytics
        every { dependencyProvider.propertyRepository } returns propertyRepository
        every { dependencyProvider.brandInfo } returns brandInfo
        every { dependencyProvider.contentResolver } returns contentResolver
    }

    private fun defaultPropertyRepositoryMockks(propertyCode: String) {
        every {
            propertyRepository.getMedia(
                    propertyCode = propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = propertyCode,
                        mediaMap = mapOf(Pair(any(), any()))
                )
        )

        every {
            propertyRepository.getAttractions(
                    propertyCode = propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyAttractionsModel>().copy(
                        propertyCode = propertyCode,
                        attractionsList = listOf(
                                defaultData<PropertyAttraction>()
                        ),
                        total = 1
                )
        )

        every {
            propertyRepository.getDining(
                    propertyCode = propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyDiningModel>().copy(
                        propertyCode = propertyCode,
                        diningList = listOf(
                                defaultData<PropertyDining>().copy(
                                        name = propertyCode,
                                        onProperty = true
                                ),
                                defaultData<PropertyDining>().copy(
                                        name = propertyCode,
                                        onProperty = true
                                ),
                        ),
                        total = 1
                )
        )
    }

    @Suppress("LongMethod")
    private fun mockkManyDining(onProperty: Boolean) {
        if (onProperty) {
            every {
                propertyRepository.getDining(
                        propertyCode = testString
                )
            } returns mockModelStateSuccess(
                    defaultData<PropertyDiningModel>().copy(
                            propertyCode = testString,
                            diningList = listOf(
                                    defaultData<PropertyDining>().copy(
                                            name = "first",
                                            onProperty = true,
                                            images = listOf(
                                                    defaultData<ImageModel>().copy(
                                                            imageUrl = "firstImage"
                                                    )
                                            ),
                                            defaultImage = 1
                                    ),
                                    defaultData<PropertyDining>().copy(
                                            name = "second",
                                            onProperty = true,
                                            images = listOf(
                                                    defaultData<ImageModel>().copy(
                                                            imageUrl = "secondImage"
                                                    )
                                            ),
                                            defaultImage = 2
                                    ),
                                    defaultData<PropertyDining>().copy(
                                            name = "third",
                                            onProperty = true,
                                            images = listOf(
                                                    defaultData<ImageModel>().copy(
                                                            imageUrl = "thirdImage"
                                                    )
                                            ),
                                            defaultImage = 3
                                    ),
                            ),
                            total = 3
                    )
            )
        } else {
            every {
                propertyRepository.getDining(
                        propertyCode = testString
                )
            } returns mockModelStateSuccess(
                    defaultData<PropertyDiningModel>().copy(
                            propertyCode = testString,
                            diningList = listOf(
                                    defaultData<PropertyDining>().copy(
                                            name = "first",
                                            onProperty = false,
                                            images = listOf(
                                                    defaultData<ImageModel>().copy(
                                                            imageUrl = "firstImage"
                                                    )
                                            ),
                                            defaultImage = 1
                                    ),
                                    defaultData<PropertyDining>().copy(
                                            name = "second",
                                            onProperty = false,
                                            images = listOf(
                                                    defaultData<ImageModel>().copy(
                                                            imageUrl = "secondImage"
                                                    )
                                            ),
                                            defaultImage = 2
                                    ),
                                    defaultData<PropertyDining>().copy(
                                            name = "third",
                                            onProperty = false,
                                            images = listOf(
                                                    defaultData<ImageModel>().copy(
                                                            imageUrl = "thirdImage"
                                                    )
                                            ),
                                            defaultImage = 3
                                    ),
                            ),
                            total = 3
                    )
            )
        }
    }

    @Suppress("LongMethod")
    private fun mockkManyOnPropertyAndOffPropertyDining() {
        every {
            propertyRepository.getDining(
                    propertyCode = testString
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyDiningModel>().copy(
                        propertyCode = testString,
                        diningList = listOf(
                                defaultData<PropertyDining>().copy(
                                        name = "first",
                                        onProperty = true,
                                        images = listOf(
                                                defaultData<ImageModel>().copy(
                                                        imageUrl = "firstImage"
                                                )
                                        ),
                                        defaultImage = 1
                                ),
                                defaultData<PropertyDining>().copy(
                                        name = "second",
                                        onProperty = true,
                                        images = listOf(
                                                defaultData<ImageModel>().copy(
                                                        imageUrl = "secondImage"
                                                )
                                        ),
                                        defaultImage = 2
                                ),
                                defaultData<PropertyDining>().copy(
                                        name = "third",
                                        onProperty = true,
                                        images = listOf(
                                                defaultData<ImageModel>().copy(
                                                        imageUrl = "thirdImage"
                                                )
                                        ),
                                        defaultImage = 3
                                ),
                                defaultData<PropertyDining>().copy(
                                        name = "firstOFf",
                                        onProperty = false,
                                        images = listOf(
                                                defaultData<ImageModel>().copy(
                                                        imageUrl = "firstImageOff"
                                                )
                                        ),
                                        defaultImage = 4
                                ),
                                defaultData<PropertyDining>().copy(
                                        name = "secondOff",
                                        onProperty = false,
                                        images = listOf(
                                                defaultData<ImageModel>().copy(
                                                        imageUrl = "secondImageOff"
                                                )
                                        ),
                                        defaultImage = 5
                                ),
                                defaultData<PropertyDining>().copy(
                                        name = "thirdOff",
                                        onProperty = false,
                                        images = listOf(
                                                defaultData<ImageModel>().copy(
                                                        imageUrl = "thirdImageOff"
                                                )
                                        ),
                                        defaultImage = 6
                                ),
                        ),

                        total = 6
                )
        )
    }

    @Suppress("LongMethod")
    private fun mockkSpaAndFitnessMediaModel(isRitz: Boolean) {
        if (!isRitz) {
            every {
                propertyRepository.getMedia(
                        propertyCode = testString
                )
            } returns mockModelStateSuccess(
                    defaultData<PropertyMediaModel>().copy(
                            propertyCode = testString,
                            mediaMap = mapOf(
                                    Pair(
                                            PropertyMediaType.SPA,
                                            defaultData<PropertyFeatureImagesModel>().copy(
                                                    imageModel = listOf(
                                                            defaultData<ImageModel>().copy(
                                                                    imageUrl = "testImageSpa"
                                                            )
                                                    )
                                            )
                                    ),
                                    Pair(
                                            PropertyMediaType.RECREATION_FITNESS,
                                            defaultData<PropertyFeatureImagesModel>().copy(
                                                    imageModel = listOf(
                                                            defaultData<ImageModel>().copy(
                                                                    imageUrl = "testImageFitness"
                                                            )
                                                    )
                                            )
                                    )
                            )
                    )
            )
        } else {
            every {
                propertyRepository.getMedia(
                        propertyCode = "BCNRZ"
                )
            } returns mockModelStateSuccess(
                    defaultData<PropertyMediaModel>().copy(
                            propertyCode = "BCNRZ",
                            mediaMap = mapOf(
                                    Pair(
                                            PropertyMediaType.SPA,
                                            defaultData<PropertyFeatureImagesModel>().copy(
                                                    imageModel = listOf(
                                                            defaultData<ImageModel>().copy(
                                                                    imageUrl = "testImageSpa"
                                                            )
                                                    )
                                            )
                                    ),
                                    Pair(
                                            PropertyMediaType.RECREATION_FITNESS,
                                            defaultData<PropertyFeatureImagesModel>().copy(
                                                    imageModel = listOf(
                                                            defaultData<ImageModel>().copy(
                                                                    imageUrl = "testImageFitness"
                                                            )
                                                    )
                                            )
                                    )
                            )
                    )
            )
        }
    }

    private fun mockkSpaAndGolfMediaModel() {
        every {
            propertyRepository.getMedia(
                    propertyCode = "BCNRZ"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = "BCNRZ",
                        mediaMap = mapOf(
                                Pair(
                                        PropertyMediaType.SPA,
                                        defaultData<PropertyFeatureImagesModel>().copy(
                                                imageModel = listOf(
                                                        defaultData<ImageModel>().copy(
                                                                imageUrl = "testImageSpa"
                                                        )
                                                )
                                        )
                                ),
                                Pair(
                                        PropertyMediaType.GOLF,
                                        defaultData<PropertyFeatureImagesModel>().copy(
                                                imageModel = listOf(
                                                        defaultData<ImageModel>().copy(
                                                                imageUrl = "testImageGolf"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
    }

    private fun mockkGolfAndFitnessMediaModel() {
        every {
            propertyRepository.getMedia(
                    propertyCode = "BCNRZ"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = "BCNRZ",
                        mediaMap = mapOf(
                                Pair(
                                        PropertyMediaType.RECREATION_FITNESS,
                                        defaultData<PropertyFeatureImagesModel>().copy(
                                                imageModel = listOf(
                                                        defaultData<ImageModel>().copy(
                                                                imageUrl = "testImageFitness"
                                                        )
                                                )
                                        )
                                ),
                                Pair(
                                        PropertyMediaType.GOLF,
                                        defaultData<PropertyFeatureImagesModel>().copy(
                                                imageModel = listOf(
                                                        defaultData<ImageModel>().copy(
                                                                imageUrl = "testImageGolf"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
    }

    private fun mockkSpaGolfAndFitnessMediaModels() {
        every {
            propertyRepository.getMedia(
                    propertyCode = "BCNRZ"
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = "BCNRZ",
                        mediaMap = mapOf(
                                Pair(
                                        PropertyMediaType.RECREATION_FITNESS,
                                        defaultData<PropertyFeatureImagesModel>().copy(
                                                imageModel = listOf(
                                                        defaultData<ImageModel>().copy(
                                                                imageUrl = "testImageFitness"
                                                        )
                                                )
                                        )
                                ),
                                Pair(
                                        PropertyMediaType.GOLF,
                                        defaultData<PropertyFeatureImagesModel>().copy(
                                                imageModel = listOf(
                                                        defaultData<ImageModel>().copy(
                                                                imageUrl = "testImageGolf"
                                                        )
                                                )
                                        )
                                ),
                                Pair(
                                        PropertyMediaType.SPA,
                                        defaultData<PropertyFeatureImagesModel>().copy(
                                                imageModel = listOf(
                                                        defaultData<ImageModel>().copy(
                                                                imageUrl = "testImageSpa"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
    }
}

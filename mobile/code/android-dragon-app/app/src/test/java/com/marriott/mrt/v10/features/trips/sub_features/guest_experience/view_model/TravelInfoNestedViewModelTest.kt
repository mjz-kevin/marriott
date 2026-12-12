package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model

import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttMonetaryAmount
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceNrpAddOnType
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseNestedViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_A
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProductRate
import com.marriott.mrt.v10.core.persistence.models.reservation.RateSegment
import com.marriott.mrt.v10.core.persistence.models.reservation.toRatePrice
import com.marriott.mrt.v10.core.persistence.models.traveler_content.DestinationType
import com.marriott.mrt.v10.core.persistence.models.traveler_content.TravelerDestinationModel
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.ProductRateSource
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsProductDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsRoomDetailsModel
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeModel
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeOptionsModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.traveler_content.TravelerContentRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.upsell.RoomUpgradeRepository
import com.marriott.mrt.v10.core.repositories.upsell.observeRoomUpgradeOptions
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.features.common.header_tile.HeaderTileItem
import com.marriott.mrt.v10.features.trips.common.CoachMessage
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.GuestExperienceUtils
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.analytics.GuestExperienceAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.GuestExperienceEvents.GuestExperienceNavEvents
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceCategory
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceSharedData
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.travel_info.GuestExperienceTravelInfoActions
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.travel_info.GuestExperienceTravelInfoNestedViewModel
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.travel_info.GuestExperienceTravelInfoState
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.travel_info.adapter_model.GuestExperienceReservationHubItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.travel_info.adapter_model.GuestExperienceTravelerCardItem
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.model.property.PropertyAmenitiesModel
import com.marriott.mrt.v10.model.property.PropertyFeatureImagesModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.model.property.PropertyMediaType
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.StandardCardItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem
import com.marriott.mrt.v10.utils.FakeModels
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.branch.referral.util.CurrencyType
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.runs
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.util.Locale

class TravelInfoNestedViewModelTest :
    MarriottBaseNestedViewModelTest<GuestExperienceTravelInfoState, GuestExperienceTravelInfoNestedViewModel>() {

    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val demContentRepository: DEMContentRepository = mockk(relaxed = true)
    private val travelerContentRepository: TravelerContentRepository = mockk(relaxed = true)
    private val analytics: GuestExperienceAnalytics = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val tripsContentProvider: TripsContentProvider = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val roomUpgradeRepository: RoomUpgradeRepository = mockk(relaxed = true)
    private val actions: GuestExperienceTravelInfoActions = mockk(relaxed = true)
    private val tripsRoomDetailsModel: TripsRoomDetailsModel = mockk(relaxed = true)
    private val dependencyProvider: GuestExperienceDependencyProvider = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val roomUpgradeModelState: MRTModelState<RoomUpgradeOptionsModel> = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val coBrandRepository: CoBrandRepository = mockk(relaxed = true)

    private val tripId = "999999999"
    private val propertyCode = "BOSLO"
    private val brandCode = "JW"
    private val regularRateCode = "24.RPT"
    private val rollawayBed = "Rollaway Bed"

    private val _sharedDataMutableFlow by lazy {
        registerDefaultDataForSharedData()
        MutableStateFlow(
                defaultData<GuestExperienceSharedData>().copy(
                        trip = defaultData<Trip>(),
                        tripDetailsModel = defaultData<TripDetailsModel>(),
                        propertyInfoModel = defaultData<PropertyInfoModel>(),
                        userRewardsModel = FakeModels.userRewardsModel(),
                        nuaTripStatusModel = defaultData<NUATripStatusModel>()
                )
        )
    }

    private val sharedDataFlow = _sharedDataMutableFlow.asStateFlow()

    private val monetaryAmount = AndroidDttMonetaryAmount(
            amount = 10,
            currency = "currency",
            decimalPoint = 1
    )
    private val id = "id"
    private val descriptions = "descriptions"
    private val endDate = "endDate"
    private val startDate = "startDate"
    private val inventoryTypeCode = "ROLLAWAY"
    private val name = "name"
    private val ratePlanCode = "ratePlanCode"
    private val freeCancellationUntil = "freeCancellationUntil"

    private val nonRoomProduct = NonRoomProduct(
            id = id,
            descriptions = listOf(descriptions),
            endDate = endDate,
            startDate = startDate,
            inventoryTypeCode = inventoryTypeCode,
            minimumQuantityAvailable = 1,
            name = name,
            nonRoomProductRate = NonRoomProductRate(
                    freeCancellationUntil = freeCancellationUntil,
                    cancelFee = monetaryAmount.toRatePrice(),
                    fee = monetaryAmount.toRatePrice(),
                    grandTotal = monetaryAmount.toRatePrice(),
                    subTotalRate = monetaryAmount.toRatePrice(),
                    taxes = monetaryAmount.toRatePrice()
            ),
            nonRoomProductType = CommerceNrpAddOnType.ANCILLARY.name,
            ordinal = 1,
            ratePlanCode = ratePlanCode
    )

    override fun viewModelProvider(): GuestExperienceTravelInfoNestedViewModel {
        every {
            actions.nestedScope
        } returns testScope

        return GuestExperienceTravelInfoNestedViewModel(
                dependencyProvider = dependencyProvider,
                actions = actions
        )
    }

    @After
    override fun tearDown() {
        clearAllMocks()
        unmockkAll()
        super.tearDown()
    }

    @Before
    fun setUp() {
        super.setup()
        clearAllMocks()
        unmockkAll()
        mockDataForInit()
    }

    @Test
    fun `given viewModel is initialized when building initial state then initial state is built correctly`() {
        setupViewModel()
        val travelInfoInitialState = viewModel.buildInitialState()

        travelInfoInitialState.reservationHubItem isEqualTo SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_guest_experience_res_hub_skeleton_10,
                sectionMatcher = GuestExperienceCategory.TRAVEL_INFO.ordinal,
                headerLayoutId = R.layout.platform_item_divider_section_header_10
        )

        travelInfoInitialState.travelerContentItem isEqualTo null
        travelInfoInitialState.promotionsItems.size isEqualTo 0
    }

    @Test
    fun `given onReservationHubViewDetailsClicked is called when tracking analytics and triggering navigation then verify analytics and navigation actions are performed`() {
        justRun {
            analytics.trackReservationHubLinkClick(
                    GuestExperienceAnalytics.RESERVATION_HUB_VIEW_DETAILS
            )
        }
        every { dependencyProvider.guestExperienceAnalytics } returns analytics

        setupViewModel()

        viewModel.onReservationHubViewDetailsClicked()
        verify(exactly = 1) {
            analytics.trackReservationHubLinkClick(
                    GuestExperienceAnalytics.RESERVATION_HUB_VIEW_DETAILS
            )
        }

        verify(exactly = 1) {
            actions.sendEvent(
                    GuestExperienceNavEvents.NavigateToReservationDetails(tripId = tripId)
            )
        }
    }

    @Test
    fun `given onModifyOrCancelReservationLinkClicked is called when tracking analytics and triggering navigation then verify analytics and navigation actions are performed`() {
        justRun {
            analytics.trackReservationHubLinkClick(
                    GuestExperienceAnalytics.RESERVATION_HUB_MODIFY_OR_CANCEL_RESERVATION
            )
        }
        every { dependencyProvider.guestExperienceAnalytics } returns analytics

        setupViewModel()

        viewModel.onModifyOrCancelReservationLinkClicked()
        verify(exactly = 1) {
            analytics.trackReservationHubLinkClick(
                    GuestExperienceAnalytics.RESERVATION_HUB_MODIFY_OR_CANCEL_RESERVATION
            )
        }

        verify(exactly = 1) {
            actions.sendEvent(
                    GuestExperienceNavEvents.NavigateToReservationDetails(tripId = tripId)
            )
        }
    }

    @Test
    fun `given onReservationHubViewDetailsClicked() is clicked when tracking analytics and sending an event then track reservation view details click and navigate to legacy reservation details`() {
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_NEW_RESERVATION_DETAILS)
        } returns false

        justRun {
            analytics.trackReservationHubLinkClick(
                    GuestExperienceAnalytics.RESERVATION_HUB_VIEW_DETAILS
            )
        }
        every { dependencyProvider.guestExperienceAnalytics } returns analytics

        setupViewModel()

        viewModel.onReservationHubViewDetailsClicked()
        verify(exactly = 1) {
            analytics.trackReservationHubLinkClick(
                    GuestExperienceAnalytics.RESERVATION_HUB_VIEW_DETAILS
            )
        }

        verify(exactly = 1) {
            actions.sendEvent(
                    GuestExperienceNavEvents.NavigateToLegacyReservationDetails(tripId = tripId)
            )
        }
    }

    @Test
    fun `given onModifyOrCancelReservationLinkClicked() is clicked when tracking analytics and sending an event then track reservation view details click and navigate to legacy reservation details`() {
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_NEW_RESERVATION_DETAILS)
        } returns false

        justRun {
            analytics.trackReservationHubLinkClick(
                    GuestExperienceAnalytics.RESERVATION_HUB_MODIFY_OR_CANCEL_RESERVATION
            )
        }
        every { dependencyProvider.guestExperienceAnalytics } returns analytics

        setupViewModel()

        viewModel.onModifyOrCancelReservationLinkClicked()
        verify(exactly = 1) {
            analytics.trackReservationHubLinkClick(
                    GuestExperienceAnalytics.RESERVATION_HUB_MODIFY_OR_CANCEL_RESERVATION
            )
        }

        verify(exactly = 1) {
            actions.sendEvent(
                    GuestExperienceNavEvents.NavigateToLegacyReservationDetails(tripId = tripId)
            )
        }
    }

    @Test
    fun `given onRequestUpgradeLinkClicked() is clicked when tracking analytics and nuaTripStatus is ELIGIBLE then navigate to nua request`() {
        every {
            dependencyProvider.sharedDataFlow
        } returns sharedDataFlow

        justRun {
            analytics.trackReservationHubLinkClick(
                    GuestExperienceAnalytics.RESERVATION_HUB_REQUEST_UPGRADE
            )
        }

        setupViewModel()

        viewModel.onRequestUpgradeLinkClicked()

        verify(exactly = 1) {
            analytics.trackReservationHubLinkClick(
                    GuestExperienceAnalytics.RESERVATION_HUB_REQUEST_UPGRADE
            )
        }
        verify(exactly = 1) {
            actions.sendEvent(
                    GuestExperienceNavEvents.NavigateToNUARequest(tripId = tripId)
            )
        }
    }

    @Test
    fun `given onTravelerCardClicked() clicked with a webUrl and then navigate to web`() {
        justRun {
            analytics.trackTravelersContentClick(
                    location = "location",
                    isCityDestination = true
            )
        }
        registerDefaultValue(
                PropertyMediaModel::class,
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = propertyCode
                )
        )
        registerDefaultValue(
                DEMModel::class,
                defaultData<DEMModel>().copy(
                        adobeTargetKey = TargetMbox.Trips.STAY_DETAILS_SHOPPING.mbox
                )
        )

        every { LocaleUtils.isEnglishLocale() } returns true

        every {
            dependencyProvider.sharedDataFlow
        } returns sharedDataFlow

        setupViewModel()

        viewModel.onTravelerCardClicked("webUrl")

        verify {
            actions.sendEvent(GuestExperienceNavEvents.NavigateToWeb("webUrl"))
        }
    }

    @Test
    fun `given onRequestMobileKeyLinkClicked() when method is called correct event and analytics are sent`() {
        setupViewModel()
        viewModel.onRequestMobileKeyLinkClicked()
        verify {
            analytics.trackReservationHubLinkClick(any())
        }
        verify {
            actions.onRequestMobileKeyClicked()
        }
    }

    @Test
    fun `given onMobileKeyLinkClicked() clicked with a webUrl and then navigate to mobile key`() {
        every { tripsRoomDetailsModel.mobileKeyStatus } returns MobileKeyStatus.KEY_READY
        setupViewModel()
        viewModel.onMobileKeyLinkClicked()
        verify {
            analytics.trackReservationHubLinkClick(
                    GuestExperienceAnalytics.RESERVATION_HUB_MOBILE_KEY
            )
        }
        verify {
            actions.sendEvent(
                    GuestExperienceNavEvents.NavigateToMobileKey(tripId = tripId, false)
            )
        }
    }

    @Test
    fun `given successful load of GuestExperienceSharedData, build reservationHubItem with guest night header`() {
        val guestNightLabel = "1 Guest 2 nights"
        mockkObject(TripUtils)
        every { tripsContentProvider.getGuestsAndNightsLabel(any(), any()) } returns guestNightLabel

        setupViewModel()

        val reservationHubItem =
                (currentState.reservationHubItem as GuestExperienceReservationHubItem)
        reservationHubItem.brandCode isEqualTo brandCode
        reservationHubItem.nightsGuestsInfo isEqualTo guestNightLabel
    }

    @Test
    fun `given the user's locale is english and traveler destination is returned, build a GuestExperienceTravelerCardItem`() {
        val webUrl = "linkUrl"
        val imageUrl = "imageUrl"
        every { LocaleUtils.isEnglishLocale() } returns true
        mockTravelerDestination(linkUrl = webUrl, imageUrl = imageUrl)

        setupViewModel()

        coVerify(exactly = 1) {
            travelerContentRepository.getTravelerDestination(
                    any(),
                    any(),
                    any(),
                    any()
            )
        }

        val travelerContentItem =
                (currentState.travelerContentItem as GuestExperienceTravelerCardItem)
        travelerContentItem.webUrl isEqualTo webUrl
        travelerContentItem.imageUrl isEqualTo imageUrl
    }

    @Test
    fun `given the users locale is not english do not load traveler content`() {
        every { LocaleUtils.isEnglishLocale() } returns false

        setupViewModel()

        coVerify(exactly = 0) {
            travelerContentRepository.getTravelerDestination(
                    any(),
                    any(),
                    any(),
                    any()
            )
        }
        currentState.travelerContentItem isEqualTo null
    }

    @Test
    fun `given coachmark is available for res hub, verify attach to res hub`() {
        every { tripsRepository.getResHubCoachMarkShownForUserKey() } returns false

        setupViewModel()

        val reservationHubItem =
                (currentState.reservationHubItem as? GuestExperienceReservationHubItem)
        reservationHubItem?.message isNotEqualTo null
    }

    @Test
    fun `given coachmark has already been shown, verify coach mark is not attached to res hub`() {
        every { tripsRepository.getResHubCoachMarkShownForUserKey() } returns true

        setupViewModel()

        val reservationHubItem =
                (currentState.reservationHubItem as? GuestExperienceReservationHubItem)
        reservationHubItem?.message isEqualTo null
    }

    @Test
    fun `given coachmark for reservation hub is shown ensure call to cache flag for shown`() {
        every { dependencyProvider.coachShownEvents } returns sharedFlowOf(
                defaultData<CoachMessage>().copy(
                        anchorId = R.id.guest_experience_res_hub_title_text_view
                )
        )

        setupViewModel()
        verify(exactly = 1) {
            tripsRepository.setResHubCoachMarkShownForUserKey()
        }
    }

    @Test
    fun `given shopping promotions are available from DEM then build promotion carousel`() {
        val headlineText = "DEM Shopping Content 1"
        val destinationUrl = "ShoppingDestURL.com"
        val imageUrl = "imageShoppingUrl.com"

        val headlineText2 = "DEM Content 2"
        val destinationUrl2 = "ShoppingDestURL2.com"
        val imageUrl2 = "imageShoppingUrl2.com"

        mockDemContent(
                listOf(
                        defaultData<DEMModel>().copy(
                                adobeTargetKey = TargetMbox.Trips.STAY_DETAILS_SHOPPING.mbox,
                                demContentList = mutableListOf(
                                        defaultData<DEMContent>().copy(
                                                headLineText = headlineText,
                                                destinationUrl = destinationUrl,
                                                imageUrl = imageUrl,
                                                adobeTargetKey = TargetMbox.Trips.STAY_DETAILS_SHOPPING.mbox
                                        ),
                                        defaultData<DEMContent>().copy(
                                                headLineText = headlineText2,
                                                destinationUrl = destinationUrl2,
                                                imageUrl = imageUrl2,
                                                adobeTargetKey = TargetMbox.Trips.STAY_DETAILS_SHOPPING.mbox
                                        )
                                )
                        )
                )
        )

        setupViewModel()

        val promotionsItems = currentState.promotionsItems
        promotionsItems.size isEqualTo 2

        val headerTile = promotionsItems[0] as HeaderTileItem
        headerTile.titleRes isEqualTo R.string.GUEST_EXPERIENCE_EXCLUSIVE_OFFERS_TITLE

        val carouselTile = promotionsItems[1] as CarouselBaseTileListItem
        carouselTile.carouselTileList?.size isEqualTo 2

        val cardOne = carouselTile.carouselTileList?.get(0) as StandardCardItem
        cardOne.headlineText isEqualTo headlineText
        cardOne.destinationUrl isEqualTo destinationUrl
        cardOne.imageUrl isEqualTo imageUrl

        val cardTwo = carouselTile.carouselTileList?.get(1) as StandardCardItem
        cardTwo.headlineText isEqualTo headlineText2
        cardTwo.destinationUrl isEqualTo destinationUrl2
        cardTwo.imageUrl isEqualTo imageUrl2
    }

    @Test
    fun `given promotions are available from DEM then build promotion carousel`() {
        val headlineText = "DEM Promo Content 1"
        val destinationUrl = "PromoDestURL.com"
        val imageUrl = "imagePromoUrl.com"

        val headlineText2 = "DEM Promo Content 2"
        val destinationUrl2 = "PromoDestURL2.com"
        val imageUrl2 = "imagePromoUrl2.com"

        mockDemContent(
                listOf(
                        defaultData<DEMModel>().copy(
                                adobeTargetKey = TargetMbox.Trips.STAY_DETAILS_SHOPPING.mbox,
                                demContentList = mutableListOf(
                                        defaultData<DEMContent>().copy(
                                                headLineText = headlineText,
                                                destinationUrl = destinationUrl,
                                                imageUrl = imageUrl,
                                                adobeTargetKey = TargetMbox.Trips.STAY_DETAILS_SHOPPING.mbox
                                        ),
                                        defaultData<DEMContent>().copy(
                                                headLineText = headlineText2,
                                                destinationUrl = destinationUrl2,
                                                imageUrl = imageUrl2,
                                                adobeTargetKey = TargetMbox.Trips.STAY_DETAILS_SHOPPING.mbox
                                        )
                                )
                        )
                )
        )
        setupViewModel()

        val promotionsItems = currentState.promotionsItems
        promotionsItems.size isEqualTo 2

        val headerTile = promotionsItems[0] as HeaderTileItem
        headerTile.titleRes isEqualTo R.string.GUEST_EXPERIENCE_EXCLUSIVE_OFFERS_TITLE

        val carouselTile = promotionsItems[1] as CarouselBaseTileListItem
        carouselTile.carouselTileList?.size isEqualTo 2

        val cardOne = carouselTile.carouselTileList?.get(0) as StandardCardItem
        cardOne.headlineText isEqualTo headlineText
        cardOne.destinationUrl isEqualTo destinationUrl
        cardOne.imageUrl isEqualTo imageUrl

        val cardTwo = carouselTile.carouselTileList?.get(1) as StandardCardItem
        cardTwo.headlineText isEqualTo headlineText2
        cardTwo.destinationUrl isEqualTo destinationUrl2
        cardTwo.imageUrl isEqualTo imageUrl2
    }

    @Test
    fun `given shopping and promotions are available from DEM then build both carousels`() {
        val headlineText = "DEM Shopping Content"

        mockDemContent(
                listOf(
                        defaultData<DEMModel>().copy(
                                adobeTargetKey = TargetMbox.Trips.STAY_DETAILS_SHOPPING.mbox,
                                demContentList = mutableListOf(
                                        defaultData<DEMContent>().copy(
                                                headLineText = headlineText,
                                                adobeTargetKey = TargetMbox.Trips.STAY_DETAILS_SHOPPING.mbox
                                        )
                                )
                        )
                )
        )

        setupViewModel()

        val promotionsItems = currentState.promotionsItems
        promotionsItems.size isEqualTo 2

        val headerTile = promotionsItems[0] as HeaderTileItem
        headerTile.titleRes isEqualTo R.string.GUEST_EXPERIENCE_EXCLUSIVE_OFFERS_TITLE

        val shoppingCarouselTile = promotionsItems[1] as CarouselBaseTileListItem
        shoppingCarouselTile.carouselTileList?.size isEqualTo 1

        val cardOne = shoppingCarouselTile.carouselTileList?.get(0) as StandardCardItem
        shoppingCarouselTile.carouselTileList?.size isEqualTo 1
        cardOne.headlineText isEqualTo headlineText
    }

    @Test
    fun `given the user clicks on a shopping tile, process the URL`() {
        val headlineText = "DEM Shopping Content"
        val destinationUrl = "goDestination.com"

        mockDemContent(
                listOf(
                        defaultData<DEMModel>().copy(
                                adobeTargetKey = TargetMbox.Trips.STAY_DETAILS_SHOPPING.mbox,
                                demContentList = mutableListOf(
                                        defaultData<DEMContent>().copy(
                                                headLineText = headlineText,
                                                destinationUrl = destinationUrl,
                                                adobeTargetKey = TargetMbox.Trips.STAY_DETAILS_SHOPPING.mbox
                                        )
                                )
                        )
                )
        )

        setupViewModel()

        val promoCarouselTile = currentState.promotionsItems[1] as CarouselBaseTileListItem
        val promoCard = promoCarouselTile.carouselTileList?.get(0) as StandardCardItem

        promoCarouselTile.carouselTileList?.size isEqualTo 1
        promoCard.headlineText isEqualTo headlineText

        val demTile = promoCard as BaseDEMTileItem
        demTile.onItemClicked()

        verify(exactly = 1) {
            actions.processUrl(destinationUrl, headlineText)
        }
    }

    @Test
    fun `given viewmodel is initiated then verify LoadUpgradeOptions event is fired if eligible for Room Upgrade`() {
        every { authManager.customerIdOrEmpty } returns "authed"
        every {
            TripUtils.isEligibleForRoomUpgrade(
                    any(), any(), any(), any(), any(), any(), any()
            )
        } returns true
        setupViewModel()
        coVerify(exactly = 1) {
            actions.sendEvent(
                    GuestExperienceEvents.LoadUpgradeOptionsWithViewScope
            )
        }
    }

    @Test
    fun `given viewmodel is initiated then verify LoadUpgradeOptions event is not executed if not eligible for Room Upgrade`() {
        every { authManager.customerIdOrEmpty } returns "authed"
        every {
            TripUtils.isEligibleForRoomUpgrade(
                    any(), any(), any(), any(), any(), any(), any()
            )
        } returns false
        setupViewModel()
        coVerify(exactly = 0) {
            actions.sendEvent(
                    GuestExperienceEvents.LoadUpgradeOptionsWithViewScope
            )
        }
    }

    @Test
    fun `given loadUpgradeOptions is called and room upgrade is available, show room upgrade list link in reservation hub`() =
            runTest {
                every { authManager.customerIdOrEmpty } returns "authed"
                every { roomUpgradeModelState.observeRoomUpgradeOptions() } returns flowOf(
                        LoadingState.Success(
                                defaultData<RoomUpgradeOptionsModel>().copy(
                                        tripId = "12345",
                                        listOf(defaultData<RoomUpgradeModel>())
                                )
                        )
                )
                coEvery {
                    roomUpgradeRepository.getRoomUpgradeOptionsForTrip(
                            tripId, true
                    )
                } returns roomUpgradeModelState
                setupViewModel()
                viewModel.loadUpgradeOptions()

                coVerify(exactly = 1) {
                    roomUpgradeRepository.getRoomUpgradeOptionsForTrip(tripId, true)
                }

                val resHub = currentState.reservationHubItem as GuestExperienceReservationHubItem
                resHub.isRoomUpgradeVisible.value isEqualTo true
            }

    @Test
    fun `given isStayCustomizable is true when building items then show customize your stay CTA`() {
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_ROLLAWAY_BED
            )
        } returns rollawayBed

        every { tripsContentProvider.mapNrpToBulletedString(any()) } returns rollawayBed

        val _sharedDataMutableFlow by lazy {
            registerDefaultDataForSharedData()
            MutableStateFlow(
                    defaultData<GuestExperienceSharedData>().copy(
                            trip = defaultData<Trip>(),
                            tripDetailsModel = defaultData<TripDetailsModel>().copy(
                                    roomDetails = tripsRoomDetailsModel,
                                    productDetails = listOf(
                                            defaultData<TripsProductDetailsModel>().copy(
                                                    rateSegment = defaultData<RateSegment>().copy(
                                                            planTypeCode = regularRateCode
                                                    )
                                            )
                                    ),
                                    isVistana = true,
                                    isModifiable = true,
                                    numberOfRooms = 1,
                                    sourceOfRate = ProductRateSource.ACRS,
                                    nonRoomProductsAvailable = listOf(
                                            nonRoomProduct
                                    ),
                                    nonRoomProductsSelected = listOf(
                                            defaultData<NonRoomProduct>().copy(
                                                    inventoryTypeCode = "ROLLAWAY"
                                            )
                                    )
                            ),
                            propertyInfoModel = defaultData<PropertyInfoModel>(),
                            userRewardsModel = FakeModels.userRewardsModel(),
                            nuaTripStatusModel = defaultData<NUATripStatusModel>()
                    )
            )
        }

        every {
            dependencyProvider.sharedDataFlow
        } returns _sharedDataMutableFlow.asStateFlow()

        setupViewModel()

        val resHub = currentState.reservationHubItem as GuestExperienceReservationHubItem
        resHub.isCustomizeYourStayVisible isEqualTo true
        resHub.nonRoomProducts isEqualTo rollawayBed
    }

    @Test
    fun `given NUA is ELIGIBLE when trip is a WMP reservation then request upgrade is not visible`() {
        val _sharedDataMutableFlow by lazy {
            registerDefaultDataForSharedData()
            MutableStateFlow(
                    defaultData<GuestExperienceSharedData>().copy(
                            trip = defaultData<Trip>(),
                            tripDetailsModel = defaultData<TripDetailsModel>().copy(
                                    roomDetails = tripsRoomDetailsModel,
                                    creatorId = "WWWDS"
                            ),
                            propertyInfoModel = defaultData<PropertyInfoModel>(),
                            userRewardsModel = FakeModels.userRewardsModel(),
                            nuaTripStatusModel = defaultData<NUATripStatusModel>().copy(
                                    status = NUATripStatus.ELIGIBLE,
                                    hideNUAStatus = false
                            )
                    )
            )
        }

        every {
            dependencyProvider.sharedDataFlow
        } returns _sharedDataMutableFlow.asStateFlow()

        setupViewModel()

        val resHub = currentState.reservationHubItem as GuestExperienceReservationHubItem
        resHub.isRequestUpgradeVisible.isFalse()
    }

    private fun registerDefaultDataForSharedData() {
        registerDefaultValue(
                Status::class,
                Status.BOOKED
        )
        registerDefaultValue(
                HousekeepingSelection::class,
                HousekeepingSelection.NONE
        )
        registerDefaultValue(
                StayStatus::class,
                StayStatus.NONE
        )
        registerDefaultValue(
                NUATripStatus::class,
                NUATripStatus.ELIGIBLE
        )
        registerDefaultValue(
                Trip::class,
                defaultData<Trip>().copy(
                        confirmationNumber = tripId,
                        propertyCode = propertyCode
                )
        )
        registerDefaultValue(
                TripDetailsModel::class,
                defaultData<TripDetailsModel>().copy(
                        roomDetails = tripsRoomDetailsModel,
                        productDetails = listOf(
                                defaultData<TripsProductDetailsModel>().copy(
                                        rateSegment = defaultData<RateSegment>().copy(
                                                planTypeCode = regularRateCode
                                        )
                                )
                        ),
                        isVistana = true
                )
        )
        registerDefaultValue(
                PropertyInfoModel::class,
                defaultData<PropertyInfoModel>().copy(
                        propertyCode = propertyCode,
                        brandCode = brandCode,
                        countryCode = Locale.US.country,
                        currency = CurrencyType.USD.name
                )
        )
        registerDefaultValue(
                NUATripStatusModel::class,
                defaultData<NUATripStatusModel>().copy(
                        tripId = tripId
                )
        )
    }

    private fun mockDataForInit() {
        mockObjects()
        mockTripRoomDetails()
        mockDependencyProvider()
        mockFeatureFlags()
        mockDemContent()
        mockPropertyMedia()
        mockTravelerDestination()
        mockPropertyAmenities()
        mockPropertyPolicies()
    }

    private fun mockTripRoomDetails() {
        every { tripsRoomDetailsModel.roomName } returns "RoomName"
        every { tripsRoomDetailsModel.mobileKeyStatus } returns MobileKeyStatus.KEY_READY
        every { tripsRoomDetailsModel.roomType } returns "RoomType"
        every { tripsRoomDetailsModel.roomNumber } returns "106"
        every { tripsRoomDetailsModel.roomDirections } returns "Through the Front Entrance"
        every { tripsRoomDetailsModel.roomDescription } returns "ROOM_DESCRIPTION"
        every { tripsRoomDetailsModel.isRoomNumberHidden } returns true
        every { tripsRoomDetailsModel.getRoomNameAndDescription() } returns ""
    }

    private fun mockDependencyProvider() {
        every { dependencyProvider.contentResolver } returns contentResolver
        every { dependencyProvider.tripsContentProvider } returns tripsContentProvider
        every { dependencyProvider.demRepository } returns demContentRepository
        every { dependencyProvider.guestExperienceAnalytics } returns analytics
        every { dependencyProvider.featureFlagRepository } returns featureFlagRepository
        every { dependencyProvider.tripId } returns tripId
        every { dependencyProvider.propertyRepository } returns propertyRepository
        every { dependencyProvider.sharedDataFlow } returns sharedDataFlow
        every { dependencyProvider.authManager } returns authManager
        every { dependencyProvider.tripsRepository } returns tripsRepository
        every { dependencyProvider.roomUpgradeRepository } returns roomUpgradeRepository
        every { dependencyProvider.travelerContentRepository } returns travelerContentRepository
        every { dependencyProvider.configRepository } returns configRepository
        every { dependencyProvider.coBrandRepository } returns coBrandRepository
    }

    private fun mockFeatureFlags() {
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_NEW_RESERVATION_DETAILS)
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.EDIT_MOBILE_KEY_OPT_IN)
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_TRIPS_ROOM_UPGRADE_FEATURE)
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_TRIPS_CUSTOMIZE_YOUR_STAY)
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.ROOM_RATE_NON_ROOM_PRODUCTS)
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED, FLAG_RECIPE_A
            )
        } returns false
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_BOOKING_FEATURE)
        } returns true
    }

    private fun mockDemContent(demModelList: List<DEMModel> = emptyList()) {
        coEvery {
            demContentRepository.fetchDynamicContent(
                    demList = any(),
                    cachePolicy = any(),
                    targetExpPolicy = any()
            )
        } returns flowOf(
                LoadingState.Success(ArrayList<DEMModel>(demModelList))
        )
    }

    private fun mockTravelerDestination(linkUrl: String = "", imageUrl: String = "") {
        registerDefaultValue(
                DestinationType::class,
                DestinationType.CITY
        )
        registerDefaultValue(
                TravelerDestinationModel::class,
                defaultData<TravelerDestinationModel>()
        )

        coEvery {
            travelerContentRepository.getTravelerDestination(
                    latitude = any(),
                    longitude = any(),
                    regionCode = any(),
                    countryCode = any()
            ).value()
        } returns defaultData<TravelerDestinationModel>().copy(
                imageUrl = imageUrl,
                linkUrl = linkUrl
        )
    }

    private fun mockPropertyMedia() {
        every {
            propertyRepository.getMedia(propertyCode = propertyCode)
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = propertyCode,
                        mediaMap = mapOf(
                                Pair(
                                        PropertyMediaType.RECREATION_FITNESS,
                                        defaultData<PropertyFeatureImagesModel>().copy(
                                                imageModel = listOf(
                                                        defaultData<ImageModel>().copy(
                                                                roomTypeIds = listOf("roomId"),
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
                                                                roomTypeIds = listOf("roomId"),
                                                                imageUrl = "testImageGolf"
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
    }

    private fun mockPropertyPolicies() {
        every { propertyRepository.getPolicyInformation(propertyCode) } returns mockModelStateSuccess(
                defaultData<PropertyPoliciesModel>().copy(
                        petsAllowed = true
                )
        )
    }

    private fun mockPropertyAmenities() {
        every {
            propertyRepository.getAmenitiesInformation(
                    propertyCode
            )
        } returns mockModelStateSuccess(
                listOf(
                        defaultData<PropertyAmenitiesModel>().copy(
                                description = rollawayBed
                        )
                )
        )
    }

    private fun mockObjects() {
        mockkObject(MainApplication)
        every { MainApplication.instance } returns mainApplication
        mockkObject(LocaleUtils)
        mockkObject(LocaleManager)

        mockkObject(CrashReporter)
        every { CrashReporter.startTrace(any(), any()) } just runs
        every { CrashReporter.stopTrace(any(), any(), any()) } just runs
        every { CrashReporter.startTransactionTimerProperty(any(), any(), any(), any()) } just runs
        every { CrashReporter.endTransactionTimerProperty(any(), any(), any()) } just runs

        mockkObject(GuestExperienceUtils.MobileKey)
        every {
            GuestExperienceUtils.MobileKey.shouldAllowInStayMKRequest(
                    any(), any()
            )
        } returns true

        mockkObject(TripUtils)
        every { tripsContentProvider.getGuestsAndNightsLabel(any(), any()) } returns ""
    }

    private fun <T> sharedFlowOf(vararg elements: T): SharedFlow<T> {
        val sharedFlow = MutableSharedFlow<T>(replay = elements.size)
        elements.forEach { sharedFlow.tryEmit(it) }
        return sharedFlow
    }
}

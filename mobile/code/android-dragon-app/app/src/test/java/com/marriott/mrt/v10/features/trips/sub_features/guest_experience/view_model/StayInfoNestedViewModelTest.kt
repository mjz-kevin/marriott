package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model

import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.titleCase
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseNestedViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.MobileDiningData
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsRoomDetailsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlist
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.repositories.wishlist.observeUserWishlist
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.adapter_model.RoomNumberToggleItem
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.analytics.GuestExperienceAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.analytics.GuestExperienceWishlistAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceCategory
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceSharedData
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.GuestExperienceQuickActions
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.GuestExperienceStayInfoActions
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.GuestExperienceStayInfoNestedViewModel
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.GuestExperienceStayInfoState
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.adapter_model.GuestExperienceHeaderHighlightItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.adapter_model.GuestExperienceQuickActionsListItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.adapter_model.PrimaryActionType
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.util.Calendar
import java.util.Date

class StayInfoNestedViewModelTest :
    MarriottBaseNestedViewModelTest<GuestExperienceStayInfoState, GuestExperienceStayInfoNestedViewModel>() {

    private val dependencyProvider: GuestExperienceDependencyProvider = mockk(relaxed = true)
    private val actions: GuestExperienceStayInfoActions = mockk(relaxed = true)
    private val guestExperienceAnalytics: GuestExperienceAnalytics = mockk(relaxed = true)
    private val wishlistAnalytics: GuestExperienceWishlistAnalytics = mockk(relaxed = true)
    private val wishlistRepository: WishlistRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val tripsContentProvider: TripsContentProvider = mockk(relaxed = true)
    private val demContentRepository: DEMContentRepository = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val mrtDateResolver: MRTDateResolver = mockk(relaxed = true)
    private val userInfoModelState: MRTCustomerModelState<UserInfoModel> = mockk(relaxed = true)
    private val tripsRoomDetailsModel: TripsRoomDetailsModel = mockk(relaxed = true)

    private val tripId = "999999999"
    private val propertyCode = "PCODE"
    private val startDate = "2024-01-02"
    private val endDate = "2024-01-09"
    private val brandCode = "JW"

    private val _sharedDataMutableFlow by lazy {
        registerDefaultDataForSharedData()

        MutableStateFlow(
                GuestExperienceSharedData(
                        trip = defaultData<Trip>().copy(
                                propertyCode = propertyCode
                        ),
                        tripDetailsModel = defaultData<TripDetailsModel>(),
                        propertyInfoModel = defaultData<PropertyInfoModel>(),
                        userRewardsModel = FakeModels.userRewardsModel(
                                currentLevelCode = "currentLevelCode"
                        ),
                        nuaTripStatusModel = defaultData<NUATripStatusModel>()

                )
        )
    }

    private val sharedDataFlow = _sharedDataMutableFlow.asStateFlow()

    override fun viewModelProvider(): GuestExperienceStayInfoNestedViewModel {
        every {
            actions.nestedScope
        } returns testScope

        return GuestExperienceStayInfoNestedViewModel(
                dependencyProvider = dependencyProvider,
                actions = actions
        )
    }

    @Before
    fun setUp() {
        super.setup()
        clearAllMocks()
        unmockkAll()
        mockkObject(MainApplication)
        every { MainApplication.instance } returns mainApplication
        registerDefaultValue(
                HousekeepingSelection::class,
                HousekeepingSelection.NONE
        )
        mockDataForInit()
    }

    @After
    override fun tearDown() {
        clearAllMocks()
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given viewModel is initialized when building initial state then initial state is built correctly`() {
        setupViewModel()
        val guestExperienceStayInfoState = viewModel.buildInitialState()

        guestExperienceStayInfoState.headerHighlightItem isEqualTo SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_guest_experience_header_highlight_skeleton_10,
                sectionMatcher = GuestExperienceCategory.STAY_INFO.ordinal,
                itemId = GuestExperienceHeaderHighlightItem.ITEM_ID
        )

        guestExperienceStayInfoState.brandContentItem isEqualTo null
        guestExperienceStayInfoState.roomNumberToggleItem isEqualTo SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_guest_experience_room_number_toggle_skeleton_10,
                sectionMatcher = GuestExperienceCategory.STAY_INFO.ordinal
        )
        guestExperienceStayInfoState.quickActionListItem isEqualTo SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_guest_experience_quick_actions_skeleton_10,
                sectionMatcher = GuestExperienceCategory.STAY_INFO.ordinal,
                itemId = GuestExperienceQuickActionsListItem.ITEM_ID
        )
    }

    @Test
    fun `given GuestExperienceSharedData has no nulls of headerHighlightItem when observing shared data then build headerHighlightItem for Time to check in string`() {
        registerDefaultValueForHeaderHighlight(
                status = Status.CHECK_IN_ELIGIBLE,
                stayStatus = StayStatus.NONE
        )

        setupViewModel()

        val headerHighlightItem =
                (currentState.headerHighlightItem as GuestExperienceHeaderHighlightItem)
        headerHighlightItem.title isEqualTo contentResolver.getString(
                R.string.GUEST_EXPERIENCE_HIGHLIGHT_CHECK_IN_ELIGIBLE_TITLE
        )
    }

    @Test
    fun `given GuestExperienceSharedData has no nulls of headerHighlightItem when observing shared data then build headerHighlightItem for See you soon string`() {
        mockkObject(TripUtils)
        every { TripUtils.isInStayExcludingStartDate(any(), any(), any()) } returns false
        registerDefaultValueForHeaderHighlight(
                status = Status.CHECK_IN_MODIFIABLE,
                stayStatus = StayStatus.PHYSICAL_CHECKED_IN
        )
        setupViewModel()

        val headerHighlightItem =
                (currentState.headerHighlightItem as GuestExperienceHeaderHighlightItem)
        headerHighlightItem.title isEqualTo contentResolver.getString(
                R.string.GUEST_EXPERIENCE_HIGHLIGHT_CHECK_IN_MODIFIABLE_TITLE
        )
    }

    @Test
    fun `given GuestExperienceSharedData has no nulls of headerHighlightItem when observing shared data then build headerHighlightItem for We miss you already string`() {
        registerDefaultValueForHeaderHighlight(
                status = Status.CHECK_OUT_ELIGIBLE,
                stayStatus = StayStatus.PHYSICAL_CHECKED_OUT
        )
        setupViewModel()

        val headerHighlightItem =
                (currentState.headerHighlightItem as GuestExperienceHeaderHighlightItem)
        headerHighlightItem.title isEqualTo contentResolver.getString(
                R.string.GUEST_EXPERIENCE_HIGHLIGHT_CHECK_OUT_TITLE
        )
    }

    @Test
    fun `given GuestExperienceSharedData has no nulls of headerHighlightItem when observing shared data then build headerHighlightItem for Enjoy your stay string`() {
        mockkObject(TripUtils)
        every { TripUtils.isInStayExcludingStartDate(any(), any(), any()) } returns true
        registerDefaultValueForHeaderHighlight(
                status = Status.CHECK_IN_MODIFIABLE,
                stayStatus = StayStatus.NONE
        )
        setupViewModel()

        val headerHighlightItem =
                (currentState.headerHighlightItem as GuestExperienceHeaderHighlightItem)
        headerHighlightItem.title isEqualTo contentResolver.getString(
                R.string.GUEST_EXPERIENCE_HIGHLIGHT_IN_STAY_TITLE
        )
    }

    @Test
    fun `given GuestExperienceSharedData has no nulls of datesAndCtaItem when observing shared data then build datesAndCtaItem`() {
        val startDate = Date()

        every { mrtDateResolver.genericDateParse(any<String>()) } returns startDate
        every {
            mrtDateResolver.genericTimeParse(any())?.toCalendar()?.get(Calendar.HOUR_OF_DAY)
        } returns 2
        every {
            mrtDateResolver.dateFormatter(
                    date = "2024-01-02", displayToday = false
            )
        } returns "Mon, Jun 5"
        registerDefaultValueForHeaderHighlight(
                status = Status.CHECK_IN_ELIGIBLE,
                stayStatus = StayStatus.NONE
        )
        setupViewModel()

        val headerHighlightItem = currentState.datesAndCtaItem
        headerHighlightItem isNotEqualTo null
    }

    @Test
    fun `given GuestExperienceSharedData has no nulls of brandContentItem when observing shared data then build brandContentItem`() {
        setupViewModel()

        val brandContentItem = currentState.brandContentItem
        brandContentItem isNotEqualTo null
    }

    @Test
    fun `given the reservation has a room number and is mobile key enabled and physically checked in then build roomNumberToggleItem`() {
        _sharedDataMutableFlow.value = sharedDataFlow.value.copy(
                tripDetailsModel = defaultData<TripDetailsModel>().copy(
                        mobileKeySupported = true,
                        stayStatus = StayStatus.PHYSICAL_CHECKED_IN
                )
        )

        setupViewModel()
        verifyValidRoomNumberTile()
    }

    @Test
    fun `given the reservation has a room number and is mobile key enabled and key ready then build roomNumberToggleItem`() {
        _sharedDataMutableFlow.value = sharedDataFlow.value.copy(
                tripDetailsModel = defaultData<TripDetailsModel>().copy(
                        mobileKeySupported = true
                )
        )
        every { tripsRoomDetailsModel.mobileKeyStatus } returns MobileKeyStatus.KEY_READY

        setupViewModel()
        verifyValidRoomNumberTile()
    }

    @Test
    fun `given the reservation is NOT a mobile key enabled then hide the roomNumberToggleItem`() {
        _sharedDataMutableFlow.value = sharedDataFlow.value.copy(
                tripDetailsModel = defaultData<TripDetailsModel>().copy(
                        mobileKeySupported = false
                )
        )
        every { tripsRoomDetailsModel.mobileKeyStatus } returns MobileKeyStatus.KEY_READY

        setupViewModel()
        currentState.roomNumberToggleItem isEqualTo null
    }

    @Test
    fun `given the reservation is pre-arrival and room number is available then hide the roomNumberToggleItem`() {
        _sharedDataMutableFlow.value = sharedDataFlow.value.copy(
                tripDetailsModel = defaultData<TripDetailsModel>().copy(
                        mobileKeySupported = true,
                        stayStatus = StayStatus.NONE
                )
        )

        setupViewModel()
        currentState.roomNumberToggleItem isEqualTo null
    }

    @Test
    fun `given GuestExperienceSharedData has null of roomNumberToggleItem when observing shared data then build roomNumberToggleItem`() {
        every { tripsRoomDetailsModel.roomNumber } returns ""
        setupViewModel()

        val roomNumberToggleItem = currentState.roomNumberToggleItem
        roomNumberToggleItem isEqualTo null
    }

    @Test
    fun `given GuestExperienceSharedData has no nulls of quickActionListItem when observing shared data then build quickActionListItem`() {
        registerDefaultValueForHeaderHighlight(
                status = Status.CHECK_IN_ELIGIBLE,
                stayStatus = StayStatus.NONE
        )
        setupViewModel()

        val quickActionListItem = currentState.quickActionListItem
        quickActionListItem isNotEqualTo null
    }

    @Test
    fun `given onPrimaryCTAClicked() is clicked when tracking analytics and PrimaryActionType is CHECK_IN or EDIT_CHECK_IN then navigate to check in`() {
        setupViewModel()

        viewModel.onPrimaryCTAClicked(PrimaryActionType.CHECK_IN)

        verify {
            guestExperienceAnalytics.trackGuestExperienceAction(
                    GuestExperienceAnalytics.GuestExperienceActions.CHECK_IN_CTA
            )
        }

        verify {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToCheckIn(
                            tripId = tripId,
                            pageName = guestExperienceAnalytics.pageName(),
                            isRedesignEnabled = true
                    )
            )
        }

    }

    @Test
    fun `given onPrimaryCTAClicked() is clicked when tracking analytics and PrimaryActionType is EDIT_CHECK_IN then navigate to check in`() {
        setupViewModel()

        viewModel.onPrimaryCTAClicked(PrimaryActionType.EDIT_CHECK_IN)

        verify {
            guestExperienceAnalytics.trackGuestExperienceAction(
                    GuestExperienceAnalytics.GuestExperienceActions.EDIT_CHECK_IN_CTA
            )
        }

        verify {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToCheckIn(
                            tripId = tripId,
                            pageName = guestExperienceAnalytics.pageName(),
                            isRedesignEnabled = true
                    )
            )
        }

    }

    @Test
    fun `given onPrimaryCTAClicked() is clicked when tracking analytics and PrimaryActionType is CHECK_OUT then navigate to check out`() {
        setupViewModel()

        viewModel.onPrimaryCTAClicked(PrimaryActionType.CHECK_OUT)

        verify {
            guestExperienceAnalytics.trackGuestExperienceAction(
                    GuestExperienceAnalytics.GuestExperienceActions.CHECK_OUT_CTA
            )
        }

        verify {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToCheckOut(
                            tripId = tripId
                    )
            )
        }

    }

    @Test
    fun `given onRoomNumberToggle() is clicked when isRoomNumberHidden is false then tracking analytics`() {
        coEvery {
            tripsRepository.updateRoomNumberHidden(any(), any())
        } returns flowOf(
                defaultData<TripDetailsModel>().copy(
                        roomDetails = defaultData<TripsRoomDetailsModel>().copy(
                                isRoomNumberHidden = false
                        )
                )
        )

        setupViewModel()

        viewModel.onRoomNumberToggle(true)

        verify {
            guestExperienceAnalytics.trackRoomNumberToggle(false)
        }

    }

    @Test
    fun `given onQuickActionClicked() is clicked when GuestExperienceQuickActions is CALL then validate the action`() {
        setupViewModel()

        viewModel.onQuickActionClicked(GuestExperienceQuickActions.CALL)

        verify {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToDialer(
                            phoneNumber = "123456"
                    )
            )
        }
    }

    @Test
    fun `given onQuickActionClicked() is clicked when tracking analytics and GuestExperienceQuickActions is ADD_TO_WISHLIST then validate the action Complete`() {
        every { wishlistRepository.getDefaultWishListId() } returns "wishListId"
        every { wishlistRepository.userWishlist.observeUserWishlist() } returns
                flowOf(
                        LoadingState.Success(
                                defaultData<UserWishlistModel>().copy(
                                        wishlistList = listOf(
                                                defaultData<UserWishlist>().copy(
                                                        wishlistId = "wishListId",
                                                        name = "nameWishList"
                                                )
                                        )
                                )
                        )
                )

        setupViewModel()

        viewModel.onQuickActionClicked(GuestExperienceQuickActions.ADD_TO_WISHLIST)

        verify {
            actions.sendEvent(
                    GuestExperienceEvents.DisplayWishlistConfirmationMessage(
                            defaultWishList = "nameWishList",
                            propertyId = propertyCode
                    )
            )
        }
    }

    @Test
    fun `given onQuickActionClicked() is clicked when tracking analytics and GuestExperienceQuickActions is ADD_TO_WISHLIST then validate the action LaunchBottomSheet`() {
        every { wishlistRepository.getDefaultWishListId() } returns ""
        every { wishlistRepository.userWishlist.observeUserWishlist() } returns
                flowOf(
                        LoadingState.Success(
                                defaultData<UserWishlistModel>().copy(
                                        wishlistList = listOf(
                                                defaultData<UserWishlist>().copy(
                                                        wishlistId = "wishListId",
                                                        name = "nameWishList"
                                                )
                                        )
                                )
                        )
                )

        setupViewModel()

        viewModel.onQuickActionClicked(GuestExperienceQuickActions.ADD_TO_WISHLIST)

        verify {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToCreateWishlist(
                            propertyCode = propertyCode
                    )
            )
        }
    }

    @Test
    fun `given onQuickActionClicked() is clicked when GuestExperienceQuickActions is GET_DIRECTIONS then validate the action`() {
        setupViewModel()

        viewModel.onQuickActionClicked(GuestExperienceQuickActions.GET_DIRECTIONS)

        verify {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToMap(
                            lat = 22.0,
                            long = 22.0,
                            name = "propertyName",
                            address = "addressLine1\naddressCity, addressCountryDescription",
                            countryCode = "countryCode"
                    )
            )
        }
    }

    @Test
    fun `given onQuickActionClicked() is clicked when GuestExperienceQuickActions is ADD_TO_CALENDAR then validate the action`() {
        val startDate = Date()

        every { mrtDateResolver.genericDateParse(any<String>()) } returns startDate

        setupViewModel()

        viewModel.onQuickActionClicked(GuestExperienceQuickActions.ADD_TO_CALENDAR)

        verify {
            actions.sendEvent(
                    GuestExperienceEvents.AddToCalendar(
                            title = "",
                            location = "addressLine1\naddressCity, addressCountryDescription",
                            startMillis = startDate.time,
                            endMillis = startDate.time
                    )
            )
        }
    }

    @Test
    fun `given onQuickActionClicked() is clicked when GuestExperienceQuickActions is MESSAGE then validate the action`() {
        setupViewModel()

        viewModel.onQuickActionClicked(GuestExperienceQuickActions.MESSAGE)

        verify {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToChatMessage(
                            tripId = tripId
                    )
            )
        }
    }

    @Test
    fun `given onQuickActionClicked() is clicked when GuestExperienceQuickActions is ORDER_FOOD then validate the dining token is empty`() {
        mockMobileDining()
        setupViewModel()

        viewModel.onQuickActionClicked(GuestExperienceQuickActions.ORDER_FOOD)

        verify {
            actions.sendEvent(
                    GuestExperienceEvents.DisplayToast(message = "", isError = true)
            )
        }
    }

    @Test
    fun `given onQuickActionClicked() is clicked when GuestExperienceQuickActions is ORDER_FOOD then validate the dining token is not empty`() {
        mockMobileDining(url = "url", token = "token")
        setupViewModel()

        viewModel.onQuickActionClicked(GuestExperienceQuickActions.ORDER_FOOD)

        verify {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToMobileDining(
                            url = "url",
                            token = "token"
                    )
            )
        }
    }

    @Test
    fun `given onQuickActionClicked() is clicked when GuestExperienceQuickActions is TRACK_SHUTTLE then validate the action`() {
        setupViewModel()

        viewModel.onQuickActionClicked(GuestExperienceQuickActions.TRACK_SHUTTLE)

        verify {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToShuttleTracker(
                            url = "https://PCODE.ridemarriott.com/stopcarousel/default"
                    )
            )
        }
    }

    @Test
    fun `given onQuickActionClicked() is clicked when GuestExperienceQuickActions is REQUEST_SERVICES then validate the action`() {
        setupViewModel()

        viewModel.onQuickActionClicked(GuestExperienceQuickActions.REQUEST_SERVICES)

        verify {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToRequestServices(
                            tripId = tripId
                    )
            )
        }
    }

    @Test
    fun `given onQuickActionClicked() is clicked when GuestExperienceQuickActions is SHARE`() {
        setupViewModel()
        viewModel.onQuickActionClicked(GuestExperienceQuickActions.SHARE)

        verify(exactly = 1) {
            tripsContentProvider.buildShareReservationDetails(
                    any(),
                    any(),
                    any(),
                    any(),
                    any(),
                    any(),
                    any(),
            )
        }
    }

    @Test
    fun `given onQuickActionClicked() is clicked when GuestExperienceQuickActions is UNLOCK_DOOR then validate the action`() {
        setupViewModel()

        viewModel.onQuickActionClicked(GuestExperienceQuickActions.UNLOCK_DOOR)

        verify {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToMobileKey(
                            tripId = tripId,
                            shouldTriggerUnlock = true
                    )
            )
        }
    }

    @Test
    fun `given onQuickActionClicked() is clicked when GuestExperienceQuickActions is RESERVE_RIDE then validate the action`() {
        setupViewModel()

        viewModel.onQuickActionClicked(GuestExperienceQuickActions.RESERVE_RIDE)

        verify {
            actions.sendEvent(
                    GuestExperienceEvents.ShowRideShareBottomSheet(
                            latitude = "22.0",
                            longitude = "22.0",
                            address = "addressLine1"
                    )
            )
        }
    }

    @Test
    fun `given promotions are available when destinationUrl is not empty then validate the action and navigate to web`() {
        setupViewModel()

        val brandContentItem = currentState.brandContentItem
        val demTile = brandContentItem as BaseDEMTileItem
        demTile.onItemClicked()
        verify {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToWeb(
                            "destinationUrl",
                            "headlineText"
                    )
            )
        }
    }

    @Test
    fun `given promotions are available when destinationUrl is not empty then validate the destination url`() {
        setupViewModel()

        val brandContentItem = currentState.brandContentItem
        brandContentItem isNotEqualTo null

        brandContentItem?.headlineText isEqualTo "headlineText"
        brandContentItem?.destinationUrl isEqualTo "destinationUrl"
    }

    @Test
    fun `given GuestExperienceSharedData has nulls and brandContentItem then observing shared data then build brandContentItem`() {
        coEvery {
            demContentRepository.fetchDynamicContent(
                    targetKey = any(),
                    cachePolicy = any(),
                    targetExpPolicy = any()
            )
        } returns flowOf(
                LoadingState.Error()
        )

        setupViewModel()

        val brandContentItem = currentState.brandContentItem
        brandContentItem isEqualTo null

    }

    private fun mockDataForInit() {
        mockDependencyProvider()
        mockFeatureFlags()
        mockConfigRepo()
        mockDemContent()
        mockPolicyInformation()
        mockUserInfo()
        mockTripRoomDetails()
    }

    private fun mockTripRoomDetails() {
        every { tripsRoomDetailsModel.roomName } returns "RoomName"
        every { tripsRoomDetailsModel.roomNumber } returns "123"
        every { tripsRoomDetailsModel.isRoomNumberHidden } returns false
    }

    private fun mockDependencyProvider() {
        every { dependencyProvider.sharedDataFlow } returns sharedDataFlow
        every { dependencyProvider.tripId } returns tripId
        every { dependencyProvider.wishlistRepository } returns wishlistRepository
        every { dependencyProvider.demRepository } returns demContentRepository
        every { dependencyProvider.featureFlagRepository } returns featureFlagRepository
        every { dependencyProvider.guestExperienceAnalytics } returns guestExperienceAnalytics
        every { dependencyProvider.dateResolver } returns mrtDateResolver
        every { dependencyProvider.userRepository } returns userRepository
        every { dependencyProvider.propertyRepository } returns propertyRepository
        every { dependencyProvider.tripsRepository } returns tripsRepository
        every { dependencyProvider.guestExperienceAnalytics } returns guestExperienceAnalytics
        every { dependencyProvider.wishlistAnalytics } returns wishlistAnalytics
        every { dependencyProvider.contentResolver } returns contentResolver
        every { dependencyProvider.tripsContentProvider } returns tripsContentProvider
        every { dependencyProvider.configRepository } returns configRepository
    }

    private fun mockMobileDining(url: String = "", token: String = "") {
        coEvery {
            tripsRepository.getMobileDiningData(
                    sharedDataFlow.value.tripDetailsModel,
                    sharedDataFlow.value.userRewardsModel?.currentLevelCode.orEmpty(),
                    "id",
                    "lname",
                    sharedDataFlow.value.propertyInfoModel?.brandCode.orEmpty(),
                    sharedDataFlow.value.trip?.propertyCode.orEmpty(),
                    sharedDataFlow.value.trip
            )
        } returns LoadingState.Success(
                defaultData<MobileDiningData>().copy(
                        token = token,
                        url = url
                )
        )
    }

    private fun mockUserInfo() {
        every { userRepository.userInfo } returns userInfoModelState
        every { userInfoModelState.observeUser() } returns
                flowOf(
                        LoadingState.Success(
                                defaultData<UserInfoModel>().copy(
                                        customerId = "id",
                                        lastName = "lname"
                                )
                        )
                )
    }

    private fun mockPolicyInformation() {
        every {
            propertyRepository.getPolicyInformation(propertyCode).observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        PropertyPoliciesModel(
                                propertyCode = propertyCode
                        )
                )
        )
    }

    private fun mockConfigRepo() {
        every { configRepository.config() } returns flowOf(
                defaultData<ConfigModel>()
        )
    }

    private fun mockFeatureFlags() {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE
            )
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_UBER_RESERVE_ENABLED)
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_CHECK_IN_REFRESH_FEATURE
            )
        } returns true
    }

    private fun mockDemContent() {
        coEvery {
            demContentRepository.fetchDynamicContent(
                    targetKey = any(),
                    cachePolicy = any(),
                    targetExpPolicy = any()
            )
        } returns flowOf(
                LoadingState.Success(
                        ArrayList<DEMModel>(
                                listOf(
                                        defaultData<DEMModel>().copy(
                                                adobeTargetKey = TargetMbox.Trips.STAY_DETAILS_BRAND_CONTENT.mbox,
                                                demContentList = mutableListOf(
                                                        defaultData<DEMContent>().copy(
                                                                headLineText = "headlineText",
                                                                destinationUrl = "destinationUrl",
                                                                adobeTargetKey = TargetMbox.Trips.STAY_DETAILS_BRAND_CONTENT.mbox
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
    }

    private fun registerDefaultValueForHeaderHighlight(status: Status, stayStatus: StayStatus) {
        registerDefaultValue(
                PropertyInfoModel::class,
                defaultData<PropertyInfoModel>().copy(
                        propertyCode = propertyCode
                )
        )

        registerDefaultValue(
                Trip::class,
                defaultData<Trip>().copy(
                        startDate = startDate,
                        endDate = endDate
                )
        )

        registerDefaultValue(
                TripDetailsModel::class,
                defaultData<TripDetailsModel>().copy(
                        status = status,
                        stayStatus = stayStatus
                )
        )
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
                TripDetailsModel::class,
                defaultData<TripDetailsModel>().copy(
                        roomDetails = tripsRoomDetailsModel
                )
        )
        registerDefaultValue(
                PropertyInfoModel::class,
                defaultData<PropertyInfoModel>().copy(
                        propertyCode = propertyCode,
                        countryCode = "countryCode",
                        isMaxHotel = true,
                        addressStateProvince = "",
                        addressCountryDescription = "addressCountryDescription",
                        addressLine1 = "addressLine1",
                        addressCity = "addressCity",
                        latitude = 22.0,
                        longitude = 22.0,
                        propertyName = "propertyName",
                        brandCode = brandCode,
                        phones = listOf("123456")
                )
        )
    }

    private fun verifyValidRoomNumberTile() {
        val roomNumberToggleItem = (currentState.roomNumberToggleItem as RoomNumberToggleItem)
        roomNumberToggleItem isNotEqualTo null
        roomNumberToggleItem.roomNumber isEqualTo "123"
        roomNumberToggleItem.header isEqualTo "RoomName".titleCase()
        roomNumberToggleItem.isRoomNumberObscured isEqualTo false
    }
}

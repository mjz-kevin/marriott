package com.marriott.mrt.v10.features.trips.sub_features.home

import android.content.Context
import android.view.View
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.push.NotificationTypes.SharedMobileKeyIdRequiredNotification
import com.marriott.mrt.core.push.NotificationTypes.SharedMobileKeyReadyNotification
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKey
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeysModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlist
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.chat.ChatRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.folio.FolioRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.shared_key.SharedKeyRepository
import com.marriott.mrt.v10.core.repositories.trips.ReservationRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.repositories.wishlist.observeUserWishlist
import com.marriott.mrt.v10.core.util.ActionableSharingUtils
import com.marriott.mrt.v10.core.util.ActionableSharingUtils.sharePropertyDetailsWithTripInfo
import com.marriott.mrt.v10.core.util.URLUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableShareAnalytics
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripEvents
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripState
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsActions
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsPageName
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsViewModel
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsViewModel.Companion.CANCELED_TAB_POSITION
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsViewModel.Companion.CURRENT_TAB_POSITION
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsViewModel.Companion.PAST_TAB_POSITION
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model.CanceledTripsTabItem
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model.CurrentTripsTabItem
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model.PastTripsTabItem
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model.SharedMobileKeyAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.sonder_prearrival.TripsSonderAnalytics
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils
import com.marriott.mrt.v10.features.wishlist.create_wishlist.CreateWishlistAnalytics
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import com.marriott.mrt.v10.utils.mockModelStateError
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import java.util.Date
import java.util.UUID

class TripsViewModelTest : MarriottBaseViewModelTest<TripState, TripEvents, TripsViewModel>() {
    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val reservationRepository: ReservationRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val mobileKeyRepository: MobileKeyRepository = mockk(relaxed = true)
    private val sharedKeyRepository: SharedKeyRepository = mockk(relaxed = true)
    private val folioRepository: FolioRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val sharedKeyAnalytics: SharedMobileKeyAnalytics = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val wishlistRepository: WishlistRepository = mockk(relaxed = true)
    private val nuaRepository: NUARepository = mockk(relaxed = true)
    private val wishlistAnalytics: CreateWishlistAnalytics = mockk(relaxed = true)
    private val chatRepository: ChatRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val tripsAnalytics: TripsAnalytics = mockk(relaxed = true)
    private val sonderAnalytics: TripsSonderAnalytics = mockk(relaxed = true)
    private val tripsContentProvider: TripsContentProvider = mockk(relaxed = true)
    private val actionableShareAnalytics: ActionableShareAnalytics = mockk(relaxed = true)

    private val context: Context = mockk(relaxed = true)
    private val view = View(context)

    override fun viewModelProvider(): TripsViewModel = TripsViewModel(
            dateResolver = dateResolver,
            contentResolver = contentResolver,
            tripsRepository = tripsRepository,
            reservationRepository = reservationRepository,
            propertyRepository = propertyRepository,
            mobileKeyRepository = mobileKeyRepository,
            sharedKeyRepository = sharedKeyRepository,
            folioRepository = folioRepository,
            userRepository = userRepository,
            featureFlagRepository = featureFlagRepository,
            sharedKeyAnalytics = sharedKeyAnalytics,
            configRepository = configRepository,
            wishlistRepository = wishlistRepository,
            nuaRepository = nuaRepository,
            wishlistAnalytics = wishlistAnalytics,
            chatRepository = chatRepository,
            bookingRepository = bookingRepository,
            tripsAnalytics = tripsAnalytics,
            sonderAnalytics = sonderAnalytics,
            tripsContentProvider = tripsContentProvider,
            actionableShareAnalytics = actionableShareAnalytics
    )

    private val confirmationNumber = "confirmationNumber"
    private val propertyCode = "propertyCode"
    private val startDate = "startDate"
    private val endDate = "endDate"
    private val itemId = "itemId"
    private val wishListId = "wishListId"
    private val sharedKeyToken = "sharedKeyToken"
    private val brandCode = "brandCode"
    private val baseUrl = "baseUrl"
    private val linkDescription = "linkDescription"

    @Before
    fun setUp() {
        super.setup()
        clearAllMocks()
        unmockkAll()
        mockkStatic(MainApplication::class)
        MainApplication.instance = mainApplication
        mockkObject(ActionableSharingUtils)
        mockkObject(WishListUtils)
        mockkObject(URLUtils)
        registerDefaultValues()
        repositoryMocks()
        justRunMocks()
    }

    @After
    override fun tearDown() {
        clearAllMocks()
        unmockkAll()
        unmockkStatic(MainApplication::class)
        super.tearDown()
    }

    @Test
    fun `verify basic events`() {
        //when
        setupViewModel()
        viewModel.refreshActiveTrips()
        viewModel.onNavigateToChatConversations()

        //then
        verifyEvents(
                TripEvents.OnLoading,
                TripEvents.OnLoading,
                TripEvents.NavigateToChatConversation
        )
    }

    @Test
    fun `given viewModel is initialized when building initial state then initial state is built correctly`() {
        //given
        every {
            contentResolver.getString(
                    R.string.CHAT_WITH_US_TITLE
            )
        } returns "CHAT_WITH_US_TITLE"

        //when
        setupViewModel()
        viewModel.buildInitialState()

        //then
        currentState.tripsListItems.size isEqualTo 3
        currentState.chatContentDescription isEqualTo "CHAT_WITH_US_TITLE"
    }

    @Test
    fun `given methods run properly when calling onShareClickedPast then verify event`() {
        //given
        justRun {
            tripsAnalytics.trackTripsAction(
                    TripsPageName.PAST_TRIP,
                    TripsActions.SHARE_PAST
            )
        }

        //when
        setupViewModel()
        viewModel.onShareClickedPast(
                propertyCode = propertyCode,
                startDate = startDate,
                endDate = endDate
        )

        //then
        verify(exactly = 1) {
            tripsAnalytics.trackTripsAction(TripsPageName.PAST_TRIP, TripsActions.SHARE_PAST)
        }
    }

    @Test
    fun `given onSuccessCallback when calling onShareClickedCurrent then verify analytics`() {
        //when
        setupViewModel()
        viewModel.onShareClickedCurrent(
                confirmationNumber = confirmationNumber,
                propertyCode = propertyCode
        )

        //then
        verify(exactly = 1) {
            tripsAnalytics.trackTripsAction(TripsPageName.CURRENT_TRIP, TripsActions.SHARE_CURRENT)
        }
    }

    @Test
    fun `given onFailureCallback when calling onShareClickedCurrent then verify analytics and event`() {
        //given
        every {
            propertyRepository.getPropertyInformation(
                    propertyCode = propertyCode
            )
        } returns mockModelStateError()

        every {
            contentResolver.getString(
                    R.string.API_ERROR_API_IS_DOWN_MESSAGE
            )
        } returns "API_ERROR_API_IS_DOWN_MESSAGE"

        //when
        setupViewModel()
        viewModel.onShareClickedCurrent(
                confirmationNumber = confirmationNumber,
                propertyCode = propertyCode
        )

        //then
        verify(exactly = 1) {
            tripsAnalytics.trackTripsAction(TripsPageName.CURRENT_TRIP, TripsActions.SHARE_CURRENT)
        }

        verifyEvent(
                TripEvents.DisplayErrorMessage(
                        "API_ERROR_API_IS_DOWN_MESSAGE"
                )
        )
    }

    @Test
    fun `given WishListActionResult is LaunchBottomSheet when calling onSaveToWishlistClicked then verify analytics and events`() {
        //given
        setupWishlistData()
        every {
            WishListUtils.shouldLaunchCreateWishlist(
                    wishListId,
                    listOf(defaultUserWishlistModel()),
                    propertyCode
            )
        } returns true

        //when
        setupViewModel()
        viewModel.onSaveToWishlistClicked(propertyCode)

        //then
        verify(exactly = 1) {
            wishlistAnalytics.propertyHeartClicked()
        }

        verifyEvent(
                TripEvents.NavigateToCreateWishList(propertyCode = propertyCode)
        )
    }

    @Test
    fun `given WishListActionResult is Complete when calling onSaveToWishlistClicked then verify analytics and events`() {
        //given
        every {
            WishListUtils.shouldLaunchCreateWishlist(
                    wishListId,
                    listOf(defaultData<UserWishlist>()),
                    propertyCode
            )
        } returns false

        //when
        setupViewModel()
        viewModel.onSaveToWishlistClicked(propertyCode)

        //then
        verify(exactly = 1) {
            wishlistAnalytics.propertyHeartClicked()
        }

        verifyEvent(
                TripEvents.DisplayConfirmationMessage("name", propertyCode)
        )
    }

    @Test
    fun `given clearBooking runs when calling navigateToHotelDetails then verify event`() {
        //given
        coEvery { bookingRepository.clearBooking() } returns Unit

        //when
        setupViewModel()
        viewModel.navigateToHotelDetails(propertyCode)

        //then
        verifyEvent(TripEvents.NavigateToHotelDetails(propertyCode))
    }

    @Test
    fun `given there are RecipientSharedKeys when calling handleSharedMobileKeyNotification with SharedMobileKeyIdRequiredNotification then verify event`() {
        //when
        setupViewModel()
        viewModel.handleSharedMobileKeyNotification(
                sharedToken = sharedKeyToken,
                fid = SharedMobileKeyIdRequiredNotification.type,
                isFromPushNotification = true
        )

        //then
        verifyEvent(
                TripEvents.NavigateToActionDialog(
                        icon = R.drawable.ic_identification_10,
                        title = R.string.TRIPS_SHOW_YOUR_ID_TITLE,
                        subtitle = R.string.TRIPS_SHOW_YOUR_ID_SUBTITLE,
                        button = R.string.GOT_IT,
                        brandCode = brandCode
                )
        )
    }

    @Test
    fun `given there are RecipientSharedKeys when calling handleSharedMobileKeyNotification with SharedMobileKeyReadyNotification then verify event`() {
        //when
        setupViewModel()
        viewModel.handleSharedMobileKeyNotification(
                sharedToken = sharedKeyToken,
                fid = SharedMobileKeyReadyNotification.type,
                isFromPushNotification = true
        )

        //then
        verifyEvent(
                TripEvents.NavigateToActionDialog(
                        icon = R.drawable.ic_mobile_key_10,
                        title = R.string.TRIPS_MOBILE_KEY_READY_TITLE,
                        subtitle = R.string.TRIPS_MOBILE_KEY_READY_SUBTITLE,
                        button = R.string.TRIPS_VIEW_MOBILE_KEY_BUTTON_TITLE,
                        dialogId = confirmationNumber,
                        brandCode = brandCode
                )
        )
    }

    @Test
    fun `given position is CURRENT_TAB_POSITION when calling onPageSelected then verify analytics`() {
        //when
        setupViewModel()
        viewModel.onPageSelected(CURRENT_TAB_POSITION)

        //then
        verify(exactly = 1) {
            tripsAnalytics.trackTripsPageView(TripsPageName.CURRENT_TRIP)
        }
    }

    @Test
    fun `given position is PAST_TAB_POSITION when calling onPageSelected then verify analytics`() {
        //when
        setupViewModel()
        viewModel.onPageSelected(PAST_TAB_POSITION)

        //then
        verify(exactly = 1) {
            tripsAnalytics.trackTripsPageView(TripsPageName.PAST_TRIP)
        }
    }

    @Test
    fun `given position is CANCELED_TAB_POSITION when calling onPageSelected then verify analytics`() {
        //when
        setupViewModel()
        viewModel.onPageSelected(CANCELED_TAB_POSITION)

        //then
        verify(exactly = 1) {
            tripsAnalytics.trackTripsPageView(TripsPageName.CANCELLED_TRIP)
        }
    }

    @Test
    fun `given forceUpdate just runs when calling onRefresh then verify method call`() {
        //given
        justRun { userRepository.rewards.forceUpdate() }

        //when
        setupViewModel()
        viewModel.onRefresh()

        //then
        verify(exactly = 1) {
            userRepository.rewards.forceUpdate()
        }
    }

    @Test
    fun `given MRT_GUEST_EXPERIENCE is true when handlAction is called with a false positivePressed then verify event`() {
        //when
        setupViewModel()
        viewModel.handleAction(
                titleRes = R.string.TRIPS_MOBILE_KEY_READY_TITLE,
                positivePressed = true,
                dialogId = confirmationNumber
        )

        //then
        verifyEvent(
                TripEvents.NavigateToMobileKey(
                        confirmationNumber = confirmationNumber,
                        sharedKeyToken = "",
                        shouldTriggerUnlock = false
                )
        )
    }

    @Test
    fun `given buttonRes is REPORT_A_MISSING_STAY and isBrowserAuthRequired is true when calling handleMessage then verify analytics and event`() {
        //given
        every { URLUtils.isBrowserAuthRequired(baseUrl) } returns true

        //when
        setupViewModel()
        viewModel.handleMessage(
                buttonRes = R.string.REPORT_A_MISSING_STAY,
                buttonPressed = true
        )

        //then
        verify(exactly = 1) {
            tripsAnalytics.trackTripsAction(
                    TripsPageName.PAST_TRIP_MISSING_STAY,
                    TripsActions.FIND_MISSING_STAY
            )
        }

        verifyEvent(
                TripEvents.NavigateToWebView(baseUrl)
        )
    }

    @Test
    fun `given buttonRes is REPORT_A_MISSING_STAY and isBrowserAuthRequired is false when calling handleMessage then verify analytics and event`() {
        //given
        every { URLUtils.isBrowserAuthRequired(baseUrl) } returns false

        //when
        setupViewModel()
        viewModel.handleMessage(
                buttonRes = R.string.REPORT_A_MISSING_STAY,
                buttonPressed = true
        )

        //then
        verify(exactly = 1) {
            tripsAnalytics.trackTripsAction(
                    TripsPageName.PAST_TRIP_MISSING_STAY,
                    TripsActions.FIND_MISSING_STAY
            )
        }

        verifyEvent(
                TripEvents.NavigateToWebView(baseUrl)
        )
    }

    @Test
    fun `given buttonRes is RESERVATION_SEARCH_VIEW_CONTROLLER_TITLE when calling handleMessage then verify analytics and event`() {
        //when
        setupViewModel()
        viewModel.handleMessage(
                buttonRes = R.string.RESERVATION_SEARCH_VIEW_CONTROLLER_TITLE,
                buttonPressed = true
        )

        //then
        verifyEvent(
                TripEvents.NavigateToFindReservation
        )
    }

    @Test
    fun `given trackActionPopupMenu just runs when calling onCurrentTripsPopupMenuItemClickAnalytics then verify analytics`() {
        //given
        justRun {
            actionableShareAnalytics.trackActionPopupMenu(
                    TripsPageName.CURRENT_TRIP.key,
                    linkDescription = linkDescription
            )
        }

        //when
        setupViewModel()
        viewModel.onCurrentTripsPopupMenuItemClickAnalytics(linkDescription)

        //then
        verify(exactly = 1) {
            actionableShareAnalytics.trackActionPopupMenu(
                    TripsPageName.CURRENT_TRIP.key,
                    linkDescription = linkDescription
            )
        }
    }

    @Test
    fun `given observeUnreadMessages returns true and getString returns CHAT_ADA_NEW_MESSAGE when calling init then newChat is true and chatContentDescription is CHAT_ADA_NEW_MESSAGE `() {
        //given
        every {
            chatRepository.observeUnreadMessages()
        } returns flowOf(true)

        every {
            contentResolver.getString(
                    R.string.CHAT_ADA_NEW_MESSAGE
            )
        } returns "CHAT_ADA_NEW_MESSAGE"

        //when
        setupViewModel()

        //then
        currentState.newChat isEqualTo true
        currentState.chatContentDescription isEqualTo "CHAT_ADA_NEW_MESSAGE"
    }

    @Test
    fun `given observeUnreadMessages returns false and getString returns CHAT_WITH_US_TITLE when calling init then newChat is true and chatContentDescription is CHAT_WITH_US_TITLE`() {
        //given
        every {
            chatRepository.observeUnreadMessages()
        } returns flowOf(false)

        every {
            contentResolver.getString(
                    R.string.CHAT_WITH_US_TITLE
            )
        } returns "CHAT_WITH_US_TITLE"

        //when
        setupViewModel()

        //then
        currentState.newChat isEqualTo false
        currentState.chatContentDescription isEqualTo "CHAT_WITH_US_TITLE"
    }

    @Test
    fun `given on init when observeTripsTabEvents is called and tab is OnBookAgainClicked then verify event and repo call`() {
        //given
        setupViewModel()

        //when
        (currentState.tripsListItems[CANCELED_TAB_POSITION] as CanceledTripsTabItem).onBookAgainClicked(
                propertyCode
        )

        //then
        verifyEvent(TripEvents.NavigateToHotelDetails(propertyCode))
        coVerify(exactly = 1) {
            bookingRepository.clearBooking()
        }
    }

    @Test
    fun `given on init when observeTripsTabEvents is called and tab is CurrentTripsTabEvents with OnActiveTripMissingClicked event then verify event`() {
        //given
        setupViewModel()

        //when
        (currentState.tripsListItems[CURRENT_TAB_POSITION] as CurrentTripsTabItem).onMissingTripLinkClicked(
                1
        )

        //then
        verifyEvent(TripEvents.NavigateToFindReservation)
    }

    @Test
    fun `given on init when observeTripsTabEvents is called and tab is CurrentTripsTabEvents with onClickInfo event then verify event`() {
        //given
        setupViewModel()

        //when
        (currentState.tripsListItems[CURRENT_TAB_POSITION] as CurrentTripsTabItem).onClickInfo()

        //then
        verifyEvent(
                TripEvents.DisplayMessageModalWithButton(
                        titleRes = R.string.TRIPS_MISSING_A_TRIP_LABEL,
                        bodyRes = R.string.TRIPS_NOT_LISTED,
                        detailResList = listOf(
                                R.string.TRIPS_NOT_LISTED_NOT_SIGNED_IN,
                                R.string.TRIPS_NOT_LISTED_THIRD_PARTY_SITE
                        ),
                        buttonRes = R.string.RESERVATION_SEARCH_VIEW_CONTROLLER_TITLE
                )
        )
    }

    @Test
    fun `given on init when observeTripsTabEvents is called and tab is CurrentTripsTabEvents with OnSharedKeyHotelDetailsClicked event then verify event`() {
        //given
        setupViewModel()

        //when
        (currentState.tripsListItems[CURRENT_TAB_POSITION] as CurrentTripsTabItem).onSharedKeyHotelDetailsClicked(
                propertyCode
        )

        //then
        verifyEvent(
                TripEvents.NavigateToHotelDetails(propertyCode)
        )
    }

    @Test
    fun `given on init and MRT_GUEST_EXPERIENCE is true when observeTripsTabEvents is called and tab is CurrentTripsTabEvents with OnSharedKeyClicked event then verify event`() {
        //given
        setupViewModel()

        //when
        (currentState.tripsListItems[CURRENT_TAB_POSITION] as CurrentTripsTabItem).onSharedKeyClicked(
                confirmationNumber,
                sharedKeyToken
        )

        //then
        verifyEvent(
                TripEvents.NavigateToMobileKey(
                        confirmationNumber = confirmationNumber,
                        sharedKeyToken = sharedKeyToken,
                        shouldTriggerUnlock = false
                )
        )
    }

    @Test
    fun `given on init and MRT_GUEST_EXPERIENCE is false when observeTripsTabEvents is called and tab is CurrentTripsTabEvents with OnSharedKeyClicked event then verify event`() {
        setupViewModel()

        //when
        (currentState.tripsListItems[CURRENT_TAB_POSITION] as CurrentTripsTabItem).onSharedKeyClicked(
                confirmationNumber,
                sharedKeyToken
        )

        //then
        verifyEvent(
                TripEvents.NavigateToMobileKey(
                        confirmationNumber = confirmationNumber,
                        sharedKeyToken = sharedKeyToken
                )
        )
    }

    @Test
    fun `given on init when observeTripsTabEvents is called and tab is CurrentTripsTabEvents with OnSharedKeyShowIdInfoClicked event then verify event`() {
        //given
        setupViewModel()

        //when
        (currentState.tripsListItems[CURRENT_TAB_POSITION] as CurrentTripsTabItem).onSharedKeyShowIdInfoClicked(
                brandCode
        )

        //then
        verifyEvent(
                TripEvents.NavigateToActionDialog(
                        icon = R.drawable.ic_identification_10,
                        title = R.string.TRIPS_SHOW_YOUR_ID_TITLE,
                        subtitle = R.string.TRIPS_SHOW_YOUR_ID_SUBTITLE,
                        button = R.string.GOT_IT,
                        brandCode = brandCode
                )
        )
    }

    @Test
    fun `given on init when observeTripsTabEvents is called and tab is CurrentTripsTabEvents with OnClickTripAlerts event then verify analytics and event`() {
        //given
        setupViewModel()

        //when
        (currentState.tripsListItems[CURRENT_TAB_POSITION] as CurrentTripsTabItem).onTripAlertClicked(
                confirmationNumber
        )

        //then
        verify(exactly = 1) {
            tripsAnalytics.trackTripsAction(TripsPageName.CURRENT_TRIP, TripsActions.TRIP_UPDATES)
        }

        verifyEvent(
                TripEvents.NavigateToTripAlerts(confirmationNumber)
        )
    }

    @Test
    fun `given on init when observeTripsTabEvents is called and tab is CurrentTripsTabEvents with CheckInClicked event then verify event`() {
        //given
        setupViewModel()

        //when
        (currentState.tripsListItems[CURRENT_TAB_POSITION] as CurrentTripsTabItem).onCheckInClicked(
                confirmationNumber
        )

        //then
        verifyEvent(
                TripEvents.NavigateToCheckIn(
                        confirmationNumber,
                        TripsPageName.CURRENT_TRIP.key,
                        false,
                )
        )
    }

    @Test
    fun `given on init when observeTripsTabEvents is called and tab is CurrentTripsTabEvents with UnlockDoorClicked event then verify event`() {
        //given
        setupViewModel()

        //when
        (currentState.tripsListItems[CURRENT_TAB_POSITION] as CurrentTripsTabItem).onUnlockDoorClicked(
                confirmationNumber
        )

        //then
        verifyEvent(
                TripEvents.NavigateToMobileKey(
                        confirmationNumber = confirmationNumber,
                        sharedKeyToken = null,
                        shouldTriggerUnlock = true
                )
        )
    }

    @Test
    fun `given on init when observeTripsTabEvents is called and tab is CurrentTripsTabEvents with CurrentTripItemClicked event then verify event`() {
        //given
        setupViewModel()

        //when
        (currentState.tripsListItems[CURRENT_TAB_POSITION] as CurrentTripsTabItem).onCurrentTripItemClicked(
                confirmationNumber
        )

        //then
        verifyEvent(
                TripEvents.NavigateToGuestExperience(confirmationNumber, any())
        )
    }

    @Test
    fun `given on init when observeTripsTabEvents is called and tab is PastTripsTabEvents with OnClickMissingPastStayInfo event then verify analytics and event`() {
        //given
        setupViewModel()

        //when
        (currentState.tripsListItems[PAST_TAB_POSITION] as PastTripsTabItem).onClickInfo()

        //then
        verifyEvent(
                TripEvents.DisplayMessageModal(
                        titleRes = R.string.TRIPS_MISSING_A_PAST_STAY,
                        bodyRes = R.string.MISSING_TRIP_HAPPY_TO_HELP,
                        detailResList = listOf(
                                R.string.PAST_STAY_TWO_WEEK_APPEAR,
                                R.string.PAST_STAY_POINTS_EARNING_STAYS_TWELVE_MONTHS,
                                R.string.BOOKING_CONDITIONS_NOT_ELIGIBLE_FOR_POINTS
                        ),
                        buttonRes = R.string.REPORT_A_MISSING_STAY
                )
        )
    }

    @Test
    fun `given on init when observeTripsTabEvents is called and tab is PastTripsTabEvents with PropertyClicked event then verify repository call and event`() {
        //given
        setupViewModel()

        //when
        (currentState.tripsListItems[PAST_TAB_POSITION] as PastTripsTabItem).onPastTripImageClicked(
                propertyCode
        )

        //then
        coVerify(exactly = 1) {
            bookingRepository.clearBooking()
        }

        verifyEvent(
                TripEvents.NavigateToHotelDetails(propertyCode)
        )
    }

    private fun registerDefaultValues() {
        registerDefaultValue(
                BookingModel::class,
                defaultData<BookingModel>()
        )

        registerDefaultValue(
                PropertyInfoModel::class,
                defaultData<PropertyInfoModel>().copy(
                        propertyCode = propertyCode,
                        brandCode = brandCode
                )
        )

        registerDefaultValue(
                UserWishlist::class,
                defaultData<UserWishlist>().copy(
                        wishlistId = wishListId,
                        name = "name"
                )
        )

        registerDefaultValue(
                UserWishlistModel::class,
                defaultData<UserWishlistModel>().copy(
                        wishlistList = listOf(defaultData<UserWishlist>())
                )
        )

        registerDefaultValue(
                RecipientSharedKey::class,
                defaultData<RecipientSharedKey>().copy(
                        sharedKeyToken = sharedKeyToken,
                        itemId = itemId,
                        propertyCode = propertyCode,
                        startDate = startDate,
                        endDate = endDate,
                        tripId = confirmationNumber
                )
        )

        registerDefaultValue(
                RecipientSharedKeysModel::class,
                defaultData<RecipientSharedKeysModel>().copy(
                        sharedKeys = listOf(defaultData<RecipientSharedKey>())
                )
        )

        registerDefaultValue(
                ConfigModel::class,
                defaultData<ConfigModel>().copy(
                        baseUrl = baseUrl,
                        mobileNativeAppLinks = mapOf(
                                Pair(ConfigModelKeys.KEY_MISSING_PAST_STAY_URL, baseUrl)
                        )
                )
        )
    }

    @Suppress("LongMethod")
    private fun repositoryMocks() {
        coEvery {
            bookingRepository.createDeepLinkBookingModelWithProperty(
                    propertyCode
            )
        } returns LoadingState.Success(
                defaultData<BookingModel>()
        )

        every {
            propertyRepository.getPropertyInformation(
                    propertyCode = propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyInfoModel>()
        )

        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE
            )
        } returns false

        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_WISHLIST_FEATURE
            )
        } returns true

        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.CONTEXT_MENU_GLOBAL
            )
        } returns true

        every {
            tripsRepository.getTrips(
                    status = TripStatus.ACTIVE
            )
        } returns mockCustomerModelStateSuccess(
                FakeModels.tripsModel().copy(
                        status = TripStatus.ACTIVE,
                        trips = listOf(
                                FakeModels.tripModel().copy(
                                        confirmationNumber = confirmationNumber,
                                        propertyCode = propertyCode,
                                        startDate = startDate,
                                        endDate = endDate,
                                        itemId = itemId
                                )
                        )
                )
        )

        coEvery { wishlistRepository.userWishlist.observeUserWishlist() } returns flowOf(
                LoadingState.Success(
                        defaultData<UserWishlistModel>()
                )
        )

        every { wishlistRepository.getDefaultWishListId() } returns wishListId

        every { sharedKeyRepository.getRecipientSharedKeys() } returns mockModelStateSuccess(
                defaultData<RecipientSharedKeysModel>()
        )

        every { configRepository.config() } returns flowOf(defaultData<ConfigModel>())
    }

    private fun justRunMocks() {
        justRun {
            sharePropertyDetailsWithTripInfo(
                    propertyInfoModel = defaultData<PropertyInfoModel>(),
                    startDate = startDate,
                    endDate = endDate,
                    isBypassInterruptEnabled = false,
                    onSharingCallback = any(),
                    contentResolver = contentResolver,
                    dateResolver = dateResolver
            )
        }

        justRun {
            tripsAnalytics.trackTripsAction(TripsPageName.CURRENT_TRIP, TripsActions.SHARE_CURRENT)
        }

        justRun {
            tripsAnalytics.trackTripsAction(
                    TripsPageName.PAST_TRIP_MISSING_STAY,
                    TripsActions.FIND_MISSING_STAY
            )
        }

        justRun {
            tripsAnalytics.trackTripsAction(
                    TripsPageName.CURRENT_TRIP,
                    TripsActions.TRIP_UPDATES
            )
        }

        justRun {
            tripsAnalytics.trackTripsPageView(TripsPageName.PAST_TRIP_MISSING_STAY)
        }
    }

    private fun setupWishlistData() {
        every { wishlistRepository.getDefaultWishListId() } returns "1"
        val userWishlistModel = defaultData<UserWishlistModel>().copy(
                wishlistList = listOf(
                        defaultUserWishlistModel()
                )
        )
        every { wishlistRepository.userWishlist } returns mockCustomerModelStateSuccess(
                userWishlistModel
        )
    }

    private fun defaultUserWishlistModel() = UserWishlist(
            wishlistId = UUID.randomUUID().toString(),
            name = "wishlist",
            startDate = Date(0L),
            endDate = Date(0L),
            numRooms = 5,
            numGuests = 5,
            properties = listOf(propertyCode)
    )
}

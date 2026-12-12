package com.marriott.mrt.v10.features.booking.sub_features.home

import android.content.SharedPreferences
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.filter.FilterRepository
import com.marriott.mrt.v10.core.repositories.flexible_lineup.FlexibleLineupRepository
import com.marriott.mrt.v10.core.repositories.home_search_hub_coach.HomeSearchHubCoachRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.ratetype.RateTypeRepository
import com.marriott.mrt.v10.core.repositories.search.RecentBookingSearchRepository
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.MbopUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.common.location.LocationService
import com.marriott.mrt.v10.features.home.inapp_notice.HomeNoticeService
import com.marriott.mrt.v10.features.home.inapp_notice.HomeNoticeStatusRepository
import com.marriott.mrt.v10.features.home.tracker.HomeTracker
import com.marriott.mrt.v10.features.home.view_model.HomeAnalytics
import com.marriott.mrt.v10.features.home.view_model.HomeEvents
import com.marriott.mrt.v10.features.home.view_model.HomeUIState
import com.marriott.mrt.v10.features.home.view_model.HomeViewModel
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.utils.mockCustomerModelStateError
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class HomeViewModelTest : MarriottBaseViewModelTest<HomeUIState, HomeEvents, HomeViewModel>() {

    private val authManager: AuthManager = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val demRepository: DEMContentRepository = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val recentViewedRepository: RecentViewedRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val analytics: HomeAnalytics = mockk(relaxed = true)
    private val tracker: HomeTracker = mockk(relaxed = true)
    private val coBrandRepository: CoBrandRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val wishlistRepository: WishlistRepository = mockk(relaxed = true)
    private val mobileKeyRepository: MobileKeyRepository = mockk(relaxed = true)
    private val flexibleLineupRepository: FlexibleLineupRepository = mockk(relaxed = true)
    private val recentBookingSearchRepository: RecentBookingSearchRepository = mockk(relaxed = true)
    private val filterRepository: FilterRepository = mockk(relaxed = true)
    private val locationService: LocationService = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val tripsContentProvider: TripsContentProvider = mockk(relaxed = true)
    private val searchHubCoachRepository: HomeSearchHubCoachRepository = mockk(relaxed = true)
    private val rateTypeRepository: RateTypeRepository = mockk(relaxed = true)
    private val mbopUtils: MbopUtils = mockk(relaxed = true)
    private val noticeService: HomeNoticeService = mockk(relaxed = true)
    private val noticeStatusRepository: HomeNoticeStatusRepository = mockk(relaxed = true)
    private val loyaltySharedPrefs: SharedPreferences = mockk(relaxed = true)
    private val userPromotionsModel: UserPromotionsModel = mockk(relaxed = true)
    private val promotionId = "12345"
    private val promotionTitle = "promo title"
    private val propertyCode = "AAESI"
    private val testString = "testString"

    override fun viewModelProvider(): HomeViewModel = HomeViewModel(
            authManager = authManager,
            userRepository = userRepository,
            demRepository = demRepository,
            tripsRepository = tripsRepository,
            propertyRepository = propertyRepository,
            recentViewedRepository = recentViewedRepository,
            bookingRepository = bookingRepository,
            contentResolver = contentResolver,
            dateResolver = dateResolver,
            analytics = analytics,
            tracker = tracker,
            coBrandRepository = coBrandRepository,
            featureFlagRepository = featureFlagRepository,
            wishlistRepository = wishlistRepository,
            mobileKeyRepository = mobileKeyRepository,
            flexibleLineupRepository = flexibleLineupRepository,
            mbopUtils = mbopUtils,
            loyaltySharedPrefs = loyaltySharedPrefs,
            recentBookingSearchRepository = recentBookingSearchRepository,
            filterRepository = filterRepository,
            locationService = locationService,
            configRepository = configRepository,
            tripsContentProvider = tripsContentProvider,
            searchHubCoachRepository = searchHubCoachRepository,
            rateTypeRepository = rateTypeRepository,
            noticeService = noticeService,
            noticeStatusRepository = noticeStatusRepository,
    )

    @Test
    fun `initial state check`() {
        setupViewModel()

        currentState.loading isEqualTo  true
    }

    @Test
    fun `basic verify events`() {
        setupViewModel()
        featureFlagMocks()

        every { bookingRepository.booking() } returns flowOf(DataDefaults.defaultData<BookingModel>())

        every {
            userRepository.registerPromotion(promotionId)
        } returns flowOf(
                LoadingState.Success(userPromotionsModel)
        )

        viewModel.onLocationClick()
        viewModel.onDateSelectClick()
        viewModel.onPromotionDetailsButtonClick(promotionId)
        viewModel.onRegisterButtonClick(promotionId, promotionTitle)
        viewModel.onRecentlyViewedItemClicked(RecentViewedRepository.RecentlyViewedType.PROPERTY, propertyCode, null)

        verifyEvents(
                HomeEvents.NavigateToLocationInputScreen(
                        isMGPLocationSearchRedesignEnabled = false
                ),
                HomeEvents.NavigateToDialogCalendar,
                HomeEvents.NavigateToPromotionDetail(promotionId),
                HomeEvents.DisplayMessage(R.string.PROMOTIONS_REGISTRATION_SUCCESSFUL),
                HomeEvents.NavigateToHotelDetails(propertyCode),
        )

    }

    @Test
    fun `given user uses booking deeplink when the property deeplink is valid then navigate to calendar`() {
        runTest {
            val bookingModel = DataDefaults.defaultData<BookingModel>()

            coEvery {
                bookingRepository.createDeepLinkBookingModelWithProperty(propertyCode)
            } returns LoadingState.Success(bookingModel)

            setupViewModel()

            viewModel.onDateSelectClick()

            verifyEvent(
                    HomeEvents.NavigateToDialogCalendar
            )

        }

    }

    @Test
    fun `given user clicks category search item when there is an error fetching the offer then they are not navigated to offer`() {
        runTest {
            val lambdaCapture = slot<AreaModel.() -> AreaModel>()

            coEvery {
                bookingRepository.updateArea(any(), update = capture(lambdaCapture))
            } just Runs

            coEvery { bookingRepository.clearBooking() } returns Unit

            val mockedMS: MRTCustomerModelState<UserRewardsModel> = mockk()
            every { userRepository.rewards } returns mockedMS
            coEvery { mockedMS.observeUser() } returns flowOf(LoadingState.Error())
            every { authManager.customerIdOrEmpty } returns "user"

            setupViewModel()

            viewModel.onCategorySearchItemClick(testString, "url", "analytics")

            verify {
                analytics.trackCategorySearchClick(
                    buttonCtaText = testString,
                    analyticsLocation = "analytics",
                    parentHeroDEMTileItem = null
                )
            }

            coVerify {
                bookingRepository.clearBooking()
            }

            lambdaCapture.captured.invoke(
                    AreaModel()
            ).category?.categoryText isEqualTo testString
        }

    }

    @Test
    fun `given user registers a promotion when it is successful then they see confirmation message`() {
        every {
            userRepository.registerPromotion(promotionId)
        } returns flowOf(
                LoadingState.Success(userPromotionsModel)
        )

        setupViewModel()

        viewModel.onRegisterButtonClick(promotionId, testString)

        verifyEvent(
                HomeEvents.DisplayMessage(R.string.PROMOTIONS_REGISTRATION_SUCCESSFUL)
        )

    }

    @Test
    fun `given user registers a promotion when there is an API error then they see error message`() {
        every {
            userRepository.registerPromotion(promotionId)
        } returns flowOf(
                LoadingState.Error()
        )

        setupViewModel()

        viewModel.onRegisterButtonClick(promotionId, testString)

        verifyEvent(
                HomeEvents.DisplayErrorMessage("")
        )

    }

    @Test
    fun `validate handleDeeplink method when both parameters are null`() {
        //Given
        setupViewModel()
        //when
        viewModel.handleDeeplink(null, null)
        //Then
        verify(exactly = 0) {
            viewModel.sendEvent(HomeEvents.NavigateToWeb("", ""))
        }
    }

    @Test
    fun `validate handleDeeplink method when both parameters are empty`() {
        //Given
        setupViewModel()
        //when
        viewModel.handleDeeplink("", "")
        //Then
        verify(exactly = 0) {
            viewModel.sendEvent(HomeEvents.NavigateToWeb("", ""))
        }
    }

    @Test
    fun `validate handleDeeplink method when both parameters with valid data`() {
        //Given
        setupViewModel()
        //when
        val url = "https://www.marriott.com"
        val title = "Marriott Test"
        viewModel.handleDeeplink(url, title)
        //Then
        verify {
            viewModel.sendEvent(HomeEvents.NavigateToWeb(url, title))
        }
    }

    override fun setupViewModel() {
        every { authManager.customerIdOrEmpty } returns "authenticated"
        every { userRepository.rewards } returns mockCustomerModelStateError()
        every {
            noticeService.fetchNoticeContent(any(), any())
        } returns flowOf(LoadingState.Error())
        super.setupViewModel()
    }

    private fun featureFlagMocks(
            locationInput: Boolean = false,
            flexibleLineup: Boolean = false,
            wishList: Boolean = false
    ) {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN
            )
        } returns locationInput
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.FLEXIBLE_LINEUP_FEATURE
            )
        } returns flexibleLineup
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_WISHLIST_FEATURE
            )
        } returns wishList
    }

}

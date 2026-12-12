package com.marriott.mrt.v10.features.booking.sub_features.offer_details

import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.offers.OfferRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.sub_features.offer_details.view_model.OfferDetailsAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.offer_details.view_model.OfferDetailsEvents
import com.marriott.mrt.v10.features.booking.sub_features.offer_details.view_model.OfferDetailsState
import com.marriott.mrt.v10.features.booking.sub_features.offer_details.view_model.OfferDetailsViewModel
import com.marriott.mrt.v10.utils.FakeModels
import com.marriott.mrt.v10.utils.mockModelStateError
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class OfferDetailsViewModelTest :
        MarriottBaseViewModelTest<OfferDetailsState, OfferDetailsEvents, OfferDetailsViewModel>() {

    private val authManager: AuthManager = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val offerRepository: OfferRepository = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private var analytics: OfferDetailsAnalytics = mockk(relaxed = true)
    private var stringResolver: MRTContentResolver = mockk(relaxed = true)

    override fun viewModelProvider(): OfferDetailsViewModel = OfferDetailsViewModel(
            authManager = authManager,
            bookingRepository = bookingRepository,
            contentResolver = contentResolver,
            offerRepository = offerRepository,
            dateResolver = dateResolver,
            featureFlagRepository = featureFlagRepository,
            propertyRepository = propertyRepository,
            userRepository = userRepository,
            analytics = analytics,
            stringResolver = stringResolver
    )

    @Test
    fun `given we view offer details, when the view model loads, then state is initialized`() {
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns false
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        setupViewModel()
        viewModel.buildInitialState() isEqualTo OfferDetailsState()
    }

    @Test
    fun `given we view offer details and have participating property info from a loaded offer, when we tap search, then we fetch property info`() {
        mockkObject(MainApplication)
        every { MainApplication.instance } returns mockk(relaxed = true)
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns true
        every { offerRepository.getOfferById("OFF-12345") } returns mockModelStateSuccess(
                FakeModels.offerModel(
                        title = "Test Offer Title",
                        applicablePropertiesCount = 1,
                        participatingProperties = listOf("property")
                )
        )
        every {
            propertyRepository.getPropertyInformation(
                    "property"
            )
        } returns mockModelStateSuccess(
                FakeModels.propertyInfoModel(
                        "property",
                        propertyName = "name",
                        brandCode = "code"
                )
        )
        mockUserRewards()

        setupViewModel()

        viewModel.fetchOfferDetails(
                offerId = "OFF-12345",
                offerOriginPageName = "page",
                offerIsFromHotelDetails = false,
                offerFallbackImageRes = 0
        )

        viewModel.onSearchButtonClicked()

        verify {
            propertyRepository.getPropertyInformation("property")
        }
    }

    @Test
    fun `given we view offer details and are performing an MBOP anywhere search, when we tap search, then we navigate to the calendar`() {
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns false
        every { bookingRepository.booking() } returns flowOf(
                BookingModel(
                        bookingPrimaryKey = "testBookingModel",
                        search = SearchModel(
                                area = AreaModel(
                                        offer = FakeModels.offerModel(
                                                participatingProperties = listOf("test property")
                                        ),
                                        isAnywhereSearchFlow = true
                                )
                        )
                )
        )

        setupViewModel()

        viewModel.onSearchButtonClicked()

        verifyEvent(
                OfferDetailsEvents.NavigateToCalendar(
                        showOfferNudge = true,
                        isMGPYourSearchEnabled = false
                )
        )
    }

    @Test
    fun `given we view offer details and the user hasn't selected a location or property, when we tap search, then we navigate to search location`() {
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns false
        every { bookingRepository.booking() } returns flowOf(
                BookingModel(
                        bookingPrimaryKey = "testBookingModel",
                        search = SearchModel(
                                area = AreaModel(
                                        property = null,
                                        location = null
                                )
                        )
                )
        )

        setupViewModel()

        viewModel.onSearchButtonClicked()

        verifyEvent(OfferDetailsEvents.NavigateToSearchLocation(false))
    }

    @Test
    fun `given we view offer details with a flexible date, when we tap search, then we navigate to the flex calendar`() {
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns false
        every { bookingRepository.booking() } returns flowOf(
                BookingModel(
                        bookingPrimaryKey = "testBookingModel",
                        search = SearchModel(
                                area = AreaModel(
                                        property = null,
                                        location = FakeModels.locationModel()
                                ),
                                flexibleDate = true
                        )
                )
        )

        setupViewModel()

        viewModel.onSearchButtonClicked()

        verifyEvent(OfferDetailsEvents.NavigateToFlexCalendar)
    }

    @Test
    fun `given offer details from hotel details with valid dates, when we tap search, then hotel details offer criteria is applied before room list`() {
        val offer = FakeModels.offerModel(
                id = "OFF-123",
                stayEndDate = 0,
                stayStartDate = 100,
                minimumStay = 0,
        )
        val bookingModelFlow = MutableStateFlow(
                BookingModel(
                        search = SearchModel(
                                area = AreaModel(
                                        property = FakeModels.selectedPropertyModel(),
                                ),
                                startDate = 25,
                                endDate = 50,
                        )
                )
        )
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns true
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN) } returns false
        every { bookingRepository.booking() } returns bookingModelFlow
        every { offerRepository.getOfferById("OFF-123") } returns mockModelStateSuccess(offer)
        every { contentResolver.getString(R.string.SEARCH_RATE_LOWEST_REGULAR) } returns "Lowest Regular Rate"
        coEvery { bookingRepository.updateStaging(shouldSave = true, update = any()) } coAnswers {
            val update = secondArg<SearchModel.() -> SearchModel>()
            val updated = bookingModelFlow.value.search.update()
            bookingModelFlow.value = bookingModelFlow.value.copy(search = updated, staging = updated)
        }
        coEvery { bookingRepository.updateArea(shouldSave = true, update = any()) } coAnswers {
            val update = secondArg<AreaModel.() -> AreaModel>()
            val updated = bookingModelFlow.value.search.area.update()
            val updatedSearch = bookingModelFlow.value.search.copy(area = updated)
            bookingModelFlow.value = bookingModelFlow.value.copy(search = updatedSearch, staging = updatedSearch)
        }

        setupViewModel()
        viewModel.fetchOfferDetails(
                offerId = "OFF-123",
                offerOriginPageName = "hotel_details",
                offerIsFromHotelDetails = true,
                offerFallbackImageRes = 0,
        )
        viewModel.onSearchButtonClicked()

        coVerify { bookingRepository.updateStaging(shouldSave = true, update = any()) }
        verifyEvent(OfferDetailsEvents.NavigateToRoomList)
    }

    @Test
    fun `given we view offer details with valid dates for an offer, when we tap search, then we navigate to room rates`() {
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns false
        every { bookingRepository.booking() } returns flowOf(
                BookingModel(
                        bookingPrimaryKey = "testBookingModel",
                        search = SearchModel(
                                area = AreaModel(
                                        offer = FakeModels.offerModel(
                                                stayEndDate = 0,
                                                stayStartDate = 100,
                                                minimumStay = 0
                                        ),
                                        property = null,
                                        location = FakeModels.locationModel()
                                ),
                                startDate = 25,
                                endDate = 50

                        )
                )
        )

        setupViewModel()

        viewModel.onSearchButtonClicked()

        verifyEvent(OfferDetailsEvents.NavigateToRoomList)
    }

    @Test
    fun `given we view offer details with invalid dates for an offer, when we tap search, then we navigate to calendar`() {
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns false
        every { bookingRepository.booking() } returns flowOf(
                BookingModel(
                        bookingPrimaryKey = "testBookingModel",
                        search = SearchModel(
                                area = AreaModel(
                                        offer = FakeModels.offerModel(
                                                stayEndDate = 100,
                                                stayStartDate = 200,
                                                minimumStay = 7
                                        ),
                                        property = null,
                                        location = FakeModels.locationModel()
                                ),
                                startDate = 25,
                                endDate = 50

                        )
                )
        )

        setupViewModel()

        viewModel.onSearchButtonClicked()

        verifyEvent(
                OfferDetailsEvents.NavigateToCalendar(
                        showOfferNudge = true,
                        isMGPYourSearchEnabled = false
                )
        )
    }

    @Test
    fun `given we view offer details and the MBOP_FEATURE flag is off, when we fetch offer details from nav args, then an error is displayed`() {
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns false
        every { bookingRepository.booking() } returns flowOf(BookingModel())

        setupViewModel()

        viewModel.fetchOfferDetails(
                offerId = "OFF-12345",
                offerOriginPageName = "page",
                offerIsFromHotelDetails = false,
                offerFallbackImageRes = 0
        )

        verifyEvent(OfferDetailsEvents.DisplayErrorMessage())
    }

    @Test
    fun `given we view offer details without an offer ID, when we fetch offer details from nav args, then an error is displayed`() {
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns true
        every { bookingRepository.booking() } returns flowOf(BookingModel())

        setupViewModel()

        viewModel.fetchOfferDetails(
                offerId = null,
                offerOriginPageName = "page",
                offerIsFromHotelDetails = false,
                offerFallbackImageRes = 0
        )

        verifyEvent(OfferDetailsEvents.DisplayErrorMessage())
    }

    @Test
    fun `given we view offer details, when we fetch offer details from nav args and receive an auth required error, then the auth dialogue is displayed`() {
        every {
            authManager.signInStatusFlow
        } returns MutableStateFlow(AuthStatus.UserSignedIn) andThen MutableStateFlow(AuthStatus.UserSignedOut)
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns true
        every { offerRepository.getOfferById("OFF-12345") } returns mockModelStateError(
                ApiError(
                        message = "Message",
                        code = OfferModel.OFFER_CODE_SIGN_IN_REQUIRED,
                        httpStatus = OfferModel.GATED_OFFER_ERROR_STATUS
                )
        )

        setupViewModel()

        viewModel.fetchOfferDetails(
                offerId = "OFF-12345",
                offerOriginPageName = "page",
                offerIsFromHotelDetails = false,
                offerFallbackImageRes = 0
        )

        verify {
            authManager.postSignInStatus(AuthStatus.SignInRequired)
        }
    }

    @Test
    fun `given we view offer details and receive an auth required error, when we sign in, then another call is made to get offer details`() {
        every {
            authManager.signInStatusFlow
        } returns MutableStateFlow(AuthStatus.UserSignedIn) andThen MutableStateFlow(AuthStatus.UserSignedOut)
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns true
        every { offerRepository.getOfferById("OFF-12345") } returns mockModelStateError(
                ApiError(
                        message = "Message",
                        code = OfferModel.OFFER_CODE_SIGN_IN_REQUIRED,
                        httpStatus = OfferModel.GATED_OFFER_ERROR_STATUS
                )
        )

        setupViewModel()

        viewModel.fetchOfferDetails(
                offerId = "OFF-12345",
                offerOriginPageName = "page",
                offerIsFromHotelDetails = false,
                offerFallbackImageRes = 0
        )

        verify {
            authManager.postSignInStatus(AuthStatus.SignInRequired)
        }

    }

    @Test
    fun `given we view offer details and receive an auth required error, if we refuse to sign in, then an error is displayed`() {
        every { authManager.signInStatusFlow } returns MutableStateFlow(AuthStatus.UserSignedOut)
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns true
        every { offerRepository.getOfferById("OFF-12345") } returns mockModelStateError(
                ApiError(
                        message = "Message",
                        code = OfferModel.OFFER_CODE_SIGN_IN_REQUIRED,
                        httpStatus = OfferModel.GATED_OFFER_ERROR_STATUS
                )
        )

        setupViewModel()

        viewModel.fetchOfferDetails(
                offerId = "OFF-12345",
                offerOriginPageName = "page",
                offerIsFromHotelDetails = false,
                offerFallbackImageRes = 0
        )

        verify {
            authManager.postSignInStatus(AuthStatus.SignInRequired)
        }

        verifyEvent(
                OfferDetailsEvents.DisplayErrorMessage(
                        R.string.OFFER_DETAILS_SCREEN_OFFER_NOT_ELIGIBLE
                )
        )
    }

    @Test
    fun `given we view offer details, when we fetch offer details from nav args and receive an ineligible error, then an error is displayed`() {
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns true
        every { offerRepository.getOfferById("OFF-12345") } returns mockModelStateError(
                ApiError(
                        message = "Message",
                        code = OfferModel.OFFER_CODE_CUSTOMER_NOT_ELIGIBLE,
                        httpStatus = OfferModel.GATED_OFFER_ERROR_STATUS
                )
        )

        setupViewModel()

        viewModel.fetchOfferDetails(
                offerId = "OFF-12345",
                offerOriginPageName = "page",
                offerIsFromHotelDetails = false,
                offerFallbackImageRes = 0
        )

        verifyEvent(
                OfferDetailsEvents.NavigateBackThenDisplayErrorMessage(
                        contentResolver.getString(R.string.OFFER_DETAILS_SCREEN_OFFER_NOT_ELIGIBLE)
                )
        )
    }

    @Test
    fun `given we view offer details, when we fetch offer details from nav args and receive no errors, then the offer is displayed`() {
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns true
        every { offerRepository.getOfferById("OFF-12345") } returns mockModelStateSuccess(
                FakeModels.offerModel(title = "Test Offer Title")
        )
        mockUserRewards()

        setupViewModel()

        viewModel.fetchOfferDetails(
                offerId = "OFF-12345",
                offerOriginPageName = "page",
                offerIsFromHotelDetails = false,
                offerFallbackImageRes = 0
        )

        currentState.title isEqualTo "Test Offer Title"
    }

    @Test
    fun `given we view offer details, when we fetch offer details from nav args and receive a non-bookable offer, then an error is displayed`() {
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns true
        every { offerRepository.getOfferById("OFF-12345") } returns mockModelStateSuccess(
                FakeModels.offerModel(
                        title = "Test Offer Title",
                        bookingStartDate = 0,
                        bookingEndDate = 1
                )
        )
        mockUserRewards()

        setupViewModel()

        viewModel.fetchOfferDetails(
                offerId = "OFF-12345",
                offerOriginPageName = "page",
                offerIsFromHotelDetails = false,
                offerFallbackImageRes = 0
        )

        verifyEvent(
                OfferDetailsEvents.DisplayErrorMessage(
                        R.string.OFFER_DETAILS_SCREEN_OFFER_NOT_AVAILABLE
                )
        )
    }

    @Test
    fun `given we view offer details, when we set toolbar visibility, then view state is updated appropriately`() {
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE) } returns false
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        setupViewModel()

        viewModel.setToolbarVisibility(true)
        currentState.isToolbarVisible isEqualTo true

        viewModel.setToolbarVisibility(false)
        currentState.isToolbarVisible isEqualTo false
    }

    private fun mockUserRewards() {
        val userRewardsModel = DataDefaults.defaultData(UserRewardsModel::class)
                .copy(
                        rewardsNumber = "rewardsNumber",
                        currentLevelCode = "R",
                        enrollmentDate = "2024-10-23",
                        availablePoints = 100
                )
        val mockedMS = mockk<MRTCustomerModelState<UserRewardsModel>>()
        every { userRepository.rewards } returns mockedMS
        every { mockedMS.observe(any(), any()) } returns flowOf(
                LoadingState.Success(userRewardsModel)
        )
    }
}

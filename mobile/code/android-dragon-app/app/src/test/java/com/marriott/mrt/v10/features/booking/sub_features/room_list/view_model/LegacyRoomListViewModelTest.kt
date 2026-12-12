package com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model

import androidx.lifecycle.SavedStateHandle
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseViewModelTestV2
import com.marriott.mrt.core_test.awaitThenVerify
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isNotInstanceOf
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.room_product.CashRate
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct
import com.marriott.mrt.v10.core.persistence.models.room_product.RateTypeEnum
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomAttribute
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomAttribute.Companion.ROOM_ADDON_CATEGORY_CODE_ACCESSIBILITY
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.room_product.TaxesFeesRate
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.search.TravelerDetailsModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.booking.BookingSharedPrefsRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.rooms_rates.RoomRateRepository
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import com.marriott.mrt.v10.features.booking.common.RoomRateUtils
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.utils.CustomBrandHeaderInfo
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.AccessibleRoomMessageItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.RoomListErrorMessageItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.RoomListErrorScenario
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test
import java.util.Date

class LegacyRoomListViewModelTest :
    MarriottBaseViewModelTestV2<RoomListState, RoomListEvents, LegacyRoomListViewModel>() {

    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val tripsContentProvider: TripsContentProvider = mockk(relaxed = true)
    private val bookingSharedRepository: BookingSharedPrefsRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk()
    private val exchangeRateRepository: ExchangeRateRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk()
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val roomRateRepository: RoomRateRepository = mockk()
    private val recentViewedRepository: RecentViewedRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val roomRateUtils: RoomRateUtils = mockk()
    private val reservationUtils: ReservationUtils = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val analytics: RoomListAnalytics = mockk(relaxed = true)
    private val propertyInfoState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)
    private val brandInfo: BrandInfo = mockk(relaxed = true)
    private val propertyPoliciesInfoState: MRTModelState<PropertyPoliciesModel> = mockk(
        relaxed = true
    )

    private var savedStateHandle: SavedStateHandle = SavedStateHandle()

    private val tracker: RoomListTracker = mockk(relaxed = true)

    override fun viewModelProvider(): LegacyRoomListViewModel = LegacyRoomListViewModel(
        contentResolver = contentResolver,
        tripsContentProvider = tripsContentProvider,
        bookingRepository = bookingRepository,
        exchangeRateRepository = exchangeRateRepository,
        propertyRepository = propertyRepository,
        featureFlagRepository = featureFlagRepository,
        roomRateRepository = roomRateRepository,
        recentViewedRepository = recentViewedRepository,
        roomRateUtils = roomRateUtils,
        reservationUtils = reservationUtils,
        dateResolver = dateResolver,
        analytics = analytics,
        bookingSharedRepo = bookingSharedRepository,
        configRepository = configRepository,
        brandInfo = brandInfo,
        savedStateHandle = savedStateHandle,
        tracker = tracker
    )

    @Before
    override fun setup() {
        registerDefaultValue(RateTypeEnum.CASH_ONLY)
        registerDefaultValue(RateTypeEnum.POINTS_ONLY)
        analytics.trackSelectRoomClick()

        every { roomRateUtils.verifyValidSearchCriteria(any(), any()) } returns true
        setupPropertyMocks()
        setupBookingRepositoryMocks(isSearchingWithPets = false)
        setupContentResolverMocks()
        setupFFMocks()

        // random success
        setupRoomRateMocks()
    }

    @Test
    fun `GIVEN user is NOT searching with pets WHEN Room List loads THEN "Pets" is NOT indicated in the header text`() {
        setupPetsMocks(isSearchingWithPets = false)
        setupTripsContentResolverMocks()
        setupPropertyTypeMocks()

        setupViewModel()

        currentState.roomsAndGuestsSelected isEqualTo "Rooms, Guests"
    }

    @Test
    fun `GIVEN user is searching with pets WHEN Room List loads THEN "Pets" is indicated in the header text`() {
        setupBookingRepositoryMocks(isSearchingWithPets = true)
        setupTripsContentResolverMocks()
        setupPetsMocks(isSearchingWithPets = true)
        setupPropertyTypeMocks()

        setupViewModel()

        currentState.roomsAndGuestsSelected isEqualTo "Rooms, Guests, Pets"
    }

    @Test
    fun `GIVEN hotel is a "Max" property WHEN screen is initialized THEN verify accessibility message is NOT displayed`() {
        setupPropertyMocks(isMaxHotel = true)
        setupPetsMocks(isSearchingWithPets = false)
        setupPropertyTypeMocks()

        setupViewModel()

        currentState.roomCardListItems.forEach { it isNotInstanceOf AccessibleRoomMessageItem::class.java }
    }

    @Test
    fun `GIVEN user is on Room List WHEN various onClicks() are called THEN verify the corresponding navigation events`() {
        setupPropertyTypeMocks()
        setupViewModel()

        viewModel.onBackClicked()
        viewModel.onHotelClicked()
        viewModel.onRoomsGuestsClicked()

        verifyEvents(
            RoomListEvents.NavigateBack,
            RoomListEvents.NavigateToHotelDetails,
            RoomListEvents.NavigateToRoomsAndGuests(false)
        )
    }

    @Test
    fun `GIVEN hotel is eligible for room filtering WHEN user clicks filter button THEN navigate to Filters page`() {
        // GIVEN
        setupPropertyMocks()
        setupPetsMocks(isSearchingWithPets = false)
        setupRoomRateMocks()
        setupPropertyTypeMocks()

        setupViewModel()

        // WHEN
        viewModel.onFilterButtonClicked()

        // THEN
        verifyEvents(RoomListEvents.NavigateToFilters(getSampleRoomAttributes(), emptyList()))
    }

    @Test
    fun `GIVEN user is on an ERS hotel AND user has applied filters WHEN no rooms match THEN display Change Filters message`() {
        // GIVEN
        setupPropertyMocks(isMaxHotel = true)
        setupRoomRateMocks(isERSReservation = true)
        setupPropertyTypeMocks()
        coEvery {
            // simulate that WHEN filters are applied -> no rooms match
            roomRateRepository.roomResults
        } returns flowOf(LoadingState.Success(emptyList()))

        setupViewModel()

        // THEN
        currentState.roomCardListItems.contains(
            RoomListErrorMessageItem(
                errorType = RoomListErrorScenario.CHANGE_FILTERS,
                maxOccupancyError = null,
            )
        ).isTrue()
    }

    @Test
    fun `GIVEN user is on Room List WHEN user clicks on Dates THEN navigate to Regular Calendar`() {
        // GIVEN
        every { bookingRepository.booking() } returns flowOf(
            BookingModel(
                search = generateSearch().copy(flexibleDate = false)
            )
        )

        coEvery {
            propertyRepository.getPropertyInformation(
                propertyCode = any()
            )
        } returns propertyInfoState

        coEvery { propertyInfoState.observe(any(), any()) } returns flowOf(
            LoadingState.Error()
        )

        coEvery {
            propertyRepository.getPolicyInformation(any()).observe(any(), any())
        } returns flowOf(LoadingState.Error())

        coEvery {
            roomRateRepository.roomResults
        } returns flowOf(
            LoadingState.Error(
                error = ApiError(
                    message = "500 Error",
                    httpStatus = 500
                )
            )
        )

        setupPropertyTypeMocks()
        setupViewModel()

        // WHEN
        viewModel.onDatesClicked()

        // THEN
        verifyEvents(RoomListEvents.NavigateToCalendar)
        verifyEvent(RoomListEvents.NavigateToFlexCalendar, exactly = 0)
    }

    @Test
    fun `GIVEN user is on Room List with a flexible date search WHEN user clicks on Dates THEN navigate to Flex Calendar`() {
        // GIVEN
        every { bookingRepository.booking() } returns flowOf(
            BookingModel(
                search = generateSearch().copy(flexibleDate = true)
            )
        )

        setupPropertyTypeMocks()
        setupViewModel()

        // WHEN
        viewModel.onDatesClicked()

        // THEN
        verifyEvents(RoomListEvents.NavigateToFlexCalendar)
        verifyEvent(RoomListEvents.NavigateToCalendar, exactly = 0)
    }

    @Test
    fun `GIVEN user is on RoomList WHEN user applies filters THEN state is updated and analytics are submitted`() {
        setupPropertyTypeMocks()
        setupViewModel()

        val selectedFilters = listOf("Filter1", "Filter2")

        viewModel.updateFilters(selectedFilters)

        currentState.selectedFilters isEqualTo selectedFilters

        coVerify { roomRateRepository.findAvailableRooms(any(), any()) }
        verify { analytics.trackFilterApply(any()) }
    }

    @Test
    fun `GIVEN user has filters applied AND no rooms match applied WHEN user clicks "Change Filters" button THEN navigate to Room Filters screen`() {
        // GIVEN
        setupPropertyMocks()
        setupPetsMocks(isSearchingWithPets = false)
        setupRoomRateMocks()
        setupPropertyTypeMocks()
        setupViewModel()

        // WHEN
        viewModel.processIntent(RoomListIntent.OnErrorActionSelected(RoomListErrorScenario.CHANGE_FILTERS))

        // THEN
        verifyEvents(RoomListEvents.NavigateToFilters(getSampleRoomAttributes(), emptyList()))
    }

    @Test
    fun `GIVEN an error occurred fetched WHEN user clicks Retry action THEN an attempt is made to re-fetch available rooms`() {
        // GIVEN
        setupPetsMocks(isSearchingWithPets = false)
        setupPropertyTypeMocks()
        coEvery { roomRateRepository.findAvailableRooms(any(), any(), any()) } just Runs
        coEvery {
            roomRateRepository.roomResults
        } returns flowOf(
            LoadingState.Error(
                error = ApiError(httpStatus = 500, message = "some generic failure")
            )
        )

        setupViewModel()

        // THEN
        coVerify(exactly = 1) { roomRateUtils.verifyValidSearchCriteria(any(), any()) }
        coVerify(exactly = 1) { roomRateRepository.findAvailableRooms(any(), any(), any()) }
        currentState.roomCardListItems.contains(
            RoomListErrorMessageItem(
                errorType = RoomListErrorScenario.RETRY,
                maxOccupancyError = null,
            )
        ).isTrue()

        // WHEN
        viewModel.processIntent(RoomListIntent.OnErrorActionSelected(RoomListErrorScenario.RETRY))

        // THEN
        coVerify(exactly = 2) { roomRateUtils.verifyValidSearchCriteria(any(), any()) }
        coVerify(exactly = 2) { roomRateRepository.findAvailableRooms(any(), any(), any()) }
        coVerify(exactly = 1) { roomRateRepository.findAvailableRooms(any(), any(), forceRefresh = true) }
    }

    @Test
    fun `GIVEN user is searching for too many guests WHEN user clicks "Edit Guests" button THEN navigate to Rooms & Guests screen`() {
        setupPropertyTypeMocks()
        setupViewModel()

        viewModel.processIntent(RoomListIntent.OnErrorActionSelected(RoomListErrorScenario.EDIT_GUESTS))

        verifyEvents(RoomListEvents.NavigateToRoomsAndGuests(false))
    }

    @Test
    fun `GIVEN no rooms came back for the search WHEN user clicks "Change Dates" button THEN navigate to Calendar screen`() {
        // GIVEN
        every { bookingRepository.booking() } returns flowOf(
            BookingModel(
                search = generateSearch().copy(flexibleDate = false)
            )
        )

        coEvery {
            propertyRepository.getPropertyInformation(
                propertyCode = any()
            )
        } returns propertyInfoState

        coEvery { propertyInfoState.observe(any(), any()) } returns flowOf(
            LoadingState.Error()
        )

        coEvery {
            propertyRepository.getPolicyInformation(any()).observe(any(), any())
        } returns flowOf(LoadingState.Error())

        coEvery {
            roomRateRepository.roomResults
        } returns flowOf(
            LoadingState.Error(
                error = ApiError(
                    message = "No matching rooms found",
                    httpStatus = 404
                )
            )
        )

        setupPropertyTypeMocks()
        setupViewModel()

        // WHEN
        viewModel.processIntent(RoomListIntent.OnErrorActionSelected(RoomListErrorScenario.NEW_DATES))

        // THEN
        verifyEvents(RoomListEvents.NavigateToCalendar)
    }

    @Test
    fun `GIVEN user is searching with pets WHEN pets are removed from the BookingModel THEN update header text to remove "Pets"`() {
        // GIVEN
        val lambdaCapture = slot<TravelerDetailsModel.() -> TravelerDetailsModel>()
        setupBookingRepositoryMocks(isSearchingWithPets = true)
        setupPetsMocks(isSearchingWithPets = true)
        setupTripsContentResolverMocks()
        setupPropertyTypeMocks()
        coEvery {
            bookingRepository.updateTravelerDetails(any(), capture(lambdaCapture))
        } just Runs

        setupViewModel()

        // THEN
        currentState.roomsAndGuestsSelected isEqualTo "Rooms, Guests, Pets"

        // WHEN
        viewModel.removePetsFromBooking()

        // THEN
        coVerify { bookingRepository.updateTravelerDetails(any(), capture(lambdaCapture)) }

        //Verify Is Searching with Pets
        false isEqualTo lambdaCapture.captured.invoke(
            TravelerDetailsModel()
        ).isSearchingWithPets
    }

    @Test
    fun `GIVEN an error occurs fetching Property data WHEN the screen is loading THEN display error message and auto-navigate back`() {
        val propertyCode = "ABC"
        setupPropertyTypeMocks()
        setupBookingRepositoryMocks(
            propertyName = "ABC",
            propertyCode = propertyCode,
            isSearchingWithPets = false
        )
        coEvery { contentResolver.getString(R.string.GENERAL_RETRY_MESSAGE) } returns "Error"
        coEvery { propertyInfoState.observe(any(), any()) } returns flowOf(
            LoadingState.Error()
        )

        coEvery {
            propertyRepository.getPolicyInformation(any()).observe(any(), any())
        } returns flowOf(LoadingState.Error())

        coEvery {
            roomRateRepository.roomResults
        } returns flowOf(
            LoadingState.Error(
                error = ApiError(
                    message = "500 Error",
                    httpStatus = 500
                )
            )
        )

        coEvery {
            propertyRepository.getPropertyInformation(
                propertyCode = any()
            )
        } returns propertyInfoState

        setupViewModel()

        verifyEvents(
            RoomListEvents.DisplayError(
                message = "Error",
                navigateBack = true
            )
        )
    }

    @Test
    fun `GIVEN an httpStatus 500 error occurs WHEN fetching rooms WHEN the rooms are fetched THEN show a Retry error message`() {
        coEvery {
            roomRateRepository.roomResults
        } returns flowOf(
            LoadingState.Error(
                error = ApiError(
                    message = "500 Error",
                    httpStatus = 500
                )
            )
        )

        setupPropertyTypeMocks()
        setupViewModel()

        assert(
            currentState.roomCardListItems.contains(
                RoomListErrorMessageItem(
                    errorType = RoomListErrorScenario.RETRY,
                    maxOccupancyError = null,
                )
            )
        )
    }

    @Test
    fun `GIVEN an httpStatus 400 error occurs WHEN fetching rooms WHEN the rooms are fetched THEN show a Select New Dates error message`() {
        setupBookingRepositoryMocks(isSearchingWithPets = false, hasOffer = false)
        coEvery {
            roomRateRepository.roomResults
        } returns flowOf(
            LoadingState.Error(
                error = ApiError(
                    message = "400 Error",
                    httpStatus = 400
                )
            )
        )
        setupTripsContentResolverMocks()
        setupPropertyTypeMocks()
        setupViewModel()

        currentState.isPropertyLoading.isFalse()
        currentState.roomCardListItems isEqualTo listOf(
            RoomListErrorMessageItem(
                errorType = RoomListErrorScenario.NEW_DATES,
                maxOccupancyError = null,
            )
        )
    }

    @Test
    fun `GIVEN an httpStatus 400 error with max occupancy occurs WHEN fetching rooms WHEN the rooms are fetched THEN show a max occupancy error message`() {
        setupBookingRepositoryMocks(isSearchingWithPets = false, numberOfGuests = 10)

        coEvery {
            roomRateRepository.roomResults
        } returns flowOf(
            LoadingState.Error(
                error = ApiError(
                    message = "400 Error",
                    httpStatus = 400
                )
            )
        )

        coEvery {
            contentResolver.getString(R.string.MAXIMUM_OCCUPANCY_PER_ROOM_MESSAGE, 4)
        } returns "MAXIMUM_OCCUPANCY_PER_ROOM_MESSAGE"
        setupTripsContentResolverMocks()
        setupPropertyTypeMocks()
        setupViewModel()

        currentState.isPropertyLoading.isFalse()
        currentState.roomCardListItems isEqualTo listOf(
            RoomListErrorMessageItem(
                errorType = RoomListErrorScenario.EDIT_GUESTS,
                maxOccupancyError = "MAXIMUM_OCCUPANCY_PER_ROOM_MESSAGE",
            )
        )
    }

    @Test
    fun `GIVEN an httpStatus 200 success but empty list of roomResults WHEN the rooms are fetched THEN show pick New Dates error message`() {
        setupBookingRepositoryMocks(isSearchingWithPets = false, hasOffer = false)
        coEvery {
            roomRateRepository.roomResults
        } returns flowOf(
            LoadingState.Error(
                error = ApiError(
                    message = "200 Ok",
                    httpStatus = 200
                )
            )
        )
        setupTripsContentResolverMocks()
        setupPropertyTypeMocks()
        setupViewModel()

        currentState.isPropertyLoading.isFalse()
        currentState.roomCardListItems isEqualTo listOf(
            RoomListErrorMessageItem(
                errorType = RoomListErrorScenario.NEW_DATES,
                maxOccupancyError = null,
            )
        )
    }

    @Test
    fun `GIVEN an httpStatus 300 error WHEN the rooms are fetched THEN show pick New Dates error message`() {
        setupBookingRepositoryMocks(isSearchingWithPets = false, hasOffer = false)
        coEvery {
            roomRateRepository.roomResults
        } returns flowOf(
            LoadingState.Error(
                error = ApiError(
                    message = "300 Error",
                    httpStatus = 300
                )
            )
        )
        setupTripsContentResolverMocks()
        setupPropertyTypeMocks()
        setupViewModel()

        currentState.isPropertyLoading.isFalse()
        currentState.roomCardListItems isEqualTo listOf(
            RoomListErrorMessageItem(
                errorType = RoomListErrorScenario.NEW_DATES,
                maxOccupancyError = null,
            )
        )
    }

    @Test
    fun `GIVEN toolbar is hidden WHEN visibility is toggled THEN the toolbar should become visible`() {
        val propertyCode = "ABC"
        val propertyName = "ABC Hotel"

        setupBookingRepositoryMocks(
            propertyCode = propertyCode,
            propertyName = propertyName,
            isSearchingWithPets = false
        )

        setupPropertyMocks(
            propertyCode = propertyCode,
            propertyName = propertyName
        )

        setupPetsMocks(
            propertyCode = propertyCode,
            isSearchingWithPets = false
        )
        setupPropertyTypeMocks()

        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MANDATORY_FEES_TOOLTIP)
        } returns false
        setupRoomRateMocks()
        setupContentResolverMocks()

        setupViewModel()

        currentState.isToolbarVisible.isFalse()
        viewModel.setToolbarVisibility(isVisible = true)
        currentState.isToolbarVisible.isTrue()
    }

    @Test
    fun `GIVEN hotel brand is a custom brand WHEN the user lands on the room list page THEN isCustomBrand should be true in the View State`() {
        setupPropertyMocks(brandCode = "SN")
        setupCustomBrandsMocks()
        setupPropertyTypeMocks()

        val customBrandHeaderInfo = CustomBrandHeaderInfo(
            customBrandDescription = "Custom Brand header description",
            customBrandButtonText = "Know before you book"
        )

        setupViewModel()

        currentState.brandCode isEqualTo "SN"
        currentState.customBrandHeaderInfo isEqualTo customBrandHeaderInfo
        currentState.hotelNameContentDescription isEqualTo "XYZ Hotel, Custom Brand header description"
    }

    @Test
    fun `GIVEN hotel brand is a custom brand WHEN the user taps on custom brands header button THEN user is navigated to custom brands bottom sheet`() {
        setupPropertyMocks(brandCode = "SN")
        setupCustomBrandsMocks()
        setupAnalytics()
        setupPropertyTypeMocks()

        setupViewModel()

        viewModel.viewState.awaitThenVerify {
            check(it.customBrandHeaderInfo != null)
        }

        viewModel.onCustomBrandsHeaderButtonClicked()

        verifyEvents(RoomListEvents.NavigateToCustomBrandInfo("SN", pageName = "Room List"))
    }

    @Test
    fun `GIVEN we visit room list for a custom brand for the first time, WHEN the custom brands FF is ON and the custom brand auto display FF is ON, THEN the bottom sheet automatically displays`() {
        setupPropertyMocks(brandCode = "SN")
        setupCustomBrandsMocks(
            customBrandsFeatureFlag = true,
            customBrandsAutoDialogueFeatureFlag = true
        )
        setupAnalytics()
        setupPropertyTypeMocks()

        // simulate our first visit to the screen
        every {
            bookingSharedRepository.getCustomBrandDialogDisplayFlag("SN")
        } returns true

        setupViewModel()

        verifyEvent(RoomListEvents.NavigateToCustomBrandInfo("SN", "Room List"))
    }

    @Test
    fun `GIVEN we visit room list for a custom brand for a second or later time, WHEN the custom brands FF is ON and the custom brand auto display FF is ON, THEN the bottom sheet automatically displays`() {
        setupPropertyMocks(brandCode = "SN")
        setupCustomBrandsMocks(
            customBrandsFeatureFlag = true,
            customBrandsAutoDialogueFeatureFlag = true
        )
        setupAnalytics()
        setupPropertyTypeMocks()

        // simulate our first visit to the screen
        every {
            bookingSharedRepository.getCustomBrandDialogDisplayFlag("SN")
        } returns false

        setupViewModel()

        verifyEvent(RoomListEvents.NavigateToCustomBrandInfo("SN", "Room List"), 0)
    }

    @Test
    fun `GIVEN we visit room list for a custom brand for the first time, WHEN the custom brands FF is OFF and the custom brand auto display FF is ON, THEN the bottom sheet will not automatically display`() {
        setupPropertyMocks(brandCode = "SN")
        setupCustomBrandsMocks(
            customBrandsFeatureFlag = false,
            customBrandsAutoDialogueFeatureFlag = true
        )
        setupAnalytics()
        setupPropertyTypeMocks()

        // simulate our first visit to the screen
        every {
            bookingSharedRepository.getCustomBrandDialogDisplayFlag("SN")
        } returns true

        setupPropertyTypeMocks()
        setupViewModel()

        verifyEvent(RoomListEvents.NavigateToCustomBrandInfo("SN", "Room List"), 0)
    }

    @Test
    fun `GIVEN we visit room list for a custom brand for the first time, WHEN the custom brands FF is ON and the custom brand auto display FF is OFF, THEN the bottom sheet will not automatically display`() {
        setupPropertyMocks(brandCode = "SN")
        setupCustomBrandsMocks(
            customBrandsFeatureFlag = true,
            customBrandsAutoDialogueFeatureFlag = false
        )
        setupAnalytics()
        setupPropertyTypeMocks()

        // simulate our first visit to the screen
        every {
            bookingSharedRepository.getCustomBrandDialogDisplayFlag("SN")
        } returns true

        setupViewModel()

        verifyEvent(RoomListEvents.NavigateToCustomBrandInfo("SN", "Room List"), 0)
    }

    @Test
    fun `GIVEN user is on roomlist screen and is seeing a custom brand, WHEN user clicks custom brands header CTA, THEN user is navigated to Custom Brand Bottom sheet`() {
        // setup mocks
        setupPropertyMocks(brandCode = "SN")
        setupCustomBrandsMocks(
            customBrandsFeatureFlag = true,
            customBrandsAutoDialogueFeatureFlag = false
        )
        setupAnalytics()
        setupPropertyTypeMocks()

        // simulate our first visit to the screen
        every {
            bookingSharedRepository.getCustomBrandDialogDisplayFlag("SN")
        } returns true

        // initialize VM
        setupViewModel()
        viewModel.onCustomBrandsHeaderButtonClicked()

        //assert
        verifyEvent(RoomListEvents.NavigateToCustomBrandInfo("SN", "Room List"))
    }

    @Test
    fun `GIVEN studioRes FF on WHEN brand code matches THEN navigate to Studio Res`() {
        //Setup
        setupPropertyMocks(brandCode = "RS", propertyName = "Studio Res")
        setupPropertyTypeMocks()
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_STUDIO_RES_FEATURE)
        } returns true
        every {
            bookingSharedRepository.getStudioResShowDialogFlag()
        } returns false
        coEvery {
            propertyInfoState.currentValue
        } returns LoadingState.Success(
            FakeModels.propertyInfoModel(
                brandCode = "RS"
            )
        )
        coEvery {
            propertyRepository.getPropertyInformation(
                propertyCode = any()
            )
        } returns propertyInfoState

        //Run
        setupViewModel()

        //Verify
        verifyEvent(RoomListEvents.NavigateToStudioRes)
    }

    private fun setupBookingRepositoryMocks(
        propertyCode: String = "XYZ",
        propertyName: String = "XYZ Hotel",
        isSearchingWithPets: Boolean,
        numberOfGuests: Int = 1,
        hasOffer: Boolean = true
    ) {
        coEvery { bookingRepository.applyStagedChanges() } just runs
        coEvery { bookingRepository.updateRoomRate(any()) } just runs
        every { bookingRepository.booking() } returns flowOf(
            BookingModel(
                search = SearchModel(
                    startDate = DateUtils.getTodayCalendar().timeInMillis,
                    endDate = DateUtils.getTomorrowCalendar().timeInMillis,
                    area = AreaModel(
                        property = SelectedPropertyModel(
                            propertyCode = propertyCode,
                            propertyName = propertyName
                        ),
                        offer = if (hasOffer) {
                            OfferModel(
                                id = "id",
                                title = "title",
                                offerUrl = "url",
                                offerCategory = null,
                                offerType = null,
                                descriptionTeaser = null,
                                imageUrl = null,
                                imageCaptionText = null,
                                participatingProperties = emptyList(),
                                brandCode = null,
                                termsAndConditions = null,
                                additionalTerms = null,
                                needToKnow = emptyList(),
                                description = null,
                                minimumStay = null,
                                stayStartDate = 1L,
                                stayEndDate = 1L,
                                bookingStartDate = 1L,
                                bookingEndDate = 1L,
                                clusterCode = "code",
                                applicablePropertiesCount = null
                            )
                        } else {
                            null
                        }
                    ),
                    travelerDetails = TravelerDetailsModel(
                        numberOfGuests = numberOfGuests,
                        numberOfRooms = 1,
                        isSearchingWithPets = isSearchingWithPets
                    )
                )
            )
        )
    }

    private fun setupPropertyMocks(
        propertyCode: String = "XYZ",
        propertyName: String = "XYZ Hotel",
        brandCode: String = "ABC",
        brandName: String = "ABC",
        isMaxHotel: Boolean = false
    ) {
        coEvery { propertyInfoState.observe(any(), any()) } returns flowOf(
            LoadingState.Success(
                FakeModels.propertyInfoModel(
                    brandCode = brandCode,
                    brandName = brandName,
                    hasUniqueLogo = false,
                    propertyCode = propertyCode,
                    primaryImageModel = null,
                    propertyName = propertyName,
                    maxNumberInRooms = 4,
                    isMaxHotel = isMaxHotel
                )
            )
        )

        coEvery {
            propertyRepository.getPolicyInformation(propertyCode).observe(any(), any())
        } returns flowOf(
            LoadingState.Success(
                PropertyPoliciesModel(
                    propertyCode = propertyCode
                )
            )
        )

        coEvery {
            propertyRepository.getPropertyInformation(
                propertyCode = propertyCode
            )
        } returns propertyInfoState
    }

    private fun setupPetsMocks(
        propertyCode: String = "XYZ",
        isSearchingWithPets: Boolean
    ) {
        coEvery { propertyPoliciesInfoState.observe(any(), any()) } returns flowOf(
            LoadingState.Success(
                PropertyPoliciesModel(
                    propertyCode = propertyCode,
                    petsAllowed = isSearchingWithPets
                )
            )
        )

        coEvery {
            propertyRepository.getPolicyInformation(
                propertyCode
            )
        } returns propertyPoliciesInfoState
    }

    private fun setupContentResolverMocks() {
        coEvery {
            contentResolver.getString(
                R.string.MOBILE_KEY_SHARED_KEY_HOTEL_DETAILS_LINK
            )
        } returns "Hotel Details"
        coEvery {
            contentResolver.getQuantityString(
                R.plurals.ROOM_PLURAL, any(), any()
            )
        } returns "Rooms"
        coEvery {
            contentResolver.getQuantityString(
                R.plurals.NUMBER_OF_GUESTS_PLURAL, any(), any()
            )
        } returns "Guests"
        coEvery { contentResolver.getString(R.string.PETS_LABEL) } returns "Pets"
        coEvery {
            contentResolver.getString(R.string.CUSTOM_BRAND_HEADER_DESCRIPTION)
        } returns "Custom Brand header description"
        coEvery {
            contentResolver.getString(
                R.string.CUSTOM_BRAND_HEADER_BUTTON
            )
        } returns "Know before you book"
    }

    private fun setupTripsContentResolverMocks() {
        coEvery {
            tripsContentProvider.getRoomsGuestsAndPetsShortLabel(
                any(),
                any(),
                false
            )
        } returns "Rooms, Guests"

        coEvery {
            tripsContentProvider.getRoomsGuestsAndPetsShortLabel(
                any(),
                any(),
                true
            )
        } returns "Rooms, Guests, Pets"
    }

    private fun setupPropertyTypeMocks() = Unit

    private fun setupRoomRateMocks(
        isERSReservation: Boolean = false,
        includeAccessible: Boolean = true
    ) {
        coEvery { roomRateRepository.findAvailableRooms(any(), any()) } just Runs
        coEvery { roomRateRepository.isErs } returns isERSReservation
        coEvery { roomRateRepository.hasAccessibleRoomAttributes } returns includeAccessible
        coEvery { roomRateRepository.allRoomAttributes } returns getSampleRoomAttributes(
            includeAccessible
        )
        coEvery {
            roomRateRepository.roomResults
        } returns flowOf(LoadingState.Success(listOf(createRoomTypeLowestRate())))
    }

    private fun setupFFMocks() = coEvery {
        featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN)
    } returns true

    private fun setupCustomBrandsMocks(
        customBrandsFeatureFlag: Boolean = true,
        customBrandsAutoDialogueFeatureFlag: Boolean = true
    ) {
        // must be in config "customBrands" list to be considered a custom brand
        coEvery { configRepository.config() } returns flowOf(
            defaultData(ConfigModel::class).copy(customBrands = listOf("SN"))
        )

        // custom brands feature flag
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_CUSTOM_BRANDS_FEATURE)
        } returns customBrandsFeatureFlag

        // custom brands auto display feature flag
        coEvery {
            featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_CUSTOM_BRANDS_SHOW_BOTTOM_SHEET_FEATURE
            )
        } returns customBrandsAutoDialogueFeatureFlag
    }

    private fun setupAnalytics() {
        every { analytics.pageName() } returns "Room List"
    }

    private fun createRoomTypeLowestRate(
        offerCode: String? = null,
        roomProducts: List<RoomProductModel>? = null
    ): RoomTypeLowestRate {
        val roomProductModels = roomProducts ?: listOf(
            createRoomProductModel(
                isERSReservation = true, amount = 1
            ),
            createRoomProductModel(
                isERSReservation = true, amount = 5
            ),
            createRoomProductModel(
                isERSReservation = true, amount = 3
            ),
            createRoomProductModel(
                isERSReservation = true, amount = 4
            ),
        )

        return defaultData<RoomTypeLowestRate>().copy(
            offerCode = offerCode,
            roomProducts = roomProductModels
        )
    }

    private fun createRoomProductModel(
        amount: Int,
        isERSReservation: Boolean = false,
        roomTypedId: String = "genr"
    ): RoomProductModel {
        return RoomProductModel(
            roomTypeId = roomTypedId,
            name = "Junior Suite",
            description = "Guest Room, 1 King",
            productRates = listOf(
                defaultData<RateProduct>().copy(
                    id = "RateProductID",
                    rateType = RateTypeEnum.CASH_ONLY,
                    cashRate = CashRate(
                        avgNightlyRate = createRatePrice(amount),
                        grandTotalRate = createRatePrice(amount),
                    ),
                    pointsRate = null,
                    mixedRate = null,
                    taxesFeesRate = TaxesFeesRate(
                        totalTaxesFees = createRatePrice(amount),
                        dailyMandatoryFees = null
                    )
                )
            ),
            attributes = getSampleRoomAttributes(),
            isERSReservation = isERSReservation,
            isRepresentativeRoom = false,
            actualRoomsAvailable = 10,
            numberAvailable = 1,
            inventoryTypeNames = emptyMap(),
            primaryAttributeMetadata = null,
            sourceOfRate = null,
            startDate = "",
            endDate = "",
        )
    }

    private fun createRatePrice(amount: Int) = RatePrice(
        originCurrency = "USD",
        localCurrency = "USD",
        originValue = 10.0 * amount,
        localValue = 10.0 * amount,
    )

    /**
     * sample values from eAPI /v2/queries/products?...products.attributes response
     */
    private fun getSampleRoomAttributes(
        includeAccessible: Boolean = true,
    ): List<RoomAttribute> = mutableListOf(
        defaultData<RoomAttribute>().copy(
            id = "BMBT0005",
            name = "2 Double Beds",
            categoryId = "4CAT004",
            category = "Bed Type"
        ),
        defaultData<RoomAttribute>().copy(
            id = "ROOM0005",
            name = "Guest Room",
            categoryId = "1CAT001",
            category = "Room Type"
        ),
    ).apply {
        if (includeAccessible) {
            defaultData<RoomAttribute>().copy(
                id = "MHEA0002",
                name = "Hearing Accessible",
                categoryId = ROOM_ADDON_CATEGORY_CODE_ACCESSIBILITY,
                category = "Accessibility Type"
            )
            defaultData<RoomAttribute>().copy(
                id = "MRIS0002",
                name = "Mobility Accessible Room with Roll-In Shower",
                categoryId = ROOM_ADDON_CATEGORY_CODE_ACCESSIBILITY,
                category = "Accessibility Type"
            )
        }
    }

    private fun generateSearch(
        propertyCode: String? = "XYZ",
        numberOfDaysOfStay: Int? = 2,
        startDate: Long? = Date().time,
    ): SearchModel = defaultData<SearchModel>().copy(
        area = generateArea(propertyCode),
        startDate = startDate,
        endDate = startDate?.let {
            numberOfDaysOfStay?.let {
                generateDateXDays(startDate, numberOfDaysOfStay)
            }
        }
    )

    private fun generateArea(propertyCode: String?): AreaModel {
        val property = propertyCode?.let {
            defaultData<SelectedPropertyModel>()
                .copy(propertyCode = it)
        }
        return defaultData<AreaModel>().copy(property = property)
    }

    private fun generateDateXDays(dateToAddTo: Long, daysInFuture: Int): Long =
        dateToAddTo + (daysInFuture * 1000 * 60 * 60 * 24)
}

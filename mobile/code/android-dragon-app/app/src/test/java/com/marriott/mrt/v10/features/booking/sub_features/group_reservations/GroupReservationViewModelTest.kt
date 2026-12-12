package com.marriott.mrt.v10.features.booking.sub_features.group_reservations

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.GroupsReslinkType
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationEventImage
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationEventLink
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationHotel
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationMiniHotelInfo
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationModel
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationRate
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationRateAmount
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlist
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.group_reservations.GroupReservationsRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationHotelTileItem
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationLandingDetailsItem
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationLandingErrorItem
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationLandingImageHeaderItem
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view_model.GroupReservationLandingAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view_model.GroupReservationLandingEvents
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view_model.GroupReservationLandingState
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view_model.GroupReservationViewModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import com.marriott.mrt.v10.utils.mockModelStateError
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import java.util.Date
import java.util.UUID

class GroupReservationViewModelTest :
    MarriottBaseViewModelTest<GroupReservationLandingState, GroupReservationLandingEvents, GroupReservationViewModel>() {

    private val groupReservationsRepository: GroupReservationsRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val wishlistRepository: WishlistRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val recentViewedRepository: RecentViewedRepository = mockk(relaxed = true)
    private val brandInfo: BrandInfo = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val analytics: GroupReservationLandingAnalytics = mockk(relaxed = true)

    private val eventType: String = "group"

    private val minimumStateModel: GroupReservationModel = GroupReservationModel(
        eventId = "12345",
        eventType = GroupsReslinkType.RESLINK_GROUP,
        eventName = "Title",
        eventDescription = "Description",
        eventLinks = listOf(
                defaultData<GroupReservationEventLink>().copy(
                    name = "Link 1",
                    link = "https://www.google.com"
                ),
                defaultData<GroupReservationEventLink>().copy(
                    name = "Link 2",
                    link = "https://www.google.com"
                )
        ),
        eventImages = emptyList(),
        eventStartDate = 0,
        eventEndDate = DateUtils.getDayFromToday(1).timeInMillis,
        isActive = true,
        hotels = listOf(
            groupReservationHotel(
                propertyId = "ABCDE",
                overriddenStartDate = 123,
                overriddenEndDate = 456
            )
        )
    )

    private val maximumStateModel: GroupReservationModel = GroupReservationModel(
        eventId = "12345",
        eventType = GroupsReslinkType.RESLINK_GROUP,
        eventName = "Title",
        eventDescription = "Description",
        eventLinks = listOf(
                defaultData<GroupReservationEventLink>().copy(
                    name = "Link 1",
                    link = "https://www.google.com"
                ),
                defaultData<GroupReservationEventLink>().copy(
                    name = "Link 2",
                    link = "https://www.google.com"
                )
        ),
        eventImages = listOf(
                defaultData<GroupReservationEventImage>().copy(
                    name = "Image 1",
                    link = "image link 1"
                ),
                defaultData<GroupReservationEventImage>().copy(
                    name = "Image 2",
                    link = "image link 2"
                ),
        ),
        eventStartDate = 0,
        eventEndDate = DateUtils.getDayFromToday(1).timeInMillis,
        isActive = true,
        hotels = listOf(
            groupReservationHotel(
                propertyId = "ABCDE",
                overriddenStartDate = 123,
                overriddenEndDate = 456
            ),
            groupReservationHotel(
                propertyId = "FGHIJ",
                overriddenStartDate = 700,
                overriddenEndDate = 800
            ),
            groupReservationHotel(
                propertyId = "KLMNO",
                overriddenStartDate = 900,
                overriddenEndDate = 1000
            )
        )
    )

    private val expiredModel: GroupReservationModel = GroupReservationModel(
            eventId = "12345",
            eventType = GroupsReslinkType.RESLINK_GROUP,
            eventName = "Title",
            eventDescription = "Description",
            eventLinks = listOf(
                    defaultData<GroupReservationEventLink>().copy(
                            name = "Link 1",
                            link = "https://www.google.com"
                    ),
                    defaultData<GroupReservationEventLink>().copy(
                            name = "Link 2",
                            link = "https://www.google.com"
                    )
            ),
            eventImages = listOf(
                    defaultData<GroupReservationEventImage>().copy(
                            name = "Image 1",
                            link = "image link 1"
                    ),
                    defaultData<GroupReservationEventImage>().copy(
                            name = "Image 2",
                            link = "image link 2"
                    ),
            ),
            eventStartDate = 0,
            eventEndDate = DateUtils.getDayFromToday(-1).timeInMillis,
            isActive = true,
            hotels = listOf(
                    groupReservationHotel(
                            propertyId = "ABCDE",
                            overriddenStartDate = 123,
                            overriddenEndDate = 456
                    ),
                    groupReservationHotel(
                            propertyId = "FGHIJ",
                            overriddenStartDate = 700,
                            overriddenEndDate = 800
                    ),
                    groupReservationHotel(
                            propertyId = "KLMNO",
                            overriddenStartDate = 900,
                            overriddenEndDate = 1000
                    )
            )
    )

    private val inactiveModel: GroupReservationModel = GroupReservationModel(
            eventId = "12345",
            eventType = GroupsReslinkType.RESLINK_GROUP,
            eventName = "Title",
            eventDescription = "Description",
            eventLinks = listOf(
                    defaultData<GroupReservationEventLink>().copy(
                            name = "Link 1",
                            link = "https://www.google.com"
                    ),
                    defaultData<GroupReservationEventLink>().copy(
                            name = "Link 2",
                            link = "https://www.google.com"
                    )
            ),
            eventImages = listOf(
                    defaultData<GroupReservationEventImage>().copy(
                            name = "Image 1",
                            link = "image link 1"
                    ),
                    defaultData<GroupReservationEventImage>().copy(
                            name = "Image 2",
                            link = "image link 2"
                    ),
            ),
            eventStartDate = 0,
            eventEndDate = DateUtils.getDayFromToday(1).timeInMillis,
            isActive = false,
            hotels = listOf(
                    groupReservationHotel(
                            propertyId = "ABCDE",
                            overriddenStartDate = 123,
                            overriddenEndDate = 456
                    ),
                    groupReservationHotel(
                            propertyId = "FGHIJ",
                            overriddenStartDate = 700,
                            overriddenEndDate = 800
                    ),
                    groupReservationHotel(
                            propertyId = "KLMNO",
                            overriddenStartDate = 900,
                            overriddenEndDate = 1000
                    )
            )
    )

    private val noAvailabilityModel: GroupReservationModel = GroupReservationModel(
            eventId = "12345",
            eventType = GroupsReslinkType.RESLINK_GROUP,
            eventName = "Title",
            eventDescription = "Description",
            eventLinks = listOf(
                    GroupReservationEventLink(
                            name = "Link 1",
                            link = "https://www.google.com"
                    ),
                    GroupReservationEventLink(
                            name = "Link 2",
                            link = "https://www.google.com"
                    )
            ),
            eventImages = emptyList(),
            eventStartDate = 0,
            eventEndDate = DateUtils.getDayFromToday(1).timeInMillis,
            isActive = true,
            hotels = emptyList()
    )

    private val expiredNoAvailabilityModel: GroupReservationModel = GroupReservationModel(
            eventId = "12345",
            eventType = GroupsReslinkType.RESLINK_GROUP,
            eventName = "Title",
            eventDescription = "Description",
            eventLinks = listOf(
                    GroupReservationEventLink(
                            name = "Link 1",
                            link = "https://www.google.com"
                    ),
                    GroupReservationEventLink(
                            name = "Link 2",
                            link = "https://www.google.com"
                    )
            ),
            eventImages = emptyList(),
            eventStartDate = 0,
            eventEndDate = DateUtils.getDayFromToday(-1).timeInMillis,
            isActive = true,
            hotels = emptyList()
    )

    override fun viewModelProvider(): GroupReservationViewModel = GroupReservationViewModel(
        groupReservationsRepository = groupReservationsRepository,
        bookingRepository = bookingRepository,
        featureFlagRepository = featureFlagRepository,
        dateResolver = dateResolver,
        contentResolver = contentResolver,
        wishlistRepository = wishlistRepository,
        userRepository = userRepository,
        propertyRepository = propertyRepository,
        recentViewedRepository = recentViewedRepository,
        brandInfo = brandInfo,
        authManager = authManager,
        analytics = analytics
    )

    @Test
    fun `given we navigate to the group reservation view, when we load group event details unsuccessfully, then an error is displayed`() {
        every {
            groupReservationsRepository.getEventDetails("12345", GroupsReslinkType.RESLINK_GROUP)
        } returns mockModelStateError()

        setupViewModel()

        viewModel.fetchEventDetails("12345", eventType)

        verifyEvent(
            GroupReservationLandingEvents.DisplayErrorMessage(
                    contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
            )
        )
    }

    @Test
    fun `given we navigate to the group reservation view, when we load group event details successfully but fail to load property info, then an error is displayed`() {
        every {
            groupReservationsRepository.getEventDetails("12345", GroupsReslinkType.RESLINK_GROUP)
        } returns mockModelStateSuccess(
            minimumStateModel
        )
        every {
            propertyRepository.getPropertyInformation(listOf("ABCDE"), any(), any())
        } returns mockModelStateError()

        setupViewModel()

        viewModel.fetchEventDetails("12345", eventType)

        verifyEvent(
            GroupReservationLandingEvents.DisplayErrorMessage(
                    contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
            )
        )
    }

    @Test
    fun `given we navigate to the group reservation view, when we load group event details successfully, then the view state is updated`() {
        every {
            groupReservationsRepository.getEventDetails("12345", GroupsReslinkType.RESLINK_GROUP)
        } returns mockModelStateSuccess(
            maximumStateModel
        )
        setupGroupsMaximumEventMocks()
        every {
            dateResolver.dateToString(any(), R.string.GROUP_BOOKING_DATE_WITH_YEAR_WITHOUT_WEEKDAY)
        } returnsMany listOf("Thursday, January 1, 1970", "Monday, January 2, 1970")

        setupViewModel()

        viewModel.fetchEventDetails("12345", eventType)

        currentState.isLoading isEqualTo false
        currentState.eventName isEqualTo "Title"

        val headerItem = (currentState.items[0] as GroupReservationLandingImageHeaderItem)
        headerItem.eventImages.size isEqualTo 2

        val detailsItem = (currentState.items[1] as GroupReservationLandingDetailsItem)
        detailsItem.eventName isEqualTo "Title"
        detailsItem.eventStartDate isEqualTo "Thursday, January 1, 1970 - Monday, January 2, 1970"
        detailsItem.eventDescription isEqualTo "Description"
        detailsItem.primaryEventLink?.name isEqualTo "Link 1"
        detailsItem.secondaryEventLink?.name isEqualTo "Link 2"
    }

    @Test
    fun `given we navigate to the group reservation view, when we tap a link in the event details, then we navigate to that link in the browser`() {
        every {
            groupReservationsRepository.getEventDetails("12345", GroupsReslinkType.RESLINK_GROUP)
        } returns mockModelStateSuccess(
            maximumStateModel
        )
        setupGroupsMaximumEventMocks()

        setupViewModel()

        viewModel.fetchEventDetails("12345", eventType)

        val detailsItem = (currentState.items[1] as GroupReservationLandingDetailsItem)
        val primaryLinkURL = detailsItem.primaryEventLink?.link!!
        detailsItem.onLinkClicked(primaryLinkURL)

        verifyEvent(
            GroupReservationLandingEvents.OpenLink(primaryLinkURL)
        )
    }

    @Test
    fun `given we navigate to the group reservation view, when the event is loaded, then we see relevant property detail cards`() {
        every {
            groupReservationsRepository.getEventDetails("12345", GroupsReslinkType.RESLINK_GROUP)
        } returns mockModelStateSuccess(
            maximumStateModel
        )
        setupGroupsMaximumEventMocks()

        setupViewModel()

        viewModel.fetchEventDetails("12345", eventType)

        currentState.items.filterIsInstance<GroupReservationHotelTileItem>().size isEqualTo 3
    }

    @Test
    fun `given we navigate to the group reservation view, when the event is loaded with an eligible property, then a hotel info card should be populated`() {
        every {
            groupReservationsRepository.getEventDetails("12345", GroupsReslinkType.RESLINK_GROUP)
        } returns mockModelStateSuccess(
            minimumStateModel
        )
        mockMinimumStatePropertyInfo()

        setupViewModel()

        viewModel.fetchEventDetails("12345", eventType)

        val hotelCardItem = currentState.items.filterIsInstance<GroupReservationHotelTileItem>().first()

        hotelCardItem.hotelName isEqualTo "Test Property"
        hotelCardItem.bookByDate?.toInt() isEqualTo 123
        hotelCardItem.rate isEqualTo 300.0
    }

    @Test
    fun `given we navigate to the group reservation view, and the wishlist feature flags is enabled, then hotel cards should show the wishlist icon`() {
        every {
            groupReservationsRepository.getEventDetails("12345", GroupsReslinkType.RESLINK_GROUP)
        } returns mockModelStateSuccess(
                minimumStateModel
        )
        mockMinimumStatePropertyInfo()

        setupViewModel()

        viewModel.fetchEventDetails("12345", eventType)
    }

    @Test
    fun `given we navigate to the group reservation view, and the wishlist feature flag is disabled, then hotel cards should not show the wishlist icon`() {
        every {
            groupReservationsRepository.getEventDetails("12345", GroupsReslinkType.RESLINK_GROUP)
        } returns mockModelStateSuccess(
                minimumStateModel
        )
        mockMinimumStatePropertyInfo()

        setupViewModel()

        viewModel.fetchEventDetails("12345", eventType)
    }

    @Test
    fun `given we navigate to the group reservation view, when we select a property rate, then we are navigated to room list for that property`() {
        every {
            groupReservationsRepository.getEventDetails("12345", GroupsReslinkType.RESLINK_GROUP)
        } returns mockModelStateSuccess(
            maximumStateModel
        )
        setupGroupsMaximumEventMocks()

        setupViewModel()
        viewModel.fetchEventDetails("12345", eventType)
        val hotelCardItem = currentState.items.filterIsInstance<GroupReservationHotelTileItem>().first()
        viewModel.onViewRateButtonClicked(hotelCardItem)

        verifyEvent(
            GroupReservationLandingEvents.NavigateToRoomList
        )
    }

    @Test
    fun `given the user is not logged in, when the user clicks the wishlist save icon, then the login to save bottomsheet is displayed`() {
        setupWishlistMocks()

        coEvery {
            authManager.customerIdFlow
        } returns flowOf("")

        setupWishlistData()

        setupViewModel()

        viewModel.fetchEventDetails("12345", eventType)
        val hotelCardItem = currentState.items.filterIsInstance<GroupReservationHotelTileItem>().first()
        viewModel.onFavoriteClicked(hotelCardItem)

        verifyEvent(GroupReservationLandingEvents.NavigateToWishListPrompt)
    }

    @Test
    fun `given the user is logged in and there is no default wishlist, when the user clicks the wishlist save icon, then the create wishlist bottomsheet is displayed`() {
        setupWishlistMocks()

        coEvery {
            authManager.customerIdFlow
        } returns flowOf("customer_id")

        setupWishlistData()

        setupViewModel()

        viewModel.fetchEventDetails("12345", eventType)
        val hotelCardItem = currentState.items.filterIsInstance<GroupReservationHotelTileItem>().first()
        viewModel.onFavoriteClicked(hotelCardItem)

        verifyEvent(GroupReservationLandingEvents.NavigateToCreateWishList("ABCDE", WishListMode.VIEW))
    }

    @Test
    fun `given the user is logged in and there is a default wishlist, when the user clicks the wishlist save icon, then the confirmation mewssage is displayed`() {
        setupWishlistMocks()

        coEvery {
            authManager.customerIdFlow
        } returns flowOf("customer_id")

        val propertyInfoModelState: MRTModelState<PropertyInfoModel> = mockk()
        coEvery {
            propertyRepository.getPropertyInformation(any<String>())
        } returns propertyInfoModelState

        every {
            propertyInfoModelState.observe(any(), any())
        } returns flowOf(
            LoadingState.Success(defaultData<PropertyInfoModel>().copy(isMaxHotel = false))
        )

        setupWishlistData("1")

        setupViewModel()

        viewModel.fetchEventDetails("12345", eventType)
        val hotelCardItem =
            currentState.items.filterIsInstance<GroupReservationHotelTileItem>().first()
        viewModel.onFavoriteClicked(hotelCardItem)

        verifyEvent(GroupReservationLandingEvents.DisplayWishlistSavedMessage("wishlist", "ABCDE", ""))
    }

    @Test
    fun `given we navigate to the group reservation view, when we tap on a listed property, we navigate to hotel details`() {
        every {
            groupReservationsRepository.getEventDetails("12345", GroupsReslinkType.RESLINK_GROUP)
        } returns mockModelStateSuccess(
            maximumStateModel
        )
        setupGroupsMaximumEventMocks()

        setupViewModel()
        viewModel.fetchEventDetails("12345", eventType)
        val hotelCardItem = currentState.items.filterIsInstance<GroupReservationHotelTileItem>().first()
        viewModel.onHotelCardClicked(hotelCardItem)

        verifyEvent(
            GroupReservationLandingEvents.NavigateToHotelDetails
        )
    }

    @Test
    fun `given we navigate to the group reservation view, when the event has expired, then an inactive error message is shown`() {
        every {
            groupReservationsRepository.getEventDetails("12345", GroupsReslinkType.RESLINK_GROUP)
        } returns mockModelStateSuccess(
                expiredModel
        )
        setupGroupsMaximumEventMocks()

        setupViewModel()
        viewModel.fetchEventDetails("12345", eventType)
        val eventErrorItem = currentState.items.filterIsInstance<GroupReservationLandingErrorItem>().first()
        eventErrorItem.errorTitle isEqualTo contentResolver.getString(R.string.GROUP_RESERVATIONS_ERROR_INACTIVE_TITLE)
    }

    @Test
    fun `given we navigate to the group reservation view, when the event is not active, then an inactive error message is shown`() {
        every {
            groupReservationsRepository.getEventDetails("12345", GroupsReslinkType.RESLINK_GROUP)
        } returns mockModelStateSuccess(
                inactiveModel
        )
        setupGroupsMaximumEventMocks()

        setupViewModel()
        viewModel.fetchEventDetails("12345", eventType)
        val eventErrorItem = currentState.items.filterIsInstance<GroupReservationLandingErrorItem>().first()
        eventErrorItem.errorTitle isEqualTo contentResolver.getString(R.string.GROUP_RESERVATIONS_ERROR_INACTIVE_TITLE)
    }

    @Test fun `given we navigate to the group reservation view, when no hotel information is provided, then an availability error message is shown`() {
        every {
            groupReservationsRepository.getEventDetails("12345", GroupsReslinkType.RESLINK_GROUP)
        } returns mockModelStateSuccess(
                noAvailabilityModel
        )
        setupGroupsMaximumEventMocks()

        setupViewModel()
        viewModel.fetchEventDetails("12345", eventType)
        val eventErrorItem = currentState.items.filterIsInstance<GroupReservationLandingErrorItem>().first()
        eventErrorItem.errorTitle isEqualTo contentResolver.getString(R.string.GROUP_RESERVATIONS_ERROR_AVAILABILITY_TITLE)
    }

    @Test fun `given we navigate to the group reservation view, when an event is expired AND has no hotel information, then an inactive error message is shown`() {
        every {
            groupReservationsRepository.getEventDetails("12345", GroupsReslinkType.RESLINK_GROUP)
        } returns mockModelStateSuccess(
                expiredNoAvailabilityModel
        )
        setupGroupsMaximumEventMocks()

        setupViewModel()
        viewModel.fetchEventDetails("12345", eventType)
        val eventErrorItem = currentState.items.filterIsInstance<GroupReservationLandingErrorItem>().first()
        eventErrorItem.errorTitle isEqualTo contentResolver.getString(R.string.GROUP_RESERVATIONS_ERROR_INACTIVE_TITLE)
    }

    /**
     * Helper to create a [GroupReservationHotel] with everything needed for a success response from the builder.
     */
    private fun groupReservationHotel(
        propertyId: String,
        overriddenStartDate: Long,
        overriddenEndDate: Long
    ): GroupReservationHotel {
        return GroupReservationHotel(
            propertyId = propertyId,
            groupCodes = listOf("1"),
            overriddenStartDate = overriddenStartDate,
            overriddenEndDate = overriddenEndDate,
            miniHotelDetails = listOf(
                GroupReservationMiniHotelInfo(
                    bookByDate = 123,
                    isHousingProtected = false,
                    rates = listOf(
                        GroupReservationRate(
                            amounts = listOf(
                                GroupReservationRateAmount(
                                    currency = "USD",
                                    amount = 300.0,
                                    decimal = 0
                                )
                            ),
                            groupCode = "0",
                            startDate = 123,
                            endDate = 456
                        )
                    )
                )
            )
        )
    }

    private fun mockMinimumStatePropertyInfo() {
        every {
            propertyRepository.getPropertyInformation(listOf("ABCDE"), any(), any())
        } returns mockModelStateSuccess(
            listOf(
                defaultData<PropertyInfoModel>().copy(
                    propertyCode = "ABCDE",
                    propertyName = "Test Property"
                )
            )
        )
        every { propertyRepository.getMedia("ABCDE") } returns mockModelStateSuccess(
            defaultData<PropertyMediaModel>()
        )
    }

    private fun setupGroupsMaximumEventMocks() {
        every {
            propertyRepository.getPropertyInformation(
                listOf("ABCDE", "FGHIJ", "KLMNO"), any(),
                any()
            )
        } returns mockModelStateSuccess(
            listOf(
                defaultData<PropertyInfoModel>().copy(
                    propertyCode = "ABCDE",
                    propertyName = "Test Property"
                ),
                defaultData<PropertyInfoModel>().copy(
                    propertyCode = "FGHIJ",
                    propertyName = "Test Property 2"
                ),
                defaultData<PropertyInfoModel>().copy(
                    propertyCode = "KLMNO",
                    propertyName = "Test Property 3"
                )
            )
        )
        every { propertyRepository.getMedia("ABCDE") } returns mockModelStateSuccess(
            defaultData<PropertyMediaModel>()
        )
        every { propertyRepository.getMedia("FGHIJ") } returns mockModelStateSuccess(
            defaultData<PropertyMediaModel>()
        )
        every { propertyRepository.getMedia("KLMNO") } returns mockModelStateSuccess(
            defaultData<PropertyMediaModel>()
        )
    }

    private fun setupWishlistData(wishlistId: String = UUID.randomUUID().toString()) {
        every { wishlistRepository.getDefaultWishListId() } returns "1"
        val userWishlistModel = defaultData<UserWishlistModel>().copy(
            wishlistList = listOf(
                UserWishlist(
                    wishlistId = wishlistId,
                    name = "wishlist",
                    startDate = Date(0L),
                    endDate = Date(0L),
                    numRooms = 5,
                    numGuests = 5,
                    properties = listOf("marriott")
                )
            )
        )
        every { wishlistRepository.userWishlist } returns mockCustomerModelStateSuccess(
            userWishlistModel
        )
    }

    private fun setupWishlistMocks() {
        every {
            groupReservationsRepository.getEventDetails("12345", GroupsReslinkType.RESLINK_GROUP)
        } returns mockModelStateSuccess(
            maximumStateModel
        )

        setupGroupsMaximumEventMocks()
    }
}

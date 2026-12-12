package com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests

import androidx.lifecycle.SavedStateHandle
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.search.TravelerDetailsModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.booking.BookingSharedPrefsRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view.RoomsAndGuestsDialogFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view.adapter_model.ChildAgeTileItem
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view_model.RoomsAndGuestsAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view_model.RoomsAndGuestsEvents
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view_model.RoomsAndGuestsState
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view_model.RoomsAndGuestsViewModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test
class RoomsAndGuestsViewModelTest :
        MarriottBaseViewModelTest<RoomsAndGuestsState, RoomsAndGuestsEvents, RoomsAndGuestsViewModel>() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val analytics: RoomsAndGuestsAnalytics = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val bookingSharedRepository: BookingSharedPrefsRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val ageHeader = "testString"
    private var savedStateHandle: SavedStateHandle =
            RoomsAndGuestsDialogFragmentArgs(applyChangesToSearch = true).toSavedStateHandle()

    override fun viewModelProvider(): RoomsAndGuestsViewModel =
            RoomsAndGuestsViewModel(
                    bookingRepository = bookingRepository,
                    analytics = analytics,
                    contentResolver = contentResolver,
                    propertyRepository = propertyRepository,
                    bookingSharedPrefsRepository = bookingSharedRepository,
                    configRepository = configRepository,
                    stateHandle = savedStateHandle,
            )

    @Before
    fun setUp() {
        savedStateHandle =
                RoomsAndGuestsDialogFragmentArgs(applyChangesToSearch = true).toSavedStateHandle()
        every { contentResolver.getString(any(), any()) } returns "testString"
        every { contentResolver.getString(any(), any<Any>()) } returns "testString"
        every { contentResolver.getString(R.string.LOWEST_CHILD_AGE_OPTION) } returns "0 to 12 Months"
    }

    @Test
    fun `initial state check`() {
        setupViewModel()
        RoomsAndGuestsState() isEqualTo viewModel.buildInitialState()

        RoomsAndGuestsViewModel.MIN_NUM_ROOMS isEqualTo 1
        RoomsAndGuestsViewModel.MAX_NUM_ROOMS isEqualTo 3
        RoomsAndGuestsViewModel.MIN_NUM_GUEST_PER_ROOM isEqualTo 1
        RoomsAndGuestsViewModel.MAX_NUM_GUEST_PER_ROOM isEqualTo 8
        RoomsAndGuestsViewModel.MIN_NUM_CHILD_PER_ROOM isEqualTo 0

        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 1,
                        totalNumOfGuests = 1,
                        numOfAdults = 1,
                        numOfChildren = 0,
                        isRoomsStepperPlusEnabled = true,
                        isRoomsStepperMinusEnabled = false,
                        isAdultsStepperPlusEnabled = true,
                        isAdultsStepperMinusEnabled = false,
                        isChildrenStepperPlusEnabled = true,
                        isChildrenStepperMinusEnabled = false,
                        isPetsSelected = false,
                        isPetsVisible = false,
                        isChildrenStepperVisible = false,
                        rememberForFutureSearch = false,
                        showPetsNotAllowedMessage = false,
                        travelingWithPetsBodyText = null,
                        childAgeItemList = emptyList()
                )
        )
    }

    @Test
    fun `verify basic events`() {
        setupViewModel()
        viewModel.onCancelClicked()
        viewModel.onTravelingWithPetsInfoClicked()

        verifyEvents(RoomsAndGuestsEvents.OnCancelClicked)
        verifyEvents(RoomsAndGuestsEvents.NavigateTravelingWithPetsInfo)
    }

    @Test
    fun `number of rooms increased from minimum`() {
        setupViewModel()

        1 isEqualTo currentState.numOfRooms
        currentState.isRoomsStepperMinusEnabled.isFalse()
        viewModel.roomCountIncreased(true)
        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 2,
                        totalNumOfGuests = 1,
                        isRoomsStepperMinusEnabled = true,
                        isAdultsStepperPlusEnabled = true,
                        isAdultsStepperMinusEnabled = false
                )
        )
    }

    @Test
    fun `number of adults per room increased from minimum`() {
        setupViewModel()

        1 isEqualTo currentState.totalNumOfGuests
        currentState.isAdultsStepperMinusEnabled.isFalse()
        viewModel.adultCountIncreased(true)
        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 1,
                        totalNumOfGuests = 2,
                        numOfAdults = 2,
                        isRoomsStepperPlusEnabled = true,
                        isRoomsStepperMinusEnabled = false,
                        isAdultsStepperPlusEnabled = true,
                        isAdultsStepperMinusEnabled = true,
                        isChildrenStepperPlusEnabled = true,
                        isChildrenStepperMinusEnabled = false
                )
        )
    }

    @Test
    fun `number of children per room increased from minimum`() {
        every { bookingRepository.booking() } returns flowOf(BookingModel())

        val childAgeOptions = List(18) {
            if (it == 0) {
                contentResolver.getString(R.string.LOWEST_CHILD_AGE_OPTION)
            } else {
                it.toString()
            }
        }

        val childAgeList = List(1) {
            ChildAgeTileItem(ageHeader = ageHeader, ageOptions = childAgeOptions)
        }

        setupViewModel()

        viewModel.setGlobalVars(false)

        1 isEqualTo currentState.totalNumOfGuests
        1 isEqualTo currentState.numOfAdults
        0 isEqualTo currentState.numOfChildren
        currentState.isChildrenStepperMinusEnabled.isFalse()
        currentState.isChildrenStepperPlusEnabled.isTrue()
        currentState.childAgeItemList.isEmpty().isTrue()
        viewModel.childCountIncreased(true)

        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 1,
                        numOfAdults = 1,
                        totalNumOfGuests = 2,
                        numOfChildren = 1,
                        isRoomsStepperPlusEnabled = true,
                        isRoomsStepperMinusEnabled = false,
                        isAdultsStepperPlusEnabled = true,
                        isAdultsStepperMinusEnabled = false,
                        isChildrenStepperPlusEnabled = true,
                        isChildrenStepperMinusEnabled = true,
                        isPetsSelected = false,
                        isPetsVisible = true,
                        isChildrenStepperVisible = true,
                        rememberForFutureSearch = false,
                        showPetsNotAllowedMessage = false,
                        travelingWithPetsBodyText = "",
                        childAgeItemList = childAgeList
                )
        )
    }

    @Test
    fun `number of rooms decreased from maximum`() {
        val bookingModel = BookingModel(
                staging = SearchModel(travelerDetails = TravelerDetailsModel(numberOfRooms = 3))
        )
        every { bookingRepository.booking() } returns flowOf(bookingModel)
        setupViewModel()

        viewModel.setGlobalVars(false)
        3 isEqualTo currentState.numOfRooms
        currentState.isRoomsStepperPlusEnabled.isFalse()
        viewModel.roomCountIncreased(false)
        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 2,
                        totalNumOfGuests = 1,
                        numOfAdults = 1,
                        numOfChildren = 0,
                        isRoomsStepperPlusEnabled = true,
                        isRoomsStepperMinusEnabled = true,
                        isAdultsStepperPlusEnabled = true,
                        isAdultsStepperMinusEnabled = false,
                        isChildrenStepperPlusEnabled = true,
                        isChildrenStepperMinusEnabled = false,
                        isPetsSelected = false,
                        isPetsVisible = true,
                        isChildrenStepperVisible = true,
                        rememberForFutureSearch = false,
                        showPetsNotAllowedMessage = false,
                        travelingWithPetsBodyText = "",
                        childAgeItemList = emptyList()
                )
        )
    }

    @Test
    fun `number of adults per room decreased from maximum`() {
        val bookingModel = BookingModel(
                staging = SearchModel(travelerDetails = TravelerDetailsModel(numberOfGuests = 8))
        )
        every { bookingRepository.booking() } returns flowOf(bookingModel)
        setupViewModel()

        viewModel.setGlobalVars(false)
        8 isEqualTo currentState.totalNumOfGuests
        currentState.isAdultsStepperPlusEnabled.isFalse()
        currentState.isChildrenStepperPlusEnabled.isFalse()
        viewModel.adultCountIncreased(false)
        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 1,
                        totalNumOfGuests = 7,
                        numOfAdults = 7,
                        numOfChildren = 0,
                        isRoomsStepperPlusEnabled = true,
                        isRoomsStepperMinusEnabled = false,
                        isAdultsStepperPlusEnabled = true,
                        isAdultsStepperMinusEnabled = true,
                        isChildrenStepperPlusEnabled = true,
                        isChildrenStepperMinusEnabled = false,
                        isPetsSelected = false,
                        isPetsVisible = true,
                        isChildrenStepperVisible = true,
                        rememberForFutureSearch = false,
                        showPetsNotAllowedMessage = false,
                        travelingWithPetsBodyText = "",
                        childAgeItemList = emptyList()
                )
        )
    }

    @Test
    fun `number of children per room decreased from maximum`() {
        val childAgeOptions = List(18) {
            if (it == 0) {
                contentResolver.getString(R.string.LOWEST_CHILD_AGE_OPTION)
            } else {
                it.toString()
            }
        }

        val childAgeList = List(6) {
            ChildAgeTileItem(ageHeader = ageHeader, ageOptions = childAgeOptions, selectedAge = it + 1)
        }

        val bookingModel = BookingModel(
                search = SearchModel(
                        travelerDetails = TravelerDetailsModel(
                                numberOfGuests = 8,
                                childAges = (1..7).toList()
                        )
                )
        )
        every { bookingRepository.booking() } returns flowOf(bookingModel)
        setupViewModel()
        viewModel.setGlobalVars(false)

        1 isEqualTo currentState.numOfAdults
        7 isEqualTo currentState.numOfChildren
        8 isEqualTo currentState.totalNumOfGuests
        currentState.isAdultsStepperPlusEnabled.isFalse()
        currentState.isAdultsStepperMinusEnabled.isFalse()
        currentState.isChildrenStepperPlusEnabled.isFalse()
        currentState.isChildrenStepperMinusEnabled.isTrue()
        7 isEqualTo currentState.childAgeItemList.size

        viewModel.childCountIncreased(false)

        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 1,
                        totalNumOfGuests = 7,
                        numOfAdults = 1,
                        numOfChildren = 6,
                        isRoomsStepperPlusEnabled = true,
                        isRoomsStepperMinusEnabled = false,
                        isAdultsStepperPlusEnabled = true,
                        isAdultsStepperMinusEnabled = false,
                        isChildrenStepperPlusEnabled = true,
                        isChildrenStepperMinusEnabled = true,
                        childAgeItemList = childAgeList,
                        isPetsSelected = false,
                        isPetsVisible = true,
                        isChildrenStepperVisible = true,
                        rememberForFutureSearch = false,
                        showPetsNotAllowedMessage = false,
                        travelingWithPetsBodyText = ""
                )
        )
    }

    @Test
    fun `number of rooms decreased to minimum`() {
        val bookingModel = BookingModel(
                staging = SearchModel(travelerDetails = TravelerDetailsModel(numberOfRooms = 2))
        )
        every { bookingRepository.booking() } returns flowOf(bookingModel)
        setupViewModel()

        viewModel.setGlobalVars(false)

        2 isEqualTo currentState.numOfRooms
        currentState.isRoomsStepperMinusEnabled.isTrue()
        viewModel.roomCountIncreased(false)
        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 1,
                        totalNumOfGuests = 1,
                        isRoomsStepperPlusEnabled = true,
                        isRoomsStepperMinusEnabled = false,
                        isAdultsStepperPlusEnabled = true,
                        isAdultsStepperMinusEnabled = false,
                        isChildrenStepperPlusEnabled = true,
                        isChildrenStepperMinusEnabled = false,
                        isPetsSelected = false,
                        isPetsVisible = true,
                        isChildrenStepperVisible = true,
                        rememberForFutureSearch = false,
                        showPetsNotAllowedMessage = false,
                        travelingWithPetsBodyText = "",
                        childAgeItemList = emptyList()
                )
        )
    }

    @Test
    fun `number of adults per room decreased to minimum`() {
        val bookingModel = BookingModel(
                staging = SearchModel(travelerDetails = TravelerDetailsModel(numberOfGuests = 2))
        )
        every { bookingRepository.booking() } returns flowOf(bookingModel)
        setupViewModel()

        viewModel.setGlobalVars(false)

        2 isEqualTo currentState.totalNumOfGuests
        currentState.isAdultsStepperMinusEnabled.isTrue()
        viewModel.adultCountIncreased(false)
        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 1,
                        totalNumOfGuests = 1,
                        isRoomsStepperPlusEnabled = true,
                        isRoomsStepperMinusEnabled = false,
                        isAdultsStepperPlusEnabled = true,
                        isAdultsStepperMinusEnabled = false,
                        isChildrenStepperPlusEnabled = true,
                        isChildrenStepperMinusEnabled = false,
                        isPetsSelected = false,
                        isPetsVisible = true,
                        isChildrenStepperVisible = true,
                        rememberForFutureSearch = false,
                        showPetsNotAllowedMessage = false,
                        travelingWithPetsBodyText = "",
                        childAgeItemList = emptyList()
                )
        )
    }

    @Test
    fun `number of children per room decreased to minimum`() {
        val bookingModel = BookingModel(
                search = SearchModel(
                        travelerDetails = TravelerDetailsModel(
                                numberOfGuests = 2,
                                childAges = listOf(1)
                        )
                )
        )
        every { bookingRepository.booking() } returns flowOf(bookingModel)
        setupViewModel()
        viewModel.setGlobalVars(false)

        1 isEqualTo currentState.numOfAdults
        1 isEqualTo currentState.numOfChildren
        2 isEqualTo currentState.totalNumOfGuests
        1 isEqualTo currentState.childAgeItemList.size
        currentState.isChildrenStepperMinusEnabled.isTrue()

        viewModel.childCountIncreased(false)

        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 1,
                        totalNumOfGuests = 1,
                        numOfAdults = 1,
                        numOfChildren = 0,
                        isRoomsStepperPlusEnabled = true,
                        isRoomsStepperMinusEnabled = false,
                        isAdultsStepperPlusEnabled = true,
                        isAdultsStepperMinusEnabled = false,
                        isChildrenStepperPlusEnabled = true,
                        isChildrenStepperMinusEnabled = false,
                        childAgeItemList = emptyList(),
                        isPetsSelected = false,
                        isPetsVisible = true,
                        isChildrenStepperVisible = true,
                        rememberForFutureSearch = false,
                        showPetsNotAllowedMessage = false,
                        travelingWithPetsBodyText = ""
                )
        )
    }

    @Test
    fun `number of rooms increased to maximum`() {
        val bookingModel = BookingModel(
                staging = SearchModel(travelerDetails = TravelerDetailsModel(numberOfRooms = 2))
        )
        every { bookingRepository.booking() } returns flowOf(bookingModel)
        setupViewModel()

        viewModel.setGlobalVars(false)

        2 isEqualTo currentState.numOfRooms
        currentState.isRoomsStepperPlusEnabled.isTrue()
        viewModel.roomCountIncreased(true)
        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 3,
                        totalNumOfGuests = 1,
                        isRoomsStepperPlusEnabled = false,
                        isRoomsStepperMinusEnabled = true,
                        isAdultsStepperPlusEnabled = true,
                        isAdultsStepperMinusEnabled = false,
                        isChildrenStepperPlusEnabled = true,
                        isChildrenStepperMinusEnabled = false,
                        isPetsSelected = false,
                        isPetsVisible = true,
                        isChildrenStepperVisible = true,
                        rememberForFutureSearch = false,
                        showPetsNotAllowedMessage = false,
                        travelingWithPetsBodyText = "",
                        childAgeItemList = emptyList()
                )
        )
    }

    @Test
    fun `number of adults per room increased to maximum`() {
        val bookingModel = BookingModel(
                staging = SearchModel(travelerDetails = TravelerDetailsModel(numberOfGuests = 7))
        )
        every { bookingRepository.booking() } returns flowOf(bookingModel)
        setupViewModel()

        viewModel.setGlobalVars(false)

        7 isEqualTo currentState.totalNumOfGuests
        7 isEqualTo currentState.numOfAdults
        currentState.isAdultsStepperPlusEnabled.isTrue()
        viewModel.adultCountIncreased(true)
        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 1,
                        totalNumOfGuests = 8,
                        numOfAdults = 8,
                        isRoomsStepperPlusEnabled = true,
                        isRoomsStepperMinusEnabled = false,
                        isAdultsStepperPlusEnabled = false,
                        isAdultsStepperMinusEnabled = true,
                        isChildrenStepperPlusEnabled = false,
                        isChildrenStepperMinusEnabled = false,
                        isPetsSelected = false,
                        isPetsVisible = true,
                        isChildrenStepperVisible = true,
                        rememberForFutureSearch = false,
                        showPetsNotAllowedMessage = false,
                        travelingWithPetsBodyText = "",
                        childAgeItemList = emptyList()
                )
        )
    }

    @Test
    fun `number of children per room increased to maximum`() {
        val childAgeOptions = List(18) {
            if (it == 0) {
                contentResolver.getString(R.string.LOWEST_CHILD_AGE_OPTION)
            } else {
                it.toString()
            }
        }

        val childAgeList = listOf(
                ChildAgeTileItem(ageHeader = ageHeader, ageOptions = childAgeOptions, selectedAge = 1),
                ChildAgeTileItem(ageHeader = ageHeader, ageOptions = childAgeOptions, selectedAge = 2),
                ChildAgeTileItem(ageHeader = ageHeader, ageOptions = childAgeOptions, selectedAge = 3),
                ChildAgeTileItem(ageHeader = ageHeader, ageOptions = childAgeOptions, selectedAge = 4),
                ChildAgeTileItem(ageHeader = ageHeader, ageOptions = childAgeOptions, selectedAge = 5),
                ChildAgeTileItem(ageHeader = ageHeader, ageOptions = childAgeOptions, selectedAge = 6),
                ChildAgeTileItem(ageHeader = ageHeader, ageOptions = childAgeOptions, selectedAge = -1)
        )

        val bookingModel = BookingModel(
                search = SearchModel(
                        travelerDetails = TravelerDetailsModel(
                                numberOfGuests = 7,
                                childAges = (1..6).toList()
                        )
                )
        )
        every { bookingRepository.booking() } returns flowOf(bookingModel)
        setupViewModel()
        viewModel.setGlobalVars(false)

        1 isEqualTo currentState.numOfAdults
        6 isEqualTo currentState.numOfChildren
        7 isEqualTo currentState.totalNumOfGuests
        6 isEqualTo currentState.childAgeItemList.size
        currentState.isAdultsStepperPlusEnabled.isTrue()
        currentState.isAdultsStepperMinusEnabled.isFalse()
        currentState.isChildrenStepperPlusEnabled.isTrue()
        currentState.isChildrenStepperMinusEnabled.isTrue()
        viewModel.childCountIncreased(true)

        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 1,
                        totalNumOfGuests = 8,
                        numOfAdults = 1,
                        numOfChildren = 7,
                        isRoomsStepperPlusEnabled = true,
                        isRoomsStepperMinusEnabled = false,
                        isAdultsStepperPlusEnabled = false,
                        isAdultsStepperMinusEnabled = false,
                        isChildrenStepperPlusEnabled = false,
                        isChildrenStepperMinusEnabled = true,
                        childAgeItemList = childAgeList,
                        isPetsSelected = false,
                        isPetsVisible = true,
                        isChildrenStepperVisible = true,
                        rememberForFutureSearch = false,
                        showPetsNotAllowedMessage = false,
                        travelingWithPetsBodyText = ""
                )
        )
    }

    @Test
    fun `verify select child age dropdown list`() {
        val childAgeOptions = List(18) {
            if (it == 0) {
                contentResolver.getString(R.string.LOWEST_CHILD_AGE_OPTION)
            } else {
                it.toString()
            }
        }

        val expected = listOf(
                ChildAgeTileItem(
                        ageHeader = ageHeader,
                        ageOptions = childAgeOptions
                )
        )

        setupViewModel()

        viewModel.childCountIncreased(true)
        currentState.childAgeItemList.isEmpty().isFalse()
        currentState.childAgeItemList.forEachIndexed { index, item ->
            item.ageHeader isEqualTo expected[index].ageHeader
            item.ageOptions isEqualTo expected[index].ageOptions
        }
    }

    @Test
    fun `dynamic stepper state for adults and children`() {
        val childAgeOptions = List(18) {
            if (it == 0) {
                contentResolver.getString(R.string.LOWEST_CHILD_AGE_OPTION)
            } else {
                it.toString()
            }
        }

        val childAgeList = listOf(
                ChildAgeTileItem(ageHeader = ageHeader, ageOptions = childAgeOptions, selectedAge = 1),
                ChildAgeTileItem(ageHeader = ageHeader, ageOptions = childAgeOptions, selectedAge = 2),
                ChildAgeTileItem(ageHeader = ageHeader, ageOptions = childAgeOptions, selectedAge = 3),
                ChildAgeTileItem(ageHeader = ageHeader, ageOptions = childAgeOptions, selectedAge = 4)
        )
        val bookingModel = BookingModel(
                search = SearchModel(
                        travelerDetails = TravelerDetailsModel(
                                numberOfGuests = 7,
                                childAges = (1..5).toList()
                        )
                )
        )
        every { bookingRepository.booking() } returns flowOf(bookingModel)
        setupViewModel()
        viewModel.setGlobalVars(false)

        2 isEqualTo currentState.numOfAdults
        5 isEqualTo currentState.numOfChildren
        currentState.isAdultsStepperPlusEnabled.isTrue()
        currentState.isAdultsStepperMinusEnabled.isTrue()
        currentState.isChildrenStepperPlusEnabled.isTrue()
        currentState.isChildrenStepperMinusEnabled.isTrue()

        viewModel.adultCountIncreased(true)
        currentState.isChildrenStepperPlusEnabled.isFalse()
        currentState.isAdultsStepperPlusEnabled.isFalse()

        viewModel.childCountIncreased(false)

        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 1,
                        totalNumOfGuests = 7,
                        numOfAdults = 3,
                        numOfChildren = 4,
                        isRoomsStepperPlusEnabled = true,
                        isRoomsStepperMinusEnabled = false,
                        isAdultsStepperPlusEnabled = true,
                        isAdultsStepperMinusEnabled = true,
                        isChildrenStepperPlusEnabled = true,
                        isChildrenStepperMinusEnabled = true,
                        childAgeItemList = childAgeList,
                        isPetsSelected = false,
                        isPetsVisible = true,
                        isChildrenStepperVisible = true,
                        rememberForFutureSearch = false,
                        showPetsNotAllowedMessage = false,
                        travelingWithPetsBodyText = ""
                )
        )
    }

    @Test
    fun `display error when no age is selected`() {
        setupViewModel()

        viewModel.childCountIncreased(true)
        currentState.childAgeItemList.isEmpty().isFalse()
        currentState.childAgeItemList.forEach {
            it.childAgeSelectionLD.value isEqualTo -1
        }
        viewModel.onApplyClicked()
        verifyEvents(RoomsAndGuestsEvents.DisplayChildAgesNotSelected)
    }

    @Test
    fun `pet tile is visible with no property code`() {
        every {
            contentResolver.getString(R.string.TRAVELING_WITH_PET_BODY_MORE_INFO)
        } returns "More Info"
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        setupViewModel()

        viewModel.setGlobalVars(false)

        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 1,
                        totalNumOfGuests = 1,
                        numOfAdults = 1,
                        numOfChildren = 0,
                        isRoomsStepperPlusEnabled = true,
                        isRoomsStepperMinusEnabled = false,
                        isAdultsStepperPlusEnabled = true,
                        isAdultsStepperMinusEnabled = false,
                        isChildrenStepperPlusEnabled = true,
                        isChildrenStepperMinusEnabled = false,
                        isPetsSelected = false,
                        isPetsVisible = true,
                        isChildrenStepperVisible = true,
                        rememberForFutureSearch = false,
                        showPetsNotAllowedMessage = false,
                        travelingWithPetsBodyText = "More Info",
                        childAgeItemList = emptyList()
                )
        )
    }

    @Test
    fun `pet tile is visible with property code and pet is allowed`() {
        every {
            contentResolver.getString(R.string.TRAVELING_WITH_PET_BODY_MORE_INFO)
        } returns "More Info"
        val bookingModel = BookingModel(
                staging = SearchModel(
                        area = AreaModel(
                                property = SelectedPropertyModel(
                                        propertyCode = "ABC",
                                        propertyName = "ABC"
                                )
                        )
                )
        )

        every { propertyRepository.getPolicyInformation("ABC").observe(any(), any()) } returns flowOf(
                LoadingState.Success(
                        PropertyPoliciesModel(
                                "ABC", petsAllowed = true, petsPolicyDescription = "abc",
                                petsPolicyNumberAllowed = 2
                        )
                )
        )
        every { bookingRepository.booking() } returns flowOf(bookingModel)
        setupViewModel()

        viewModel.setGlobalVars(true)

        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 1,
                        totalNumOfGuests = 1,
                        numOfAdults = 1,
                        numOfChildren = 0,
                        isRoomsStepperPlusEnabled = true,
                        isRoomsStepperMinusEnabled = false,
                        isAdultsStepperPlusEnabled = true,
                        isAdultsStepperMinusEnabled = false,
                        isChildrenStepperPlusEnabled = true,
                        isChildrenStepperMinusEnabled = false,
                        isPetsSelected = false,
                        isPetsVisible = true,
                        isChildrenStepperVisible = true,
                        rememberForFutureSearch = false,
                        showPetsNotAllowedMessage = false,
                        travelingWithPetsBodyText = "More Info",
                        childAgeItemList = emptyList()
                )
        )
    }

    @Test
    fun `pet tile is not visible with property code, pet is not allowed`() {
        val bookingModel = BookingModel(
                staging = SearchModel(
                        area = AreaModel(
                                property = SelectedPropertyModel(
                                        propertyCode = "ABC",
                                        propertyName = "ABC"
                                )
                        )
                )
        )

        every { propertyRepository.getPolicyInformation("ABC").observe(any(), any()) } returns flowOf(
                LoadingState.Success(PropertyPoliciesModel("ABC"))
        )
        every { bookingRepository.booking() } returns flowOf(bookingModel)
        setupViewModel()

        viewModel.setGlobalVars(true)

        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 1,
                        totalNumOfGuests = 1,
                        numOfAdults = 1,
                        numOfChildren = 0,
                        isRoomsStepperPlusEnabled = true,
                        isRoomsStepperMinusEnabled = false,
                        isAdultsStepperPlusEnabled = true,
                        isAdultsStepperMinusEnabled = false,
                        isChildrenStepperPlusEnabled = true,
                        isChildrenStepperMinusEnabled = false,
                        isPetsSelected = false,
                        isPetsVisible = false,
                        isChildrenStepperVisible = true,
                        rememberForFutureSearch = false,
                        showPetsNotAllowedMessage = true,
                        travelingWithPetsBodyText = "",
                        childAgeItemList = emptyList()
                )
        )
    }

    @Test
    fun `given user selected a property, when property is adult only, then adding child is not visible`() {
        val bookingModel = BookingModel(
                staging = SearchModel(
                        area = AreaModel(
                                property = SelectedPropertyModel(
                                        propertyCode = "ABC",
                                        propertyName = "ABC"
                                )
                        )
                )
        )
        val config = DataDefaults.defaultData<ConfigModel>().copy(adultOnlyProperties = listOf("ABC"))

        every { propertyRepository.getPolicyInformation("ABC").observe(any(), any()) } returns flowOf(
                LoadingState.Success(PropertyPoliciesModel("ABC"))
        )

        every {
            configRepository.config()
        } returns flowOf(config)

        every { bookingRepository.booking() } returns flowOf(bookingModel)
        setupViewModel()

        viewModel.setGlobalVars(true)

        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 1,
                        totalNumOfGuests = 1,
                        numOfAdults = 1,
                        numOfChildren = 0,
                        isRoomsStepperPlusEnabled = true,
                        isRoomsStepperMinusEnabled = false,
                        isAdultsStepperPlusEnabled = true,
                        isAdultsStepperMinusEnabled = false,
                        isChildrenStepperPlusEnabled = true,
                        isChildrenStepperMinusEnabled = false,
                        isPetsSelected = false,
                        isPetsVisible = false,
                        isChildrenStepperVisible = false,
                        rememberForFutureSearch = false,
                        showPetsNotAllowedMessage = false,
                        childAgeItemList = emptyList()
                )
        )
    }

    @Test
    fun `pet tile is visible with property code but property is not prioritized`() {
        every {
            contentResolver.getString(R.string.TRAVELING_WITH_PET_BODY_MORE_INFO)
        } returns "More Info"

        val bookingModel = BookingModel(
                staging = SearchModel(
                        area = AreaModel(
                                property = SelectedPropertyModel(
                                        propertyCode = "ABC",
                                        propertyName = "ABC"
                                )
                        )
                )
        )

        every { propertyRepository.getPolicyInformation("ABC").observe(any(), any()) } returns flowOf(
                LoadingState.Success(PropertyPoliciesModel("ABC"))
        )

        every { bookingRepository.booking() } returns flowOf(bookingModel)
        setupViewModel()

        viewModel.setGlobalVars(false)

        verifyState(
                RoomsAndGuestsState(
                        numOfRooms = 1,
                        totalNumOfGuests = 1,
                        numOfAdults = 1,
                        numOfChildren = 0,
                        isRoomsStepperPlusEnabled = true,
                        isRoomsStepperMinusEnabled = false,
                        isAdultsStepperPlusEnabled = true,
                        isAdultsStepperMinusEnabled = false,
                        isChildrenStepperPlusEnabled = true,
                        isChildrenStepperMinusEnabled = false,
                        isPetsSelected = false,
                        isPetsVisible = true,
                        isChildrenStepperVisible = true,
                        rememberForFutureSearch = false,
                        showPetsNotAllowedMessage = false,
                        travelingWithPetsBodyText = "More Info",
                        childAgeItemList = emptyList()
                )
        )
    }

    @Test
    fun `verify on pet tile toggle change on and off`() {
        every {
            contentResolver.getString(R.string.TRAVELING_WITH_PET_BODY_MORE_INFO)
        } returns "More Info"
        every {
            contentResolver.getString(R.string.TRAVELING_WITH_PET_BODY_FEES)
        } returns "Fees may apply"

        every { bookingRepository.booking() } returns flowOf(BookingModel())
        setupViewModel()

        viewModel.setGlobalVars(false)
        currentState.isPetsVisible.isTrue()
        currentState.isPetsSelected.isFalse()
        currentState.travelingWithPetsBodyText isEqualTo "More Info"

        viewModel.onTravelingWithPetsCheckChanged()
        currentState.isPetsSelected.isTrue()
        currentState.travelingWithPetsBodyText isEqualTo "Fees may apply"

        viewModel.onTravelingWithPetsCheckChanged()
        currentState.isPetsSelected.isFalse()
        currentState.travelingWithPetsBodyText isEqualTo "More Info"
    }

    @Test
    fun `verify on remember for future search checkbox change checked and unchecked`() {
        setupViewModel()

        currentState.rememberForFutureSearch.isFalse()

        viewModel.onRememberForFutureSearchClicked()
        currentState.rememberForFutureSearch.isTrue()

        viewModel.onRememberForFutureSearchClicked()
        currentState.rememberForFutureSearch.isFalse()
    }

    @Test
    fun `verify on apply clicked with traveler details`() {
        val lambdaCapture = slot<TravelerDetailsModel.() -> TravelerDetailsModel>()

        val travelerDetailsModel = TravelerDetailsModel(
                numberOfGuests = 3,
                childAges = listOf(1, 2)
        )

        val updateTravelerDetailsModel = TravelerDetailsModel(
                numberOfRooms = 2,
                numberOfGuests = 3,
                childAges = listOf(1),
                isSearchingWithPets = true
        )

        val startingModel = BookingModel(search = SearchModel(travelerDetails = travelerDetailsModel))

        every { bookingRepository.booking() } returns flowOf(startingModel)

        coEvery {
            bookingRepository.updateTravelerDetails(any<Boolean>(), capture(lambdaCapture))
        } just Runs

        setupViewModel()
        viewModel.setGlobalVars(false)

        viewModel.roomCountIncreased(true)
        viewModel.adultCountIncreased(true)
        viewModel.childCountIncreased(false)
        viewModel.onTravelingWithPetsCheckChanged()
        viewModel.onApplyClicked()

        coVerify {
            bookingRepository.updateTravelerDetails(any<Boolean>(), update = capture(lambdaCapture))
        }

        updateTravelerDetailsModel isEqualTo lambdaCapture.captured.invoke(TravelerDetailsModel())
        verifyEvents(RoomsAndGuestsEvents.OnApplyClicked)
    }

    @Test
    fun `verify on apply clicked booking shared preference changes`() {
        val updateTravelerDetailsModel = TravelerDetailsModel(
                numberOfRooms = 2,
                numberOfGuests = 3,
                childAges = listOf(1),
                isSearchingWithPets = true
        )

        val startingModel = BookingModel(
                search = SearchModel(
                        travelerDetails = TravelerDetailsModel(
                                numberOfGuests = 3,
                                childAges = listOf(1, 2)
                        )
                )
        )

        every { bookingRepository.booking() } returns flowOf(startingModel)

        setupViewModel()
        viewModel.setGlobalVars(false)

        viewModel.roomCountIncreased(true)
        viewModel.adultCountIncreased(true)
        viewModel.childCountIncreased(false)
        viewModel.onTravelingWithPetsCheckChanged()
        viewModel.onRememberForFutureSearchClicked()
        viewModel.onApplyClicked()

        coVerify {
            bookingSharedRepository.setTravelerDetailsModel(updateTravelerDetailsModel)
        }
    }

    @Test
    fun `verify on apply clicked when applyChangesToSearch is true`() {
        savedStateHandle =
                RoomsAndGuestsDialogFragmentArgs(applyChangesToSearch = true).toSavedStateHandle()

        every { bookingRepository.booking() } returns flowOf(BookingModel())

        coEvery {
            bookingRepository.updateTravelerDetails(any<Boolean>(), any())
        } just Runs

        setupViewModel()
        viewModel.setGlobalVars(false)
        viewModel.onApplyClicked()

        coVerify {
            bookingRepository.updateTravelerDetails(true, any())
        }
    }

    @Test
    fun `verify on apply clicked when applyChangesToSearch is false`() {
        savedStateHandle =
                RoomsAndGuestsDialogFragmentArgs(applyChangesToSearch = false).toSavedStateHandle()

        every { bookingRepository.booking() } returns flowOf(BookingModel())

        coEvery {
            bookingRepository.updateTravelerDetails(any<Boolean>(), any())
        } just Runs

        setupViewModel()
        viewModel.setGlobalVars(false)
        viewModel.onApplyClicked()

        coVerify {
            bookingRepository.updateTravelerDetails(false, any())
        }
    }
}

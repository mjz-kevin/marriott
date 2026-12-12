package com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view_model

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.contains
import com.marriott.mrt.core.extensions.getOrEmpty
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.search.TravelerDetailsModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.booking.BookingSharedPrefsRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view.RoomsAndGuestsDialogFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view.adapter_model.ChildAgeTileItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for Rooms & Guests Screen
 */
@HiltViewModel
class RoomsAndGuestsViewModel @Inject constructor(
        private val bookingRepository: BookingRepository,
        private val propertyRepository: PropertyRepository,
        private val analytics: RoomsAndGuestsAnalytics,
        private val bookingSharedPrefsRepository: BookingSharedPrefsRepository,
        private val configRepository: ConfigRepository,
        private val contentResolver: MRTContentResolver,
        stateHandle: SavedStateHandle
) : MarriottBaseViewModel<RoomsAndGuestsState, RoomsAndGuestsEvents>(analytics) {

    companion object {
        private val TAG: String by lazy { RoomsAndGuestsViewModel::class.java.simpleName }
        const val MAX_NUM_ROOMS = 3
        const val MIN_NUM_ROOMS = 1
        const val MAX_NUM_GUEST_PER_ROOM = 8
        const val MIN_NUM_GUEST_PER_ROOM = 1
        const val MIN_NUM_CHILD_PER_ROOM = 0
    }

    private val childAgeOptions = List(18) {
        if (it == 0) {
            contentResolver.getString(R.string.LOWEST_CHILD_AGE_OPTION)
        } else {
            it.toString()
        }
    }

    private val applyChangesToSearch =
        RoomsAndGuestsDialogFragmentArgs.fromSavedStateHandle(stateHandle).applyChangesToSearch
    private var shouldPrioritizeProperty: Boolean = false

    override fun buildInitialState() = RoomsAndGuestsState()

    fun onCancelClicked() {
        sendEvent(RoomsAndGuestsEvents.OnCancelClicked)
        analytics.trackCancelButtonClick()
    }

    fun onRememberForFutureSearchClicked() {
        updateState { copy(rememberForFutureSearch = !currentState.rememberForFutureSearch) }
    }

    fun roomCountIncreased(roomCountIncreased: Boolean) {
        var numOfRooms = currentState.numOfRooms
        if (roomCountIncreased && currentState.numOfRooms < MAX_NUM_ROOMS) {
            numOfRooms++
        } else if (!roomCountIncreased && currentState.numOfRooms > 1) {
            numOfRooms--
        } else {
            TLogger.d(TAG, "Error Adding The Number Of Rooms")
        }
        val (isRoomsStepperPlusEnabled, isRoomsStepperMinusEnabled) = updatedRoomsStepper(
                numOfRooms
        )

        updateState {
            copy(
                    numOfRooms = numOfRooms,
                    isRoomsStepperPlusEnabled = isRoomsStepperPlusEnabled,
                    isRoomsStepperMinusEnabled = isRoomsStepperMinusEnabled
            )
        }
    }

    fun childCountIncreased(childCountIncreased: Boolean) {
        var numOfChildren = currentState.numOfChildren
        val numOfAdult = currentState.numOfAdults

        if (childCountIncreased && numOfChildren < MAX_NUM_GUEST_PER_ROOM - numOfAdult) {
            numOfChildren++
            addChildAgeSelector(numOfChildren)
        } else if (!childCountIncreased && numOfChildren > 0) {
            numOfChildren--
            removeChildAgeSelector()
        } else {
            TLogger.d(TAG, "Error Adding The Number Of Children")
        }

        updateState {
            copy(
                    numOfChildren = numOfChildren,
                    totalNumOfGuests = numOfAdult + numOfChildren
            )
        }
        updateGuestsStepper(numOfChildren, numOfAdult)
    }

    fun childAgeSelected(itemIndex: Int, ageIndex: Int) {
        updateState {
            copy(
                    childAgeItemList = currentState.childAgeItemList.mapIndexed { index, childAgeTileItem ->
                        if (index == itemIndex) {
                            childAgeTileItem.copy(selectedAge = ageIndex)
                        } else { childAgeTileItem }
                    }
            )
        }
    }

    fun adultCountIncreased(adultCountIncreased: Boolean) {
        var numOfAdults = currentState.numOfAdults
        val numOfChildren = currentState.numOfChildren
        if (adultCountIncreased && currentState.numOfAdults < MAX_NUM_GUEST_PER_ROOM - numOfChildren) {
            numOfAdults++
        } else if (!adultCountIncreased && currentState.numOfAdults > 0) {
            numOfAdults--
        } else {
            TLogger.d(TAG, "Error Adding The Number Of Adults")
        }
        updateState {
            copy(
                    numOfAdults = numOfAdults,
                    totalNumOfGuests = numOfAdults + numOfChildren
            )
        }
        updateGuestsStepper(numOfChildren, numOfAdults)
    }

    fun onApplyClicked() {
        viewModelScope.launch {
            getChildAgeList()?.let {
                if (currentState.rememberForFutureSearch) {
                    bookingSharedPrefsRepository.setTravelerDetailsModel(
                            TravelerDetailsModel(
                                    numberOfRooms = currentState.numOfRooms,
                                    numberOfGuests = currentState.totalNumOfGuests,
                                    childAges = it,
                                    isSearchingWithPets = currentState.isPetsSelected
                            )
                    )
                }
                bookingRepository.updateTravelerDetails(shouldSave = applyChangesToSearch) {
                    copy(
                            numberOfRooms = currentState.numOfRooms,
                            numberOfGuests = currentState.totalNumOfGuests,
                            childAges = it,
                            isSearchingWithPets = currentState.isPetsSelected
                    )
                }
                sendEvent(RoomsAndGuestsEvents.OnApplyClicked)

                //To display error message if any child age is not selected
            } ?: sendEvent(RoomsAndGuestsEvents.DisplayChildAgesNotSelected)
            analytics.trackApplyButtonClick()
        }
    }

    fun onTravelingWithPetsInfoClicked() {
        sendEvent(RoomsAndGuestsEvents.NavigateTravelingWithPetsInfo)
    }

    /**
     * Changes Traveling with Pets Switch's body text dependant on switch's state
     */
    fun onTravelingWithPetsCheckChanged() {
        updateState {
            copy(
                    isPetsSelected = !currentState.isPetsSelected,
                    travelingWithPetsBodyText = isTravelingWithPetsBodyText(
                            !currentState.isPetsSelected
                    )
            )
        }
    }

    fun onBookAnotherRoomClicked() {
        viewModelScope.launch {
            val oldBooking = bookingRepository.booking().first()
            val freshBooking = bookingRepository.getFreshBooking()
            val newSearch = freshBooking.search.copy(
                    startDate = oldBooking.search.startDate,
                    endDate = oldBooking.search.endDate,
                    rateNameCodes = oldBooking.search.rateNameCodes,
                    area = freshBooking.search.area.copy(
                            property = oldBooking.search.area.property,
                            offer = oldBooking.search.area.offer
                    )
            )

            val newReservation = freshBooking.reservation.copy(
                    paymentMethodId = oldBooking.reservation.paymentMethodId,
                    confirmation = null,
                    finalCart = null
            )
            val newBooking = freshBooking.copy(search = newSearch, staging = newSearch, reservation = newReservation)
            bookingRepository.resetBooking(newBooking)

            bookingRepository.updateBooking {
                copy(search = newSearch, staging = newSearch, reservation = newReservation)
            }

            sendEvent(RoomsAndGuestsEvents.NavigateToRoomList)
        }
    }

    fun setGlobalVars(shouldPrioritizeProperty: Boolean) {
        this.shouldPrioritizeProperty = shouldPrioritizeProperty
        initializeRoomsAndGuestsSelections()
    }

    private fun initializeRoomsAndGuestsSelections() {
        viewModelScope.launch {
            val booking = bookingRepository.booking().first()
            val isModifyFlow = booking.reservation.isExistingReservation()
            val search = booking.staging
            val totalNumOfGuests = search.numberOfGuests
            val numOfChildren = search.childAges.getOrEmpty().size
            val numberOfAdults = totalNumOfGuests - numOfChildren
            val numOfRoom = search.numberOfRooms
            val isTravelingWithPets = search.isSearchingWithPets
            val isTravelingWithPetsBodyText = isTravelingWithPetsBodyText(isTravelingWithPets)
            updateCoreRoomGuestData(
                numOfRoom = numOfRoom,
                totalNumOfGuests = totalNumOfGuests,
                numOfChildren = numOfChildren,
                numberOfAdults = numberOfAdults
            )
            val isChildrenStepperVisible = booking.propertyCode?.let {
                !configRepository.config().first().adultOnlyProperties.contains(
                        it, ignoreCase = true
                )
            }.getOrTrue()

            val propertyPolicyLoadingState =
                    search.area.property?.propertyCode?.let { propertyCode ->
                        propertyRepository.getPolicyInformation(propertyCode).observeProperty()
                                .filterTerminalValues().first()
                    }

            val isPetsSupported: Boolean = propertyPolicyLoadingState?.takeIf {
                it.isSuccess && shouldPrioritizeProperty
            }?.value()?.let {
                it.petsAllowed && it.hasPetData()
            }.getOrTrue()

            val (isRoomsStepperPlusEnabled, isRoomsStepperMinusEnabled) = updatedRoomsStepper(
                    numOfRoom
            )
            updateGuestsStepper(numOfChildren, numberOfAdults)
            populateChildAgeSelector(search.childAges.getOrEmpty())

            updateState {
                copy(
                        numOfRooms = numOfRoom,
                        totalNumOfGuests = totalNumOfGuests,
                        numOfAdults = numberOfAdults,
                        numOfChildren = numOfChildren,
                        isRoomsStepperPlusEnabled = isRoomsStepperPlusEnabled,
                        isRoomsStepperMinusEnabled = isRoomsStepperMinusEnabled,
                        isAdultsStepperPlusEnabled = isAdultsStepperPlusEnabled,
                        isAdultsStepperMinusEnabled = isAdultsStepperMinusEnabled,
                        isChildrenStepperPlusEnabled = isChildrenStepperPlusEnabled,
                        isChildrenStepperMinusEnabled = isChildrenStepperMinusEnabled,
                        isChildrenStepperVisible = isChildrenStepperVisible,
                        isPetsVisible = isPetsSupported,
                        isPetsSelected = isTravelingWithPets,
                        isRoomsVisible = !isModifyFlow,
                        showPetsNotAllowedMessage = !isPetsSupported,
                        travelingWithPetsBodyText = isTravelingWithPetsBodyText
                )
            }
        }
    }

    /**
     * Updates core room and guest data immediately after loading from booking cache.
     * This is fast (<1ms) because booking().first() reads from StateFlow memory cache.
     *
     * @param numOfRoom Number of rooms from booking
     * @param totalNumOfGuests Total number of guests from booking
     * @param numOfChildren Number of children (derived from childAges list size)
     * @param numberOfAdults Number of adults (totalNumOfGuests - numOfChildren)
     */
    private fun updateCoreRoomGuestData(
        numOfRoom: Int,
        totalNumOfGuests: Int,
        numOfChildren: Int,
        numberOfAdults: Int
    ) {
        updateState {
            copy(
                numOfRooms = numOfRoom,
                totalNumOfGuests = totalNumOfGuests,
                numOfAdults = numberOfAdults,
                numOfChildren = numOfChildren
            )
        }
    }

    private fun isTravelingWithPetsBodyText(isChecked: Boolean) = if (isChecked) {
        contentResolver.getString(R.string.TRAVELING_WITH_PET_BODY_FEES)
    } else {
        contentResolver.getString(R.string.TRAVELING_WITH_PET_BODY_MORE_INFO)
    }

    private fun populateChildAgeSelector(childAges: List<Int>) {
        val childAgeList = childAges.mapIndexed { index, age ->
            ChildAgeTileItem(
                    ageHeader = contentResolver.getString(
                            R.string.CHILD_AGE_REQUIRED, index + 1
                    ),
                    ageOptions = childAgeOptions,
                    selectedAge = age
            )
        }
        updateState { copy(childAgeItemList = childAgeList) }
    }

    private fun updateGuestsStepper(numOfChildren: Int, numberOfAdults: Int) {
        val (isChildrenStepperPlusEnabled, isChildrenStepperMinusEnabled) =
                updatedGuestsStepper(
                        numOfChildren, MAX_NUM_GUEST_PER_ROOM - numberOfAdults,
                        MIN_NUM_CHILD_PER_ROOM
                )
        val (isAdultsStepperPlusEnabled, isAdultsStepperMinusEnabled) =
                updatedGuestsStepper(
                        numberOfAdults, MAX_NUM_GUEST_PER_ROOM - numOfChildren,
                        MIN_NUM_GUEST_PER_ROOM
                )

        updateState {
            copy(
                    isAdultsStepperPlusEnabled = isAdultsStepperPlusEnabled,
                    isAdultsStepperMinusEnabled = isAdultsStepperMinusEnabled,
                    isChildrenStepperPlusEnabled = isChildrenStepperPlusEnabled,
                    isChildrenStepperMinusEnabled = isChildrenStepperMinusEnabled
            )
        }
    }

    private fun removeChildAgeSelector() =
            updateState { copy(childAgeItemList = currentState.childAgeItemList.dropLast(1)) }

    private fun addChildAgeSelector(numOfChildren: Int) {
        var childAgeList = currentState.childAgeItemList
        childAgeList += ChildAgeTileItem(
                ageHeader = contentResolver.getString(R.string.CHILD_AGE_REQUIRED, numOfChildren),
                ageOptions = childAgeOptions
        )
        updateState { copy(childAgeItemList = childAgeList) }
    }

    private fun updatedRoomsStepper(count: Int): Pair<Boolean, Boolean> {
        val stepperMinusEnabled = when (count) {
            MIN_NUM_ROOMS -> false
            else -> true
        }
        val stepperPlusEnabled = when (count) {
            MAX_NUM_ROOMS -> false
            else -> true
        }
        return Pair(stepperPlusEnabled, stepperMinusEnabled)
    }

    private fun updatedGuestsStepper(count: Int, max: Int, min: Int): Pair<Boolean, Boolean> {
        val isNumOfGuestsMaxed = currentState.totalNumOfGuests == MAX_NUM_GUEST_PER_ROOM
        val stepperMinusEnabled = when (count) {
            min -> false
            else -> true
        }
        val stepperPlusEnabled = when {
            isNumOfGuestsMaxed -> false
            count == max -> false
            else -> true
        }
        return Pair(stepperPlusEnabled, stepperMinusEnabled)
    }

    /**
     * Returns the list of selected child ages.
     * If any child age is not selected then returns null
     */
    //todo need to revert this change after using RoomsAndGuestsDialogFragment instead of RoomsAndGuestsFragment
    private fun getChildAgeList(): List<Int>? =
            if (currentState.childAgeItemList.any { it.childAgeSelectionLD.value == -1 }) {
                null
            } else {
                currentState.childAgeItemList.mapNotNull { it.childAgeSelectionLD.value }
            }
}

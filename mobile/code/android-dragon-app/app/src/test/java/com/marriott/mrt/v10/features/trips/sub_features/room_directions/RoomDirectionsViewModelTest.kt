package com.marriott.mrt.v10.features.trips.sub_features.room_directions

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEmptyString
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKey
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeyDetailsModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeysModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsRoomDetailsModel
import com.marriott.mrt.v10.core.repositories.shared_key.SharedKeyRepository
import com.marriott.mrt.v10.core.repositories.shared_key.observeSharedKeyDetails
import com.marriott.mrt.v10.core.repositories.shared_key.observeSharedKeys
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.features.trips.sub_features.room_directions.view_model.RoomDirectionsEvents
import com.marriott.mrt.v10.features.trips.sub_features.room_directions.view_model.RoomDirectionsState
import com.marriott.mrt.v10.features.trips.sub_features.room_directions.view_model.RoomDirectionsViewModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test

class RoomDirectionsViewModelTest :
        MarriottBaseViewModelTest<RoomDirectionsState, RoomDirectionsEvents, RoomDirectionsViewModel>() {
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val sharedKeyRepository: SharedKeyRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val recipientSharedKeysModel: RecipientSharedKeysModel = mockk(relaxed = true)
    private val recipientSharedKeyDetailsModel: RecipientSharedKeyDetailsModel = mockk(relaxed = true)
    private val tripsRoomDetailsModel: TripsRoomDetailsModel = mockk(relaxed = true)

    private val recipientSharedKey = RecipientSharedKey(
            sharedKeyToken = SHARED_KEY_TOKEN,
            tripId = CONFIRMATION_NUMBER,
            itemId = ITEM_ID,
            propertyCode = PROPERTY_CODE,
            startDate = START_DATE,
            endDate = END_DATE
    )

    companion object {
        private const val CONFIRMATION_NUMBER = "11111111"
        private const val ROOM_DIRECTIONS = "Through the Front Entrance, make a right towards the North Tower." +
                " The elevators will be ahead on the left and select floor number one for your room."
        private const val ROOM_NUMBER = "106"
        private const val NO_SHARED_KEY_TOKEN = ""
        private const val SHARED_KEY_TOKEN = "123"
        private const val REWARDS_NUMBER = "321"
        private const val ITEM_ID = "456"
        const val PROPERTY_CODE = "WALDO"
        const val START_DATE = "1/1/1"
        const val END_DATE = "1/2/2"
    }

    override fun viewModelProvider() = RoomDirectionsViewModel(
            tripsRepo = tripsRepository,
            sharedKeyRepository = sharedKeyRepository,
            userRepo = userRepository
    )

    @Before
    fun initTests() {
        setupViewModel()
    }

    @Test
    fun `verify initial state`() {
        val initialState = viewModel.buildInitialState()
        initialState.isLoading.isTrue()
        initialState.roomNumber.isEmptyString()
        initialState.roomDirections.isEmptyString()
        initialState.isRoomNumberHidden.isFalse()
    }

    @Test
    fun `given that the user clicks back, then we send a navigate back event`() {
        // Action
        viewModel.onBackClicked()

        // Verify
        verifyEvent(RoomDirectionsEvents.NavigateBack)
    }

    @Test
    fun `given the user is a primary key holder and clicks the room number visibility toggle, then the state updates as expected`() {
        // Setup
        mockPrimaryKeyHolderCalls(isSuccessful = true)

        // Actions
        viewModel.init(
                tripId = CONFIRMATION_NUMBER,
                sharedKeyToken = NO_SHARED_KEY_TOKEN
        )
        viewModel.showHideRoomDirectionsClick(isRoomHidden = true)

        // Verify
        currentState.isRoomNumberHidden.isTrue()
        coVerify {
            tripsRepository.updateRoomNumberHidden(
                    tripId = CONFIRMATION_NUMBER,
                    isHidden = true
            )
        }
    }

    @Test
    fun `given the user is a shared key holder and clicks the room number visibility toggle, then the state updates as expected`() {
        // Setup
        mockSharedKeyHolderCalls(isSuccessful = true)

        // Actions
        viewModel.init(
                tripId = CONFIRMATION_NUMBER,
                sharedKeyToken = SHARED_KEY_TOKEN
        )
        viewModel.showHideRoomDirectionsClick(isRoomHidden = true)

        // Verify
        currentState.isRoomNumberHidden.isTrue()
        coVerify {
            sharedKeyRepository.setSharedKeyRoomVisibility(
                    sharedKeyToken = SHARED_KEY_TOKEN,
                    isVisible = true
            )
        }
    }

    @Test
    fun `given that the user is the primary key holder and loads room directions successfully, then the state updates as expected`() {
        // Setup
        mockPrimaryKeyHolderCalls(isSuccessful = true)

        // Actions
        viewModel.init(
                tripId = CONFIRMATION_NUMBER,
                sharedKeyToken = NO_SHARED_KEY_TOKEN
        )

        // Verify
        verify(exactly = 0) {
            sharedKeyRepository.getRecipientSharedKeys()
        }
        currentState.isLoading.isFalse()
        currentState.roomNumber isEqualTo ROOM_NUMBER
        currentState.roomDirections isEqualTo ROOM_DIRECTIONS
        currentState.isRoomNumberHidden.isTrue()
    }

    @Test
    fun `given that the user is the primary key holder and loads room directions unsuccessfully, then the state updates as expected`() {
        // Setup
        mockPrimaryKeyHolderCalls(isSuccessful = false)

        // Actions
        viewModel.init(
                tripId = CONFIRMATION_NUMBER,
                sharedKeyToken = NO_SHARED_KEY_TOKEN
        )

        // Verify
        verify(exactly = 0) {
            sharedKeyRepository.getRecipientSharedKeys()
        }

        currentState.isLoading.isTrue()
        currentState.roomNumber.isEmptyString()
        currentState.roomDirections.isEmptyString()
        currentState.isRoomNumberHidden.isFalse()

        verifyEvents(RoomDirectionsEvents.DisplayErrorMessage)
    }

    @Test
    fun `given that the user is a shared key holder and loads room directions successfully, then the state updates as expected`() {
        // Setup
        mockSharedKeyHolderCalls(isSuccessful = true)

        // Action
        viewModel.init(
                tripId = CONFIRMATION_NUMBER,
                sharedKeyToken = SHARED_KEY_TOKEN
        )

        // Verify
        verify(exactly = 0) {
            tripsRepository.getTripDetails(CONFIRMATION_NUMBER)
        }
        currentState.isLoading.isFalse()
        currentState.roomNumber isEqualTo ROOM_NUMBER
        currentState.roomDirections isEqualTo ROOM_DIRECTIONS
        currentState.isRoomNumberHidden.isTrue()
    }

    @Test
    fun `given that the user is a shared key holder and loads room directions unsuccessfully, then the state updates as expected`() {
        // Setup
        mockSharedKeyHolderCalls(isSuccessful = false)

        // Action
        viewModel.init(
                tripId = CONFIRMATION_NUMBER,
                sharedKeyToken = SHARED_KEY_TOKEN
        )

        // Verify
        verify(exactly = 0) {
            tripsRepository.getTripDetails(CONFIRMATION_NUMBER)
        }
        currentState.isLoading.isTrue()
        currentState.roomNumber.isEmptyString()
        currentState.roomDirections.isEmptyString()
        currentState.isRoomNumberHidden.isFalse()
        verifyEvents(RoomDirectionsEvents.DisplayErrorMessage)
    }

    /**
     * Mocks the necessary API calls for the primary key holder to obtain their room directions
     */
    private fun mockPrimaryKeyHolderCalls(isSuccessful: Boolean) {
        val tripOutput = if (isSuccessful) {
            every {
                tripsRoomDetailsModel.roomNumber
            } returns ROOM_NUMBER
            every {
                tripsRoomDetailsModel.roomDirections
            } returns ROOM_DIRECTIONS
            every {
                tripsRoomDetailsModel.isRoomNumberHidden
            } returns true
            LoadingState.Success(
                    FakeModels.tripDetailsMock(
                            confirmationNumber = CONFIRMATION_NUMBER,
                            roomDetails = tripsRoomDetailsModel
                    )
            )
        } else {
            LoadingState.Error(error = ApiError("Error loading trip details..."))
        }

        coEvery {
            tripsRepository.getTripDetails(CONFIRMATION_NUMBER).observeTripDetails()
        } returns flowOf(tripOutput)
    }

    /**
     * Mocks the necessary API calls for a user who was shared a key to obtain their room directions
     */
    private fun mockSharedKeyHolderCalls(isSuccessful: Boolean) {
        mockRewardsCall(isSuccessful = isSuccessful)
        mockRecipientSharedKeysCall(isSuccessful = isSuccessful)
        mockRecipientSharedKeyDetailsCall(isSuccessful = isSuccessful)
    }

    private fun mockRewardsCall(isSuccessful: Boolean) {
        val rewardsOutput = if (isSuccessful) {
            LoadingState.Success(
                    FakeModels.userRewardsModel(rewardsNumber = REWARDS_NUMBER)
            )
        } else {
            LoadingState.Error(error = ApiError("Error loading rewards...."))
        }

        coEvery {
            userRepository.rewards.observeUser()
        } returns flowOf(rewardsOutput)
    }

    private fun mockRecipientSharedKeysCall(isSuccessful: Boolean) {
        val getRecipientSharedKeysOutput = if (isSuccessful) {
            every {
                recipientSharedKeysModel.sharedKeys
            } returns listOf(recipientSharedKey)

            LoadingState.Success(recipientSharedKeysModel)
        } else {
            LoadingState.Error(error = ApiError("Error loading recipient shared keys..."))
        }

        coEvery {
            sharedKeyRepository.getRecipientSharedKeys().observeSharedKeys()
        } returns flowOf(getRecipientSharedKeysOutput)
    }

    private fun mockRecipientSharedKeyDetailsCall(isSuccessful: Boolean) {
        val getRecipientSharedKeyDetailsOutput = if (isSuccessful) {
            every {
                recipientSharedKeyDetailsModel.roomNumber
            } returns ROOM_NUMBER
            every {
                recipientSharedKeyDetailsModel.directions
            } returns ROOM_DIRECTIONS
            every {
                recipientSharedKeyDetailsModel.isRoomNumberHidden
            } returns true

            LoadingState.Success(recipientSharedKeyDetailsModel)
        } else {
            LoadingState.Error(error = ApiError("Error loading recipient shared key details..."))
        }

        every {
            sharedKeyRepository.getRecipientSharedKeyDetails(
                    rewardsNumber = REWARDS_NUMBER,
                    sharedKey = recipientSharedKey
            ).observeSharedKeyDetails()
        } returns flowOf(getRecipientSharedKeyDetailsOutput)
    }
}

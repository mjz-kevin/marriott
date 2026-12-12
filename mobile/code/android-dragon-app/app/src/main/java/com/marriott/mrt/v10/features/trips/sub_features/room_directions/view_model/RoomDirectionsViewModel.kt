package com.marriott.mrt.v10.features.trips.sub_features.room_directions.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKey
import com.marriott.mrt.v10.core.repositories.shared_key.SharedKeyRepository
import com.marriott.mrt.v10.core.repositories.shared_key.observeSharedKeyDetails
import com.marriott.mrt.v10.core.repositories.shared_key.observeSharedKeys
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterTerminalValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * View model to display a trip's room directions.
 */
@HiltViewModel
class RoomDirectionsViewModel @Inject constructor(
        private val userRepo: UserRepository,
        private val tripsRepo: TripsRepository,
        private val sharedKeyRepository: SharedKeyRepository
) : MarriottBaseViewModel<RoomDirectionsState, RoomDirectionsEvents>() {

    private var tripId: String = ""
    private var sharedKeyToken: String? = null

    override fun buildInitialState(): RoomDirectionsState = RoomDirectionsState(isLoading = true)

    /**
     * If [sharedKeyToken] is provided, it is considered a recipient shared mobile key
     * where room directions is derived from the [SharedKeyRepository] instead of the
     * [TripsRepository].
     *
     * @param tripId - the confirmation number
     * @param sharedKeyToken - the shared key token associated to the confirmation number, this param
     * would be provided when the user is a recipient of a shared key.
     */
    fun init(tripId: String, sharedKeyToken: String?) {
        this.tripId = tripId
        this.sharedKeyToken = sharedKeyToken
        loadRoomDirection()
    }

    /**
     * Callback to retry loading the room directions.
     */
    fun onRetryClicked() {
        loadRoomDirection()
    }

    fun onBackClicked() {
        sendEvent(RoomDirectionsEvents.NavigateBack)
    }

    private fun loadRoomDirection() {
        if (sharedKeyToken.isNullOrEmpty()) {
            loadTripDetails()
        } else {
            sharedKeyForToken()
        }
    }

    private fun sharedKeyForToken() = viewModelScope.launch {
        val rewardsNumberDeferred = async {
            userRepo.rewards.observeUser().filterTerminalValues().first().value()?.rewardsNumber
        }

        val keyDeferred = async {
            sharedKeyRepository.getRecipientSharedKeys()
                    .observeSharedKeys()
                    .filterTerminalValues().first().value()?.sharedKeys
                    ?.firstOrNull { sharedKeyToken.equals(it.sharedKeyToken, true) }
        }

        val rewardsNumber = rewardsNumberDeferred.await()
        val key = keyDeferred.await()

        if (key != null && rewardsNumber != null) {
            getSharedKeyInfo(rewardsNumber, key)
        } else {
            sendEvent(RoomDirectionsEvents.DisplayErrorMessage)
        }
    }

    private fun getSharedKeyInfo(rewardsNumber: String, sharedKey: RecipientSharedKey) = viewModelScope.launch {
        sharedKeyRepository.getRecipientSharedKeyDetails(
                rewardsNumber = rewardsNumber,
                sharedKey = sharedKey
        ).observeSharedKeyDetails().filterTerminalValues()
                .first().value()?.let { sharedKeyDetails ->
                    showRoomDirections(
                            sharedKeyDetails.roomNumber,
                            sharedKeyDetails.directions,
                            sharedKeyDetails.isRoomNumberHidden
                    )
                }
    }

    /**
     * Loads the trip details for [tripId] and displays the room number and directions.
     */
    private fun loadTripDetails() {
        viewModelScope.launch {
            val tripDetails = tripsRepo.getTripDetails(tripId).observeTripDetails()
                    .filterTerminalValues().first()
            showRoomDirections(
                    roomNumber = tripDetails.value()?.roomDetails?.roomNumber,
                    roomDirections = tripDetails.value()?.roomDetails?.roomDirections,
                    roomNumberHidden = tripDetails.value()?.roomDetails?.isRoomNumberHidden.getOrDefault()
            )
        }
    }

    private fun showRoomDirections(roomNumber: String?, roomDirections: String?, roomNumberHidden: Boolean) =
            if (!roomNumber.isNullOrEmpty() && !roomDirections.isNullOrEmpty()) {
                updateState {
                    copy(
                            roomNumber = roomNumber,
                            roomDirections = roomDirections,
                            isLoading = false,
                            isRoomNumberHidden = roomNumberHidden
                    )
                }
            } else {
                sendEvent(RoomDirectionsEvents.DisplayErrorMessage)
            }

    fun showHideRoomDirectionsClick(isRoomHidden: Boolean) {
        updateState { copy(isRoomNumberHidden = isRoomHidden) }
        viewModelScope.launch {
            if (sharedKeyToken.isNullOrEmpty()) {
                tripsRepo.updateRoomNumberHidden(tripId, isRoomHidden)
            } else {
                sharedKeyRepository.setSharedKeyRoomVisibility(sharedKeyToken.orEmpty(), isRoomHidden)
            }
        }
    }
}

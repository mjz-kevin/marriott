package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.where_mobile_key_works.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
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

@HiltViewModel
class WhereMobileKeyWorksViewModel @Inject constructor(
        private val userRepo: UserRepository,
        private val tripsRepo: TripsRepository,
        private val sharedKeyRepository: SharedKeyRepository,
        private val mrtContentResolver: MRTContentResolver
) : MarriottBaseViewModel<WhereMobileKeyWorksState, WhereMobileKeyWorksEvents>() {

    override fun buildInitialState(): WhereMobileKeyWorksState = WhereMobileKeyWorksState()

    /**
     * If [sharedKeyToken] is provided, it is considered a recipient shared mobile key
     * where non-room access is queried from the [SharedKeyRepository] instead of the
     * [TripsRepository].
     *
     * @param tripId - the confirmation number
     * @param sharedKeyToken - the shared key token associated to the confirmation number, this param
     * would be provided when the user is a recipient of a shared key.
     */
    fun initWhereMobileKeyWorks(tripId: String, sharedKeyToken: String?) {
        if (sharedKeyToken.isNullOrEmpty()) {
            loadTripDetails(tripId)
        } else {
            sharedKeyForToken(sharedKeyToken = sharedKeyToken)
        }
    }

    private fun sharedKeyForToken(sharedKeyToken: String) = viewModelScope.launch {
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
        }
    }

    private fun getSharedKeyInfo(
            rewardsNumber: String,
            sharedKey: RecipientSharedKey
    ) = viewModelScope.launch {
        sharedKeyRepository.getRecipientSharedKeyDetails(
                rewardsNumber = rewardsNumber,
                sharedKey = sharedKey
        )
                .observeSharedKeyDetails()
                .filterTerminalValues().first().value()?.let {
                    displayList(accessList = it.nonRoomAccessInformation)
                }
    }

    private fun loadTripDetails(tripId: String) = viewModelScope.launch {
        tripsRepo.getTripDetails(
                tripId
        ).observeTripDetails().filterTerminalValues().first().value()?.let { tripDetails ->
            displayList(accessList = tripDetails.nonRoomAccessInformation)
        }
    }

    private fun displayList(accessList: List<String>) {
        updateState {
            copy(
                    whereMobileKeyWorks = accessList.mapIndexed { index, string ->
                        mrtContentResolver.getString(R.string.MOBILE_KEY_WHERE_IT_WORKS_DOOR_LIST, index + 1, string)
                    }.joinToString("")
            )
        }
    }

    fun goBack() {
        sendEvent(WhereMobileKeyWorksEvents.NavigateBack)
    }

}

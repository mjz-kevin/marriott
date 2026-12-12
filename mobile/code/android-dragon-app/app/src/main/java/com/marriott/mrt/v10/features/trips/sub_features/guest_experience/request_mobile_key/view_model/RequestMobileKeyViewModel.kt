package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.request_mobile_key.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.util.filterTerminalValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Request mobile key pop up dialog.
 * Displays terms of use message with switcher
 */
@HiltViewModel
class RequestMobileKeyViewModel @Inject constructor(
        private val tripsRepository: TripsRepository,
        private val configRepository: ConfigRepository,
        private val contentResolver: MRTContentResolver
) : MarriottBaseViewModel<RequestMobileKeyState, RequestMobileKeyEvents>() {

    private var tripDetailsModel: TripDetailsModel? = null

    override fun buildInitialState(): RequestMobileKeyState = RequestMobileKeyState()

    fun loadTrip(tripId: String) = viewModelScope.launch {
        val state = tripsRepository.getTripDetails(tripId).observeTripDetails().filterTerminalValues().first()

        state.value()?.let { tripDetailsModel = it }

        updateState {
            copy(
                    message = R.string.MOBILE_KEY_STAY_ACCEPT_TC_MESSAGE,
                    messageTwo = R.string.MOBILE_KEY_STAY_ACCEPT_TC_MESSAGE_TWO
            )
        }
    }

    fun requestMobileKey() {
        sendEvent(RequestMobileKeyEvents.RequestMobileKey(currentState.termsAccepted))
    }

    fun goBack() {
        sendEvent(RequestMobileKeyEvents.NavigateBack)
    }

    fun termsAccepted(accepted: Boolean) {
        updateState { copy(termsAccepted = accepted) }
    }

    fun viewTermsAndConditions() {
        viewModelScope.launch {
            val configModel = configRepository.config().first()
            val url = configModel.getFullMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_DIGITAL_KEY_TERMS_AND_CONDITIONS_URL,
                    contentResolver = contentResolver
            )
            sendEvent(RequestMobileKeyEvents.ViewTermsAndConditions(url))
        }
    }
}

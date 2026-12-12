package com.marriott.mrt.v10.features.trips.sub_features.trips_signed_out_state.view_model

import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsActions
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsPageName
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TripsSignedOutViewModel @Inject constructor(
        private val authManager: AuthManager,
        private val tripsAnalytics: TripsAnalytics,
        private val celebrationRepository: CelebrationRepository
) : MarriottBaseViewModel<TripsSignedOutState, TripsSignedOutEvents>(tripsAnalytics) {

    override fun buildInitialState() = TripsSignedOutState(isFirstSignIn = authManager.isFirstSignIn)

    init {
        tripsAnalytics.trackTripsPageView(TripsPageName.MY_RESERVATION)
    }

    fun onSignInOrJoinClicked() {
        if (authManager.isFirstSignIn) {
            tripsAnalytics.trackTripsAction(TripsPageName.MY_RESERVATION, TripsActions.JOIN_MARRIOTT)
            sendEvent(TripsSignedOutEvents.NavigateToCreateAccount)
        } else {
            tripsAnalytics.trackTripsAction(TripsPageName.MY_RESERVATION, TripsActions.SIGN_IN)
            sendEvent(TripsSignedOutEvents.NavigateToSignIn)
        }
    }

    fun onLookUpResClicked() {
        tripsAnalytics.trackTripsAction(TripsPageName.MY_RESERVATION, TripsActions.FIND_YOUR_RESERVATION)
        sendEvent(TripsSignedOutEvents.NavigateToLookUpReservation)
    }

    fun saveIsNewJoinerFromTrips(isNewJoinerFromTrips: Boolean) {
        celebrationRepository.saveIsNewJoinerFromTrips(isNewJoinerFromTrips)
    }
}

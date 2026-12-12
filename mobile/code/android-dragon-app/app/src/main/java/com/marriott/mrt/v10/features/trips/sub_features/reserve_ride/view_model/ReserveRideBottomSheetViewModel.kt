package com.marriott.mrt.v10.features.trips.sub_features.reserve_ride.view_model

import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReserveRideBottomSheetViewModel @Inject constructor(
        val userRepository: UserRepository,
        private val reserveRideAnalytics: ReserveRideAnalytics
) : MarriottBaseViewModel<ReserveRideState, ReserveRideEvents>() {
    lateinit var latitude: String
    lateinit var longitude: String
    lateinit var address: String

    companion object {
        private const val QUERY_PARAM_KEY_DROP_OFF = "drop[0]"
        private const val QUERY_PARAM_VALUE_DROP_OFF = "{\"addressLine1\":\"%s\",\"latitude\":%s,\"longitude\":%s}"
        private const val QUERY_PARAM_KEY_UTM_CAMPAIGN = "utm_campaign"
        private const val QUERY_PARAM_VALUE_UTM_CAMPAIGN = "bd-MarriottApp"
        private const val LINK_ACCOUNT_DEEP_LINK = "https://rides.sng.link/Aw5zn/yek5?_dl=uber%3A%2F%2Fexternal_rewards" +
                "_program%2Flink%3FprogramUUID%3D57da39f4-4069-4d1f-ad4f-0e3f3b494006%26sourceId%3DMarriottTravelerUber" +
                "&_smtype=3_forward_params=1&_fallback_redirect=https%3A%2F%2Fwww.uber.com%2Fmarriottbonvoy&pcn=MarriottMarriottApp" +
                "&utm_campaign=bd-MarriottApp"
    }

    override fun buildInitialState(): ReserveRideState {
        return ReserveRideState()
    }

    /**
     * Checks if the user's account is linked to their Uber account and
     * updates the visibility of the secondary CTA and Account Linked text view
     * based on that value
     *
     * @param latitude: latitude of the property
     * @param longitude: longitude of the property
     * @param address: address of the property
     */
    fun init(latitude: String, longitude: String, address: String) {
        this.latitude = latitude
        this.longitude = longitude
        this.address = address

        viewModelScope.launch {
            val programPartners = userRepository.programPartners.observeUser().first()
            val isUserLinkedWithUber = programPartners.value()?.isUberLinked().getOrFalse()

            updateState {
                ReserveRideState(
                        isLoading = false,
                        isAccountLinked = isUserLinkedWithUber

                )
            }
        }
    }

    /**
     * Opens the Uber app with the destination pre-populated with the user’s hotel
     */
    fun onReserveYourRideClicked() {
        reserveRideAnalytics.trackReserveRideButtonClicked()
        sendEvent(ReserveRideEvents.NavigateToUberApp(deepLink = createUberReserveRideDeepLink()))
    }

    /**
     * Creates a deep link to navigate to Uber's reserve ride flow
     */
    private fun createUberReserveRideDeepLink(): String {
        val address = address
        val latitude = latitude
        val longitude = longitude
        return Uri.Builder()
                .scheme("https")
                .authority("m.uber.com")
                .path("reserve")
                .appendQueryParameter(
                        QUERY_PARAM_KEY_DROP_OFF,
                        QUERY_PARAM_VALUE_DROP_OFF.format(address, latitude, longitude)
                )
                .appendQueryParameter(QUERY_PARAM_KEY_UTM_CAMPAIGN, QUERY_PARAM_VALUE_UTM_CAMPAIGN)
                .build()
                .toString()
    }

    /**
     * Takes the user to the Uber app to link their account with their Marriott account
     */
    fun onLinkAccountClicked() {
        reserveRideAnalytics.trackLinkAccountClicked()
        sendEvent(ReserveRideEvents.NavigateToUberApp(deepLink = LINK_ACCOUNT_DEEP_LINK))
    }

    fun onBackPressed() = sendEvent(ReserveRideEvents.NavigateBack)
}

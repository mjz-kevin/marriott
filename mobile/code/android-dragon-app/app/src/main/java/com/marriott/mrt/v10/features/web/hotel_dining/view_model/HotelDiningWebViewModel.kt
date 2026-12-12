package com.marriott.mrt.v10.features.web.hotel_dining.view_model

import android.net.Uri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.web.base.view_model.BaseWebViewModel
import com.marriott.mrt.v10.features.web.hotel_dining.view.HotelDiningWebViewEvents
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * View model used for mobile dining web view.
 */
@HiltViewModel
class HotelDiningWebViewModel @Inject constructor(
        private val tripsRepository: TripsRepository,
        private val userRepository: UserRepository,
        private val propertyRepository: PropertyRepository,
        private val contentResolver: MRTContentResolver
) : BaseWebViewModel() {

    companion object {
        private const val IRIS_WEBVIEW_HTTP_HEADER_IDENTIFIER = "identifier"
        private const val WEBVIEW_EAT_DINING_EXIT_URL = "marriottmobileapp:exitEat2EatDining"
        private const val WEBVIEW_MOBILE_DINING_EXIT_URL = "marriottmobileapp:exitMobileDining"
        private const val WEBVIEW_MOBILE_DINING_ENTER_URL = "marriottmobileapp:mobileDiningAppLoaded"
        private const val WEBVIEW_MOBILE_DINING_EXIT_ORDER_PLACED_URL = "marriottmobileapp:exitMobileDiningOrderPlaced"
    }

    private val hotelDiningEventsChannel = Channel<HotelDiningWebViewEvents>(Channel.UNLIMITED)
    private val hotelDiningEvents: Flow<HotelDiningWebViewEvents>
        get() = hotelDiningEventsChannel.receiveAsFlow()

    private var trip: Trip? = null
    private var tripDetailsModel: TripDetailsModel? = null
    private var userInfoModel: UserInfoModel? = null
    private var userRewardsModel: UserRewardsModel? = null
    private var propertyInfoModel: PropertyInfoModel? = null
    var isExitHotelDining: Boolean = false

    /**
     * If a url and token are provided, use them. If not, generate our own using tripId
     */
    fun init(url: String?, token: String?, tripId: String?) {
        setData(
                url = "",
                title = contentResolver.getString(R.string.STAY_MOBILE_DINING_WEB_PAGE_TITLE)
        )
        if (url != null && token != null) {
            processUrlAndToken(url, token)
        } else {
            createUrlAndToken(tripId)
        }
    }

    /**
     * Sets the url and token needed to initialize the web view. This function will not set this
     * data if the url and token have already been set.
     */
    private fun processUrlAndToken(url: String, token: String) {
        if (!headers.containsKey(IRIS_WEBVIEW_HTTP_HEADER_IDENTIFIER)) {
            updateState {
                copy(
                        url = url,
                        headers = mapOf(IRIS_WEBVIEW_HTTP_HEADER_IDENTIFIER to token)
                )
            }
        }
    }

    private fun createUrlAndToken(tripId: String?) {
        if (tripId != null) {
            loadData(tripId)
        }
    }

    private fun loadData(tripId: String) = viewModelScope.launch {
        val tripsDeferred = async {
            tripsRepository.getTrips(status = TripStatus.ACTIVE).observeTrips()
                    .filterTerminalValues().first().value(
                            filterExpired = false
                    )?.getTripById(tripId)
        }
        val tripDetailsDeferred = async {
            tripsRepository.getTripDetails(confirmationNumber = tripId).observeTripDetails()
                    .filterTerminalValues().first().value()
        }
        val userInfoDeferred = async {
            userRepository.userInfo.observeUser().filterTerminalValues().first().value()
        }
        val userRewardsDeferred = async {
            userRepository.rewards.observeUser().filterTerminalValues().first().value()
        }

        tripsDeferred.await()?.let { tripValue ->
            trip = tripValue
            propertyInfoModel = propertyRepository.getPropertyInformation(
                    propertyCode = tripValue.propertyCode
            )
                    .observeProperty().filterTerminalValues().first().value()
        }
        tripDetailsModel = tripDetailsDeferred.await()
        userInfoModel = userInfoDeferred.await()
        userRewardsModel = userRewardsDeferred.await()

        handleOrderFoodAction()
    }

    private suspend fun handleOrderFoodAction() {
        val mobileDiningData = tripsRepository.getMobileDiningData(
                tripDetails = tripDetailsModel,
                currentLevelCode = userRewardsModel?.currentLevelCode.orEmpty(),
                customerId = userInfoModel?.customerId.orEmpty(),
                lastName = userInfoModel?.lastName.orEmpty(),
                brandCode = propertyInfoModel?.brandCode.orEmpty(),
                propertyCode = trip?.propertyCode.orEmpty(),
                trip = trip,
        )

        val mobileDiningURL = mobileDiningData.value()?.url
        val token = mobileDiningData.value()?.token
        if (mobileDiningData.isSuccess && !mobileDiningURL.isNullOrEmpty() && !token.isNullOrEmpty()) {
            processUrlAndToken(mobileDiningURL, token)
        } else {
            displayGenericAPIErrorToast()
        }
    }

    override fun shouldOverrideUrlLoading(url: Uri): Boolean {
        // We have intercepted the desired url call
        if (WEBVIEW_MOBILE_DINING_ENTER_URL.equals(url.toString(), ignoreCase = true)) {
            return true
        } else if (WEBVIEW_EAT_DINING_EXIT_URL.equals(url.toString(), ignoreCase = true) ||
                WEBVIEW_MOBILE_DINING_EXIT_URL.equals(url.toString(), ignoreCase = true) ||
                WEBVIEW_MOBILE_DINING_EXIT_ORDER_PLACED_URL.equals(url.toString(), ignoreCase = true)
        ) {
            // This will avoid redirecting to the url. We will close the web view from
            // here itself instead of closing it in the onWebViewStartLoading
            exitHotelDining()
            return true
        }
        return false
    }

    /**
     * Call this function to exit hotel dining experience. This ensures we exit the web view
     * instead of going to previous web page.
     */
    fun exitHotelDining() {
        isExitHotelDining = true
        close()
    }

    private fun displayGenericAPIErrorToast() = sendHotelDiningEvent(
            HotelDiningWebViewEvents.DisplayErrorMessage(
                    contentResolver.getString(R.string.STAY_MOBILE_DINING_UNAVAILABLE_MESSAGE)
            )
    )

    private fun sendHotelDiningEvent(event: HotelDiningWebViewEvents) {
        hotelDiningEventsChannel.trySend(event)
    }

    fun observeHotelDiningEvents(
            lifeCycle: Lifecycle,
            eventFunction: (HotelDiningWebViewEvents) -> Unit
    ) {
        lifeCycle.coroutineScope.launch {
            lifeCycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                hotelDiningEvents.collect {
                    eventFunction(it)
                }
            }
        }
    }

}

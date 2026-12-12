package com.marriott.mrt.v10.features.trips.sub_features.sonder_prearrival.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.bonvoy_components.theme.brand.BrandConstants
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.SonderUtils
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.sub_features.sonder_prearrival.TripsSonderAnalytics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TripsSonderPreArrivalBottomSheetViewModel @Inject constructor(
        private val tripsRepository: TripsRepository,
        private val propertyRepository: PropertyRepository,
        private val sonderAnalytics: TripsSonderAnalytics,
) : MarriottBaseViewModel<TripsSonderPreArrivalBottomSheetState, TripsSonderPreArrivalBottomSheetEvents>(
        baseAnalytics = sonderAnalytics
) {

    private lateinit var confirmationNumber: String
    private var tripDetails: TripDetailsModel? = null
    private var trip: Trip? = null

    override fun buildInitialState(): TripsSonderPreArrivalBottomSheetState = TripsSonderPreArrivalBottomSheetState()

    fun init(confirmationNumber: String) {
        this.confirmationNumber = confirmationNumber
        viewModelScope.launch {
            launch {
                tripDetails = getTripDetailsForConfirmationNumber(confirmationNumber)
            }
            launch {
                trip = getTripForConfirmationNumber(confirmationNumber)
                trip?.propertyCode?.let { code ->
                    propertyRepository.getPropertyInformation(propertyCode = code)
                            .observeProperty()
                            .filterSuccessfulValues()
                            .first().let { propertyInfo ->
                                updateState {
                                    copy(
                                            brandCode = propertyInfo.brandCode
                                                    ?: BrandConstants.BRAND_SN, // default to Sonder
                                            propertyCode = code,
                                            hasUniqueLogo = propertyInfo.hasUniqueLogo,
                                    )
                                }
                            }
                }
            }
        }
    }

    fun onContinueToSonderClicked() {
        viewModelScope.launch {
            sonderAnalytics.trackContinueToSonderClicked()
            val tripDetails = getTripDetailsForConfirmationNumber(confirmationNumber)
            val trip = getTripForConfirmationNumber(confirmationNumber)

            val url = SonderUtils.createPreArrivalUrl(
                    confirmationNumber = confirmationNumber,
                    firstName = tripDetails?.primaryGuestInfo?.firstName.orEmpty(),
                    lastName = tripDetails?.primaryGuestInfo?.lastName.orEmpty(),
                    checkInDate = trip?.startDate.orEmpty()
            ).orEmpty()
            sendEvent(TripsSonderPreArrivalBottomSheetEvents.NavigateToWeb(url = url))
        }
    }

    /**
     * Fetches the trip details model tied to the confirmation number
     */
    private suspend fun getTripDetailsForConfirmationNumber(
            confirmationNumber: String
    ): TripDetailsModel? {
        return tripDetails ?: run {
            tripsRepository.getTripDetails(confirmationNumber = confirmationNumber)
                    .observeTripDetails()
                    .filterTerminalValues()
                    .first()
                    .value()
        }
    }

    /**
     * Fetches the trip tied to the confirmation number
     */
    private suspend fun getTripForConfirmationNumber(confirmationNumber: String): Trip? {
        return trip ?: run {
            tripsRepository.getTrips(TripStatus.ACTIVE)
                    .observeTrips()
                    .filterTerminalValues()
                    .first()
                    .value()
                    ?.getTripById(confirmationNumber)
        }
    }

    fun onBackButtonClicked() {
        sendEvent(TripsSonderPreArrivalBottomSheetEvents.NavigateBack)
    }
}

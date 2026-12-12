package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

abstract class AmenitiesViewModel<S: AmenitiesState>(
        private val propertyRepository: PropertyRepository,
        private val bookingRepository: BookingRepository,
        private val tripsRepository: TripsRepository,
        analytics: BaseAnalytics
) : MarriottBaseViewModel<S, HotelAmenitiesEvents>(analytics) {

    protected var propertyInfo: PropertyInfoModel? = null
    protected var propertyCode: String? = null

    abstract suspend fun getPropertyAmenityInformation(propertyId: String, brandCode: String)

    /**
     * Fetches the property info for provided property code.
     *
     * @param selectedPropertyCode the property.
     * @param confirmationNumber - the confirmation number associated with the property
     * @param errorHandler an option error handler when property info fails.
     */
    fun getSelectedProperty(
            selectedPropertyCode: String? = null,
            confirmationNumber: String? = null,
            errorHandler: (() -> Unit) = { sendEvent(HotelAmenitiesEvents.DisplayErrorMessage) }
    ) = viewModelScope.launch {
        var propertyCode = selectedPropertyCode

        if (confirmationNumber != null) {
            val trip = tripsRepository.getTrips(TripStatus.ACTIVE).observeTrips()
                    .filterTerminalValues()
                    .first().value()?.trips?.firstOrNull {
                        it.confirmationNumber.equals(
                                confirmationNumber,
                                ignoreCase = true
                        )
                    }
            propertyCode = trip?.propertyCode
        }

        propertyCode.getOrDefault(
                bookingRepository.booking().first().search.area.property?.propertyCode
        ).let { code ->
            if (code.isEmpty()) {
                errorHandler.invoke()
                return@launch
            }

            val loadingState = propertyRepository.getPropertyInformation(code)
                    .observeProperty()
                    .filterTerminalValues()
                    .first()

            if (loadingState.isSuccess) {
                propertyInfo = loadingState.value()
                getPropertyAmenityInformation(code, propertyInfo?.brandCode.getOrDefault())
            } else {
                errorHandler.invoke()
            }
        }
    }

    fun onBackClicked() {
        sendEvent(HotelAmenitiesEvents.NavigateBack)
    }
}

interface AmenitiesState
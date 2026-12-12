package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.housekeeping.view_model

import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.AmenitiesViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesEvents
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@HiltViewModel
class HotelHousekeepingViewModel @Inject constructor(
        bookingRepository: BookingRepository,
        tripsRepository: TripsRepository,
        private val propertyRepository: PropertyRepository,
        analytics: HotelHousekeepingAnalytics
) : AmenitiesViewModel<HotelHousekeepingState>(
        propertyRepository,
        bookingRepository,
        tripsRepository,
        analytics
) {

    init {
        getSelectedProperty()
    }

    override fun buildInitialState() = HotelHousekeepingState()

    override suspend fun getPropertyAmenityInformation(propertyId: String, brandCode: String) {
        propertyRepository.getHousekeeping(propertyId).observeProperty().filterTerminalValues()
                .first().value()?.getHousekeepingType()?.serviceDescription?.let {
                    updateState {
                        copy(
                                serviceDescription = it
                        )
                    }
                } ?: run {
            sendEvent(HotelAmenitiesEvents.DisplayErrorMessage)
        }
    }
}

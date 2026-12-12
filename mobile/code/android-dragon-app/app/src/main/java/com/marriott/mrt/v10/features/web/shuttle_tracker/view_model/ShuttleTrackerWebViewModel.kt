package com.marriott.mrt.v10.features.web.shuttle_tracker.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.web.base.view_model.BaseWebViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * View model used for shuttle tracker web view
 */
@HiltViewModel
class ShuttleTrackerWebViewModel @Inject constructor(
    private val tripsRepository: TripsRepository,
    private val contentResolver: MRTContentResolver
) : BaseWebViewModel() {

    private var trip: Trip? = null

    /**
     * If a url is provided use it, otherwise generate our own using the tripId
     */
    fun init(url: String?, tripId: String?) {
        setData(
            url = "",
            title = contentResolver.getString(R.string.STAY_AIRPORT_SHUTTLE_CTA_BUTTON)
        )
        if (url != null) {
            processUrl(url)
        } else {
            createUrl(tripId)
        }
    }

    private fun processUrl(url: String) {
        updateState {
            copy(
                url = url
            )
        }
    }

    private fun createUrl(tripId: String?) {
        tripId?.orNull()?.let {
            loadData(it)
        }
    }

    private fun loadData(tripId: String) = viewModelScope.launch {
        trip = tripsRepository.getTrips(status = TripStatus.ACTIVE).observeTrips()
            .filterTerminalValues().first().value(
                filterExpired = false
            )?.getTripById(tripId)

        processUrl(TripUtils.getShuttleTrackerUrl(trip?.propertyCode.orEmpty()))
    }

}

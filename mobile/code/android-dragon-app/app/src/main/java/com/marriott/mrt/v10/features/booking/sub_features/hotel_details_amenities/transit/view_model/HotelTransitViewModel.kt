package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.transit.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.AmenitiesExpandableItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.AmenitiesViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesEvents
import com.marriott.mrt.v10.model.property.CAR_RENTAL_CODE
import com.marriott.mrt.v10.model.property.PropertyAirport
import com.marriott.mrt.v10.model.property.PropertyTransportation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class HotelTransitViewModel @Inject constructor(
        bookingRepository: BookingRepository,
        tripsRepository: TripsRepository,
        private val propertyRepository: PropertyRepository,
        private val contentResolver: MRTContentResolver,
        analytics: HotelTransitAnalytics
) :
        AmenitiesViewModel<HotelTransitState>(
                propertyRepository,
                bookingRepository,
                tripsRepository,
                analytics
        ) {

    override fun buildInitialState() = HotelTransitState()

    override suspend fun getPropertyAmenityInformation(propertyId: String, brandCode: String) = withContext(
            Dispatchers.Main
    ) {
        val transitsJob = async {
            propertyRepository.getTransportation(propertyId).observeProperty()
                    .filterTerminalValues().first()
        }
        val airportsJob = async {
            propertyRepository.getAirports(propertyId).observeProperty()
                    .filterTerminalValues().first()
        }

        val transitLoadingState = transitsJob.await()
        val airportLoadingState = airportsJob.await()

        if (transitLoadingState.isSuccess) {
            val airports = airportLoadingState.value()?.airports.orEmpty()
            val transits = transitLoadingState.value()?.transportationList
                    ?.map {
                        //Remove the trailing description from car rental code
                        if (it.attribute == CAR_RENTAL_CODE) {
                            it.copy(
                                    typeCode = it.typeCode?.substringBefore(",")
                            )
                        } else {
                            it
                        }
                    }
                    ?.sortedWith(
                            compareBy<PropertyTransportation> { it.typeCode }
                                    .thenBy { it.name }
                    ).orEmpty()

            buildTransitTiles(transits = transits, airports = airports)
        } else {
            sendEvent(HotelAmenitiesEvents.DisplayErrorMessage)
        }
    }

    fun onTransitTextItemClicked(url: String?) {
        url?.let {
            sendEvent(HotelAmenitiesEvents.NavigateToWebView(it))
        }
    }

    /**
     * Build the transit tiles and updates the state
     *
     * For full explanation of logic
     * @see com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.amenities.view_model.HotelAmenitiesViewModel.buildAmenitiesTiles
     */
    private fun buildTransitTiles(transits: List<PropertyTransportation>, airports: List<PropertyAirport>) {
        val items = transits.groupBy { it.typeCode }.mapKeys { entry ->
            entry.value.firstOrNull()?.typeDescription ?: entry.key.getOrDefault()
        }.map { (header, bulletItems) ->
            AmenitiesExpandableItem(
                    header.getOrDefault(),
                    bulletItems.map { item ->
                        val subHeader = item.name?.let { AmenitiesExpandableItem.Item.SubHeader(it) }
                        val descriptionItems = item.description?.split(";")?.map {
                            if (item.name.isNullOrEmpty()) {
                                AmenitiesExpandableItem.Item.Text(it.trim())
                            } else {
                                AmenitiesExpandableItem.Item.BulletItem(it.trim())
                            }
                        } ?: emptyList()
                        val airportShuttleInformation =
                                airports.find { item.transportationId == it.id }?.let { airport ->
                                    val hours = airport.shuttleOperationHours?.let {
                                        AmenitiesExpandableItem.Item.BulletItem(
                                                contentResolver.getString(
                                                        R.string.HOTEL_TRANSIT_AIRPORT_SHUTTLE_HOURS_LABEL,
                                                        it
                                                )
                                        )
                                    }
                                    val phone = airport.shuttlePhone?.let {
                                        AmenitiesExpandableItem.Item.BulletItem(
                                                contentResolver.getString(
                                                        R.string.HOTEL_TRANSIT_AIRPORT_SHUTTLE_PHONE_LABEL,
                                                        it
                                                )
                                        )
                                    }
                                    listOfNotNull(hours, phone)
                                } ?: emptyList()
                        val website = item.url?.let {
                            AmenitiesExpandableItem.Item.Text(
                                    contentResolver.getString(R.string.WEBSITE_BUTTON_TITLE), it
                            )
                        }

                        listOfNotNull(
                                subHeader, *descriptionItems.toTypedArray(),
                                *airportShuttleInformation.toTypedArray(), website
                        )
                    }.flatten()
            )
        }

        updateState {
            copy(expandableItems = items)
        }
    }
}

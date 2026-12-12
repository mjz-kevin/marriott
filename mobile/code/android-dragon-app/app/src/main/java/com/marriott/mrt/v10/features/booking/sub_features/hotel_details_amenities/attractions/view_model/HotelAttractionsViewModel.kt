package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.attractions.view_model

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.AmenitiesExpandableItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.AmenitiesViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesEvents
import com.marriott.mrt.v10.model.property.PropertyAttraction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@HiltViewModel
class HotelAttractionsViewModel @Inject constructor(
        bookingRepository: BookingRepository,
        tripsRepository: TripsRepository,
        private val propertyRepository: PropertyRepository,
        analytics: HotelAttractionsAnalytics
) : AmenitiesViewModel<HotelAttractionsState>(
                propertyRepository,
                bookingRepository,
                tripsRepository,
                analytics
        )
{

    private var attractions = listOf<PropertyAttraction>()

    override fun buildInitialState() = HotelAttractionsState()

    fun onPhoneNumberClicked(phoneNumber: String) {
        sendEvent(HotelAmenitiesEvents.NavigateToDialer(phoneNumber))
    }

    fun onVisitWebsiteClicked(url: String) {
        sendEvent(HotelAmenitiesEvents.NavigateToWebView(url))
    }

    override suspend fun getPropertyAmenityInformation(propertyId: String, brandCode: String) {
        val loadingState = propertyRepository.getAttractions(propertyId).observeProperty()
                .filterTerminalValues().first()

        if (loadingState.isSuccess) {
            attractions = loadingState.value()?.attractionsList
                    ?.sortedWith(
                            compareBy<PropertyAttraction> { it.description }
                                    .thenBy { it.name }
                    ).orEmpty()

            buildAttractionTiles(brandCode)
        } else {
            sendEvent(HotelAmenitiesEvents.DisplayErrorMessage)
        }
    }

    /**
     * Build the attraction tiles and updates the state
     * @param brandCode the brand code of the hotel
     *
     * For full explanation of logic
     * @see com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.amenities.view_model.HotelAmenitiesViewModel.buildAmenitiesTiles
     */
    private fun buildAttractionTiles(brandCode: String) {
        val items = attractions.groupBy {
            it.description.getOrDefault()
        }.map { (header, items) ->
            AmenitiesExpandableItem(header, items.map {
                AmenitiesExpandableItem.Item.ContactItem(
                        it.name,
                        it.url?.ifBlank { null },
                        it.phones.firstOrNull(),
                        brandCode
                )
            })
        }

        updateState { copy(expandableItems = items) }
    }
}

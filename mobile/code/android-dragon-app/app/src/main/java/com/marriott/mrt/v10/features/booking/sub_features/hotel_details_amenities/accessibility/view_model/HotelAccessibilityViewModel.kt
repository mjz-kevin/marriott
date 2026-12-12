package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.accessibility.view_model

import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperties
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.AmenitiesExpandableItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.AmenitiesViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesEvents
import com.marriott.mrt.v10.model.property.ACCESSIBILITY_ATTRIBUTE_CATEGORY
import com.marriott.mrt.v10.model.property.PropertyAmenitiesModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@HiltViewModel
class HotelAccessibilityViewModel @Inject constructor(
        bookingRepository: BookingRepository,
        tripsRepository: TripsRepository,
        private val propertyRepository: PropertyRepository,
        analytics: HotelAccessibilityAnalytics
) :
        AmenitiesViewModel<HotelAccessibilityState>(
                propertyRepository,
                bookingRepository,
                tripsRepository,
                analytics
        ) {

    private var accessibilities = listOf<PropertyAmenitiesModel>()

    init {
        getSelectedProperty()
    }

    override suspend fun getPropertyAmenityInformation(propertyId: String, brandCode: String) {
        val loadingState = propertyRepository.getAmenitiesInformation(propertyId)
                .observeProperties().filterTerminalValues().first()

        if (loadingState.isSuccess) {
            accessibilities = loadingState.value()?.filter { it.attributeCategory == ACCESSIBILITY_ATTRIBUTE_CATEGORY }
                    ?.sortedWith(
                            compareBy<PropertyAmenitiesModel> { it.amenityHeader }
                                    .thenBy { it.description }
                    ).orEmpty()

            buildAccessibilityTiles()
        } else {
            sendEvent(HotelAmenitiesEvents.DisplayErrorMessage)
        }
    }

    override fun buildInitialState() = HotelAccessibilityState()

    /**
     * Build the accessibility tiles and updates the state
     * @param brandCode the brand code of the hotel
     *
     * For full explanation of logic
     * @see com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.amenities.view_model.HotelAmenitiesViewModel.buildAmenitiesTiles
     */
    private fun buildAccessibilityTiles() {
        val items = accessibilities.groupBy {
            it.amenityHeader
        }.map { (header, bulletItems) ->
            AmenitiesExpandableItem(header, bulletItems.mapNotNull { item ->
                item.description?.trim()?.let {
                AmenitiesExpandableItem.Item.BulletItem(it)
            } })
        }

        updateState {
            copy(
                    expandableItems = items,
                    disclaimer = propertyInfo?.phones?.firstOrNull()
            )
        }
    }
}

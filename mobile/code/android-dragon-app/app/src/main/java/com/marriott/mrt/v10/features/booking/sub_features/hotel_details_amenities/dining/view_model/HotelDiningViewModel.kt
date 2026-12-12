package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.util.LengthUtils
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesCardTileItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.AmenitiesViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesEvents
import com.marriott.mrt.v10.model.property.PropertyDining
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@HiltViewModel
class HotelDiningViewModel @Inject constructor(
        bookingRepository: BookingRepository,
        tripsRepository: TripsRepository,
        private val propertyRepository: PropertyRepository,
        private val contentResolver: MRTContentResolver,
        private val hotelDiningAnalytics: HotelDiningAnalytics
) :
        AmenitiesViewModel<HotelDiningState>(
                propertyRepository,
                bookingRepository,
                tripsRepository,
                analytics = hotelDiningAnalytics
        ) {

    private var restaurants = listOf<PropertyDining>()
    private var originPageName: String? = null

    override fun buildInitialState() = HotelDiningState()

    fun initializeHotelDining(confirmationNumber: String?, propertyCode: String?, originPageName: String?) {
        getSelectedProperty(
                selectedPropertyCode = propertyCode,
                confirmationNumber = confirmationNumber,
                errorHandler = { showRetryErrorMessage() }
        )

        this.originPageName = originPageName
        hotelDiningAnalytics.trackStateDiningList(originPageName)
    }

    fun onAmenityActionClicked(@StringRes title: Int, name: String) {
        val restaurant = restaurants.first { name == it.name }
        when (title) {
            R.string.CALL_RESTAURANT_LABEL -> {
                restaurant.phones.firstOrNull()?.let { phoneNumber ->
                    hotelDiningAnalytics.trackDiningAction(DiningActions.CALL_RESTAURANT)
                    sendEvent(HotelAmenitiesEvents.NavigateToDialer(phoneNumber))
                }
            }

            R.string.RESTAURANT_VISIT_WEBSITE -> {
                restaurant.url?.let { url ->
                    hotelDiningAnalytics.trackDiningAction(DiningActions.VISIT_WEBSITE)
                    sendEvent(HotelAmenitiesEvents.NavigateToWebView(url))
                }
            }

            R.string.STAY_MOBILE_DINING_MAKE_RESERVATION -> {
                restaurant.reservationURL?.let { reservationURL ->
                    hotelDiningAnalytics.trackDiningAction(DiningActions.MAKE_RESERVATION)
                    sendEvent(HotelAmenitiesEvents.NavigateToWebView(reservationURL))
                }
            }
        }
    }

    fun onDineAndDrinkOptionClicked(diningId: String) {
        sendEvent(
                (
                        HotelAmenitiesEvents.NavigateToAmenityDetails(
                                propertyInfo?.brandCode.orEmpty(),
                                propertyInfo?.propertyCode.orEmpty(),
                                diningId,
                                originPageName
                        )
                        )
        )
    }

    override suspend fun getPropertyAmenityInformation(propertyId: String, brandCode: String) {
        val loadingState = propertyRepository.getDining(propertyId).observeProperty().filterTerminalValues().first()

        if (loadingState.isSuccess) {
            restaurants = loadingState.value()?.diningList
                    ?.sortedWith(
                            compareByDescending<PropertyDining> { it.onProperty }
                                    .thenBy { it.distance }
                    ).orEmpty()

            buildDiningTiles(brandCode)
        } else {
            showRetryErrorMessage()
        }
    }

    fun onRetryClicked() {
        // Show loading state
        updateState {
            buildInitialState()
        }

        // Retry property info
        getSelectedProperty(propertyCode, errorHandler = { showRetryErrorMessage() })
    }

    private fun buildDiningTiles(brandCode: String) =
            updateState {
                copy(
                        showRetryErrorMessage = false,
                        headerToDiningTileItemMap = restaurants.groupBy { it.onProperty }.mapValues { (_, restaurantList) ->
                            restaurantList.map {
                                val subtitle = listOfNotNull(it.cuisine, it.attire).toMutableList()

                                if (it.onProperty) {
                                    DiningTile.ImageGalleryDiningTile(ImageGalleryCardItem(
                                            title = it.name.getOrDefault(),
                                            description = subtitle.joinToString(" • "),
                                            imageModels = it.images,
                                            defaultImageRes = it.defaultImage,
                                            diningId = it.diningId.orEmpty()
                                    ))
                                } else {
                                    DiningTile.AmenitiesDiningTile(getNearbyDiningCardItem(
                                            propertyDining = it,
                                            brandCode = brandCode,
                                            subtitle = subtitle
                                    ))
                                }
                            }

                        }.mapKeys { (key, _) ->
                            if (key) R.string.HOTEL_INFO_DINING_AT_THIS_HOTEL else R.string.HOTEL_INFO_DINING_NEARBY
                        }
                )
            }

    private fun getNearbyDiningCardItem(
            propertyDining: PropertyDining,
            brandCode: String,
            subtitle: MutableList<String>
    ): HotelAmenitiesCardTileItem {
        propertyDining.distance?.let { distance ->
            val unitRes = if (LengthUtils.isLocaleMetric()) {
                R.string.PROPERTY_RESULTS_KILOMETERS
            } else {
                R.string.PROPERTY_RESULTS_MILES
            }
            val formattedDistance = "%.1f".format(LengthUtils.metersToLocaleDistance(distance))
            val unitString = contentResolver.getString(unitRes)
            subtitle += "$formattedDistance $unitString"
        }

        return HotelAmenitiesCardTileItem(
                title = propertyDining.name.getOrDefault(),
                subtitle = subtitle.joinToString(" • "),
                description = propertyDining.description,
                brandCode = brandCode,
                hours = propertyDining.sittingServed?.orNull(),
                phoneTextRes = if (propertyDining.phones.isNotEmpty()) R.string.CALL_RESTAURANT_LABEL else null,
                websiteTextRes = if (propertyDining.url?.isNotBlank() == true) R.string.RESTAURANT_VISIT_WEBSITE else null,
                reservationTextRes = if (propertyDining.reservationURL?.isNotBlank() == true) R.string.STAY_MOBILE_DINING_MAKE_RESERVATION else null
        )
    }

    private fun showRetryErrorMessage() {
        updateState {
            copy(showRetryErrorMessage = true)
        }
    }
}

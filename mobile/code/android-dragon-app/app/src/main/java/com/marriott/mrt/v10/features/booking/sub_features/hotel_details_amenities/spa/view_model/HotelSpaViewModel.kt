package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.spa.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.util.PhoneUtils.reformatPhoneNumberWithExtension
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesCardTileItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.AmenitiesViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesEvents
import com.marriott.mrt.v10.model.property.PropertySpa
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@HiltViewModel
class HotelSpaViewModel @Inject constructor(
        bookingRepository: BookingRepository,
        tripsRepository: TripsRepository,
        private val propertyRepository: PropertyRepository,
        analytics: HotelSpaAnalytics
) :
        AmenitiesViewModel<HotelSpaState>(
                propertyRepository,
                bookingRepository,
                tripsRepository,
                analytics = analytics
        ) {

    private var spas = listOf<PropertySpa>()

    companion object {
        private val TAG: String by lazy { HotelSpaViewModel::class.java.simpleName }
    }

    override fun buildInitialState() = HotelSpaState()

    fun onAmenityActionClicked(@StringRes title: Int, name: String) {
        val spa = spas.first { name == it.name }

        when (title) {
            R.string.CALL_SPA -> sendEvent(
                    HotelAmenitiesEvents.NavigateToDialer(
                            spa.phones.firstOrNull().reformatPhoneNumberWithExtension().getOrDefault("")
                    )
            )

            R.string.RESTAURANT_VISIT_WEBSITE -> sendEvent(
                    HotelAmenitiesEvents.NavigateToWebView(spa.url.getOrDefault())
            )

            R.string.STAY_MOBILE_DINING_MAKE_RESERVATION -> sendEvent(
                    HotelAmenitiesEvents.NavigateToWebView(spa.bookNowURL.getOrDefault())
            )
        }
    }

    override suspend fun getPropertyAmenityInformation(propertyId: String, brandCode: String) {
        val loadingState = propertyRepository.getSpas(propertyId).observeProperty()
                .filterTerminalValues().first()

        if (loadingState.isSuccess) {
            spas = loadingState.value()?.spaList
                    ?.sortedWith(
                            compareByDescending<PropertySpa> { it.onProperty }
                                    .thenBy { it.distanceDetailsValue }
                    ).orEmpty()

            buildSpaTiles(brandCode)
        } else {
            sendEvent(HotelAmenitiesEvents.DisplayErrorMessage)
        }
    }

    private fun buildSpaTiles(brandCode: String) =
            updateState {
                copy(
                        headerToTileItemMap = spas.groupBy { it.onProperty }.mapValues { (_, spaList) ->
                            spaList.map { spa ->
                                val formattedServices = spa.spaServicesList.joinToString("\n") { it.trim() }

                                HotelAmenitiesCardTileItem(
                                        title = spa.name.getOrDefault(),
                                        subtitle = spa.distanceDescription,
                                        description = spa.description,
                                        brandCode = brandCode,
                                        infoHeader = R.string.HOTEL_INFO_SPA_TREATMENT_AND_AMENITIES,
                                        info = formattedServices,
                                        hours = spa.operationHours,
                                        phoneTextRes = if (spa.phones.isNotEmpty()) R.string.CALL_SPA else null,
                                        websiteTextRes = if (spa.url?.isNotBlank() == true) R.string.RESTAURANT_VISIT_WEBSITE else null,
                                        reservationTextRes = if (spa.bookNowURL?.isNotBlank() == true) R.string.STAY_MOBILE_DINING_MAKE_RESERVATION else null
                                )
                            }
                        }.mapKeys { (key, _) ->
                            if (key) R.string.HOTEL_INFO_DINING_AT_THIS_HOTEL else R.string.HOTEL_INFO_DINING_NEARBY
                        }
                )
            }
}

package com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.toBinary
import com.marriott.mrt.v10.core.analytics.service.TrackingService
import com.marriott.mrt.v10.core.analytics.tracker.BaseTracker
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatMs
import com.marriott.mrt.v10.core.util.formatSpecialRate
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

const val SEARCH_RESULT_TRACKING_PAGE_NAME = "Search_Results_List"
private const val EVENT_SEARCH_RESULTS_LIST_SEARCH = "search_results_list_search"
private const val EVENT_SEARCH_RESULTS_LIST_HOTEL_CLICK = "Search_Results_List_hotel_click"
private const val EVENT_SEARCH_SEARCH_RESULTS_MAP_HERO_IMAGE_CLICK = "search_results_map_hero_image_click"

class SearchResultsTracker @Inject constructor(
    trackingService: TrackingService,
    private val dateResolver: MRTDateResolver,
    applicationScope: CoroutineScope,
) : BaseTracker(trackingService, applicationScope) {

    override val pageName = SEARCH_RESULT_TRACKING_PAGE_NAME
    private val dateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.API_DEFAULT_FORMAT)
    }

    fun trackingHotelItemClick(propertyCode: String?, clickEventSource: String) {
        trackEvent(EVENT_SEARCH_RESULTS_LIST_HOTEL_CLICK) {
            put("marsha_code", propertyCode ?: "")
            put("button_type", clickEventSource)
            put("button_name", "hotel card")
        }
    }

    fun trackingHeroImageClickInMap(propertyCode: String?) {
        trackEvent(EVENT_SEARCH_SEARCH_RESULTS_MAP_HERO_IMAGE_CLICK) {
            put("marsha_code", propertyCode.orEmpty())
            put("button_type", "button")
            put("button_name", "hero image")
        }
    }

    fun trackingBookingInformation(
        bookingModel: BookingModel,
        resultListCount: Int,
        showMapView: Boolean,
    ) {
        trackEvent(EVENT_SEARCH_RESULTS_LIST_SEARCH) {
            val searchModel = bookingModel.staging
            val filters = searchModel.filters
            val startDate = searchModel.startDate.getOrDefault().toCalendar()
            val endDate = searchModel.endDate.getOrDefault().toCalendar()
            val children = searchModel.childAges.size
            val isSearchingWithPets = searchModel.isSearchingWithPets
            val adults = searchModel.numberOfGuests - children
            val location = searchModel.area.location

            put("search_with_map", isSearchWithMap(showMapView))
            put("search_destination", formatDestination(location))
            put("search_checkin", dateFormatter.formatMs(searchModel.startDate))
            put("search_checkout", dateFormatter.formatMs(searchModel.endDate))
            put("search_staylength", "${startDate.calculateNumberOfNights(endDate)}")
            put("search_roomcount", "${searchModel.numberOfRooms}")
            put("search_adults", "$adults")
            put("search_children", "$children")
            put("search_pet", "${isSearchingWithPets.toBinary()}")
            put("search_special_rat", formatSpecialRate(searchModel))
            put("search_use_points", "${searchModel.isSearchingWithPoints().toBinary()}")
            put("search_datetype", if (searchModel.flexibleDate) "Flexible Dates" else "With Dates")
            put("filter_service", filters?.amenities?.joinToString(",") ?: "")
            put("filter_brand", "${filters?.brands?.joinToString(",")}")
            put("filter_hotel_type", "${filters?.propertyTypes?.joinToString(",")}")
            put("search_sorttype", searchModel.filters?.sortOrder?.name ?: "")
            put("search_resultcount", "$resultListCount")
        }
    }

    private fun isSearchWithMap(showMapView: Boolean): String {
        return if (showMapView) "0" else "1"
    }

    private fun formatDestination(locationModel: LocationModel?): String {
        val location = locationModel ?: return ""

        var city = location.city ?: ""
        val state = location.stateCode ?: ""
        val country = location.countryCode ?: ""

        if (city.isEmpty() && state.isEmpty() && country.isEmpty()) {
            city = location.locationName
        }

        return "$city:$state:$country"
    }
}

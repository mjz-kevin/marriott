package com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.emptyToNull
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.toBinary
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.StringConstants.EMPTY_STRING
import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.VAL_0
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.VAL_1
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.filter.UserFiltersModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatMs
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.SearchResultsAnalytics.Companion.SHOW_AVAILABLE_HOTELS_ONLY
import io.branch.referral.util.BRANCH_STANDARD_EVENT
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@Deprecated("Use SearchResultsTracker")
class SearchResultsAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics,
        private val contentResolver: MRTContentResolver,
        private val dateResolver: MRTDateResolver
) : BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val MAP_VIEW_PAGE_NAME = "Booking Path|Search Results Map"
        private const val LIST_VIEW_PAGE_NAME = "Booking Path|Search Results List"
        private const val PROPERTY_MAP_VIEW_PAGE_NAME = "Booking Path|Search|Property Map"
        private const val SEARCH_FILTER_ACTION = "Booking Path|Search results|Search Filters"
        const val LAR_MAP_VIEW_PAGE_NAME = "LARMapView"
        const val LAR_LIST_VIEW_PAGE_NAME = "LARListView"
        const val SHOW_AVAILABLE_HOTELS_ONLY = "Show Available Hotels Only"
    }

    private val selectedDateFormat by lazy {
        dateResolver.getDateFormatter(R.string.MONTH_DATE_YEAR)
    }

    private val indexLabels = listOf("First", "Second", "Third", "Fourth")

    override fun pageName(): String = LIST_VIEW_PAGE_NAME

    override fun trackPageView(pageName: String) {
        //overriding to do nothing since we're tracking page view manually on this page
    }

    fun trackCTAButtonClick(ctaText: String?) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "CTAButtonClick").apply {
                    if (ctaText?.isNotEmpty() == true) {
                        uri(Value.LOC_BODY, ctaText)
                    }
                }
        )
    }

    fun trackViewRatesClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "").apply {
                    uri(Value.LOC_BODY, "Search Result Selected ")
                }
        )
    }

    fun trackPropertyClick(isMaxOccupancyExceeded: Boolean) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "SERP Result Opened").apply {
                    val description = if (isMaxOccupancyExceeded) "- Max Occupancy Message" else EMPTY_STRING
                    uri("Hotel Search Results", "Property Card Tapped $description")
                }
        )
    }

    fun trackHotelClick(ribbonType: String?) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "HotelClick").apply {
                    if (ribbonType?.isNotEmpty() == true) {
                        contextData[MHR + "ribbonType"] = ribbonType
                    }
                }
        )
    }

    fun trackQuickAccessFilterClick(showMapView: Boolean, index: Int) {
        val indexLabel = indexLabels.getOrNull(index) ?: return
        trackAction(
            showMapView = showMapView,
            action = "${indexLabel}QuickAccessFilter",
            loc = Value.LOC_BODY,
            linkDescription = "$indexLabel Quick Access Filter"
        )
    }

    private fun getPageName(showMapView: Boolean): String {
        return if (showMapView) {
            MAP_VIEW_PAGE_NAME
        } else {
            LIST_VIEW_PAGE_NAME
        }
    }

    fun trackUsePointsChipClick(showMapView: Boolean) {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(
                pageName = getPageName(showMapView),
                action = "EnablePointsTapped"
            ).apply {
                toggleType("Book with Points")
            }
        )
    }

    fun trackAction(
        showMapView: Boolean,
        action: String,
        loc: String,
        linkDescription: String,
        modalName: String? = null
    ) {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(
                pageName = getPageName(showMapView),
                action = action
            ).apply {
                uri(
                    loc = loc,
                    linkDescription = linkDescription
                )
                modalName?.let {
                    modal(it)
                }
            }
        )
    }

    fun trackResultRefinement(filters: UserFiltersModel) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(SEARCH_FILTER_ACTION, SEARCH_FILTER_ACTION).apply {
                    val sortValue = contentResolver.getString(filters.sortOrder.textResId, Locale.ENGLISH)
                    uri("SortBy", sortValue)
                    contextData[MHR + "search.resultRefinements"] = filters.getResultRefinements(sortValue)
                }
        )
    }

    fun trackStates(
            bookingModel: BookingModel,
            resultListCount: Int,
            address: Triple<String, String, String>?,
            searchCount: Int,
            mandatoryFeePresent: Boolean,
            maxOccupancyPresent: Boolean
    ) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName()).apply {
                    val bookingDate = Calendar.getInstance()
                    val startDate: Calendar = bookingModel.search.startDate.getOrDefault().toCalendar()
                    val endDate: Calendar = bookingModel.search.endDate.getOrDefault().toCalendar()
                    val adults = bookingModel.search.numberOfGuests - bookingModel.search.childAges.size
                    val children = bookingModel.search.childAges.size
                    val brandsUsed = bookingModel.search.filters?.brands?.joinToString(separator = ",") {
                        it.name
                    } ?: "All"

                    contextData[MHR + "hotelAvailability.searches"] = VAL_1
                    contextData[MHR + "hotelAvailability.searchVisits"] = VAL_1
                    contextData[MHR + "hotelAvailability.hotelSearch"] = VAL_1
                    contextData[MHR + "multipleSearchPerformed"] = if (searchCount > 1) "1" else "0"
                    contextData[MHR + "checkInDayOfWeek"] = DateUtils.getDayOfWeekText(startDate.time)
                    contextData[MHR + "search.cityStateCountry"] = address?.let {
                        "${address.first},${address.second},${address.third}"
                    }.orEmpty()
                    contextData[MHR + "search.sortType"] = bookingModel.search.filters?.sortOrder?.name
                            ?: "Distance"
                    contextData[MHR + "search.checkInDate"] = selectedDateFormat.formatMs(bookingModel.search.startDate)
                    contextData[MHR + "search.checkOutDate"] = selectedDateFormat.formatMs(bookingModel.search.endDate)
                    contextData[MHR + "flexibleDatesCheckbox"] = "${bookingModel.search.flexibleDate}"
                    contextData[MHR + "searchDate.type"] = getSearchDateType(bookingModel)
                    contextData[MHR + "mobileLatLong"] = "${bookingModel.search.area.location?.latitude}, ${bookingModel.search.area.location?.longitude}"
                    contextData[MHR + "bookingLengthOfStay"] = (startDate.calculateNumberOfNights(endDate)).toString()
                    contextData[MHR + "advancePurchaseWindow"] = (bookingDate.calculateNumberOfNights(startDate, defaultNights = 0)).toString()
                    contextData[MHR + "bookingRoomSearch"] = VAL_1
                    contextData[MHR + "search.roomCount"] = bookingModel.search.numberOfRooms.toString()
                    contextData[MHR + "search.guestCount"] = bookingModel.search.numberOfGuests.toString()
                    contextData[MHR + "search.adults"] = "$adults"
                    contextData[MHR + "search.children"] = "$children"
                    contextData[MHR + "search.brandFilters"] = brandsUsed
                    contextData[MHR + "search.type"] = getSearchType(bookingModel)
                    contextData[MHR + "clusterCode"] = getRateCodes(bookingModel)
                    contextData[MHR + "currencyType"] = bookingModel.search.currencyCode?.name
                            ?: "Hotel Currency"
                    contextData[MHR + "taxesAndFeesToggle"] = "Enabled"
                    contextData[MHR + "weekdayOrWeekendStay"] = DateUtils.getWeekdayOrWeekendStayText(startDate, endDate)
                    contextData[MHR + "search.view"] = "List View"
                    contextData[MHR + "search.resultsNumber"] = resultListCount.toString()
                    contextData[MHR + "search.rateCount"] = bookingModel.search.rateNameCodes.size.toString()
                    if (bookingModel.search.rateNameCodes.size > 1) {
                        contextData[MHR + "bookingPathType"] = "Multi-Rate Enabled Search"
                        contextData[MHR + "search.MultiRate"] = VAL_1
                    } else {
                        contextData[MHR + "search.MultiRate"] = VAL_0
                    }
                    contextData[MHR + "search.petflag"] = bookingModel.search.isSearchingWithPets.toBinary().toString()
                    contextData[MHR + "search.noresultsearch"] = if (resultListCount > 0) VAL_1 else VAL_0
                    bookingModel.search.area.offer?.let {
                        contextData[MHR + "search.offersearch"] = VAL_1
                        contextData[MHR + "search.offer.id"] = it.id
                    }
                    contextData[MHR + "search.filters"] = bookingModel.search.getAppliedFilters()
                    contextData[MHR + "search.mandatoryfees"] = if (mandatoryFeePresent) "TRUE" else "FALSE"
                    if (maxOccupancyPresent) {
                        contextData[MHR + "search.maxoccupancyflag"] = VAL_1
                    }
                    bookingModel.search.fusionSearchId?.let {
                        contextData[MHR + "search.fusionSearchId"] = it
                    }
                }
        )
    }

    private fun getSearchType(bookingModel: BookingModel): String {
        val isRecentlyView = !bookingModel.search.area.property?.ribbonType.isNullOrBlank()
        val isDateSelected = bookingModel.search.startDate != null && bookingModel.search.endDate != null
        val isAutoSuggested = bookingModel.search.area.location?.isAutoSuggestion == true
        val isCurrentLocation = bookingModel.search.area.location?.isCurrentLocation == true
        val isAnywhereSearch = bookingModel.search.area.isMBOPAnywhereSearch
        val isCityPickSearch = bookingModel.search.area.location?.isCityPickList == true
        return when {
            isRecentlyView -> "Recently Viewed Hotel"
            isAnywhereSearch -> "Anywhere Search : With Dates"
            isDateSelected && isCityPickSearch -> "inCity:withDates:editSearch:City-Pick-List"
            isDateSelected && bookingModel.search.recentSearchId != null -> "inCity:withDates:editSearch:City-recentsearch"
            isDateSelected && bookingModel.search.isSearchEdited && isAutoSuggested -> "inCity:withDates:editSearch:City-autosuggest"
            isDateSelected && isCurrentLocation -> "inCity:withDates:GPS"
            !isDateSelected && bookingModel.search.isSearchEdited && isAutoSuggested -> "inCity:withoutDates:editSearch:City-autosuggest"
            else -> ""
        }
    }

    private fun getSearchDateType(bookingModel: BookingModel): String {
        val isDateSelected = bookingModel.search.startDate != null && bookingModel.search.endDate != null
        return when {
            isDateSelected && bookingModel.search.flexibleDate -> "Flexible Date Search"
            isDateSelected -> "specific date search"
            else -> "search without dates"
        }
    }

    fun trackFilterClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "").apply {
                    uri(Value.LOC_BODY, "Search Filters")
                }
        )
    }

    fun trackMapViewStates(bookingModel: BookingModel) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(MAP_VIEW_PAGE_NAME).apply {
                    contextData[MHR + "hotelAvailability.searches"] = VAL_1
                    contextData[MHR + "hotelAvailability.searchVisits"] = VAL_1
                    contextData[MHR + "hotelAvailability.hotelSearch"] = VAL_1
                    bookingModel.search.fusionSearchId?.let {
                        contextData[MHR + "search.fusionSearchId"] = it
                    }
                }
        )
    }

    //TODO when user search property from map PROPERTY_MAP_VIEW_PAGE_NAME (FSD-28437)

    private fun getRateCodes(bookingModel: BookingModel) = mutableListOf<String>().apply {
        bookingModel.search.area.offer?.let { add(it.title) }
        addAll(bookingModel.search.rateNameCodes.map { it.second })
    }.joinToString(separator = ",")

    private fun UserFiltersModel.getResultRefinements(sortValue: String) = StringBuilder().apply {
        append("Sort=$sortValue;")
        append("View=List;")
        append("Available=${isAvailable()};")
        append("Amenities=${getAmenities()};")
    }.toString()

    private fun UserFiltersModel.isAvailable() = if (showAvailableOnly) "Y" else "N"

    private fun UserFiltersModel.getAmenities() = if (amenities.isNotEmpty()) {
        amenities.filter { it.trackingCode != null }.map { it.trackingCode }.joinToString()
    } else {
        "all"
    }

    fun trackWishlistPropertyHeartClick(pageName: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, MarriottAnalyticsConstants.Common.Key.WISHLIST_LINK_CLICK).apply {
                    uri("Property Details Screen", "Property Heart")
                }
        )
    }

    fun trackSearchBranchEvent() {
        logBranchEvent(BRANCH_STANDARD_EVENT.SEARCH)
    }
}

fun SearchModel.getAppliedFilters(): String = mutableListOf<String>().apply {
    if (filters?.showAvailableOnly == true) {
        add(SHOW_AVAILABLE_HOTELS_ONLY)
    }
    filters?.amenities?.formattedNames()?.let {
        add(it)
    }
    currencyCode?.let {
        add("Currency:${it.name}")
    }
    if (filters?.priceFilters?.priceMin != null && filters.priceFilters.priceMax != null) {
        add("Price:${filters.priceFilters.priceMin}-${filters.priceFilters.priceMax}")
    }
    filters?.propertyTypes?.formattedNames()?.let {
        add("Property Types:$it")
    }
}.joinToString("|")

private fun List<Amenity>?.formattedNames() = this?.map {
    it.code
}?.emptyToNull()?.joinToString("|")

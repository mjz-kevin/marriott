package com.marriott.mrt.v10.features.booking.common

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.util.DateUtils.isInFutureFromDate
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import java.util.Calendar
import javax.inject.Inject

/**
 * Util class for common search components
 * ex: permutations text
 *
 */
class SearchResultsUtils @Inject constructor(
        private val dateResolver: MRTDateResolver
) {

    /**
     * Get Search Result Reason
     * @param propertyLARModel Property LAR Model
     * @param search Search Model
     */
    fun getSearchResultsReason(
            propertyLARModel: SelectedPropertyModel.PropertyLARModel,
            search: SearchModel
    ): SearchResultsReason = propertyLARModel.run {
        when {
            search.didLarFail -> SearchResultsReason.LAR_FAILED
            !hasNoRates && !search.flexibleDate -> SearchResultsReason.HAS_RATES
            !hasNoRates && search.flexibleDate -> SearchResultsReason.FLEX_DATES
            isMaxOccupancyExceeded() -> SearchResultsReason.MAX_OCCUPANCY
            !isOpenByStartDate(propertyLARModel, search.startDate) || notOpenTodayAndSoldOut(propertyLARModel, search.startDate) -> {
                SearchResultsReason.OPENING_SOON
            }

            isRateUnavailable() -> SearchResultsReason.RATES_UNAVAILABLE
            isSoldOut() -> SearchResultsReason.SOLD_OUT
            !bookable -> SearchResultsReason.CALL_TO_BOOK
            // Edge case: if property is bookable, not opening soon, status available, no max occ, no special rate
            // but no rate in the response. only applicable for hotels with new brands when they first show on the API with limited data
            else -> SearchResultsReason.NOT_BOOKABLE
        }
    }

    /**
     * Get Search Results Reason
     * @param search Search Model
     */
    fun getSearchResultsReason(
            search: SearchModel
    ): SearchResultsReason? {
        val propertyLARModel = search.area.property?.larModel
        return propertyLARModel?.let { getSearchResultsReason(it, search) }
    }

    /**
     * To Check if it is location permission request dialog
     */
    fun isLocationPermissionRequestResult(titleRes: Int): Boolean =
            titleRes == R.string.SEARCH_LOCATION_SERVICES_DISABLED ||
                    titleRes == R.string.SEARCH_LOCATION_SERVICES_DISABLED_CN

    /**
     * Returns true if this hotel is open by the search's start date.
     */
    private fun isOpenByStartDate(
            propertyLARModel: SelectedPropertyModel.PropertyLARModel,
            searchStartDate: Long?
    ): Boolean = propertyLARModel.run {
        if (!this.openDate.isNullOrBlank() && searchStartDate != null) {
            val startDate = searchStartDate.getOrDefault().toCalendar().time
            dateResolver.genericDateParse(this.openDate)?.let { openDate ->
                startDate.isInFutureFromDate(openDate)
            }.getOrDefault(false)
        } else {
            false
        }
    }

    /**
     * special use case to match web
     * show "opening.." copy even if hotel will be open by start date but is sold out..
     */
    private fun notOpenTodayAndSoldOut(
            propertyLARModel: SelectedPropertyModel.PropertyLARModel,
            searchStartDate: Long?
    ): Boolean = propertyLARModel.run {
        !isOpenToday(this, searchStartDate) && propertyLARModel.isSoldOut()
    }

    /**
     * Returns true if this hotel is open today.
     */
    private fun isOpenToday(
            propertyLARModel: SelectedPropertyModel.PropertyLARModel,
            searchStartDate: Long?
    ): Boolean = propertyLARModel.run {
        if (!this.openDate.isNullOrBlank() && searchStartDate != null) {
            val startDate = Calendar.getInstance().time

            dateResolver.genericDateParse(this.openDate)?.let { openDate ->
                startDate.isInFutureFromDate(openDate)
            }.getOrDefault(false)
        } else {
            false
        }
    }
}

/**
 * @param listCopy      when null, display the rates
 * @param listButtonText    when null, do NOT display the CTA button on list view, otherwise display the button with the copy shown
 * @param mapCardCopy   when null, display the rates
 * @param isPermutation designates whether this search result type is a deviation from "happy path" results and requires special considerations
 */
enum class SearchResultsReason(
        @StringRes val listCopy: Int?,
        @StringRes val listButtonText: Int?,
        @StringRes val mapCardCopy: Int?,
        val isPermutation: Boolean
) {
    HAS_RATES(
            // has rates + user can navigate to RLM
            listCopy = null,
            listButtonText = R.string.VIEW_RATES,
            mapCardCopy = null,
            isPermutation = false
    ),
    FLEX_DATES(
            // has rates + user is doing is a flex dates search so navigate to Flex Cal
            listCopy = null,
            listButtonText = R.string.PROPERTY_SEARCH_RESULTS_BROWSE_DATES,
            mapCardCopy = null,
            isPermutation = false
    ),
    MAX_OCCUPANCY(
            // user is searching for too many guests
            listCopy = R.string.MAXIMUM_OCCUPANCY_GENERIC_TEXT,
            listButtonText = R.string.EDIT_GUESTS,
            mapCardCopy = R.string.PROPERTY_MAXIMUM_OCCUPANCY_MAP_CARD_TEXT,
            isPermutation = true
    ),
    OPENING_SOON(
            listCopy = R.string.PROPERTY_COMING_SOON,
            listButtonText = R.string.PROPERTY_SEARCH_RESULTS_BROWSE_DATES,
            mapCardCopy = R.string.PROPERTY_COMING_SOON,
            isPermutation = true
    ),
    RATES_UNAVAILABLE(
            // any sold out special rate (ex. points)
            listCopy = R.string.PROPERTY_RATE_UNAVAILABLE,
            listButtonText = R.string.PROPERTY_SEARCH_RESULTS_BROWSE_DATES,
            mapCardCopy = R.string.PROPERTY_RATE_UNAVAILABLE,
            isPermutation = true
    ),
    SOLD_OUT(
            // property is bookable but it is sold out
            listCopy = R.string.PROPERTY_SOLD_OUT,
            listButtonText = R.string.PROPERTY_SEARCH_RESULTS_BROWSE_DATES,
            mapCardCopy = R.string.PROPERTY_SOLD_OUT_MAP_CARD,
            isPermutation = true
    ),

    CALL_TO_BOOK(
            // property is NOT bookable
            listCopy = null,
            listButtonText = R.string.PROPERTY_CALL_TO_BOOK,
            mapCardCopy = R.string.PROPERTY_CALL_TO_BOOK,
            isPermutation = true
    ),
    NOT_BOOKABLE(
            // Edge case: if property is bookable, not opening soon, status available, no max occ, no special rate
            // but no rate in the response. only applicable for hotels with new brands when they first show on the API with limited data
            listCopy = null,
            listButtonText = null,
            mapCardCopy = null,
            isPermutation = true
    ),
    LAR_FAILED(
            // LAR API request failed, fallback to cache + preload db
            listCopy = null,
            listButtonText = R.string.PROPERTY_RESULTS_CHECK_AVAILABILITY,
            mapCardCopy = null,
            isPermutation = true
    );

    /**
     * Get list copy
     */
    fun getListCopy(
            contentResolver: MRTContentResolver,
            dateResolver: MRTDateResolver,
            propertyLARModel: SelectedPropertyModel.PropertyLARModel?
    ): String? = when (this) {
        MAX_OCCUPANCY -> {
            if (propertyLARModel?.maxNumberInRooms != null) {
                // display the specific max # allowed, if available
                contentResolver.getString(
                        R.string.MAXIMUM_OCCUPANCY_PER_ROOM_MESSAGE,
                        propertyLARModel.maxNumberInRooms
                )
            } else {
                this.listCopy?.let { contentResolver.getString(it) }
            }
        }

        OPENING_SOON -> {
            getFormattedOpenDate(dateResolver, propertyLARModel)?.let { dateString ->
                listCopy?.let { resId -> // should always have a value
                    contentResolver.getString(resId, dateString)
                }
            }
        }

        else -> this.listCopy?.let { contentResolver.getString(it) }
    }

    /**
     * get map copy
     */
    fun getMapCopy(
            contentResolver: MRTContentResolver,
            dateResolver: MRTDateResolver,
            propertyLARModel: SelectedPropertyModel.PropertyLARModel?
    ): String? = when (this) {
        MAX_OCCUPANCY -> {
            if (propertyLARModel?.maxNumberInRooms != null) {
                // display the specific max # allowed, if available
                contentResolver.getString(
                        R.string.MAXIMUM_OCCUPANCY_MAP_CARD_PER_ROOM_MESSAGE,
                        propertyLARModel.maxNumberInRooms
                )
            } else {
                this.mapCardCopy?.let { contentResolver.getString(it) } // use generic copy
            }
        }

        OPENING_SOON -> {
            getFormattedOpenDate(dateResolver, propertyLARModel)?.let { dateString ->
                mapCardCopy?.let { resId -> // should always have a value
                    contentResolver.getString(resId, dateString)
                }
            }
        }

        else -> this.mapCardCopy?.let { contentResolver.getString(it) }
    }

    /**
     * Returns the formatted opening date for the property
     * ex. May 2023
     */
    private fun getFormattedOpenDate(
            dateResolver: MRTDateResolver,
            propertyLARModel: SelectedPropertyModel.PropertyLARModel?
    ): String? = propertyLARModel?.let {
        if (!it.openDate.isNullOrBlank()) {
            dateResolver.genericDateParse(it.openDate)?.let { date ->
                dateResolver.dateToString(date, R.string.DATE_YEAR_MONTH)
            }.orEmpty()
        } else {
            ""
        }
    }
}

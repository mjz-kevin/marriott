package com.marriott.mrt.v10.core.persistence.models.search

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.filter.UserFiltersModel
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.DateUtils.isDateBetween
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.features.booking.common.RateTypeCode
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD
import java.util.Date

/**
 * Model used to gather search data as the user navigates along the booking path.
 *
 * @param area [AreaModel] contains data related to location, offers, selected property etc
 * @param availableStartDate represents a date before which we cannot select a starting date this search
 * @param availableEndDate represents a date after which we cannot select an ending date for this search
 * @param startDate represents the selected start date for this search
 * @param endDate represents the selected end date for this search
 * @param filters [UserFiltersModel] contains data related to filters (amenities, showAvailableOnly, etc)
 * @param includeTaxesAndFees used to determine the value of the taxes and fees UI throughout the booking flow
 * @param rateNameCodes contains a list of Pairs of rate codes <UI friendly rate name, cluster code>
 * @param isGroupEventSearch indicates whether we're performing a search for a group event
 * @param searchUIMode decide how to show in SearchResultsUI MapView or ListView
 * @param lowestRateCode stores the lowest rate code to be sent into the flex date calendar. Default to standard
 */
data class SearchModel(
        val area: AreaModel = AreaModel(),
        val availableStartDate: Long? = null,
        val availableEndDate: Long? = null,
        val startDate: Long? = null,
        val endDate: Long? = null,
        val flexibleDate: Boolean = false,
        val travelerDetails: TravelerDetailsModel = TravelerDetailsModel(),
        val rateNameCodes: List<(Pair<String, String>)> = mutableListOf(),
        val recentSearchId: String? = null,
        val isSearchEdited: Boolean = false,
        val filters: UserFiltersModel? = null,
        val includeTaxesAndFees: Boolean = true,
        val currencyCode: CurrencyType? = null,
        val fusionSearchId: String? = null,
        val didLarFail: Boolean = false,
        val isGroupEventSearch: Boolean = false,
        val searchUIMode: SearchUIMode? = null,
        val lowestRateCode: String = CODE_STANDARD
) {

    /**
     * @return the [propertyCode] of the selected property for viewing
     */
    val propertyCode: String? get() = area.property?.propertyCode

    /**
     * @return the [property] which has some slimmed down hotel information
     */
    val property: SelectedPropertyModel? get() = area.property

    /**
     * @return true if [location] has a non-null latitude and longitude
     */
    val hasLatLng: Boolean get() = area.location?.latitude != null && area.location.longitude != null

    /**
     * @return true if [category] is not null
     */
    val isCategorySearch: Boolean get() = area.isCategorySearch

    /**
     * @return true if [priceFilters] is not null
     */
    val hasPriceFilters: Boolean get() = filters?.priceFilters != null

    /**
     * Helper val function to read number of rooms from [SearchModel.travelerDetails]
     * @return numberOfRooms in [SearchModel.travelerDetails]
     */
    val numberOfRooms: Int get() = travelerDetails.numberOfRooms

    /**
     * Helper val function to read number of guests from [SearchModel.travelerDetails]
     * @return numberOfGuests in [SearchModel.travelerDetails]
     */
    val numberOfGuests: Int get() = travelerDetails.numberOfGuests

    /**
     * Helper val function to read childAges list from [SearchModel.travelerDetails]
     * @return childAges in [SearchModel.travelerDetails]
     */
    val childAges get() = travelerDetails.childAges

    /**
     * Helper val function to read searching with pets boolean from [SearchModel.travelerDetails]
     * @return isSearchingWithPets in [SearchModel.travelerDetails]
     */
    val isSearchingWithPets get() = travelerDetails.isSearchingWithPets

    /**
     * @return the [propertyLarModel] of the selected property which contains some rates data
     */
    val propertyLarModel: SelectedPropertyModel.PropertyLARModel? get() = area.property?.larModel

    /**
     * @return whether or not this is a multi-night stay
     */
    fun isMultiNight(): Boolean = getNumberOfStayNights() > 1

    /**
     * @return the number of nights in the stay
     */
    fun getNumberOfStayNights(): Int = startDate?.toCalendar()
            ?.calculateNumberOfNights(endDate?.toCalendar())
            .getOrDefault(1)

    /**
     * @return true if the user has enabled Booking with Points for the search
     */
    fun isSearchingWithPoints(): Boolean = rateNameCodes.any {
        RateTypeCode.isInAllRedemptionRates(it.second)
    }

    /**
     * @return true if the user is searching for more than one room for the reservation
     */
    fun isMultiRoom(): Boolean = travelerDetails.isMultiRoom()

    /**
     * @return true if the user is searching for just ONE room for the reservation
     */
    fun isSingleRoom(): Boolean = travelerDetails.isSingleRoom()

    /**
     * @return true if the selected date range is within the offer's date range
     * and meets the minimum # nights requirement
     */
    fun areDatesValidForOffer(): Boolean? = area.offer?.areDatesValidForOffer(startDate, endDate)

    /**
     * @return true if the selected [startDate] and [endDate] are both within the
     * defined [availableStartDate] and [availableEndDate].
     */
    fun areSelectedDatesAvailable(): Boolean {
        if (startDate == null || endDate == null || availableStartDate == null || availableEndDate == null) {
            return false
        }
        val availableStart = availableStartDate.toCalendar()
        val availableEnd = availableEndDate.toCalendar()
        val stayStart = startDate.toCalendar()
        val stayEnd = endDate.toCalendar()
        return stayStart.isDateBetween(availableStart, availableEnd) &&
                stayEnd.isDateBetween(availableStart, availableEnd)
    }

    /**
     * @return whether or not the user has already selected the maximum number of rate codes
     */
    fun areMaxRateCodesSelected(
            maxRateCodeAllowed: Int
    ): Boolean = rateNameCodes.size >= maxRateCodeAllowed

    /**
     * @return the list of special rate codes which are applied
     *
     * @param includePoints when FALSE excludes the "Marriott Bonvoy Points" from the resulting list
     * @param isRateName when TRUE returns the human readable names
     *                          ex. "Marriott Bonvoy Points", "Senior Discount", "Government", etc.
     *                   when FALSE returns the rate cluster codes
     *                          ex. "MW1", "S9R", "GOV"
     */
    fun getSpecialRates(
            includePoints: Boolean = true,
            isRateName: Boolean = true
    ): List<String> = mutableListOf<String>().apply {
        area.offer?.let {
            add(if (isRateName) it.title else it.clusterCode)
        }
        val specialRates = rateNameCodes.filter {
            it.second != CODE_STANDARD && (includePoints || it.second != CODE_POINTS)
        }.map {
            if (isRateName) it.first else it.second
        }
        addAll(specialRates)
    }

    /**
     * @return the formatted Special Rate names if any, or else returns "Add Special Rates".
     * This EXCLUDES the points rate and Lowest regular rate.
     */
    fun specialRatesText(
            contentResolver: MRTContentResolver
    ) = getSpecialRates(includePoints = false, isRateName = true).joinToString().ifEmpty {
        contentResolver.getString(R.string.ADD_SPECIAL_RATES_LABEL)
    }

    /**
     * @return the formatted Special Rate names if any, or else returns null.
     * This EXCLUDES the points rate and Lowest regular rate.
     */
    fun specialRatesText() = getSpecialRates(includePoints = false, isRateName = true)
        .joinToString().ifEmpty { null }

    /**
     * Utility function to take the grand total or fees and average it out per night per room.
     */
    fun getAveragePerNightPerRoom(amount: Double?): Double {
        val numOfRooms = this.numberOfRooms.toDouble()
        val numNights = Date(this.startDate.getOrDefault())
                .calculateNumberOfNights(Date(this.endDate.getOrDefault()))
        return amount.getOrDefault() / numOfRooms / numNights
    }

    /**
     * @return the list of rates used by the user
     */
    fun getRateCodes(): List<String> = rateNameCodes.map { it.second }

    /**
     * Returns whether booking dates are selected or not.
     * */
    fun hasDatesSelected(): Boolean = startDate != null && endDate != null

    /**
     * @returns true if the user's preferred currency is the same as the hotel.
     * If the user has made no explicit currency selection, returns true.
     */
    fun isPreferredCurrencySameAsHotel(
            hotelCurrency: String
    ): Boolean = this.currencyCode?.name?.let {
        hotelCurrency == it
    }.getOrTrue()

    /**
     * Unique key for checking if a search flow has changed or not.
     * Can be used to caching the session data for specific searches.
     * */
    fun searchSessionKey(): String = StringBuilder().apply {
        append(area.property?.propertyCode)
        append(startDate)
        append(endDate)
        append(rateNameCodes.hashCode())
        append(area.offer?.clusterCode)
        append(numberOfGuests)
        append(numberOfRooms)
        append(filters?.customerId)
    }.toString()

    enum class SearchUIMode {
        ListView,
        MapView
    }
}

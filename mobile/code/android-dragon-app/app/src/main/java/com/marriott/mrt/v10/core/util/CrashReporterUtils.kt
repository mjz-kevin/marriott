package com.marriott.mrt.v10.core.util

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCode4XX
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCode5XX
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.filter.UserFiltersModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.rooms_rates.RoomRateRepository.Companion.invalidDateErrorCodes
import com.marriott.mrt.v10.core.repositories.rooms_rates.getRateTypes
import com.marriott.mrt.v10.core.util.DateUtils.toDate
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.model.property.HousekeepingType.PLAN_A_DAILY
import com.marriott.mrt.v10.model.property.HousekeepingType.PLAN_A_EVERY_OTHER_DAY
import com.marriott.mrt.v10.model.property.HousekeepingType.PLAN_B
import java.util.Date

object CrashReporterUtils {

    private const val NINETY_NINE = 99
    private const val ONE_HUNDRED = 100
    private const val ONE_HUNDRED_NINETY_NINE = 199
    private const val TWO_HUNDRED = 200
    private const val TWO_HUNDRED_NINETY_NINE = 299
    private const val THREE_HUNDRED = 300
    private const val THREE_HUNDRED_NINETY_NINE = 399
    private const val FOUR_HUNDRED = 400
    private const val FOUR_HUNDRED_NINETY_NINE = 499
    private const val FIVE_HUNDRED = 500
    private const val FIVE_HUNDRED_NINETY_NINE = 599
    private const val SIX_HUNDRED = 600
    private const val SIX_HUNDRED_NINETY_NINE = 699
    private const val SEVEN_HUNDRED = 700
    private const val SEVEN_HUNDRED_NINETY_NINE = 799
    private const val EIGHT_HUNDRED = 800
    private const val EIGHT_HUNDRED_NINETY_NINE = 899
    private const val NINE_HUNDRED = 900
    private const val NINE_HUNDRED_NINETY_NINE = 999

    /**
     *  Utility extension function that returns map of attributes related to hotel details
     *  for Embrace moment logging
     */
    fun UserFiltersModel.getFiltersDataForSearchResultsMoment(): MutableMap<String, Any> =
            mutableMapOf<String, Any>().apply {
                this["# of applied filters"] = getNumberOfAppliedFilters(true)
                this["isSavedToUserProfile"] = isSavedToUserProfile()
                this["sortOrder"] = sortOrder.name
                this["showAvailableOnly"] = showAvailableOnly
                this["priceMin"] = priceFilters?.priceMin.toString()
                this["priceMax"] = priceFilters?.priceMax.toString()
                this["isPetFilterOn"] = isPetFilterOn()
                this["amenities"] = amenities.map { it.name }
                this["brands"] = brands.map { it.name }
                this["propertyTypes"] = propertyTypes.map { it.name }
                this["distance"] = distance?.formattedDistance.toString()
            }

    /**
     * Returns a map of the search attributes associated to this specific Embrace moment.
     */
    fun SearchModel.getParametersForSearchResultsMoment(dateResolver: MRTDateResolver): MutableMap<String, Any> =
            mutableMapOf<String, Any>().apply {
                this["isSearchEdited"] = isSearchEdited
                this["recentSearchId"] = recentSearchId.toString()
                this["includeTaxesAndFees"] = includeTaxesAndFees

                // location
                area.location?.locationName?.let { this["locationName"] = it }
                area.location?.latitude?.let { this["latitude"] = it }
                area.location?.longitude?.let { this["longitude"] = it }
                area.location?.countryCode?.let { this["countryCode"] = it }
                area.location?.isCurrentLocation?.let { this["isCurrentLocation"] = it }
                area.location?.isCountrySearch?.let { this["isCountrySearch"] = it }

                // dates
                this["currentDate"] = dateResolver.dateToString(System.currentTimeMillis().toDate()).toString()
                this["startDate"] = startDate?.let { dateResolver.dateToString(it.toDate()) }.toString()
                this["endDate"] = endDate?.let { dateResolver.dateToString(it.toDate()) }.toString()
                this["isFlexibleDate"] = flexibleDate
                this["currencyCode"] = currencyCode.toString()

                // rooms / guests / rate codes
                this["numRooms"] = numberOfRooms
                this["numGuests"] = numberOfGuests
                this["isSearchingWithPets"] = isSearchingWithPets
                this["rateNameCodes"] = getRateCodes()

                // offer
                area.offer?.clusterCode?.let { this["offerClusterCode"] = it }
                area.offer?.let {
                    this["offerName"] = it.title
                    this["isBookable"] = it.isBookable
                    this["isMultiPropertyOffer"] = it.isMultiPropertyOffer
                    this["datesValidForOffer"] = areDatesValidForOffer() == true
                }
            }

    /**
     * Returns the search attributes for the Rate List screen moment.
     */
    fun BookingModel.getSearchDataForRateListMoment(
            ratesCount: Int,
            mandatoryFee: String?
    ) = mutableMapOf<String, Any>().apply {
        this["Number of Rate Codes"] = search.rateNameCodes.size
        this["Total Product Count"] = ratesCount
        this["Selected Preferred Currency"] = search.currencyCode?.name ?: "Hotel Currency"
        this["isERS"] = if (roomRate.selectedRate?.isERSReservation == true) "isERS" else "nonERS"
        this["Mandatory Fee"] = mandatoryFee?.let { "hasMandatoryFee" } ?: "noMandatoryFee"
    }

    /**
     *  Utility extension function that returns map of attributes related to hotel details
     *  for Embrace moment logging
     *  Used in HotelDetailsVM and OfferDetailsVM
     */
    fun SearchModel.getSearchDataForHotelDetailsMoment(
            dateResolver: MRTDateResolver,
            navigationResult: String? = null
    ) = mutableMapOf<String, Any>().apply {
        navigationResult?.let { this["navigationResult"] = it }
        this["propertyCode"] = area.property?.propertyCode.toString()
        this["startDate"] = startDate?.let { dateResolver.dateToString(it.toDate()) }.toString()
        this["endDate"] = endDate?.let { dateResolver.dateToString(it.toDate()) }.toString()
        this["nights"] = getNumberOfStayNights()
        this["rooms"] = numberOfRooms
        this["guests"] = numberOfGuests
        this["rateCodes"] = getRateCodes()
        area.offer?.clusterCode?.let { this["offerClusterCode"] = it }
        area.offer?.let { offer ->
            this["offerId"] = offer.id
            this["offerName"] = offer.title
            this["isBookable"] = offer.isBookable
            this["isMultiPropertyOffer"] = offer.isMultiPropertyOffer
            this["datesValidForOffer"] = offer.areDatesValidForOffer(startDate, endDate)
        }
        this["tax and fee included"] = includeTaxesAndFees == true
        this["isFlexDateSearch"] = flexibleDate
        this["isMaxHotel"] = area.property?.larModel?.isMaxHotel == true
    }

    /**
     * Returns map of attributes about the completed reservation that have been finalized
     * for Embrace moment logging.
     * Used in Review Reservation failed/end/cancelled transactions and logInfo.
     *
     * @param isAuthenticated for checking if the user is signed in or guest
     */
    fun BookingModel.getReservationDataForReviewResMoment(
            isAuthenticated: Boolean? = null
    ): MutableMap<String, Any> {
        val booking = this
        val resInfo = this.reservation
        return mutableMapOf<String, Any>().apply {
            // payment
            this["isTemporaryPayment"] = resInfo.isUsingTemporaryPaymentMethod()
            this["accertifyId"] = resInfo.accertifyTransactionId.toString()
            this["isPoints"] = booking.isBookingWithPoints()
            this["isCashAndPoints"] = booking.isBookingWithCashAndPoints()
            this["isPointsUpgrade"] = booking.isBookingRedemptionWithPointsUpgrade()
            this["appliedCertificates"] = resInfo.appliedCertificates.map { it.awardTypeCode }

            // guest
            this["isAuthenticated"] = isAuthenticated.toString()
            this["tempGuestInfo"] = resInfo.temporaryGuestInfo != null
            this["guestsId"] = resInfo.guestsId.toString()

            // add-ons
            this["roomAddOns"] = resInfo.roomAddOns.map { Pair(it.id, it.ordinal) }
            this["houseKeepingType"] = when (resInfo.housekeeping?.type) {
                PLAN_A_DAILY, PLAN_A_EVERY_OTHER_DAY -> "Plan Type A"
                PLAN_B -> "Plan Type B"
                null -> "No HouseKeeping"
            }
            this["houseKeepingSelection"] = resInfo.housekeeping?.selections?.mapIndexed { index, selection ->
                "Room ${index + 1} $selection"
            } ?: "Not Selected"
        }
    }

    /**
     * Returns map of attributes about a reservation that have been finalized
     * for Embrace error logging.
     * Used in Review Reservation terminal error use cases (prevents booking
     * reservation).
     *
     * @param isAuthenticated for checking if the user is signed in or guest
     */
    fun BookingModel.getReservationDataForReviewResErrorLog(
            isAuthenticated: Boolean = false
    ): MutableMap<String, Any> {
        val booking = this
        val resInfo = this.reservation
        return mutableMapOf<String, Any>().apply {
            // payment
            this["isTemporaryPayment"] = resInfo.isUsingTemporaryPaymentMethod()
            this["accertifyId"] = resInfo.accertifyTransactionId.toString()
            this["isPoints"] = booking.isBookingWithPoints()
            this["certificatesApplied"] = resInfo.appliedCertificates.isNotEmpty()

            // guest
            this["isAuthenticated"] = isAuthenticated

            // add-ons
            this["roomAddOnsIncluded"] = resInfo.roomAddOns.isNotEmpty()
        }
    }

    /**
     * Returns map of attributes about the booking that are fixed on Review Reservation
     * for Embrace moment logging.
     *
     * Used in ReviewReservationVM startTransaction
     */
    fun BookingModel.getSearchDataForReviewResMoment(dateResolver: MRTDateResolver): MutableMap<String, Any> {
        val booking = this
        val searchInfo = this.search
        return mutableMapOf<String, Any>().apply {
            // search
            this["propertyCode"] = booking.search.area.property?.propertyCode.toString()
            this["startDate"] = searchInfo.startDate?.let { dateResolver.dateToString(it.toDate()) }.toString()
            this["endDate"] = searchInfo.endDate?.let { dateResolver.dateToString(it.toDate()) }.toString()
            this["currentDate"] = dateResolver.dateToString(System.currentTimeMillis().toDate()).toString()
            this["numRooms"] = searchInfo.numberOfRooms
            this["numGuests"] = searchInfo.numberOfGuests
            this["childAges"] = searchInfo.childAges
            this["withPets"] = booking.reservation.isBookingWithPets()
            this["isMaxHotel"] = searchInfo.area.property?.larModel?.isMaxHotel == true

            // product
            this["productId"] = booking.roomRate.getRateProductId().toString()

            // reservation
            this["isModifyBooking"] = booking.reservation.confirmation != null
        }
    }

    fun BookingModel.getDataForReviewResMoment(isAuthenticated: Boolean, apiErrorMessage: String? = null): MutableMap<String, Any> {
        val booking = this
        return mutableMapOf<String, Any>().apply {
            booking.roomRate.selectedRate?.isERSReservation?.let { isERS ->
                this["isERS"] = if (isERS) {
                    "isERS"
                } else {
                    "nonERS"
                }
            }

            this["User Type"] = if (isAuthenticated) {
                "Authenticated User"
            } else {
                "Guest User"
            }

            this["Rate Type"] = when {
                booking.isBookingWithCashAndPoints() -> "Cash + Points"
                booking.isBookingWithPoints() || booking.isBookingRedemptionWithPointsUpgrade() -> "Points"
                else -> "Cash"
            }

            this["API Error"] = apiErrorMessage ?: "OK"
        }
    }

    fun BookingModel.getDataForBookingReservationMoment(
            isAuthenticated: Boolean,
            apiError: ApiError? = null
    ): MutableMap<String, Any> {
        val booking = this
        return mutableMapOf<String, Any>().apply {
            booking.roomRate.selectedRate?.isERSReservation?.let { isERS ->
                this["isERS"] = if (isERS) {
                    "isERS"
                } else {
                    "nonERS"
                }
            }

            this["User Type"] = if (isAuthenticated) {
                "Authenticated User"
            } else {
                "Guest User"
            }

            this["Rate Type"] = when {
                booking.isBookingWithPoints() || booking.isBookingWithCashAndPoints() ||
                        booking.isBookingRedemptionWithPointsUpgrade() -> "Redemption"

                else -> "Cash"
            }

            this["Api Error"] = when {
                apiError == null -> "OK"
                apiError.httpStatus.isHttpStatusCode4XX() -> apiError.details
                apiError.httpStatus.isHttpStatusCode5XX() -> "${apiError.httpStatus} Server Error"
                else -> "Unknown Error"
            }
        }
    }

    /**
     * Create Properties for embrace moments for room upgrade
     * TODO: APP-22517 This will need to change when scope changes.
     */
    fun BookingModel.getDataForBookingReservationUpgradeMoment(
            isAuthenticated: Boolean,
            finalCart: CartModel? = null,
            oldTotalPrice: RatePrice? = null,
            apiError: ApiError? = null
    ): MutableMap<String, Any> {
        val booking = this
        return mutableMapOf<String, Any>().apply {
            booking.roomRate.selectedRate?.isERSReservation?.let { isERS ->
                this["isERS"] = if (isERS) {
                    "isERS"
                } else {
                    "nonERS"
                }
            }

            this["User Type"] = if (isAuthenticated) {
                "Authenticated User"
            } else {
                "Guest User"
            }

            this["Rate Type"] = when {
                booking.isBookingWithPoints() || booking.isBookingWithCashAndPoints() ||
                        booking.isBookingRedemptionWithPointsUpgrade() -> "Redemption"

                else -> "Cash"
            }

            val oldRate = oldTotalPrice?.originValue
                    ?: booking.reservation.confirmation?.oldTotalPrice?.originValue

            val newRate = finalCart?.grandTotalRate?.originValue
                    ?: booking.reservation.finalCart?.grandTotalRate?.originValue

            val rateDifference = if (oldRate != null && newRate != null) {
                newRate.toInt() - oldRate.toInt()
            } else {
                -1
            }

            this["Rate Difference"] = getRateDifference(rateDifference)

            this["Api Error"] = getApiError(apiError)
        }
    }

    fun SearchModel.getRoomRatesMomentData(
            isERS: Boolean?,
            totalProductCount: Int?,
            apiError: ApiError?,
            maxOccupancyExceeded: Boolean?
    ) = mutableMapOf<String, Any>().apply {
        isERS?.let { this["isERS"] = if (it) "isERS" else "nonERS" }
        this["Number of Rate Codes"] = getRateTypes().size
        this["Selected Preferred Currency"] = currencyCode ?: "Hotel Currency"
        this["Searched Rates"] = when {
            isSearchingWithPoints() && getSpecialRates().isNotEmpty() -> "points + special"
            isSearchingWithPoints() -> "points"
            getSpecialRates().isNotEmpty() -> "special"
            else -> "regular"
        }
        this["Total Product Count"] = when (totalProductCount) {
            in 201..Int.MAX_VALUE -> "200+ rooms"
            in 151..200 -> "151 - 200 rooms"
            in 101..150 -> "101 - 150 rooms"
            in 51..100 -> "51 - 100 rooms"
            in 26..50 -> "26 - 50 rooms"
            in 1..25 -> "1 - 25 rooms"
            0 -> "0 rooms"
            else -> "ERROR"
        }
        this["Api Error"] = when {
            apiError == null -> "2XX OK"
            invalidDateErrorCodes.contains(apiError.code) -> "${apiError.httpStatus} Invalid Date Error"
            apiError.httpStatus.isHttpStatusCode4XX() && maxOccupancyExceeded == true -> "${apiError.httpStatus} Max Occupancy Exceeded"
            apiError.httpStatus.isHttpStatusCode4XX() -> "${apiError.httpStatus} Bad Request"
            apiError.httpStatus.isHttpStatusCode5XX() -> "${apiError.httpStatus} Server Error"
            else -> "Unknown Error"
        }
    }

    /**
     * Submits the Room Rates/Room List Request status as a breadcrumb to Embrace.
     */
    fun SearchModel.logRLMBreadcrumb(
            currentClass: Class<*>,
            methodName: String,
            maxNumberInRooms: Int?,
            dateResolver: MRTDateResolver
    ) {
        CrashReporter.leaveBreadCrumb(
                currentClass = currentClass,
                methodName = methodName,
                details = mutableListOf<String>().apply {
                    maxNumberInRooms?.let {
                        add("maxGuestInRoom=$it")
                    }
                    add("startDate=${startDate?.let { dateResolver.dateToString(Date(it)) }}")
                    add("endDate=${endDate?.let { dateResolver.dateToString(Date(it)) }}")

                    add("guests=$numberOfGuests")
                    add("includeTaxesAndFees=$includeTaxesAndFees")

                    add("propertyCode=${area.property?.propertyCode}")

                    area.offer?.clusterCode?.let {
                        add("offerSearchCode=$it")
                    }
                }.joinToString()
        )

        CrashReporter.leaveBreadCrumb(
                currentClass = currentClass,
                methodName = methodName,
                details = "rateCodes=${getRateCodes().joinToString()}"
        )
    }

    /**
     * Returns a map of the search attributes associated to this specific Embrace moment.
     */
    fun SearchModel.getParametersForSearchResultsTimerMoment(
            larResultSize: Int?,
            eAPIFeatureFlag: Boolean,
            apiError: ApiError?,
    ): MutableMap<String, Any> =
            mutableMapOf<String, Any>().apply {
                this["Backend System"] = if (hasLatLng && eAPIFeatureFlag) "eAPI" else "GQL"
                this["LAR Result Count"] = when (larResultSize) {
                    in 201..Int.MAX_VALUE -> "200+ results"
                    in 151..200 -> "151 - 200 results"
                    in 101..150 -> "101 - 150 results"
                    in 51..100 -> "51 - 100 results"
                    in 26..50 -> "26 - 50 results"
                    in 1..25 -> "1 - 25 results"
                    0 -> "0 results"
                    else -> "ERROR"
                }
                this["Preferred Currency"] = currencyCode?.name ?: "Hotel Currency"
                this["Api Error"] = when {
                    apiError == null -> "OK"
                    invalidDateErrorCodes.contains(apiError.code) -> "${apiError.httpStatus} Invalid Date Error"
                    apiError.httpStatus.isHttpStatusCode4XX() -> "${apiError.httpStatus} Bad Request"
                    apiError.httpStatus.isHttpStatusCode5XX() -> "${apiError.httpStatus} Server Error"
                    else -> "${apiError.httpStatus} Unknown Error"
                }
            }

    private fun getRateDifference(rateDifference: Int) = when (rateDifference) {
        in Int.MIN_VALUE..-1 -> "Error Occurred Calculating Rate Difference"
        0 -> "No Change"
        in 1..NINETY_NINE -> "< 100"
        in ONE_HUNDRED..ONE_HUNDRED_NINETY_NINE -> "100 - 200"
        in TWO_HUNDRED..TWO_HUNDRED_NINETY_NINE -> "200 - 300"
        in THREE_HUNDRED..THREE_HUNDRED_NINETY_NINE -> "300 - 400"
        in FOUR_HUNDRED..FOUR_HUNDRED_NINETY_NINE -> "400 - 500"
        in FIVE_HUNDRED..FIVE_HUNDRED_NINETY_NINE -> "500 - 600"
        in SIX_HUNDRED..SIX_HUNDRED_NINETY_NINE -> "600 - 700"
        in SEVEN_HUNDRED..SEVEN_HUNDRED_NINETY_NINE -> "700 - 800"
        in EIGHT_HUNDRED..EIGHT_HUNDRED_NINETY_NINE -> "800 - 900"
        in NINE_HUNDRED..NINE_HUNDRED_NINETY_NINE -> "900 - 1000"
        else -> "> 1000"
    }

    /**
     * Get API Errors when only need basic OK, 400, 500, Unknown
     */
    private fun getApiError(apiError: ApiError?): String {
        return when {
            apiError == null -> "OK"
            apiError.httpStatus.isHttpStatusCode4XX() -> apiError.details
            apiError.httpStatus.isHttpStatusCode5XX() -> "${apiError.httpStatus} Server Error"
            else -> "Unknown Error"
        }
    }
}

package com.marriott.mrt.v10.core.repositories.lowest_available_rate

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCalendarSearchByPropertyQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CalendarSearchByPropertyInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CalendarSearchOptionsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CalendarSearchRateRequestType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CalendarSearchRateRequestTypeOption
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.v10.core.networking.graphql_services.services.SearchGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.util.DateIterator
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatCalendar
import com.marriott.mrt.v10.features.booking.common.RateTypeCode
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_REDEMPTION
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.isSpecialCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Date
import javax.inject.Inject

/**
 * Builder to use data from the calendar search by property endpoint to create the
 * map of rate values for the months needed.
 *
 * @param authManager: used for accessing customer id if applicable
 * @param dateResolver: used for parsing calendar dates
 * @param searchGQLService: used for hitting the DTT calendar by property endpoint
 */
class DTTFlexDateCalendarBuilder @Inject constructor(
    private val authManager: AuthManager,
    private val dateResolver: MRTDateResolver,
    private val searchGQLService: SearchGQLService
) {
    private val apiDateFormatter by lazy {
        dateResolver.getDateTimeFormatter(R.string.API_DEFAULT_FORMAT)
    }

    /**
     * Take in the arguments from the BookingModel and find the rates for the months in view
     * on the flex date calendar.
     *
     * @param bookingModel current booking session
     * @param dateRange Uses the provided start/end dates or those stored in booking model.
     *
     * @return Triple<RatePointsPrice?, RatePrice?>>
     *              1. RatePointsPrice? - points rate when searching for points rates
     *              2. RatePrice? - cash rate without taxes & fees
     *              3. RatePrice? - cash rate with taxes & fees if applicable
     */
    suspend fun calendarSearchByProperty(
        bookingModel: BookingModel,
        dateRange: Pair<Calendar, Calendar>? = null
    ): Either<Map<String, Triple<RatePointsPrice?, RatePrice?, RatePrice?>>, ApiError> =
        withContext(
            Dispatchers.IO
        ) {
            val startDate = if (dateRange != null) {
                dateRange.first.time
            } else {
                Date(bookingModel.search.startDate.getOrDefault())
            }

            val endDate = if (dateRange != null) {
                dateRange.second.time
            } else {
                Date(bookingModel.search.endDate.getOrDefault())
            }

            val rateType = buildCalendarRequestRates(
                bookingModel.search.lowestRateCode,
                bookingModel.search.rateNameCodes,
                bookingModel.search.area.offer,
                bookingModel.search.isSearchingWithPoints()
            )
            val input = CalendarSearchByPropertyInput(
                propertyId = bookingModel.search.area.property?.propertyCode?.uppercase().orEmpty(),
                options = CalendarSearchOptionsInput(
                    startDate = dateResolver.dateToString(startDate).orEmpty(),
                    endDate = dateResolver.dateToString(endDate).orEmpty(),
                    numberOfDays = 1,
                    includeTaxesAndFees = bookingModel.search.includeTaxesAndFees.toOptional(),
                    numberInParty = bookingModel.search.numberOfGuests.toOptional(),
                    customerId = authManager.customerId.toOptional(),
                    rateRequestTypes = rateType
                )
            )

            val searchResponse = searchGQLService.calendarSearchByPropertyIds(input)

            if (searchResponse is Either.Success) {
                val rateMap = buildDateRateMap(
                    searchResponse.value.response?.search?.calendarSearchByProperty,
                    rateType.first().type.toString()
                )
                Either.Success(rateMap)
            } else {
                val reason = (searchResponse as? Either.Failure)?.reason ?: ""
                Either.Failure(ApiError("Failed to fetch calendar by property: $reason"))
            }
        }

    /**
     * Returns map of dates and the corresponding lowest rates for that day.
     *
     * @param searchResponse: response from the query
     */
    private fun buildDateRateMap(
        searchResponse: AndroidCalendarSearchByPropertyQuery.CalendarSearchByProperty?,
        rateType: String
    ): Map<String, Triple<RatePointsPrice?, RatePrice?, RatePrice?>> {
        val rateMap = mutableMapOf<String, Triple<RatePointsPrice?, RatePrice?, RatePrice?>>()

        searchResponse?.edges?.forEach { edge ->
            val node = edge?.node
            val rateModes = node?.rateModes

            val rate = rateModes?.lowestAverageRate?.amount
            val startDate =
                dateResolver.genericDateParse(node?.startDate.toString())?.toCalendar()
            val endDate =
                dateResolver.genericDateParse(node?.endDate.toString())?.toCalendar()

            /*Some ACRS properties return both cash and points rate, need to check if user searched with points rate code.
            Since ACRS returns both rates, if the rate the user searched for is null but the other rate returned by ACRS is available,
            the node will still be included in the response.*/
            val nightlyRate = if (rateType.lowercase().contains(CODE_REDEMPTION)) {
                //if the rate is null, dont add this node to the rate map(handles above edge case in ACRS properties)
                val points = rateModes?.pointsPerQuantity?.points ?: return@forEach
                val ratePointsPrice = RatePointsPrice(
                    freeNights = null,
                    points = points
                )
                //user was searching with points
                Triple(ratePointsPrice, null, null)
            } else {
                //user searched with cash rate code
                //if the rate amount field is null, dont add this node to the rate map(handles above edge case in ACRS properties)
                val rateAmount = rate?.amount ?: return@forEach
                val totalRate = RatePrice(
                    originCurrency = rate.currency.getOrDefault(),
                    localCurrency = rate.currency.getOrDefault(),
                    originValue = Convert.formatToDecimalPlaces(
                        rateAmount.toString().toDouble(),
                        rate.decimalPoint
                    ),
                    localValue = Convert.formatToDecimalPlaces(
                        rateAmount.toString().toDouble(),
                        rate.decimalPoint
                    )
                )
                Triple(null, totalRate, totalRate)
            }

            if (startDate != null && endDate != null) {
                /*need to clear the offset in order to match how the date iterator determines if we have
                more dates in range*/
                val endDateFormat = endDate.apply { set(Calendar.DST_OFFSET, 0) }
                val dateIterator = DateIterator(startDate, endDateFormat)
                // If a node contains a range of dates, add rate for each date in range
                dateIterator.forEach { date ->
                    rateMap[apiDateFormatter.formatCalendar(date)] = nightlyRate
                }
            }
        }

        return rateMap
    }

    /**
     * If user was searching with multiple rates, determines which rate to send into the query
     * since it only accepts one rate. Follows same logic as iOS.
     *
     * Priority as follows:
     * 1. Points
     * 2. Lowest cash rate(offer, special rates, or standard)
     *
     * @param lowestRateCode: rate code corresponding to the lowest rate for the selected property
     * @param rateNameCodes: list of user's selected rate codes
     * @param offer: offer model(if available)
     * @param isSearchingWithPoints: true if user is executing a points search
     */
    private fun buildCalendarRequestRates(
        lowestRateCode: String?,
        rateNameCodes: List<(Pair<String, String>)>,
        offer: OfferModel?,
        isSearchingWithPoints: Boolean
    ): List<CalendarSearchRateRequestTypeOption> {
        val result = mutableListOf<CalendarSearchRateRequestTypeOption>()

        when {
            //use redemption code
            isSearchingWithPoints -> {
                val rateType =
                    rateNameCodes.firstOrNull { RateTypeCode.isInAllRedemptionRates(it.second) }
                val rateRequestType = rateType?.second ?: CODE_POINTS
                result.add(
                    CalendarSearchRateRequestTypeOption(
                        CalendarSearchRateRequestType.REDEMPTION.toOptional(),
                        rateRequestType.toOptional()
                    )
                )
            }
            (isSpecialCategory(lowestRateCode)) -> {
                val rateType = CalendarSearchRateRequestType.entries.firstOrNull {
                    lowestRateCode?.contains(it.rawValue, true) == true
                }
                val rateRequestType = rateType ?: CalendarSearchRateRequestType.CLUSTER
                result.add(
                    CalendarSearchRateRequestTypeOption(
                        rateRequestType.toOptional(),
                        lowestRateCode.toOptional()
                    )
                )
            }
            (lowestRateCode?.equals(offer?.clusterCode) == true) -> {
                result.add(
                    CalendarSearchRateRequestTypeOption(
                        CalendarSearchRateRequestType.CLUSTER.toOptional(),
                        lowestRateCode.toOptional()
                    )
                )
            }
            //otherwise standard rate
            else -> {
                result.add(
                    CalendarSearchRateRequestTypeOption(
                        CalendarSearchRateRequestType.STANDARD.toOptional()
                    )
                )
            }
        }

        return result
    }
}

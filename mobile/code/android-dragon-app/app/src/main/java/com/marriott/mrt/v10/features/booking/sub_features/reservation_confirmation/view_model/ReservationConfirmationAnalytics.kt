package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.extensions.toBinary
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.LINK_CLICK
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.VAL_0
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.VAL_1
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import com.marriott.mrt.v10.core.persistence.models.booking.BookingAnalyticsModel
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.carts.numberOfFreeNights
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatCal
import com.marriott.mrt.v10.core.util.getFormattedDate
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

class ReservationConfirmationAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics,
        dateResolver: MRTDateResolver,
        contentResolver: MRTContentResolver
) : BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val MODIFY_BOOKING_PAGE_NAME = "Booking Path|Modify|Confirmation"
        private const val VERSION_NUMBER = 2
        private const val CURRENCY_CODE = "USD"
        private const val VAL_NA = "NA"

        // Booking Engine
        private const val BOOKING_ENGINE_MARSHA = "MARSHA"
        private const val BOOKING_ENGINE_ERS = "ERS"

        //housekeeping
        private const val HOUSEKEEPING_SERVICE_PLAN_A = "A"
        private const val HOUSEKEEPING_SERVICE_PLAN_B = "B"
        private const val HOUSEKEEPING_SERVICE_PLAN_A_ACCEPT = "Accept Service"
        private const val HOUSEKEEPING_SERVICE_PLAN_A_DECLINE = "Decline Service"
        private const val HOUSEKEEPING_SERVICE_PLAN_B_NO_SERVICE = "No Service"
        private const val HOUSEKEEPING_SERVICE_PLAN_B_REQUEST_SERVICE = "Request Service"

        //Upsell
        private const val UPSELL_ORIGIN_TRIPS = "TRIPS"
        private const val UPSELL_ORIGIN_COMMERCE = "COMMERCE"
    }

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_TWO_DECIMALS_NO_COMMAS))
    }

    private val dateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.MONTH_DATE_YEAR)
    }

    private val dateShortFormatter by lazy {
        SimpleDateFormat(contentResolver.getString(R.string.MONTH_DATE_YEAR_NO_GAP), Locale.getDefault())
    }

    override fun pageName(): String = "Booking Path|Confirmation"

    override fun trackPageView(pageName: String) {
        //Tracking states manually on this page
    }

    fun trackOnCustomBrandCompleteVerificationAction() {
        val pageName = pageName()
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, LINK_CLICK).apply {
                    uri(
                            MarriottAnalyticsConstants.Common.Value.LOC_BODY,
                            "$pageName:Guest Action Required:Get Started"
                    )
                }
        )
    }

    fun trackStates(
            bookingModel: BookingModel,
            cartModel: CartModel?,
            cardType: String,
            analyticsModel: ReservationConfirmationAnalyticsModel,
            numberOfUpsellRooms: Int?
    ) {
        val startDate: Calendar = Calendar.getInstance().apply {
            timeInMillis = bookingModel.search.startDate.getOrDefault()
        }
        val endDate = Calendar.getInstance().apply {
            timeInMillis = bookingModel.search.endDate.getOrDefault()
        }

        val cart = bookingModel.reservation.finalCart
        val rate = bookingModel.roomRate.selectedRate?.productRates?.firstOrNull()
        val marshaCode = bookingModel.search.area.property?.propertyCode
        val numTotalNights = startDate.calculateNumberOfNights(endDate)
        val totalRoomNights = bookingModel.search.numberOfRooms * numTotalNights
        val numFreeNights = cartModel?.nightlyRates?.numberOfFreeNights()?.zeroOrNegativeToNull()
            ?: rate?.numberFreeNights.getOrDefault()
        val numFNANights = bookingModel.reservation.appliedCertificates.sumOf { it.numberOfNights }

        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName()).apply {
                    trackStateProductsAndRevenue(
                            bookingModel,
                            marshaCode,
                            this,
                            totalRoomNights,
                            analyticsModel
                    )
                    // booking details
                    trackStateBookingDetails(contextData, bookingModel, analyticsModel)

                    contextData[MHR + "bookingLengthOfStay "] = numTotalNights.toString()
                    contextData[MHR + "brandStayIndicator"] = getBrandStayIndicator(bookingModel, startDate, endDate)
                    contextData[MHR + "checkInDayOfWeek3"] = DateUtils.getDayOfWeekText(startDate.time)
                    contextData[MHR + "rateProgramCode"] = rate?.rateSegments?.firstOrNull()?.id.orEmpty()
                    contextData[MHR + "creditCardType"] = cardType
                    contextData[MHR + "rewardsPoints"] = cart?.grandTotalPointsRate?.points?.toString().orEmpty()
                    contextData[MHR + "rateSegment"] = rate?.rateSegments?.firstOrNull()?.planTypeCode.toString()
                    contextData[MHR + "ismemberrate"] = "${rate?.isMembersOnly == true}"

                    // offer details
                    trackStateOfferDetails(contextData, bookingModel)

                    // tracking night counts
                    trackStateNightCounts(
                            contextData,
                            bookingModel,
                            numTotalNights,
                            numFreeNights,
                            numFNANights,
                            analyticsModel.usedPoints
                    )

                    //housekeeping
                    trackStateHousekeeping(contextData, bookingModel)

                    // room upgrade
                    contextData[MHR + "numberofupsellrooms"] = numberOfUpsellRooms?.toString().orEmpty()

                    // fusion
                    bookingModel.search.fusionSearchId?.let {
                        contextData[MHR + "search.fusionSearchId"] = it
                    }
                }
        )
    }

    private fun trackStateProductsAndRevenue(
            bookingModel: BookingModel,
            marshaCode: String?,
            state: AnalyticsEvent.State,
            totalRoomNights: Int,
            analyticsModel: ReservationConfirmationAnalyticsModel
    ) {
        val taxesAndFees = bookingModel.reservation.finalCart?.totalTaxesAndFees?.originValue.getOrDefault()
        val convertedTaxesAndFees = analyticsModel.taxesAndFeesUSD?.originValue
        val totalRoomNightlyAmount = analyticsModel.subTotalRateUSD?.originValue
                ?: bookingModel.reservation.finalCart?.subTotalRate?.originValue

        // FSD-74159: need to remove all commas for Adobe product purposes
        val currencyAmount = totalRoomNightlyAmount?.let { decimalFormatter.format(it).replace(",", ".") }.orEmpty()

        state.apply {
            // products data from Reservation Confirmation has marsha code, total no of nights,
            // and subtotal price of rooms with prefix ROOM as the room, price, and night are booked
            // and need to be tracked as per analytics request
            productsWithROOM("$marshaCode;$totalRoomNights;$currencyAmount")
            contextData["aa.event.currencyamount"] = currencyAmount
            contextData["aa.version"] = VERSION_NUMBER.toString()
            contextData[MHR + "averagedailyrate"] = bookingModel.search.getAveragePerNightPerRoom(
                    totalRoomNightlyAmount
            ).toString()

            if ((analyticsModel.subTotalRateUSD == null || analyticsModel.subTotalRateUSD.originCurrency != CURRENCY_CODE) &&
                    (!analyticsModel.usedPoints || bookingModel.isBookingWithCashAndPoints())
            ) {
                contextData[MHR + "currencyconversionfailed"] = "true"
                contextData[MHR + "currencycode"] = analyticsModel.subTotalRateUSD?.originCurrency.getOrDefault()
                contextData[MHR + "taxesAndFees"] = decimalFormatter.format(taxesAndFees)
            } else {
                contextData[MHR + "currencycode"] = CURRENCY_CODE
                contextData[MHR + "taxesAndFees"] = decimalFormatter.format(convertedTaxesAndFees.getOrDefault())
            }
        }
    }

    private fun trackStateBookingDetails(
            contextData: HashMap<String, String>,
            bookingModel: BookingModel,
            analyticsModel: ReservationConfirmationAnalyticsModel
    ) {
        val bookingDate = Calendar.getInstance()
        val startDate = bookingModel.search.startDate?.toCalendar()
        val numRooms = bookingModel.search.numberOfRooms

        contextData[MHR + "appBookingEngine"] = getBookingEngine(bookingModel)
        contextData[MHR + "bookingCheckinDate"] = dateFormatter.getFormattedDate(bookingModel.search.startDate)
        contextData[MHR + "bookingCheckoutDate"] = dateFormatter.getFormattedDate(bookingModel.search.endDate)
        contextData[MHR + "advancePurchaseWindow"] = Calendar.getInstance().calculateNumberOfNights(startDate, defaultNights = 0).toString()
        contextData[MHR + "bookingRoomCount "] = numRooms.toString()
        contextData[MHR + "bookingVisits"] = VAL_1
        contextData[MHR + "cashpointsmix"] = getCashType(bookingModel, analyticsModel.usedPoints)
        contextData[MHR + "clusterCode"] = bookingModel.roomRate.selectedRate?.rateCategoryCode.orEmpty()
        contextData[MHR + "confirmedBookingDetailsVisits"] = VAL_1
        contextData[MHR + "logins"] = VAL_1
        contextData[MHR + "loginVisits"] = VAL_1
        contextData[MHR + "purchase"] = VAL_1
        contextData[MHR + "rooms"] = numRooms.toString()
        contextData[MHR + "ribbonType"] = bookingModel.search.area.property?.ribbonType.orEmpty()
        contextData[MHR + "roomPool"] = bookingModel.roomRate.selectedRate?.roomTypeId?.uppercase().orEmpty()
        contextData[MHR + "purchaseID"] = getPurchaseId(bookingModel, bookingDate)

        // limited rooms
        contextData[MHR + "limitedRooms"] = bookingModel.roomRate.selectedRate?.getLimitedRoomCount()?.toString()
                ?: VAL_NA

        // pet details
        val isBookingWithPets = bookingModel.reservation.isBookingWithPets()
        contextData[MHR + "booking.petfee"] = if (isBookingWithPets) analyticsModel.petFee.toString() else VAL_0
        contextData[MHR + "booking.petflag"] = isBookingWithPets.toBinary().toString()
    }

    private fun trackStateOfferDetails(contextData: HashMap<String, String>, bookingModel: BookingModel) {
        contextData[MHR + "offer.id"] = bookingModel.search.area.offer?.id.orEmpty()
        contextData[MHR + "offer.name"] = bookingModel.search.area.offer?.title.orEmpty()
        contextData[MHR + "offer.match"] = bookingModel.getOfferMatch()
        contextData[MHR + "offer.type"] = bookingModel.search.getOfferType()
    }

    private fun trackStateNightCounts(
            contextData: HashMap<String, String>,
            bookingModel: BookingModel,
            numTotalNights: Int,
            numFreeNights: Int,
            numFNANights: Int,
            usedPoints: Boolean
    ) {
        contextData[MHR + "res_points_nights"] = bookingModel.numPointsNights(numTotalNights, numFreeNights, numFNANights, usedPoints).toString()
        contextData[MHR + "res_FNA_nights"] = bookingModel.reservation.numFNANights().toString()
        contextData[MHR + "res_cash_nights"] = bookingModel.numCashNights(numTotalNights, usedPoints, numFNANights).toString()
        contextData[MHR + "res_freenights_nights"] = numFreeNights.toString()
        contextData[MHR + "res_FNAtopoff_nights"] = bookingModel.reservation.numFNATopOffNights().toString()
        contextData[MHR + "res_fna_points"] = bookingModel.totalTopUpPointsUsed().toString()
        contextData[MHR + "res_cashandpoints_nights"] = bookingModel.numCashAndPointsNights(numTotalNights, numFreeNights).toString()
    }

    private fun trackStateHousekeeping(contextData: HashMap<String, String>, bookingModel: BookingModel) {
        bookingModel.reservation.housekeeping?.let { housekeeping ->
            val serviceDefault = housekeeping.selections.joinToString {
                if (it == housekeeping.type.defaultSelection) VAL_1 else VAL_0
            }
            when {
                housekeeping.type.isPlanA() -> {
                    contextData[MHR + "conf_service_plan"] = HOUSEKEEPING_SERVICE_PLAN_A
                    contextData[MHR + "conf_service_default"] = serviceDefault
                    contextData[MHR + "conf_service_type"] = housekeeping.selections.joinToString {
                        if (it == housekeeping.type.defaultSelection) HOUSEKEEPING_SERVICE_PLAN_A_ACCEPT else HOUSEKEEPING_SERVICE_PLAN_A_DECLINE
                    }
                }

                housekeeping.type.isPlanB() -> {
                    contextData[MHR + "conf_service_plan"] = HOUSEKEEPING_SERVICE_PLAN_B
                    contextData[MHR + "conf_service_default"] = serviceDefault
                    contextData[MHR + "conf_service_type"] = housekeeping.selections.joinToString {
                        if (it == housekeeping.type.defaultSelection) HOUSEKEEPING_SERVICE_PLAN_B_NO_SERVICE else HOUSEKEEPING_SERVICE_PLAN_B_REQUEST_SERVICE
                    }
                }
            }
        }
    }

    fun trackModifyStates(
            bookingModel: BookingModel,
            analyticsModel: BookingAnalyticsModel,
            numberOfUpsellRooms: Int?
    ) {
        val startDate: Calendar = bookingModel.search.startDate.getOrDefault().toCalendar()
        val endDate: Calendar = bookingModel.search.endDate.getOrDefault().toCalendar()
        val numRooms = bookingModel.search.numberOfRooms

        marriottAnalytics.trackState(
                AnalyticsEvent.State(MODIFY_BOOKING_PAGE_NAME).apply {
                    productsWithROOM(bookingModel.search.area.property?.propertyCode.getOrDefault())
                    contextData[MHR + "bookingLengthOfStay "] = startDate.calculateNumberOfNights(endDate).toString()
                    contextData[MHR + "checkInDayOfWeek3"] = DateUtils.getDayOfWeekText(startDate.time)
                    contextData[MHR + "loginVisits"] = VAL_1
                    contextData[MHR + "logins"] = VAL_1
                    contextData[MHR + "roomPool"] = bookingModel.roomRate.selectedRate?.roomTypeId?.uppercase().orEmpty()
                    contextData[MHR + "search.checkinDate"] = dateFormatter.getFormattedDate(bookingModel.search.startDate)
                    contextData[MHR + "search.checkoutDate"] = dateFormatter.getFormattedDate(bookingModel.search.endDate)
                    contextData[MHR + "search.roomCount "] = numRooms.toString()
                    contextData[MHR + "weekdayOrWeekendStay"] = DateUtils.getWeekdayOrWeekendStayText(startDate, endDate)
                    contextData[MHR + "appBookingEngine"] = BOOKING_ENGINE_MARSHA
                    contextData[MHR + "loggingurl"] = analyticsModel.loggingUrlStatus.orEmpty()
                    contextData[MHR + "creditCardStatus"] = analyticsModel.creditCardStatus.orEmpty()
                    contextData[MHR + "stayType"] = analyticsModel.stayType.orEmpty()
                    contextData[MHR + "ismemberrate"] = "${bookingModel.roomRate.selectedRate?.productRates?.firstOrNull()?.isMembersOnly == true}"

                    // limited rooms
                    contextData[MHR + "limitedRooms"] = bookingModel.roomRate.selectedRate?.getLimitedRoomCount()?.toString()
                            ?: VAL_NA

                    bookingModel.reservation.confirmation?.roomUpgradeAnalyticsModel?.let {
                        contextData[MHR + "purchaseID"] = getPurchaseId(bookingModel, Calendar.getInstance())
                        contextData[MHR + "upsellcard"] = it.roomUpgradeCardAnalyticsInfo.orEmpty()
                        contextData[MHR + "upsellconversion"] = VAL_1
                        contextData[MHR + "upsellorigin"] =
                                if (bookingModel.reservation.confirmation.roomUpgradeAnalyticsModel.isFromTrips) {
                                    UPSELL_ORIGIN_TRIPS
                                } else {
                                    UPSELL_ORIGIN_COMMERCE
                                }
                    }
                    contextData[MHR + "numberofupsellrooms"] = numberOfUpsellRooms?.toString().orEmpty()
                }
        )
    }

    private fun getBrandStayIndicator(bookingModel: BookingModel, startDate: Calendar, endDate: Calendar): String {
        val brandCode = bookingModel.search.area.property?.brandCode.orEmpty()
        val stayType = DateUtils.getWeekdayOrWeekendStayText(startDate, endDate)
        return "$brandCode:$stayType"
    }

    private fun getPurchaseId(bookingModel: BookingModel, bookingDate: Calendar): String {
        val confirmationNumber = bookingModel.reservation.confirmation?.roomReservationMetadata?.firstOrNull()?.confirmationNumber
        val purchaseDate = dateShortFormatter.formatCal(bookingDate)
        return "$purchaseDate$confirmationNumber"
    }

    private fun getCashType(bookingModel: BookingModel, usedPoints: Boolean): String {
        val appliedFNA = bookingModel.reservation.appliedCertificates.isNotEmpty()
        val isCashAndPoints = usedPoints && bookingModel.isBookingWithCashAndPoints()
        return when {
            appliedFNA && usedPoints -> "Points+FNA"
            appliedFNA -> "FNA"
            isCashAndPoints -> "Cash+Points"
            usedPoints -> "Points"
            else -> "Cash"
        }
    }

    private fun getBookingEngine(bookingModel: BookingModel) =
            if (bookingModel.roomRate.selectedRate?.isERSReservation == true) {
                BOOKING_ENGINE_ERS
            } else {
                BOOKING_ENGINE_MARSHA
            }

    // Number of nights using only cash.
    private fun BookingModel.numCashNights(totalNights: Int, usedPoints: Boolean, numFNANights: Int): Int {
        return when {
            !usedPoints && !isBookingWithCashAndPoints() && numFNANights.isZero() -> totalNights
            else -> 0
        }
    }

    // Total points used for fna top up.
    private fun BookingModel.totalTopUpPointsUsed(): Int = reservation.appliedCertificates.sumOf {
        it.topOffPoints.getOrDefault()
    }

    // Number of nights by fna top up.
    private fun ReservationModel.numFNATopOffNights(): Int = appliedCertificates.filter {
        it.topOffPoints.isGreaterThan(0) == true
    }.sumOf {
        it.numberOfNights
    }

    // Number of nights covered by fna with no top up.
    private fun ReservationModel.numFNANights(): Int = appliedCertificates.sumOf {
        it.numberOfNights
    } - numFNATopOffNights()

    // Number of nights using cash and points.
    private fun BookingModel.numCashAndPointsNights(totalNights: Int, numberOfFreeNights: Int): Int {
        return if (isBookingWithCashAndPoints()) {
            totalNights - numberOfFreeNights
        } else {
            0
        }
    }

    // Number of nights using only points.
    private fun BookingModel.numPointsNights(
            totalNights: Int,
            numFreeNights: Int,
            numFNANights: Int,
            usedPoints: Boolean
    ): Int {
        return when {
            !usedPoints || isBookingWithCashAndPoints() -> 0
            else -> totalNights - numFreeNights - numFNANights
        }
    }

    private fun BookingModel.getOfferMatch() = if (search.area.offer != null) {
        val matched = roomRate.selectedRate?.hasRateCategoryCode(search.area.offer.clusterCode) == true
        if (matched) {
            "Matched"
        } else {
            "Not Matched"
        }
    } else {
        "No Offer ID"
    }

    private fun SearchModel.getOfferType() = area.offer?.applicablePropertiesCount?.let {
        if (it > 1) {
            "MPO_OFFER"
        } else {
            "SPO_OFFER"
        }
    }.orEmpty()

    /**
     * Useful to check if count is 0 or not.
     * */
    private fun Int.isZero(): Boolean = this == 0
}

data class ReservationConfirmationAnalyticsModel(
        val usedPoints: Boolean,
        val petFee: Double?,
        val taxesAndFeesUSD: RatePrice?,
        val subTotalRateUSD: RatePrice?,
        val nightlyRateUSD: Double
)

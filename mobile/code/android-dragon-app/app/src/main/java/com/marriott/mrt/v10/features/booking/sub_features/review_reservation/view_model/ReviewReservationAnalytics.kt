package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LOC_BODY
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.VAL_1
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import com.marriott.mrt.v10.core.persistence.models.booking.BookingAnalyticsModel
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.getFormattedDate
import io.branch.referral.util.BRANCH_STANDARD_EVENT
import io.branch.referral.util.CurrencyType
import java.text.DecimalFormat
import java.util.Calendar
import javax.inject.Inject

class ReviewReservationAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics,
        dateResolver: MRTDateResolver,
        contentResolver: MRTContentResolver
) : BaseAnalytics(marriottAnalytics) {

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_TWO_DECIMALS_NO_COMMAS))
    }

    private val dateFormatterBranchIO by lazy {
        dateResolver.getDateFormatter(R.string.DATE_TIME_WITH_TIME_ZONE)
    }

    companion object {
        private const val MODIFY_BOOKING_PAGE_NAME = "Booking Path|Modify|Review Reservation"

        // Booking Engine
        private const val BOOKING_ENGINE_MARSHA = "MARSHA"
    }

    override fun pageName(): String = "Booking Path|Review Reservation"

    override fun trackPageView(pageName: String) {
        //overriding to do nothing since we're tracking page view manually on this page
    }

    fun trackStates(bookingModel: BookingModel) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName()).apply {
                    productsWithROOM(bookingModel.search.area.property?.propertyCode.getOrDefault())
                    contextData[MHR + "appBookingEngine"] = BOOKING_ENGINE_MARSHA
                    contextData[MHR + "ribbonType"] =
                            bookingModel.search.area.property?.ribbonType.orEmpty()
                    bookingModel.search.fusionSearchId?.let {
                        contextData[MHR + "search.fusionSearchId"] = it
                    }
                }
        )
    }

    fun trackModifyStates(bookingModel: BookingModel, analyticsModel: BookingAnalyticsModel) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(MODIFY_BOOKING_PAGE_NAME).apply {
                    productsWithROOM(bookingModel.search.area.property?.propertyCode.getOrDefault())
                    contextData[MHR + "appBookingEngine"] = BOOKING_ENGINE_MARSHA
                    contextData[MHR + "ribbonType"] =
                            bookingModel.search.area.property?.ribbonType.orEmpty()
                    contextData[MHR + "loggingurl"] = analyticsModel.loggingUrlStatus.orEmpty()
                    contextData[MHR + "creditCardStatus"] =
                            analyticsModel.creditCardStatus.orEmpty()
                    contextData[MHR + "stayType"] = analyticsModel.stayType.orEmpty()

                    bookingModel.reservation.confirmation?.roomUpgradeAnalyticsModel?.let {
                        // user clicked on a room upgrade offer
                        contextData[MHR + "upsellcard"] = it.roomUpgradeCardAnalyticsInfo.orEmpty()
                        contextData[MHR + "linkClicks"] = VAL_1
                        contextData[MarriottAnalyticsConstants.Common.Key.URI] =
                                "Booking|Confirmation:Upsell Carousel:Card ${it.roomUpgradeCardPosition}"
                    }
                }
        )
    }

    fun trackDatesClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "").apply {
                    uri(LOC_BODY, "Stay Dates")
                }
        )
    }

    fun trackRoomsAndGuestsClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "").apply {
                    uri(LOC_BODY, "Stay Information")
                }
        )
    }

    fun trackRoomTypeClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "").apply {
                    uri(LOC_BODY, "Room Type")
                }
        )
    }

    fun trackPaymentInfoClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "").apply {
                    uri(LOC_BODY, "Payment Info")
                }
        )
    }

    fun trackGuestInfoClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "").apply {
                    uri(LOC_BODY, "Guest Info")
                }
        )
    }

    fun trackPreferencesClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "").apply {
                    uri(LOC_BODY, "Preferences")
                }
        )
    }

    fun trackWhatToExpectClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "").apply {
                    uri(LOC_BODY, "What to Expect")
                }
        )
    }

    fun trackInitiatePurchaseBranchEvent() {
        logBranchEvent(BRANCH_STANDARD_EVENT.INITIATE_PURCHASE)
    }

    fun trackPurchaseCompletedBranchEvent(
            grandTotal: RatePrice?,
            countryCode: String,
            bookingModel: BookingModel,
            nightlyRateUSD: Double,
            memberLevel: String,
    ) {
        val marshaCode = bookingModel.propertyCode.orEmpty()
        val startDate: Calendar = Calendar.getInstance().apply {
            timeInMillis = bookingModel.search.startDate.getOrDefault()
        }
        val endDate = Calendar.getInstance().apply {
            timeInMillis = bookingModel.search.endDate.getOrDefault()
        }
        val numTotalNights = startDate.calculateNumberOfNights(endDate)
        // the marketCode always begins with a 2-digit prefix that indicates the type of rate - that's all we want here
        val marketCodePrefix =
                bookingModel.roomRate.selectedRate?.productRates?.firstOrNull()?.rateSegments?.firstOrNull()?.marketCode.toString()
                        .take(2)
        // TODO: should it be first or firstOrNull?
        val conversionRef = bookingModel.reservation.confirmation?.roomReservationMetadata?.firstOrNull()?.confirmationNumber
        val checkInDate = dateFormatterBranchIO.getFormattedDate(bookingModel.search.startDate)
        val checkOutDate = dateFormatterBranchIO.getFormattedDate(bookingModel.search.endDate)
        logBranchEvent(BRANCH_STANDARD_EVENT.PURCHASE) {
            setRevenue(grandTotal?.originValue.getOrDefault())
            grandTotal?.originCurrency?.let {
                setCurrency(CurrencyType.getValue(it))
            } ?: run {
                // for points only redemption reservation (with no cash taxes) send 0 USD
                setRevenue(0.0)
                setCurrency(CurrencyType.USD)
            }
            addCustomDataProperty("dest", countryCode)
            addCustomDataProperty("market_prefix", marketCodePrefix)
            addCustomDataProperty("conversionref", conversionRef)
            addCustomDataProperty("marsha_code", marshaCode)
            addCustomDataProperty("checkin_date", checkInDate)
            addCustomDataProperty("checkout_date", checkOutDate)
            addCustomDataProperty("nights", numTotalNights.toString())
            addCustomDataProperty("Nightly", decimalFormatter.format(nightlyRateUSD))
            addCustomDataProperty("memberLevel", memberLevel)
        }
    }

}

package com.marriott.mrt.v10.features.trips.sub_features.check_in.analytics

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.model.property.HousekeepingType
import io.branch.referral.util.BRANCH_STANDARD_EVENT
import javax.inject.Inject

class CheckInAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        const val PAGE_NAME = "Active Stay|Check In"
        private const val ARRIVAL_TIME_CLICK = "ArrivalTimeClick"
        private const val LATE_CHECKOUT_TIME_CLICK = "LateCheckOutTimeClick"
        private const val MOBILE_KEY_TOGGLE_TAPPED = "MobileKeyToggleTapped"
        private const val PARKING_TOGGLE_TAPPED = "ParkingToggleTapped"
        private const val CURRENCY_CLICKED = "CurrencyClick"
        private const val HOUSEKEEPING_CLICKED = "HousekeepingClick"
        private const val VAL_A = "A"
        private const val VAL_B = "B"
        private const val HOUSEKEEPING_OPTION_ACCEPTED = "Accept Service"
        private const val HOUSEKEEPING_OPTION_DECLINED = "Decline Service"
        private const val HOUSEKEEPING_OPTION_NONE = "No Service"
        private const val HOUSEKEEPING_OPTION_REQUESTED = "Request Service"
        private const val CHECK_IN_STARTED = "Check-in Started"
    }

    override fun pageName(): String = PAGE_NAME

    fun trackBackButtonClick() {
        marriottAnalytics.trackAction(AnalyticsEvent.ActionBackButton(pageName()))
    }

    fun trackArrivalTimeClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), ARRIVAL_TIME_CLICK).apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "Arrival Time")
                }
        )
    }

    fun trackHousekeepingClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), HOUSEKEEPING_CLICKED).apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "Housekeeping")
                }
        )
    }

    fun trackLateCheckoutClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), LATE_CHECKOUT_TIME_CLICK).apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "Late Check Out")
                }
        )
    }

    fun trackMobileKeyToggleClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), MOBILE_KEY_TOGGLE_TAPPED).apply {
                    toggleType("Mobile Key")
                }
        )
    }

    fun trackParkingToggleClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), PARKING_TOGGLE_TAPPED).apply {
                    toggleType("Parking")
                }
        )
    }

    fun trackCurrencyClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), CURRENCY_CLICKED).apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "Currency")
                }
        )
    }

    /**
     * Tracks Check-in initiated event.
     *
     * @param sourcePageName the source page name.
     * @param isFromPush whether the user navigated to check-in from a push notification.
     * @param isInitialCheckIn whether this is initial check-in (trip is check-in eligible).
     * @param reservationNumber the confirmation number.
     * @param isUserFraudRisk whether the user was flagged for fraud.
     * @param isOTAReservation whether this is an OTA reservation.
     * @param agentId the OTA reservation agent ID. This is only applicable when [isOTAReservation] is true.
     * @param creatorId the OTA reservation creator ID. This is only applicable when [isOTAReservation] is true.
     */
    fun trackInitiateCheckIn(
            sourcePageName: String,
            isFromPush: Boolean,
            isInitialCheckIn: Boolean,
            reservationNumber: String,
            isUserFraudRisk: Boolean,
            isOTAReservation: Boolean,
            agentId: String,
            creatorId: String
    ) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName()).apply {
                    uri(loc = MarriottAnalyticsConstants.Common.Value.LOC_BODY, linkDescription = CHECK_IN_STARTED)

                    // Add common check-in data
                    contextData.addCommonCheckInData(
                            isInitialCheckIn,
                            reservationNumber,
                            isUserFraudRisk,
                            isOTAReservation,
                            agentId,
                            creatorId
                    )

                    // Add source page name
                    contextData[MarriottAnalyticsConstants.MHR + "sourcePage"] = if (isFromPush) "Push Notification" else sourcePageName
                }
        )
    }

    /**
     * Check-in confirmation page view tracking.
     */
    fun trackStateCheckInConfirmationPage(
            params: TrackStateCheckInConfirmationParams
    ) {
        with(params) {
            marriottAnalytics.trackState(
                    AnalyticsEvent.State(pageName() + "|Confirmation").apply {
                        uri(
                            loc = MarriottAnalyticsConstants.Common.Value.LOC_BODY,
                            linkDescription = "Check In Button"
                        )

                        // Add common check-in data
                        contextData.addCommonCheckInData(
                                isInitialCheckIn,
                                reservationNumber,
                                isUserFraudRisk,
                                isOTAReservation,
                                agentId,
                                creatorId
                        )

                        // Add mobile key opt-in selection
                        contextData[MarriottAnalyticsConstants.MHR + "mobileKeyToggle"] =
                                if (mobileKeyAdded) "Enabled" else "Disabled"

                        // Add currency selection
                        contextData[MarriottAnalyticsConstants.MHR + "currencytype"] = currencySelectedToSubmit
                                ?: "LOC"

                        // Send late checkout if requested
                        if (lateCheckOutRequest) {
                            contextData[MarriottAnalyticsConstants.MHR + "lateCheckOutRequest"] = MarriottAnalyticsConstants.Common.Value.VAL_1
                        }
                        contextData.addHousekeepingAnalytics(housekeepingPlan, housekeepingOption)
                    }
            )

            // track check in
            logBranchEvent(BRANCH_STANDARD_EVENT.ACHIEVE_LEVEL)
            if (mobileKeyAdded) {
                // track MK if applied.
                logBranchEvent(BRANCH_STANDARD_EVENT.VIEW_ITEM)
            }
        }
    }

    /**
     * Adds Check-in data common to Check-in initiated and confirmation events.
     *
     * @param isInitialCheckIn whether this is initial check-in (trip is check-in eligible).
     * @param reservationNumber the confirmation number.
     * @param isUserFraudRisk whether the user was flagged for fraud.
     * @param isOTAReservation whether this is an OTA reservation.
     * @param agentId the OTA reservation agent ID.This is only applicable when [isOTAReservation] is true.
     * @param creatorId the OTA reservation creator ID. This is only applicable when [isOTAReservation] is true.
     */
    private fun HashMap<String, String>.addCommonCheckInData(
            isInitialCheckIn: Boolean,
            reservationNumber: String,
            isUserFraudRisk: Boolean,
            isOTAReservation: Boolean,
            agentId: String,
            creatorId: String,
    ) {
        // Add reservation number
        this[MarriottAnalyticsConstants.MHR + "reservationNumber"] = reservationNumber

        // Send initial check-in if applicable
        if (isInitialCheckIn) {
            this[MarriottAnalyticsConstants.MHR + "initialMobileCheckin"] = MarriottAnalyticsConstants.Common.Value.VAL_1
        }

        // Send user fraud is applicable
        if (isUserFraudRisk) {
            this[MarriottAnalyticsConstants.MHR + "fraudriskflag"] = MarriottAnalyticsConstants.Common.Value.VAL_1
        }

        // Add OTA reservation details if applicable
        if (isOTAReservation) {
            this[MarriottAnalyticsConstants.MHR + "ota_flag"] = "Y"
            this[MarriottAnalyticsConstants.MHR + "ota_res_details"] = "$agentId|$creatorId"
        } else {
            this[MarriottAnalyticsConstants.MHR + "ota_flag"] = "N"
        }
    }

    private fun HashMap<String, String>.addHousekeepingAnalytics(
            housekeepingPlan: HousekeepingType?,
            housekeepingOption: Boolean
    ) {
        // Add housekeeping plan and selection
        val isPlanA = housekeepingPlan?.isPlanA() == true
        val isPlanB = housekeepingPlan?.isPlanB() == true
        this[MarriottAnalyticsConstants.MHR + "checkin_service_plan"] =
                when {
                    isPlanA -> VAL_A
                    isPlanB -> VAL_B
                    else -> ""
                }
        this[MarriottAnalyticsConstants.MHR + "checkin_service_default"] =
                when {
                    isPlanA && housekeepingOption -> MarriottAnalyticsConstants.Common.Value.VAL_1
                    isPlanA && !housekeepingOption -> MarriottAnalyticsConstants.Common.Value.VAL_0
                    isPlanB && housekeepingOption -> MarriottAnalyticsConstants.Common.Value.VAL_0
                    isPlanB && !housekeepingOption -> MarriottAnalyticsConstants.Common.Value.VAL_1
                    else -> ""
                }
        this[MarriottAnalyticsConstants.MHR + "checkin_service_type"] =
                when {
                    isPlanA && housekeepingOption -> HOUSEKEEPING_OPTION_ACCEPTED
                    isPlanA && !housekeepingOption -> HOUSEKEEPING_OPTION_DECLINED
                    isPlanB && housekeepingOption -> HOUSEKEEPING_OPTION_REQUESTED
                    isPlanB && !housekeepingOption -> HOUSEKEEPING_OPTION_NONE
                    else -> ""
                }
    }

    fun trackStateWhatIsMobileKeyPage() {
        marriottAnalytics.trackState(AnalyticsEvent.State(pageName() + "|What Is Mobile Key"))
    }
}

/**
 * Data needed for check in confirmation analytics
 *
 * @param mobileKeyAdded whether the user opted into mobile key, otherwise false.
 * @param reservationNumber the confirmation number.
 * @param currencySelectedToSubmit the currency code or empty string.
 * @param lateCheckOutRequest if user has priority late checkout, otherwise false.
 * @param isInitialCheckIn whether this is initial check-in (trip is check-in eligible).
 * @param housekeepingPlan the housekeeping plan the property is opted into.
 * @param housekeepingOption whether the user has requested housekeeping.
 * @param isOTAReservation whether this is an OTA reservation.
 * @param agentId the OTA reservation agent ID. This is only applicable when [isOTAReservation] is true.
 * @param creatorId the OTA reservation creator ID. This is only applicable when [isOTAReservation] is true.
 * @param isUserFraudRisk whether the user was flagged for fraud.
 */
data class TrackStateCheckInConfirmationParams(
        val mobileKeyAdded: Boolean,
        val reservationNumber: String,
        val currencySelectedToSubmit: String?,
        val lateCheckOutRequest: Boolean,
        val isInitialCheckIn: Boolean,
        val housekeepingPlan: HousekeepingType?,
        val housekeepingOption: Boolean,
        val isOTAReservation: Boolean,
        val agentId: String,
        val creatorId: String,
        val isUserFraudRisk: Boolean
)

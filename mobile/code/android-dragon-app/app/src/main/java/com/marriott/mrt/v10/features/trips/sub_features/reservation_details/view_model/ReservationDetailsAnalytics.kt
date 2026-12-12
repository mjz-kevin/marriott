package com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import javax.inject.Inject

class ReservationDetailsAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics,
) : BaseAnalytics(marriottAnalytics) {

    private var isFromFindReservation: Boolean = false
    private val reservationDetailsContextData: HashMap<String, String> = HashMap()

    companion object {
        private const val RESERVATION_DETAILS_MASTER_TAG = "Reservation Details"
        private const val CTA_PREFIX = "CTA"
        const val MODIFY_RESERVATION = "Modify Reservation"
        const val CANCEL_RESERVATION = "Cancel Reservation"
        const val BOOK_ANOTHER_ROOM = "Book Another Room"
        const val PAYMENT_INFO_SUMMARY_OF_CHARGES = "Summary Of Charges"
        const val PAYMENT_INFO_PAYMENT_METHOD = "Payment Method"
        const val RES_DETAILS_GALLERY_IMAGE = "Gallery Image"
        const val RES_DETAILS_ROOM_DETAILS = "Room Details"
    }

    enum class ReservationDetailsActions(val key: String) {
        ADD_TO_TRIPS_CTA(key = "$RESERVATION_DETAILS_MASTER_TAG|$CTA_PREFIX|Add To Trips"),
        CANCEL_MODIFY_LIST_LINK(key = "$RESERVATION_DETAILS_MASTER_TAG|Cancel And Modify Section|"),
        PAYMENT_SECTION_LIST_LINK(key = "$RESERVATION_DETAILS_MASTER_TAG|Payment Information|"),
        RESERVATION_DETAILS_SECTION(
                key = "$RESERVATION_DETAILS_MASTER_TAG|Reservation Information|"
        ),
        CO_BRAND_MBOX(key = "$RESERVATION_DETAILS_MASTER_TAG|Co-Brand MBOX|"),
        REQUEST_NUA_CTA(key = "$RESERVATION_DETAILS_MASTER_TAG|$CTA_PREFIX|Request Nightly Upgrade Award(s)"),
        ROOM_UPGRADE_CTA(key = "$RESERVATION_DETAILS_MASTER_TAG|$CTA_PREFIX|Upgrade Your Room"),
        ROOM_CUSTOMIZE_YOUR_STAY_CTA(key = "$RESERVATION_DETAILS_MASTER_TAG|$CTA_PREFIX|Customize Your Stay")
    }

    override fun pageName(): String = "Active Stay|Reservation Details"

    override fun trackPageView(pageName: String) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName()).apply {
                    contextData.putAll(reservationDetailsContextData)
                }
        )
    }

    fun setIsFromFindReservation(isFromFindReservation: Boolean) {
        this.isFromFindReservation = isFromFindReservation
        reservationDetailsContextData[MHR + "isFromFindMyReservation"] = isFromFindReservation.toString()
    }

    fun trackState(isOTAReservation: Boolean, agentId: String, creatorId: String) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName()).apply {
                    if (isOTAReservation) {
                        contextData[MHR + "ota_flag"] = "Y"
                        contextData[MHR + "ota_res_details"] = "$agentId|$creatorId"
                    } else {
                        contextData[MHR + "ota_flag"] = "N"
                    }
                    contextData.putAll(reservationDetailsContextData)
                }
        )
    }

    fun trackAddToTripsClick() =
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), ReservationDetailsActions.ADD_TO_TRIPS_CTA.key)
                        .apply {
                            contextData.putAll(reservationDetailsContextData)
                        }
        )

    fun trackCoBrandLinkClick(linkTitle: String) {
        val actionEvent = AnalyticsEvent.Action(
                pageName(),
                ReservationDetailsActions.CO_BRAND_MBOX.key + linkTitle
        ).apply {
            contextData.putAll(reservationDetailsContextData)
        }
        marriottAnalytics.trackAction(actionEvent)
    }

    fun trackCancelModifyLinkClick(linkTitle: String) {
        val actionEvent = AnalyticsEvent.Action(
                pageName(),
                ReservationDetailsActions.CANCEL_MODIFY_LIST_LINK.key + linkTitle
        ).apply {
            contextData.putAll(reservationDetailsContextData)
        }
        marriottAnalytics.trackAction(actionEvent)
    }

    fun trackPaymentInfoLinkClick(linkTitle: String) {
        val actionEvent = AnalyticsEvent.Action(
                pageName(),
                ReservationDetailsActions.PAYMENT_SECTION_LIST_LINK.key + linkTitle
        ).apply {
            contextData.putAll(reservationDetailsContextData)
        }
        marriottAnalytics.trackAction(actionEvent)
    }

    fun trackResDetailsSectionClick(linkTitle: String) {
        val actionEvent = AnalyticsEvent.Action(
                pageName(),
                ReservationDetailsActions.RESERVATION_DETAILS_SECTION.key + linkTitle
        ).apply {
            contextData.putAll(reservationDetailsContextData)
        }
        marriottAnalytics.trackAction(actionEvent)
    }

    fun trackAddToTripsSuccess(isOTAReservation: Boolean, agentId: String, creatorId: String) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName()).apply {
                    contextData[MHR + "resimport"] = MarriottAnalyticsConstants.Common.Value.VAL_1
                    if (isOTAReservation) {
                        contextData[MHR + "ota_flag"] = "Y"
                        contextData[MHR + "ota_res_details"] = "$agentId|$creatorId"
                    } else {
                        contextData[MHR + "ota_flag"] = "N"
                    }
                    contextData.putAll(reservationDetailsContextData)
                }
        )
    }

    fun trackRequestNUALinkClick() {
        val actionEvent = AnalyticsEvent.Action(
                pageName(),
                ReservationDetailsActions.REQUEST_NUA_CTA.key
        ).apply {
            contextData.putAll(reservationDetailsContextData)
        }
        marriottAnalytics.trackAction(actionEvent)
    }

    fun trackRoomUpgradeLinkClick() {
        val actionEvent = AnalyticsEvent.Action(
                pageName(),
                ReservationDetailsActions.ROOM_UPGRADE_CTA.key
        ).apply {
            contextData.putAll(reservationDetailsContextData)
        }
        marriottAnalytics.trackAction(actionEvent)
    }

    fun trackCustomizeYourStayLinkClick() {
        val actionEvent = AnalyticsEvent.Action(
                pageName(),
                ReservationDetailsActions.ROOM_CUSTOMIZE_YOUR_STAY_CTA.key
        ).apply {
            contextData.putAll(reservationDetailsContextData)
        }
        marriottAnalytics.trackAction(actionEvent)
    }

    /**
     * Adds property information to contextData. This needs to be passed for all Res Details analytics calls
     */
    fun addPropertyData(
            propertyCode: String,
            brandCode: String,
            propertyCity: String,
            propertyCountry: String
    ) {
        reservationDetailsContextData["mrt.propertyCode"] = propertyCode
        reservationDetailsContextData["mrt.brandCode"] = brandCode
        reservationDetailsContextData["mrt.propertyCity"] = propertyCity
        reservationDetailsContextData["mrt.propertyCountry"] = propertyCountry
    }

    /**
     * Adds trip related information to contextData. This needs to be passed for all Res Details analytics calls
     */
    fun addTripData(
            endDate: String,
            daysToCheckin: String,
            isSMB: String,
            tripStatus: String
    ) {
        reservationDetailsContextData["mrt.endDate"] = endDate
        reservationDetailsContextData["mrt.daysToCheckin"] = daysToCheckin
        reservationDetailsContextData["mrt.isSMB"] = isSMB
        reservationDetailsContextData["mrt.tripStatus"] = tripStatus
    }
}

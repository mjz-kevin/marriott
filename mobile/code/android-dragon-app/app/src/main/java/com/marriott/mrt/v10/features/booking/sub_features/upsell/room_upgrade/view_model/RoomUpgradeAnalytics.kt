package com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.VAL_1
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import javax.inject.Inject

/**
 * Class to handle analytics for Room Upgrade journey
 */
class RoomUpgradeAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) : BaseAnalytics(marriottAnalytics) {

    override fun pageName() = "Booking Path|Confirmation"

    /**
     * Send when room upgrade results first load.
     * @param upsellCardAnalyticsInfo - Analytics info for first card "Card 1|${it.description}"
     * @param propertyCode - propertyCode for which the Room Upgrade options are loaded
     * @param pageName - Page Name where the Room Upgrade options are loaded
     */
    fun trackInitialRoomUpgradeImpression(
            propertyCode: String,
            upsellCardAnalyticsInfo: String,
            pageName: String? = null
    ) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName ?: pageName(),
                        "Upsell Card Impression"
                ).apply {
                    productsWithROOM(propertyCode)
                    contextData[MHR + "upsellcard"] = upsellCardAnalyticsInfo
                    contextData[MHR + "upsellImpression"] = VAL_1
                }
        )
    }

    /**
     * Tracks Upgrade button click action
     * @param upsellCardAnalyticsInfo - Analytics info for the card being clicked "Card $positionForAnalyticsReporting|$description"
     * @param cardPositionInList - position of the card in the list
     * @param propertyCode - propertyCode for which the Room Upgrade is being called
     * @param pageName - Page Name where the button is clicked from
     */
    fun trackClick(
            upsellCardAnalyticsInfo: String,
            cardPositionInList: Int,
            propertyCode: String,
            pageName: String? = null
    ) {
        val uriData = pageName?.let {
            "$pageName:Upsell Cards:Card $cardPositionInList"
        } ?: "Booking|Confirmation:Upsell Carousel:Card $cardPositionInList"
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName ?: pageName(),
                        "Upsell Card CTA Click"
                ).apply {
                    productsWithROOM(propertyCode)
                    contextData[MHR + "upsellcard"] = upsellCardAnalyticsInfo
                    contextData[MHR + "upsellclick"] = VAL_1
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = uriData
                }
        )
    }

}

/**
 * Data used for room upgrade analytics reporting.
 *
 * @property roomUpgradeCardPosition identifies the position of the card in the list of room upgrade results.
 * @property roomUpgradeCardAnalyticsInfo represents a unique string for a room upgrade card and
 *                                        includes card position and room description.
 * @property isFromTrips - If Room Upgrade is being done from Trips Module, default is false, done from commerce
 */
data class RoomUpgradeAnalyticsModel(
        val roomUpgradeCardPosition: Int? = null,
        val roomUpgradeCardAnalyticsInfo: String? = null,
        val isFromTrips: Boolean = false
)

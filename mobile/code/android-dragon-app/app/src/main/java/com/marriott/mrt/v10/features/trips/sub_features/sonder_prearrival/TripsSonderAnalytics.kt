package com.marriott.mrt.v10.features.trips.sub_features.sonder_prearrival

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

/**
 * Analytics for the Trips Pre-Arrival Bottom Sheet
 */
class TripsSonderAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) : BaseAnalytics(
        marriottAnalytics = marriottAnalytics
) {
    /**
     * Used for analytics from Trips Sonder Pre-Arrival bottom sheet.
     */
    object Sheet {
        const val PAGE_NAME = "Active Stay|Sonder Sheet"
        const val URI_LOC = "Sonder Bottom Sheet"
        const val LINK_DESCRIPTION = "Continue to Sonder CTA"
        const val ACTION_NAME_CONTINUE_TO_SONDER = "Continue to Sonder Click"
    }

    /**
     * Used for Sonder CTAs on Trips and Guest Experience pages.
     */
    object Cta {
        const val ACTION_NAME_UPCOMING_STAY = "Sonder Action Required Click"
        const val ACTION_NAME_CURRENT_STAY = "Sonder Access Details Click"
        const val LINK_DESCRIPTION_UPCOMING_STAY = "Sonder Action Required CTA"
        const val LINK_DESCRIPTION_CURRENT_STAY = "Sonder Access Details CTA"
        const val URI_LOC_TRIPS_CARD = "Trip Card"
        const val URI_LOC_HIGHLIGHT_HUB = "Highlight Hub"
    }

    override fun pageName(): String = Sheet.PAGE_NAME

    fun trackContinueToSonderClicked() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName = pageName(), action = Sheet.ACTION_NAME_CONTINUE_TO_SONDER).apply {
                    uri(
                            loc = Sheet.URI_LOC,
                            linkDescription = Sheet.LINK_DESCRIPTION,
                    )
                }
        )
    }

    /**
     * Tracks When the user clicks a sonder CTA for an Upcoming Stay.
     *
     * @param pageName The page name of where this tracking is being called from.
     * @param uriLoc The location at which this event was called see: [TripsSonderAnalytics.Cta]
     */
    fun trackUpcomingStayClicked(pageName: String, uriLoc: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName,
                        action = Cta.ACTION_NAME_UPCOMING_STAY,
                ).apply {
                    uri(
                            loc = uriLoc,
                            linkDescription = Cta.LINK_DESCRIPTION_UPCOMING_STAY
                    )
                }
        )
    }

    /**
     * Tracks When the user clicks a sonder CTA for a Current Stay.
     *
     * @param pageName The page name of where this tracking is being called from.
     * @param uriLoc The location at which this event was called see [TripsSonderAnalytics.Cta]
     */
    fun trackCurrentStayClicked(pageName: String, uriLoc: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName,
                        action = Cta.ACTION_NAME_CURRENT_STAY
                ).apply {
                    uri(
                        loc = uriLoc,
                        linkDescription = Cta.LINK_DESCRIPTION_CURRENT_STAY
                    )
                }
        )
    }
}

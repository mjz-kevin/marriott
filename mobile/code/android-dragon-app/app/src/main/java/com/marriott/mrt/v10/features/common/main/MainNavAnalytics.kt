package com.marriott.mrt.v10.features.common.main

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class MainNavAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    /**
     * Page Name should match whatever the previously loaded one is. This is
     * where the nav Interaction started..
     */
    override fun pageName(): String = marriottAnalytics.previousPageLoaded.orEmpty()

    /**
     * Tracks a nav change event.
     * Current page the user is looking at is used as the page name that was loaded and the previous
     * page the user was looking at is used as the page that triggered the action.
     */
    fun trackNavChange() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "Nav Interaction").apply {
                    uri(
                            MarriottAnalyticsConstants.Common.Value.LOC_NAV,
                            marriottAnalytics.currentPageLoaded.orEmpty()
                    )
                }
        )
    }
}

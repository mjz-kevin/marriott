package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import javax.inject.Inject

class LocationInputAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Booking Path|Location Search"

    fun trackUri(action: String, loc: String, linkDescription: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), action).apply {
                    uri(loc, linkDescription)
                }
        )
    }

    fun trackSearchType(action: String, searchType: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), action).apply {
                    contextData[MHR + "search.type"] = searchType
                }
        )
    }

    fun trackSearchFilters(action: String, searchFilters: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), action).apply {
                    contextData[MHR + "search.filters"] = searchFilters
                }
        )
    }

}

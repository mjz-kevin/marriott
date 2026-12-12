package com.marriott.mrt.v10.features.booking.sub_features.search_location.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class SearchLocationAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val RecentSearchesPageName = "Recent Searches"
        private const val RecentlyViewedPageName = "Recently Viewed"
    }

    override fun pageName(): String = "Booking Path|Search Selections"

    fun trackRecentSearches() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(RecentSearchesPageName, "").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, RecentSearchesPageName)
                }
        )
    }

    fun trackRecentlyViewed() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(RecentlyViewedPageName, "").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, RecentlyViewedPageName)
                }
        )
    }
}

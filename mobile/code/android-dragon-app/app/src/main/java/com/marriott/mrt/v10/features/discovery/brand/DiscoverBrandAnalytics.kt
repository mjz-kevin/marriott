package com.marriott.mrt.v10.features.discovery.brand

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import javax.inject.Inject

class DiscoverBrandAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {

    companion object {
        const val PAGE_NAME = "Discover Tab|Brand Sub-tab"
    }

    override fun pageName() = PAGE_NAME

    fun trackGetToKnowMore(brand: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "Learn More").apply {
                    contextData[Key.URI] = "Discover Tab|Brand|Get to Know More|$brand"
                    contextData[Key.LINK_CLICKS] = Value.VAL_1
                }
        )
    }

    fun trackSearchNearby(brandOrCategory: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "Search Nearby").apply {
                    contextData[Key.URI] = "Discover Tab|Brand|Search Nearby|$brandOrCategory"
                    contextData[Key.LINK_CLICKS] = Value.VAL_1
                }
        )
    }
}
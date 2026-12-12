package com.marriott.mrt.v10.features.search.sub_features.flex.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import javax.inject.Inject

class FlexBookingCalendarAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Booking Path|Rate Calendar"

    override fun trackPageView(pageName: String) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName()).apply {
                    contextData[MHR + "flexibleDateCalendar"] = Value.VAL_1
                }
        )
    }
}

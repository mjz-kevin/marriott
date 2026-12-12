package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.tooltip.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.LINK_CLICK
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LOC_MODAL
import javax.inject.Inject

class NightsDetailsTooltipAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val NIGHTS_DETAILS_MISSING_STAY_TOOLTIP_PAGE_NAME = "Nights Detail Missing Stay Tool Tip"
    }

    override fun pageName(): String = "Nights Details Tool Tip"

    /**
     * Records the PageView from Nights Detail Missing Stay Tool Tip
     */
    fun trackStateNightDetailsMissingStayToolTip() {
        marriottAnalytics.trackState(AnalyticsEvent.State(NIGHTS_DETAILS_MISSING_STAY_TOOLTIP_PAGE_NAME))
    }

    /**
     * To track if user clicked on "Report a Missing Stay" link from Nights Detail Missing Stay Tool Tip
     */
    fun trackMissingStayFormLinkClicked() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(NIGHTS_DETAILS_MISSING_STAY_TOOLTIP_PAGE_NAME, LINK_CLICK).apply {
                    uri(LOC_MODAL, "Missing Stay Link")
                }
        )
    }
}

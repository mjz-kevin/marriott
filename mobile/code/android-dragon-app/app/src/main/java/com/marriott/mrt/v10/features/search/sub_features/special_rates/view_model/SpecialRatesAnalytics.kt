package com.marriott.mrt.v10.features.search.sub_features.special_rates.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

/**
 * TODO: APP-17821 - rename and move to special_rates package
 * unless requirements change in APP-16570 then just keep separate
 */
class SpecialRatesAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Booking|Search Options|Rate Selection"

    fun trackCancelButtonClick() {
        marriottAnalytics.trackAction(AnalyticsEvent.ActionCommonClick(pageName = pageName()))
    }

    fun trackRatesButtonClick(){
        marriottAnalytics.trackAction(
                AnalyticsEvent.ActionCommonClick(
                        pageName = pageName(),
                        loc = MarriottAnalyticsConstants.Common.Value.LOC_FOOTER,
                        linkDescription = MarriottAnalyticsConstants.Common.Value.LINK_DESCRIPTION_APPLY,
                        action = ACTION_RATES_BUTTON_CLICK
                )
        )
    }

    companion object TrackingConstants {
        const val ACTION_RATES_BUTTON_CLICK = "RatesButtonClick"
    }
}
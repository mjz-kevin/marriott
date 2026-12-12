package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.annaul_elite_program.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class AnnualEliteProgramAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Annual Elite Year End Processing Nudge"

    fun trackPromotionClick() = marriottAnalytics.trackAction(actionEvent(linkDescription = "Promotions & Offers"))

    fun trackCreditCardClick() = marriottAnalytics.trackAction(actionEvent(linkDescription = "Credit Cards"))

    fun trackFAQClick() = marriottAnalytics.trackAction(actionEvent(linkDescription = "FAQs"))

    private fun actionEvent(linkDescription: String): AnalyticsEvent.Action =
            AnalyticsEvent.Action(
                    pageName = pageName(),
                    action = MarriottAnalyticsConstants.Common.Key.LINK_CLICK
            ).apply {
                contextData[MarriottAnalyticsConstants.Common.Key.URI] = MarriottAnalyticsConstants.Common.Value.uri(
                        pageName = pageName(),
                        location = MarriottAnalyticsConstants.Common.Value.LOC_MODAL,
                        linkDescription = linkDescription
                )
            }

}

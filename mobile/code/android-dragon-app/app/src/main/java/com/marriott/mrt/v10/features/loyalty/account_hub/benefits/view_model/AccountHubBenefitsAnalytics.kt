package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class AccountHubBenefitsAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val BENEFITS_PAGE = "Benefits Page"
    }
    override fun pageName(): String = BENEFITS_PAGE

    /**
     * Takes in elite level of benefits page currently being visited
     * and tracks based on that
     */
    fun trackBenefitsPageViewed(benefitLevel: String) {
        val pageState = "$benefitLevel $BENEFITS_PAGE"
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageState)
        )
    }
}

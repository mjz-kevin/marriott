package com.marriott.mrt.v10.features.loyalty.sub_features.sna.view_model

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class SuiteNightAwardsAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Rewards Summary|Suite Night Awards"
}

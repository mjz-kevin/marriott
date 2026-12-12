package com.marriott.mrt.v10.features.common.mfa.view_model

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class UpdateMobileAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Update Phone Number"
}

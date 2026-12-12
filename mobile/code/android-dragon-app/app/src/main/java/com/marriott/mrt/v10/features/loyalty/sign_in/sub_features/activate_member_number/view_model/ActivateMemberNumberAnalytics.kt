package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class ActivateMemberNumberAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {
    override fun pageName(): String = "Activate Account|1"
}

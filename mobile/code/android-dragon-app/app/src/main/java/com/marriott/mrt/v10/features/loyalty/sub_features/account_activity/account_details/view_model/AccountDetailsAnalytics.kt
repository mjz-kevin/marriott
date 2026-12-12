package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class AccountDetailsAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        const val ACCOUNT_DETAILS_PAGE = "Rewards Summary|Account Activity|Details"
    }

    override fun pageName(): String = ACCOUNT_DETAILS_PAGE
}

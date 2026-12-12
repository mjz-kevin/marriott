package com.marriott.mrt.v10.features.trips.sub_features.my_requests.view_model

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class MyRequestsAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {
    override fun pageName(): String = "Active Stay|Service Requests|My Requests"
}

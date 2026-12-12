package com.marriott.mrt.v10.features.discovery.inspiration

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class InspirationAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {

    companion object {
        const val PAGE_NAME = "Discover Tab|Inspirational Sub-tab"
    }

    override fun pageName() = PAGE_NAME
}
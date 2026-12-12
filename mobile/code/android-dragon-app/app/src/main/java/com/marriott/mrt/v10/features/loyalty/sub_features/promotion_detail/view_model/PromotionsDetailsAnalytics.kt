package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class PromotionsDetailsAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Rewards Summary|Promotions|Details"

}

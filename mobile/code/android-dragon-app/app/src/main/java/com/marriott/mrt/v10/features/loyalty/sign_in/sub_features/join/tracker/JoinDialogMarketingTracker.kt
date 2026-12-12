package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.tracker

import com.marriott.mrt.v10.core.analytics.service.MarketingService
import com.marriott.mrt.v10.core.analytics.tracker.BaseMarketingTracker
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

private const val EVENT_ENROLL_SUCCESS_PAGE = "enroll_success_page"

class JoinDialogMarketingTracker @Inject constructor(
    marketingService: MarketingService,
    applicationScope: CoroutineScope,
) : BaseMarketingTracker(marketingService, applicationScope) {

    fun trackEnrollSuccessPage() {
        trackEvent(EVENT_ENROLL_SUCCESS_PAGE)
    }
}

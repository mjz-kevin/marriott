package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.tracker

import com.marriott.mrt.v10.core.analytics.service.MarketingService
import com.marriott.mrt.v10.core.analytics.tracker.BaseMarketingTracker
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

private const val EVENT_PROMO_PAGE = "promo_page"
private const val EVENT_PROMOTION_REGISTRATION = "promotion_registration"
private const val EVENT_PROMOTION_BUTTON_CLICK = "promo_button_clk"

class RegisteredPromotionDetailsMarketingTracker @Inject constructor(
    marketingService: MarketingService,
    applicationScope: CoroutineScope,
) : BaseMarketingTracker(marketingService, applicationScope) {

    fun trackPromoPage() {
        trackEvent(EVENT_PROMO_PAGE)
    }

    fun trackPromotionRegistration() {
        trackEvent(EVENT_PROMOTION_REGISTRATION)
    }

    fun trackRegisterButtonClick() {
        trackEvent(EVENT_PROMOTION_BUTTON_CLICK) {
            put("button_name", "登记参与")
        }
    }
}

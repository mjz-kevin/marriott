package com.marriott.mrt.v10.core.analytics.tracker

import com.marriott.mrt.v10.core.analytics.service.MarketingService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

abstract class BaseMarketingTracker(
    private val marketingService: MarketingService,
    private val applicationScope: CoroutineScope,
) {

    fun trackEvent(eventCode: String, action: suspend MarketingTrackingInfoContainer.() -> Unit) {
        applicationScope.launch(Dispatchers.IO) {
            val container = MarketingTrackingInfoContainer()
            action(container)
            val map = container.build()
            marketingService.trackEvent(eventCode, map)
        }
    }

    fun trackEvent(eventCode: String) {
        marketingService.trackEvent(eventCode, emptyMap())
    }

    class MarketingTrackingInfoContainer {
        private val map = mutableMapOf<String, String>()

        fun put(key: String, value: String) {
            map[key] = value
        }

        internal fun build(): Map<String, String> = map
    }
}

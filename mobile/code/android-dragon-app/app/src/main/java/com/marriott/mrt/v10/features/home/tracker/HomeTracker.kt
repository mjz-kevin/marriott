package com.marriott.mrt.v10.features.home.tracker

import com.marriott.mrt.v10.core.analytics.service.TrackingService
import com.marriott.mrt.v10.core.analytics.tracker.BaseTracker
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

const val HOME_TRACKING_PAGE_NAME = "Home"
private const val EVENT_CODE_SEARCH_HOTEL_CLICK = "home_search_find_hotel_click"

class HomeTracker @Inject constructor(
    trackingService: TrackingService,
    applicationScope: CoroutineScope
) : BaseTracker(trackingService, applicationScope) {

    override val pageName = HOME_TRACKING_PAGE_NAME

    fun trackSearchHotelClickAction() {
        trackEvent(EVENT_CODE_SEARCH_HOTEL_CLICK) {
            put("button_name", "Find hotels")
            put("button_type", "button")
        }
    }
}

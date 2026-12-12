package com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class TripUpdatesAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        const val PAGE_NAME = "Trip Updates"
        const val HOTEL_MESSAGES = "Hotel Messages"
        const val LEARN_MORE = "Learn More"
        const val START_SHARING = "Start Sharing"
        const val REQUEST_NUA = "Request Nightly Upgrade Award(s)"
        const val EDIT_REQUEST = "Edit My Request"
    }

    override fun pageName(): String = PAGE_NAME

    fun trackMessageCTAClicks(buttonText: String) {
        marriottAnalytics.trackAction(AnalyticsEvent.Action(PAGE_NAME, "$PAGE_NAME|$buttonText"))
    }
}

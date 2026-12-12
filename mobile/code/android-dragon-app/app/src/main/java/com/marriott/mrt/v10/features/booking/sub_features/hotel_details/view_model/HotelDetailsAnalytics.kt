package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class HotelDetailsAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val PAGE_NAME = "Hotel Details"
        private const val REVIEWS_FIELD = "Reviews"
        private const val MAP_FIELD = "Map"
        private const val PHONE_NUMBER = "Phone Number"
        private const val SONDER_CARD = "Sonder Card"
    }

    override fun pageName(): String = PAGE_NAME

    fun trackReviewsFieldClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(PAGE_NAME, "$PAGE_NAME | $REVIEWS_FIELD")
        )
    }

    fun trackMapFieldClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(PAGE_NAME, "$PAGE_NAME | $MAP_FIELD")
        )
    }

    fun trackPhoneNumberFieldClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(PAGE_NAME, "$PAGE_NAME | $PHONE_NUMBER")
        )
    }

    fun trackSonderCardClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(PAGE_NAME, "$PAGE_NAME | $SONDER_CARD")
        )
    }
}

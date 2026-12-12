package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.getAppliedFilters
import javax.inject.Inject

class CityPickListAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) : BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Search Filters"

    /**
     * What % of eligible customers (device in Chinese) are entering this search feature?
     */
    fun trackEligibleCustomersState() {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName()).apply {
                    uri("filters bar", "City Pick List Filter")
                }
        )
    }

    /**
     * What % of eligible customer who enter the feature select a city for search?
     */
    fun trackSelectCityAction(bookingModel: BookingModel) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "").apply {
                    contextData[MarriottAnalyticsConstants.MHR + "search.filters"] = bookingModel.search.getAppliedFilters()
                }
        )
    }
}
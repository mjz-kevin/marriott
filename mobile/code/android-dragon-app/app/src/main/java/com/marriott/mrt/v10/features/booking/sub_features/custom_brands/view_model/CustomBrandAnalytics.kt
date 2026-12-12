package com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

/**
 * Class used to submit analytics data for the Custom Brands
 * Bottom Sheet
 */
class CustomBrandAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics,
) : BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val PAGE_NAME_PREFIX = "Staying with"
    }

    private var originPageName: String? = null

    override fun pageName(): String? = originPageName

    fun trackState(brand: String, parentPageName: String) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(getPageName(brand, parentPageName))
        )
    }

    fun trackPropertyDetailsAction(brand: String, parentPageName: String) {
        val pageName = getPageName(brand, parentPageName)
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, "PropertyDetailsClicked").apply {
                    uri(
                            MarriottAnalyticsConstants.Common.Value.LOC_BODY,
                            "$PAGE_NAME_PREFIX $brand:Property Details"
                    )
                }
        )
    }

    private fun getPageName(brand: String, parentPageName: String) =
            "$parentPageName|$PAGE_NAME_PREFIX $brand"

}

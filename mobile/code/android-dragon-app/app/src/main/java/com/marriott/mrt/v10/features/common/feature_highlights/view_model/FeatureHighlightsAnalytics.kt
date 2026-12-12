package com.marriott.mrt.v10.features.common.feature_highlights.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class FeatureHighlightsAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) : BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "carouselView"

    fun trackCarouselMove(carouselIndex: Int) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "").apply {
                    uri(carouselIndex.toString(), "new feature carousel")
                }
        )
    }
}

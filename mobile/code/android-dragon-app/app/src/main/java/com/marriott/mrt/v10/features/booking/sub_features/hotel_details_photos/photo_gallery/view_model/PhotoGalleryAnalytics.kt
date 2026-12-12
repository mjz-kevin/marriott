package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo_gallery.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class PhotoGalleryAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) : BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val BaseName = "Hotel Info|Gallery|"
        private const val CategoryAll = "All"
    }

    //Setting null here since we need different page name for each tab
    override fun pageName(): String? = null

    override fun trackPageView(pageName: String) {
        //overriding to do nothing since we're tracking page view manually on this page
    }

    fun trackState(category: String?, marshaCode: String) {
        val pageName = BaseName + (category ?: CategoryAll)

        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName).apply {
                    products("$marshaCode")
                }
        )
    }
}

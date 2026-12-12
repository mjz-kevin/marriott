package com.marriott.mrt.v10.features.booking.sub_features.home.view_model

import com.marriott.mrt.R
import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class BookingAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        const val PAGE_NAME = "Booking Path|Book a Stay"
        private const val exploreOurBrandsActionName = "ExploreOurBrands"
        private const val popupMenuActionName = "VerticalSmallLaneViewController"
    }

    override fun pageName(): String = PAGE_NAME

    override fun allowBatching() = false

    fun trackPopupMenuItemClick(menuItem: Int) {
        val description: String =
                when (menuItem) {
                    R.id.action_share -> "Share"
                    R.id.action_book_a_stay -> "Book A Stay"
                    R.id.action_view_details -> "View Details"
                    R.id.action_delete -> "Delete"
                    else -> ""
                }
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), popupMenuActionName).apply {
                    uri(loc = MarriottAnalyticsConstants.Common.Value.LONG_PRESS_MENU, description)
                }
        )
    }

    /***
     * track the clicking of Explore Our Brands item
     */
    fun trackExploreOurBrandsItemClick(brandCode: String?) {
        brandCode?.let {
            // Explore Our Brands
            marriottAnalytics.trackAction(
                    AnalyticsEvent.Action(pageName(), exploreOurBrandsActionName).apply {
                        uri(loc = MarriottAnalyticsConstants.Common.Value.EXPLORE_OUR_BRANDS, brandCode)
                    }
            )
        }
    }

}

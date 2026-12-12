package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.analytics

import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.features.wishlist.create_wishlist.CreateWishlistAnalytics
import javax.inject.Inject

class GuestExperienceWishlistAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) : CreateWishlistAnalytics(
        marriottAnalytics
) {
    companion object {
        private const val PAGE_NAME = "Guest Experience"
    }

    override var trackingPageName = PAGE_NAME
}

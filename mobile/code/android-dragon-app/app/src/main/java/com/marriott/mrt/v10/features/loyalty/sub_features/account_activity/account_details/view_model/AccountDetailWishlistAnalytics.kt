package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model

import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model.AccountDetailsAnalytics.Companion.ACCOUNT_DETAILS_PAGE
import com.marriott.mrt.v10.features.wishlist.create_wishlist.CreateWishlistAnalytics
import javax.inject.Inject

class AccountDetailWishlistAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        CreateWishlistAnalytics(
                marriottAnalytics
        ) {
    override var trackingPageName: String = ACCOUNT_DETAILS_PAGE
}

package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view_model

import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemType

sealed class EarnRedeemEvents {
    data object OnBackClicked : EarnRedeemEvents()
    data class NavigateToBuyStarbucksDialog(val pageType: EarnRedeemType) : EarnRedeemEvents()
    data class NavigateToUberEatsDialog(val pageType: EarnRedeemType) : EarnRedeemEvents()
    data object UpdateHeader : EarnRedeemEvents()
    data class NavigateToWeb(val url: String) : EarnRedeemEvents()
    data class NavigateToBookTab(val isSearchRedesignEnabled: Boolean) : EarnRedeemEvents()
    data class NavigateToEarnRedeemInfoBottomSheetFragment(val offerTag: String) : EarnRedeemEvents()
    data class NavigateToCreateWishList(
            val propertyId: String,
            val wishlistMode: WishListMode,
            val isCreateNewWishlist: Boolean
    ) : EarnRedeemEvents()
    data class DisplayConfirmationMessage(
            val defaultWishList: String,
            val propertyId: String,
            val primaryImageUrl: String
    ) : EarnRedeemEvents()
    data class NavigateToHotelDetails(val propertyCode: String) : EarnRedeemEvents()
}

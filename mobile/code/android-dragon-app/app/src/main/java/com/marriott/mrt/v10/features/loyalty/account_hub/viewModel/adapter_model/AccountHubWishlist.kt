package com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model

data class AccountHubWishlist(
    val wishlist: List<WishlistHotelItem>
)

data class WishlistHotelItem(
    val propertyCode: String,
    val imageUrl: String,
    val brandLogoResourceId: Int,
    val folderName: String,
    val hotelName: String
)

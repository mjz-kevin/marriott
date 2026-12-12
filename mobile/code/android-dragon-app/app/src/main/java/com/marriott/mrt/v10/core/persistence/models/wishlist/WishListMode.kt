package com.marriott.mrt.v10.core.persistence.models.wishlist

/**
 * WishList Mode to separate the approach during CreateWishList BottomSheetFragment
 * getting called [WishListMode] with Enum value
 * [VIEW] [EDIT] [RENAME]
 */
enum class WishListMode {
    VIEW,
    EDIT,
    RENAME
}

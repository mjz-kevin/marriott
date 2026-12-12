package com.marriott.mrt.v10.features.wishlist.adapter

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

data class WishListRetryItem(
        @StringRes val retryMessageResId: Int = R.string.HOTEL_AMENITIES_RETRY_MESSAGE,
        @StringRes val buttonResId: Int = R.string.HOTEL_AMENITIES_RETRY_BUTTON_LABEL,
        val actionCallback: WishListRetryActionCallback
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_item_wishlist_retry_10
    override fun getItemActionCallback() = actionCallback
}

interface WishListRetryActionCallback : GenericItemActionCallback {
    fun onRetryClicked()
}

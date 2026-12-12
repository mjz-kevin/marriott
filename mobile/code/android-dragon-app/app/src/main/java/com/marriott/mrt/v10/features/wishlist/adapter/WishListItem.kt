package com.marriott.mrt.v10.features.wishlist.adapter

import androidx.databinding.ViewDataBinding
import androidx.lifecycle.lifecycleScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.components.generic_adapter.GenericItemViewHolder
import com.marriott.components.view_extensions.setDrawableImage
import com.marriott.components.view_extensions.setTintColorIfValid
import com.marriott.mrt.R
import com.marriott.mrt.databinding.LoyaltyListItemWishlistSaveToItem10Binding
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view_model.CreateWishListViewModel.Companion.WISHLIST_IMAGE_PREVIEW_SIZE
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Data class to hold the Wishlist item
 */
data class WishListItem(
        val id: String? = UUID.randomUUID().toString(),
        val title: String? = null,
        val propertiesSaved: String = "",
        val propertyIds: List<String>,
        val images: List<String>? = null,
        val actions: WishListTileAction? = null,
        val itemType: WishListType = WishListType.WISHLIST_TYPE_CREATE_WISHLIST,
        val selected: Boolean = false,
        val isMaxAllowedPropertiesSavedPerWishlistReached: Boolean = false
) : GenericItem() {

    var imageList: List<String>? = emptyList()

    init {
        imageList = images?.take(WISHLIST_IMAGE_PREVIEW_SIZE)
    }

    fun wishlistItemAlpha(): Float {
        return if (isMaxAllowedPropertiesSavedPerWishlistReached) 0.5f else 1f
    }

    fun isClickable(): Boolean {
        // If the maxLimit has not reached, allow user to add/remove
        // If the maxLimit reached and property exists, allow user
        // to remove the property
        return (
                !isMaxAllowedPropertiesSavedPerWishlistReached ||
                        (isMaxAllowedPropertiesSavedPerWishlistReached && selected)
                )
    }

    override fun getLayoutId() =
            when (itemType) {
                WishListType.WISHLIST_TYPE_CREATE_WISHLIST -> R.layout.loyalty_list_item_wishlist_save_to_item_10
                WishListType.WISHLIST_TYPE_LANDING_PAGE -> R.layout.loyalty_list_item_wishlist_landing_10
            }

    override fun bindVariables(binding: ViewDataBinding, holder: GenericItemViewHolder) {
        super.bindVariables(binding, holder)
        super.bindVariables(binding)
        when (itemType) {
            WishListType.WISHLIST_TYPE_CREATE_WISHLIST -> {
                (binding as LoyaltyListItemWishlistSaveToItem10Binding).let { binding ->
                    if (!selected) {
                        binding.wishlistHeartImageView.setDrawableImage(R.drawable.ic_heart_outlined_10)
                        binding.wishlistHeartImageView.setTintColorIfValid(R.color.action_disabled_alternate)
                    } else {
                        lifecycleScope.launch {
                            binding.wishlistHeartImageView.setAnimation(R.raw.heart_animation)
                            binding.wishlistHeartImageView.playAnimation()
                            delay(timeMillis = 500)
                            binding.wishlistHeartImageView.setDrawableImage(R.drawable.ic_heart_filled_wish_list_10)
                        }
                    }
                }
            }

            else -> {}
        }
    }

    override fun getItemActionCallback(): GenericItemActionCallback? = actions

}

interface WishListTileAction : GenericItemActionCallback {
    fun onWishListClicked(wishListItem: WishListItem)
}

/**
 * As the WishlistItem data class is used commonly for creating the wishlist as well as landing page,
 * WishListType enum specifies which UI is loading, so that the correct layout is loaded.
 */
enum class WishListType {
    WISHLIST_TYPE_CREATE_WISHLIST,
    WISHLIST_TYPE_LANDING_PAGE
}

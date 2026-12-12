package com.marriott.mrt.v10.features.wishlist.common

import android.os.Parcelable
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlist
import kotlinx.parcelize.Parcelize

/**
 * Utility class for Wishlist Feature.
 */
object WishListUtils {

    private const val WISHLIST_MAX_LIMIT = 35

    /**
     * This method should be called to check if the Create Wishlist fragment has to be shown
     * or not.
     * @param defaultWishListId - Default Wishlist
     * @param wishListData - List of UserWishlist
     * @param propertyId - Marsha code of the property which has to be added to Wishlist
     * @return true if Create wishlist has to be launched and false if
     */
    fun shouldLaunchCreateWishlist(
            defaultWishListId: String?,
            wishListData: List<UserWishlist>?,
            propertyId: String?
    ): Boolean {
        // If the default wishlist is empty or
        // if already the property exist in any wishlist, then navigate to Create Wishlist
        // If id doesn't exist in wishlist or if it does but the max limit is reached.
        val formattedPropertyId = propertyId.getOrDefault().uppercase()
        return defaultWishListId.isNullOrEmpty() ||
                wishListData?.any {
                    mapPropertyIdsToUppercase(it.properties)?.contains(formattedPropertyId) == true
                } == true ||
                wishListData?.firstOrNull {
                    it.wishlistId == defaultWishListId && (
                        it.properties?.size
                            ?: 0
                    ) < WISHLIST_MAX_LIMIT
                } == null
    }

    fun getWishlistPropertyHeartRes(isAdding: Boolean): Int {
        return if (isAdding) {
            R.drawable.ic_heart_filled_10
        } else {
            R.drawable.ic_heart_outlined_10
        }
    }

    fun getWishlistAdaRes(isAdded: Boolean): Int {
        return when {
            !isAdded -> R.string.SAVE_TO_WISHLIST_TITLE
            else -> R.string.REMOVE_FROM_WISHLIST_TITLE
        }
    }

    /**
     * This function map the propertyIds to uppercase
     */
    fun mapPropertyIdsToUppercase(propertyIds: List<String>?) = propertyIds?.map { propertyId ->
        propertyId.uppercase()
    }?.distinct()

    /**
     * This data class is using to store @param title and @param propertyId for selected wishlist
     */
    @Parcelize
    data class SelectedWishListData(
            val title: String,
            val propertyId: String,
            val propertyImageUrl: String
    ) : Parcelable

}

package com.marriott.mrt.v10.core.repositories.wishlist

import com.marriott.mrt.v10.core.persistence.daos.wishlist.WishlistMapViewFilterAmenityDao
import com.marriott.mrt.v10.core.persistence.models.populateDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.wishlist.UserWishlistFiltersModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

class WishlistFilterRepository @Inject constructor(
        private val wishlistFilterDao: WishlistMapViewFilterAmenityDao,
) {
    /**
     * Restores state of user's filter preferences if any were saved
     */
    fun getUserFiltersFlow(
            wishlistId: String
    ): Flow<UserWishlistFiltersModel?> = wishlistFilterDao.wishListAmenitiesFilterFlow(
            wishlistId
    )

    /**
     * update Filters
     */
    suspend fun updateSavedFilters(model: UserWishlistFiltersModel) = withContext(Dispatchers.IO) {
        wishlistFilterDao.deleteFiltersByCustomerId(model.wishlistId)
        populateDefaultModelData(model)
        wishlistFilterDao.insert(model)
    }

    /**
     * Delete all the applied filter's
     */
    suspend fun clearFilters(wishlistId: String) = withContext(Dispatchers.IO) {
        wishlistFilterDao.deleteFiltersByCustomerId(wishlistId)
    }
}

package com.marriott.mrt.v10.core.persistence.daos.wishlist

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.wishlist.UserWishlistFiltersModel
import kotlinx.coroutines.flow.Flow

@Dao
interface WishlistMapViewFilterAmenityDao : BaseDao<UserWishlistFiltersModel> {
    @Query("SELECT * FROM UserWishlistFiltersModel WHERE wishlistId = :wishlistId")
    fun wishListAmenitiesFilterFlow(wishlistId: String): Flow<UserWishlistFiltersModel?>

    @Query("DELETE FROM UserWishlistFiltersModel WHERE wishlistId = :wishlistId")
    suspend fun deleteFiltersByCustomerId(wishlistId: String)
}

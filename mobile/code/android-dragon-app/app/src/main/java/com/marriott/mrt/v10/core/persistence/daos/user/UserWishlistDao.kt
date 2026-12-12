package com.marriott.mrt.v10.core.persistence.daos.user

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao class for Wishlist, all queries for wishlists must be defined here
 */
@Dao
interface UserWishlistDao : BaseDao<UserWishlistModel> {

    @Query("SELECT * FROM UserWishlistModel WHERE customerId = :customerId")
    fun wishListFlow(customerId: String): Flow<UserWishlistModel?>

    /** Delete all the data */
    @Query("DELETE FROM UserWishlistModel")
    suspend fun clearAll()
}

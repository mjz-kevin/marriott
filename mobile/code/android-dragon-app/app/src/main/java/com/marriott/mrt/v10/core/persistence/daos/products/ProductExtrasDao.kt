package com.marriott.mrt.v10.core.persistence.daos.products

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductExtrasModel
import kotlinx.coroutines.flow.Flow

/**
 * DAO for the "products.available-add-ons" and "products.accepted-payment-methods"
 * for a Product by a given ID.
 */
@Dao
interface ProductExtrasDao : BaseDao<ProductExtrasModel> {

    @Query("SELECT * FROM ProductExtrasModel WHERE productId = :productId LIMIT 1")
    fun getProductExtrasFlow(productId: String): Flow<ProductExtrasModel?>

    @Query("DELETE FROM ProductExtrasModel")
    suspend fun clearProductExtras()
}

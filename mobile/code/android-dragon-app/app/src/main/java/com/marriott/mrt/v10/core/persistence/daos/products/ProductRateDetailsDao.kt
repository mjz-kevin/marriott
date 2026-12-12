package com.marriott.mrt.v10.core.persistence.daos.products

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductRateDetailsModel
import kotlinx.coroutines.flow.Flow

/**
 * DAO for the "products.rate-details" for a Product by a given ID.
 */
@Dao
interface ProductRateDetailsDao : BaseDao<ProductRateDetailsModel> {

    @Query("SELECT * FROM ProductRateDetailsModel WHERE productId = :productId LIMIT 1")
    fun getProductRateDetailsFlow(productId: String): Flow<ProductRateDetailsModel?>

    @Query("DELETE FROM ProductRateDetailsModel")
    suspend fun clearProductRateDetails()
}

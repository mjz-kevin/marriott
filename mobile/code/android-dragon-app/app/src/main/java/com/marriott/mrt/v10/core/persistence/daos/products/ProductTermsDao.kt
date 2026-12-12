package com.marriott.mrt.v10.core.persistence.daos.products

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel
import kotlinx.coroutines.flow.Flow

/**
 * DAO for the "products.terms-and-conditions" for a Product by a given ID.
 */
@Dao
interface ProductTermsDao : BaseDao<ProductTermsModel> {

    @Query("SELECT * FROM ProductTermsModel WHERE productId = :productId LIMIT 1")
    fun getProductTermsFlow(productId: String): Flow<ProductTermsModel?>

    @Query("DELETE FROM ProductTermsModel")
    suspend fun clearProductTerms()
}

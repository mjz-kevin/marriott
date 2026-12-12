package com.marriott.mrt.v10.core.persistence.daos.room_details

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductDetailsModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao for room product details for various product id (rate id)
 */
@Dao
interface RoomProductDetailsDao : BaseDao<RoomProductDetailsModel> {

    @Query("SELECT * FROM RoomProductDetailsModel WHERE productId = :productId LIMIT 1")
    fun getRoomProductDetailsFlow(productId: String): Flow<RoomProductDetailsModel?>
}

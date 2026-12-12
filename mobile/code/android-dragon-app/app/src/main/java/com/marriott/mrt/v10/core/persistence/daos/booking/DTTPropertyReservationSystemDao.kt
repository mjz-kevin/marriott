package com.marriott.mrt.v10.core.persistence.daos.booking

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.booking.PropertyReservationSystemModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access booking path data
 */
@Dao
interface DTTPropertyReservationSystemDao : BaseDao<PropertyReservationSystemModel> {

    @Query("SELECT * FROM PropertyReservationSystemModel WHERE propertyId = :propertyCode COLLATE NOCASE")
    fun propertyReservationSystemModelFlow(
        propertyCode: String
    ): Flow<PropertyReservationSystemModel>
}

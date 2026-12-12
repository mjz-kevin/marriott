package com.marriott.mrt.v10.core.models.persistence.property

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.model.property.PropertyTransportationModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access PropertyTransportation data.
 */
@Dao
interface PropertyTransportationDao : BaseDao<PropertyTransportationModel> {

    @Query("SELECT * FROM PropertyTransportationModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    fun propertyTransportationFlow(propertyCode: String): Flow<PropertyTransportationModel>

    @Query("SELECT * FROM PropertyTransportationModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    suspend fun propertyTransportation(propertyCode: String): PropertyTransportationModel?

    /**
     * Delete all the data
     */
    @Query("DELETE FROM PropertyTransportationModel")
    suspend fun clearAll()
}

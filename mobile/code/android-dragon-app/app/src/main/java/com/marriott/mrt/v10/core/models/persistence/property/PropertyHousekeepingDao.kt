package com.marriott.mrt.v10.core.models.persistence.property

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.model.property.PropertyHousekeepingModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access Property Housekeeping data.
 */
@Dao
interface PropertyHousekeepingDao : BaseDao<PropertyHousekeepingModel> {

    @Query("SELECT * FROM PropertyHousekeepingModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    fun propertyHousekeepingModelFlow(propertyCode: String): Flow<PropertyHousekeepingModel>

    @Query("SELECT * FROM PropertyHousekeepingModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    suspend fun propertyHousekeeping(propertyCode: String): PropertyHousekeepingModel?

    /**
     * Delete all the data
     */
    @Query("DELETE FROM PropertyHousekeepingModel")
    suspend fun clearAll()
}

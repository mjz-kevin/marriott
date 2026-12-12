package com.marriott.mrt.v10.core.models.persistence.property

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.model.property.PropertySwimmingModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access Property Swimming data.
 */
@Dao
interface PropertySwimmingDao : BaseDao<PropertySwimmingModel> {

    @Query("SELECT * FROM PropertySwimmingModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    fun propertySwimmingFlow(propertyCode: String): Flow<PropertySwimmingModel>

    @Query("SELECT * FROM PropertySwimmingModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    suspend fun propertySwimming(propertyCode: String): PropertySwimmingModel?

    /**
     * Delete all the data
     */
    @Query("DELETE FROM PropertySwimmingModel")
    suspend fun clearAll()
}

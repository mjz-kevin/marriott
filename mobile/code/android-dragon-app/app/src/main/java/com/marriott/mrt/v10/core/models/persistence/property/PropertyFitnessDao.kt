package com.marriott.mrt.v10.core.models.persistence.property

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.model.property.PropertyFitnessModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access Property Fitness data.
 */
@Dao
interface PropertyFitnessDao : BaseDao<PropertyFitnessModel> {

    @Query("SELECT * FROM PropertyFitnessModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    fun propertyFitnessFlow(propertyCode: String): Flow<PropertyFitnessModel>

    @Query("SELECT * FROM PropertyFitnessModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    suspend fun propertyFitness(propertyCode: String): PropertyFitnessModel?

    /**
     * Delete all the data
     */
    @Query("DELETE FROM PropertyFitnessModel")
    suspend fun clearAll()
}

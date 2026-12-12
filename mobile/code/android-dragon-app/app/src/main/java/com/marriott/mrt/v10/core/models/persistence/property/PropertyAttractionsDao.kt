package com.marriott.mrt.v10.core.models.persistence.property

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.model.property.PropertyAttractionsModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access Property Attractions data.
 */
@Dao
interface PropertyAttractionsDao : BaseDao<PropertyAttractionsModel> {

    @Query("SELECT * FROM PropertyAttractionsModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    fun propertyAttractionsFlow(propertyCode: String): Flow<PropertyAttractionsModel>

    @Query("SELECT * FROM PropertyAttractionsModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    suspend fun propertyAttractions(propertyCode: String): PropertyAttractionsModel?

    /**
     * Delete all the data
     */
    @Query("DELETE FROM PropertyAttractionsModel")
    suspend fun clearAll()
}

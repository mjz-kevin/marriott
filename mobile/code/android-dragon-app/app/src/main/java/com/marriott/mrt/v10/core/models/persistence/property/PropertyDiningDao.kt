package com.marriott.mrt.v10.core.models.persistence.property

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.model.property.PropertyDiningModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access Property Dining data.
 */
@Dao
interface PropertyDiningDao : BaseDao<PropertyDiningModel> {

    @Query("SELECT * FROM PropertyDiningModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    fun propertyDiningFlow(propertyCode: String): Flow<PropertyDiningModel>

    @Query("SELECT * FROM PropertyDiningModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    suspend fun propertyDining(propertyCode: String): PropertyDiningModel?

    /**
     * Delete all the data
     */
    @Query("DELETE FROM PropertyDiningModel")
    suspend fun clearAll()
}

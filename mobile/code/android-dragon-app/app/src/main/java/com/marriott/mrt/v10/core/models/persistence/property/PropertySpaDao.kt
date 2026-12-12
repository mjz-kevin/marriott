package com.marriott.mrt.v10.core.models.persistence.property

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.model.property.PropertySpaModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access Property Spa data.
 */
@Dao
interface PropertySpaDao : BaseDao<PropertySpaModel> {

    @Query("SELECT * FROM PropertySpaModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    fun propertySpaFlow(propertyCode: String): Flow<PropertySpaModel>

    @Query("SELECT * FROM PropertySpaModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    suspend fun propertySpa(propertyCode: String): PropertySpaModel?

    /**
     * Delete all the data
     */
    @Query("DELETE FROM PropertySpaModel")
    suspend fun clearAll()
}

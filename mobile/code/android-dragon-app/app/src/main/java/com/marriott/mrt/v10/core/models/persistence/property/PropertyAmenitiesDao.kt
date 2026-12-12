package com.marriott.mrt.v10.core.models.persistence.property

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.model.property.PropertyAmenitiesModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access Property Amenities data.
 */
@Dao
interface PropertyAmenitiesDao : BaseDao<PropertyAmenitiesModel> {

    @Query("SELECT * FROM PropertyAmenitiesModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    fun propertyAmenitiesFlowList(propertyCode: String): Flow<List<PropertyAmenitiesModel>>

    @Query("SELECT * FROM PropertyAmenitiesModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    suspend fun propertyAmenitiesList(propertyCode: String): List<PropertyAmenitiesModel>

    /**
     * Delete all the data
     */
    @Query("DELETE FROM PropertyAmenitiesModel")
    suspend fun clearAll()
}

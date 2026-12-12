package com.marriott.mrt.v10.core.models.persistence.property

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.model.property.PropertyAirportModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access Property Airport data.
 */
@Dao
interface PropertyAirportDao : BaseDao<PropertyAirportModel> {

    @Query("SELECT * FROM PropertyAirportModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    fun propertyAirportFlow(propertyCode: String): Flow<PropertyAirportModel>

    @Query("SELECT * FROM PropertyAirportModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    suspend fun propertyAirport(propertyCode: String): PropertyAirportModel?

    /**
     * Delete all the data
     */
    @Query("DELETE FROM PropertyAirportModel")
    suspend fun clearAll()
}

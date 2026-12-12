package com.marriott.mrt.v10.core.models.persistence.property

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access PropertyPolicies data.
 */
@Dao
interface PropertyPoliciesDao : BaseDao<PropertyPoliciesModel> {

    @Query("SELECT * FROM PropertyPoliciesModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    fun propertyPoliciesFlow(propertyCode: String): Flow<PropertyPoliciesModel?>

    @Query("SELECT * FROM PropertyPoliciesModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    suspend fun propertyPolicies(propertyCode: String): PropertyPoliciesModel?

    /**
     * Delete all the data
     */
    @Query("DELETE FROM PropertyPoliciesModel")
    suspend fun clearAll()
}

package com.marriott.mrt.v10.core.models.persistence.property

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access property media data.
 */
@Dao
interface PropertyMediaDao : BaseDao<PropertyMediaModel> {

    @Query("SELECT * FROM PropertyMediaModel WHERE propertyCode COLLATE NOCASE in (:propertyCode)")
    fun propertyMediaFlow(propertyCode: List<String>): Flow<List<PropertyMediaModel>>

    @Query("SELECT * FROM PropertyMediaModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    fun propertyMediaFlow(propertyCode: String): Flow<PropertyMediaModel?>

    /**
     * Delete all the data
     */
    @Query("DELETE FROM PropertyMediaModel")
    suspend fun clearAll()
}

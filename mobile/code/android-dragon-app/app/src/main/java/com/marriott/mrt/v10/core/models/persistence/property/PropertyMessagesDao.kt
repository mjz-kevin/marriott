package com.marriott.mrt.v10.core.models.persistence.property

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.model.property.PropertyMessagesModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access PropertyMessage Model data.
 */
@Dao
interface PropertyMessagesDao : BaseDao<PropertyMessagesModel> {

    @Query("SELECT * FROM PropertyMessagesModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    fun propertyMessagesFlow(propertyCode: String): Flow<PropertyMessagesModel>

    @Query("SELECT * FROM PropertyMessagesModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    suspend fun propertyMessages(propertyCode: String): PropertyMessagesModel?

    /**
     * Delete all the data
     */
    @Query("DELETE FROM PropertyMessagesModel")
    suspend fun clearAll()
}

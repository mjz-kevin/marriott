package com.marriott.mrt.v10.core.models.persistence.property

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access PropertyInfo data.
 */
@Dao
interface PropertyInfoDao : BaseDao<PropertyInfoModel> {

    @Query("SELECT * FROM PropertyInfoModel WHERE propertyCode COLLATE NOCASE in (:propertyCodeList)")
    fun getPropertyInfoListFlow(propertyCodeList: List<String>): Flow<List<PropertyInfoModel>>

    @Query("SELECT * FROM PropertyInfoModel WHERE propertyCode COLLATE NOCASE in (:propertyCodeList)")
    suspend fun getPropertyInfoList(propertyCodeList: List<String>): List<PropertyInfoModel>

    @Query("SELECT * FROM PropertyInfoModel WHERE propertyCode = :propertyCode COLLATE NOCASE")
    fun getPropertyInfoFlow(propertyCode: String): Flow<PropertyInfoModel>

    @Query("SELECT * FROM PropertyInfoModel WHERE propertyCode = :propertyCode COLLATE NOCASE LIMIT 1")
    suspend fun getPropertyInfo(propertyCode: String): PropertyInfoModel?

    /**
     * Delete all the data
     */
    @Query("DELETE FROM PropertyInfoModel")
    suspend fun clearAll()
}

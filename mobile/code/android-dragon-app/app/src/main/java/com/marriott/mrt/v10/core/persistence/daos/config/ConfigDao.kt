package com.marriott.mrt.v10.core.persistence.daos.config

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access Config data.
 */
@Dao
interface ConfigDao : BaseDao<ConfigModel> {

    @Query("SELECT * FROM ConfigModel")
    fun configFlow(): Flow<ConfigModel?>

    @Query("SELECT * FROM ConfigModel")
    suspend fun config(): ConfigModel?

    @Query("SELECT dynamicHostUrl FROM ConfigModel LIMIT 1")
    suspend fun getDynamicHostUrl(): String?
}

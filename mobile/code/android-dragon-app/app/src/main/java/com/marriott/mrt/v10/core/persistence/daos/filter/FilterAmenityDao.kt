package com.marriott.mrt.v10.core.persistence.daos.filter

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.filter.UserFiltersModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access filters associated to user account
 */
@Dao
interface FilterDao : BaseDao<UserFiltersModel> {

    @Query("SELECT * FROM UserFiltersModel WHERE customerId = :customerId")
    fun filtersFlow(customerId: String): Flow<UserFiltersModel?>

    @Query("DELETE FROM UserFiltersModel WHERE customerId = :customerId")
    suspend fun deleteFiltersByCustomerId(customerId: String)
}

package com.marriott.mrt.v10.core.persistence.daos.booking

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.rate_type.DefaultRateTypesModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access [DefaultRateTypesModel] data
 */
@Dao
interface DefaultRateTypesDao : BaseDao<DefaultRateTypesModel> {

    /**
     * Get a flow of List<DefaultRateTypesModel> for the entire table based on Locale
     *
     * @return a [DefaultRateTypesModel] as Flow
     */
    @Query("SELECT * FROM DefaultRateTypesModel WHERE locale = :locale COLLATE NOCASE")
    fun defaultRateTypesFlow(locale: String): Flow<DefaultRateTypesModel>
}

package com.marriott.mrt.v10.core.persistence.daos.brand

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.brand.BrandModel
import kotlinx.coroutines.flow.Flow

@Dao
interface BrandDao : BaseDao<BrandModel> {

    @Query("SELECT * FROM BrandModel WHERE locale = :locale")
    fun getPreLoadBrands(locale: String): Flow<List<BrandModel>>
}

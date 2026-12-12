package com.marriott.mrt.v10.core.persistence.daos.hvmb

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.hvmb.PartnerSessionRedirect
import kotlinx.coroutines.flow.Flow

@Dao
interface PartnerSessionRedirectDao : BaseDao<PartnerSessionRedirect> {
    @Query("SELECT * FROM PartnerSessionRedirect ORDER BY modelUpdateTime DESC LIMIT 1")
    fun getPartnerRedirectUri(): Flow<PartnerSessionRedirect?>

    @Query("DELETE FROM PartnerSessionRedirect")
    suspend fun deleteAllPartnerRedirectUris()
}

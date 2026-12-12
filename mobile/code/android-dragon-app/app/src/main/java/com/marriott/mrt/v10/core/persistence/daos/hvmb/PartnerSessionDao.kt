package com.marriott.mrt.v10.core.persistence.daos.hvmb

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.hvmb.PartnerSession
import kotlinx.coroutines.flow.Flow

@Dao
interface PartnerSessionDao : BaseDao<PartnerSession> {
    @Query("SELECT * FROM PartnerSession ORDER BY modelUpdateTime DESC LIMIT 1")
    fun getPartnerSession(): Flow<PartnerSession?>

    @Query("DELETE FROM PartnerSession")
    suspend fun deleteAllPartnerSessions()
}

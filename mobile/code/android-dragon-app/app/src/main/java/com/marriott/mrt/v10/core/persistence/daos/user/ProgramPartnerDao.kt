package com.marriott.mrt.v10.core.persistence.daos.user

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.user.MyProgramPartners
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgramPartnerDao : BaseDao<MyProgramPartners> {
    @Query("SELECT * FROM MyProgramPartners WHERE altCustomerId = :customerId")
    fun programPartnerFlow(customerId: String): Flow<MyProgramPartners?>

    @Query("DELETE FROM MyProgramPartners")
    suspend fun clearAll()

}

package com.marriott.mrt.v10.core.persistence.daos.shared_key

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyInvitesModel
import kotlinx.coroutines.flow.Flow

@Dao
interface SharedKeyInvitesDao : BaseDao<SharedKeyInvitesModel> {

    @Query("SELECT * FROM SharedKeyInvitesModel WHERE confirmationNumber = :confirmationNumber")
    fun getSharedKeyInvites(confirmationNumber: String): Flow<SharedKeyInvitesModel?>

    @Query("SELECT COUNT(*) FROM SharedKeyInvitesModel")
    fun getSharedKeyCount(): Int

    @Query("DELETE FROM SharedKeyInvitesModel")
    suspend fun clearAll()
}

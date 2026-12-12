package com.marriott.mrt.v10.core.persistence.daos.shared_key

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeysModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access [RecipientSharedKeysModel] data.
 */
@Dao
interface RecipientSharedKeysDao : BaseDao<RecipientSharedKeysModel> {

    @Query("SELECT * FROM RecipientSharedKeysModel")
    fun recipientSharedKeysFlow(): Flow<RecipientSharedKeysModel?>

    @Query("SELECT * FROM RecipientSharedKeysModel LIMIT 1")
    fun getRecipientSharedKeys(): RecipientSharedKeysModel?

    @Query("DELETE FROM RecipientSharedKeysModel")
    suspend fun clearRecipientSharedKeys()
}

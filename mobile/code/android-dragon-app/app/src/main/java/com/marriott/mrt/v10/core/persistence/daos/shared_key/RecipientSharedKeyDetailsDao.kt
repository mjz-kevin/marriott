package com.marriott.mrt.v10.core.persistence.daos.shared_key

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeyDetailsModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access [RecipientSharedKeyDetailsModel] data.
 */
@Dao
interface RecipientSharedKeyDetailsDao : BaseDao<RecipientSharedKeyDetailsModel> {

    @Query("SELECT * FROM RecipientSharedKeyDetailsModel WHERE sharedKeyToken = :sharedKeyToken COLLATE NOCASE")
    suspend fun getRecipientSharedKeyDetails(sharedKeyToken: String): RecipientSharedKeyDetailsModel?

    @Query(
            "SELECT isRoomNumberHidden FROM RecipientSharedKeyDetailsModel WHERE sharedKeyToken = :sharedKeyToken COLLATE NOCASE"
    )
    fun recipientSharedKeyRoomVisibilityFlow(sharedKeyToken: String): Flow<Boolean?>

    @Query("SELECT * FROM RecipientSharedKeyDetailsModel WHERE sharedKeyToken = :sharedKeyToken COLLATE NOCASE")
    fun recipientSharedKeyDetailsFlow(sharedKeyToken: String): Flow<RecipientSharedKeyDetailsModel>

    @Query("SELECT * FROM RecipientSharedKeyDetailsModel WHERE sharedKeyToken COLLATE NOCASE in (:sharedKeyTokenList)")
    fun recipientSharedKeyDetailsFlow(sharedKeyTokenList: List<String>): Flow<List<RecipientSharedKeyDetailsModel>>

    @Query(
            "UPDATE RecipientSharedKeyDetailsModel SET isRoomNumberHidden = :isRoomNumberHidden WHERE sharedKeyToken = :sharedKeyToken COLLATE NOCASE"
    )
    suspend fun updateIsRoomNumberHidden(sharedKeyToken: String, isRoomNumberHidden: Boolean)

    @Query("DELETE FROM RecipientSharedKeyDetailsModel WHERE sharedKeyToken = :sharedKeyToken COLLATE NOCASE")
    suspend fun deleteRecipientSharedKeyDetails(sharedKeyToken: String)

    @Query("DELETE FROM RecipientSharedKeyDetailsModel")
    suspend fun clearRecipientSharedKeyDetails()

    @Query("DELETE FROM RecipientSharedKeyDetailsModel WHERE sharedKeyToken COLLATE NOCASE in (:sharedKeyTokenList)")
    suspend fun deleteRecipientSharedKeyDetailsList(sharedKeyTokenList: List<String>)
}

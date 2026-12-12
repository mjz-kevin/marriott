package com.marriott.mrt.v10.core.persistence.daos.chat

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.chat.ChatModel
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao : BaseDao<ChatModel> {

    @Query("SELECT * FROM ChatModel WHERE confirmationNumber = :confirmationNumber")
    fun getChat(confirmationNumber: String): Flow<ChatModel?>

    @Query("SELECT * FROM ChatModel")
    fun getAllChats(): Flow<List<ChatModel>>

}

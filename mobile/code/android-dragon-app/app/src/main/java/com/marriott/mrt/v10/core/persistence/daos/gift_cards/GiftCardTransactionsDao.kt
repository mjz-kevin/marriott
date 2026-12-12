package com.marriott.mrt.v10.core.persistence.daos.gift_cards

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardTransactionModel
import kotlinx.coroutines.flow.Flow

@Dao
interface GiftCardTransactionsDao : BaseDao<GiftCardTransactionModel> {
    /**
     * Returns GiftCardTransactionModel Model
     * @param cardKey card key (serial + ISO)
     * @param offset
     * @return flow of GiftCardTransactionModel
     */
    @Query("SELECT * FROM GiftCardTransactionModel WHERE cardKey = :cardKey AND position >= :offset")
    fun giftCardTransactionsFlow(cardKey: String, offset: Int): Flow<List<GiftCardTransactionModel>>

    /** Delete all the data */
    @Query("DELETE FROM GiftCardTransactionModel")
    suspend fun clearAll()
}

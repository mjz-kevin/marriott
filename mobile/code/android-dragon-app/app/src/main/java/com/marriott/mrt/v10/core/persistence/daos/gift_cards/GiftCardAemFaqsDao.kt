package com.marriott.mrt.v10.core.persistence.daos.gift_cards

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardAemFaqItemModel
import kotlinx.coroutines.flow.Flow

@Dao
interface GiftCardAemFaqsDao : BaseDao<GiftCardAemFaqItemModel> {
    /**
     * Returns GiftCardAemFaqItemModel Model
     * @return flow of GiftCardAemFaqItemModel
     */
    @Query("SELECT * FROM GiftCardAemFaqItemModel")
    fun giftCardAemFaqsFlow(): Flow<List<GiftCardAemFaqItemModel>>

    /** Delete all the data */
    @Query("DELETE FROM GiftCardAemFaqItemModel")
    suspend fun clearAll()
}

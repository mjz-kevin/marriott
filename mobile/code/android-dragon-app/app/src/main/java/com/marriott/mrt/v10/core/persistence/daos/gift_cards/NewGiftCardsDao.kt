package com.marriott.mrt.v10.core.persistence.daos.gift_cards

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.gift_cards.NewGiftCardModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.NewGiftCardsModel
import kotlinx.coroutines.flow.Flow

@Dao
interface NewGiftCardsDao : BaseDao<NewGiftCardsModel> {
    /**
     * Returns New Gift Cards Model for given customer ID
     * @param customerId
     * @return flow of NewGiftCardsModel
     */
    @Query("SELECT * FROM NewGiftCardsModel WHERE customerId = :customerId")
    fun newGiftCardsFlow(customerId: String): Flow<NewGiftCardsModel>

    /**
     * Update DB with latest NewGiftCardsModel
     * @param customerId customer id of the user
     * @param newGiftCards latest new gift cards
     */
    @Query("UPDATE NewGiftCardsModel SET newGiftCards = :newGiftCards WHERE customerId = :customerId")
    suspend fun updateGiftCardsAsSeen(customerId: String, newGiftCards: List<NewGiftCardModel>)

    /** Delete all the data */
    @Query("DELETE FROM NewGiftCardsModel")
    suspend fun clearAll()
}

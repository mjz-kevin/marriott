package com.marriott.mrt.v10.core.persistence.daos.gift_cards

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardModel
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardsModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access gift cards.
 */
@Dao
interface GiftCardsDao : BaseDao<GiftCardsModel> {
    /**
     * Returns Gift Cards Model for given customer ID
     * @param customerId
     * @return flow of GiftCardsModel
     */
    @Query("SELECT * FROM GiftCardsModel WHERE customerId = :customerId")
    fun giftCardsFlow(customerId: String): Flow<GiftCardsModel>

    /**
     * Update DB with latest GiftCardsModel
     * @param customerId customer id of the user
     * @param giftCards latest gift cards
     */
    @Query("UPDATE GiftCardsModel SET giftCards = :giftCards WHERE customerId = :customerId")
    suspend fun updateGiftCardsModel(customerId: String, giftCards: List<GiftCardModel>)

    /** Delete all the data */
    @Query("DELETE FROM GiftCardsModel")
    suspend fun clearAll()
}

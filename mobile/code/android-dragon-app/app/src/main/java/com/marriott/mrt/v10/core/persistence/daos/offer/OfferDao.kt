package com.marriott.mrt.v10.core.persistence.daos.offer

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access Marriott Bonvoy Offers Platform (MBOP) offers.
 */
@Dao
interface OfferDao : BaseDao<OfferModel> {

    /**
     * Get MBOP offer by ID. Could be for single or multi-property offers.
     */
    @Query("SELECT * FROM OfferModel WHERE id = :offerId")
    fun getOfferById(offerId: String): Flow<OfferModel?>

    /**
     * Clears out gated offers.
     */
    @Query("DELETE FROM OfferModel")
    suspend fun clearOffers()
}

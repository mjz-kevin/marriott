package com.marriott.mrt.v10.core.persistence.daos.offer

import androidx.room.Dao
import androidx.room.Query
import com.marriott.mrt.v10.core.persistence.daos.BaseDao
import com.marriott.mrt.v10.model.property.PropertyOfferModel
import kotlinx.coroutines.flow.Flow

/**
 * Dao used to store and access property hotel offers
 */
@Dao
interface PropertyOfferDao : BaseDao<PropertyOfferModel> {

    /**
     * Get offers for a certain property
     */
    @Query("SELECT * FROM PropertyOfferModel WHERE propertyCode = :propertyCode")
    fun getPropertyOfferFlow(propertyCode: String): Flow<PropertyOfferModel>
}

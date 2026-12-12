package com.marriott.mrt.v10.core.repositories.offers

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.daos.offer.OfferDao
import com.marriott.mrt.v10.core.persistence.daos.offer.PropertyOfferDao
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyEightHours
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.model.property.PropertyOfferModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Generic Policies for OfferRepository
 */
private val expirePolicy = cachePolicyEightHours
private val refreshPolicy = cachePolicyNoExpire

/**
 * This observer should used when we need to fetch the information about the list of offers
 * for a particular hotel
 */
fun MRTModelState<PropertyOfferModel>.observePropertyOffers(): Flow<LoadingState<PropertyOfferModel>> = observe(
        expirePolicy,
        refreshPolicy
)

/**
 * This observer should used when we need to fetch the information about a specific offer
 */
fun MRTModelState<OfferModel>.observeOffer(): Flow<LoadingState<OfferModel>> = observe(
        expirePolicy,
        refreshPolicy
)

/**
 * This repository to fetch all the Hotel Offers related information.
 */
@Singleton
class OfferRepository @Inject constructor(
        private val propertyOfferBuilder: PropertyOfferBuilder,
        private val propertyOfferDao: PropertyOfferDao,
        private val offerDao: OfferDao,
        private val mrtModelStateManager: MRTModelStateManager,
        private val authManager: AuthManager
) {

    /**
     * Get all offers for a specific property
     *
     * @param propertyId - property id (marsha code)
     * @return list of [OfferModel]
     */
    fun getOffersByProperty(
            propertyId: String
    ): MRTModelState<PropertyOfferModel> =
            mrtModelStateManager.mrtModelState(
                    model = {
                        propertyOfferDao.getPropertyOfferFlow(propertyId)
                    },
                    modelBuilder = {
                        propertyOfferBuilder.build(propertyId)
                    },
                    persist = {
                        propertyOfferDao.insert(it)
                    },
                    cacheKey = "$propertyId PropertyOfferModel"
            )

    /**
     * Get an offer by its ID.
     */
    fun getOfferById(
            offerId: String
    ): MRTModelState<OfferModel> = mrtModelStateManager.mrtModelState(
            model = {
                offerDao.getOfferById(offerId)
            },
            modelBuilder = {
                propertyOfferBuilder.buildOffer(offerId)
            },
            persist = {
                offerDao.insert(it)
            },
            cacheKey = "$offerId ${authManager.customerIdOrEmpty} OfferModel"
    )

    /**
     * Deletes offers from database when the user signs out.
     */
    suspend fun signOut() {
        offerDao.clearOffers()
    }
}

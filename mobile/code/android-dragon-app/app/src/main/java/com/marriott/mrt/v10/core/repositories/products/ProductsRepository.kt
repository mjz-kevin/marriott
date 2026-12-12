package com.marriott.mrt.v10.core.repositories.products

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.v10.core.persistence.daos.products.ProductExtrasDao
import com.marriott.mrt.v10.core.persistence.daos.products.ProductRateDetailsDao
import com.marriott.mrt.v10.core.persistence.daos.products.ProductTermsDao
import com.marriott.mrt.v10.core.persistence.daos.room_details.RoomProductDetailsDao
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.booking.RoomRateModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductExtrasModel
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductRateDetailsModel
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductTermsModel
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductDetailsModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.CachePolicy
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyFifteenMinutes
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

fun <T : BaseModel> MRTModelState<T>.observeProducts(
        forceRefresh: Boolean = false
): Flow<LoadingState<T>> {
    val shouldRefresh = cachePolicyFifteenMinutes
    val hasExpired: CachePolicy =
            if (forceRefresh) cachePolicyNoCache else cachePolicyFifteenMinutes
    return observe(hasExpired, shouldRefresh)
}

/**
 * Used to manage the various detailed data objects for a Room Product.
 */
@Singleton
class ProductsRepository @Inject constructor(
        private val productTermsDao: ProductTermsDao,
        private val dttProductTermsBuilder: DTTProductTermsBuilder,
        private val productExtrasDao: ProductExtrasDao,
        private val productExtrasBuilder: ProductExtrasBuilder,
        private val dttProductExtrasBuilder: DTTProductExtrasBuilder,
        private val productRateDetailsDao: ProductRateDetailsDao,
        private val productRateDetailsBuilder: ProductRateDetailsBuilder,
        private val roomProductDetailsDao: RoomProductDetailsDao,
        private val roomProductDetailsBuilder: RoomProductDetailsBuilder,
        private val dttRoomProductDetailsBuilder: DTTRoomProductDetailsBuilder,
        private val mrtModelStateManager: MRTModelStateManager,
        private val dttBookingUtils: DTTBookingUtils
) {

    /**
     * Return back available rooms based on the provided booking model search criteria.
     * Should ONLY be used in specific scenarios: ex. Room Upgrade.
     * Has to do with state / race conditions.
     *
     * @param productId product id to fetch fresh rate details
     */
    suspend fun getFreshProductRateDetails(
        productId: String
    ): LoadingState<ProductRateDetailsModel> =
        productRateDetailsBuilder.buildProductRateDetails(productId).mapToLoadingState().apply {
                if (this is LoadingState.Success) {
                    productRateDetailsDao.insert(value.addDefaultModelData())
                }
            }

    /**
     * Returns the Rate Details for the Product with [productId].
     * This should be cached for SOME use cases (ex. EligibleAwards) but refreshed on ReviewRes
     * whenever the cart is changed.
     *
     * @param productId product id to fetch rate details
     */
    fun getProductRateDetails(
        productId: String
    ): MRTModelState<ProductRateDetailsModel> =
            mrtModelStateManager.mrtModelState(
                    model = { productRateDetailsDao.getProductRateDetailsFlow(productId) },
                    modelBuilder = {
                        productRateDetailsBuilder.buildProductRateDetails(productId)
                    },
                    persist = { productRateDetailsDao.insert(it) },
                    cacheKey = "$productId ProductRateDetailsModel"
            )

    /**
     * Returns the Terms & Conditions for the Product with [productId].
     *
     * @param productId product id to fetch terms and conditions
     */
    fun getProductTerms(
            productId: String
    ): MRTModelState<ProductTermsModel> =
            mrtModelStateManager.mrtModelState(
                    model = { productTermsDao.getProductTermsFlow(productId) },
                    modelBuilder = {
                        dttProductTermsBuilder.buildProductTerms(productId)
                    },
                    persist = { productTermsDao.insert(it) },
                    cacheKey = "$productId ProductTermsModel"
            )

    /**
     * Returns the Available Add-Ons and Accepted Payment Methods
     * for the Product with [productId].
     *
     * @param productId product id to fetch add ons, non room products and accepted payment methods
     * @param propertyId property id associated with the product
     */
    fun getProductExtras(
            productId: String,
            propertyId: String
    ): MRTModelState<ProductExtrasModel> =
            mrtModelStateManager.mrtModelState(
                    model = { productExtrasDao.getProductExtrasFlow(productId) },
                    modelBuilder = {
                        if (isDTTProductsEnabled(propertyId)) {
                            dttProductExtrasBuilder.buildProductExtras(productId, propertyId)
                        } else {
                            productExtrasBuilder.buildProductExtras(productId, propertyId)
                        }
                    },
                    persist = { productExtrasDao.insert(it) },
                    cacheKey = "$productId ProductExtrasModel"
            )

    /**
     * Returns the Room Details for the Product with [productId].
     *
     * @param productId product id to fetch room details
     */
    fun getRoomProductDetails(
            propertyId: String,
            productId: String,
            searchModel: SearchModel? = null,
            roomRateModel: RoomRateModel? = null
    ): MRTModelState<RoomProductDetailsModel> =
            mrtModelStateManager.mrtModelState(
                    model = { roomProductDetailsDao.getRoomProductDetailsFlow(productId) },
                    modelBuilder = {
                        if (isDTTProductsEnabled(propertyId)) {
                            dttRoomProductDetailsBuilder.buildRoomProductDetails(
                                productId = productId,
                                searchModel = searchModel,
                                roomRateModel = roomRateModel
                            )
                        } else {
                            roomProductDetailsBuilder.buildRoomProductDetails(productId)
                        }
                    },
                    persist = { roomProductDetailsDao.insert(it) },
                    cacheKey = "$productId RoomProductDetailsModel"
            )

    /**
     * Used to clear the on-device caches for [ProductTermsModel] and [ProductExtrasModel].
     */
    suspend fun clearCaches() {
        productRateDetailsDao.clearProductRateDetails()
        productTermsDao.clearProductTerms()
        productExtrasDao.clearProductExtras()
    }

    /**
     * Per UXL Product By Id will be the same for SRB, MRB, and Modify since the ids on the
     * backend are not changing. The decision was made with APP-34122 not to check anything
     * but the feature flag associated with DTT for the Product feature.
     */
    private suspend fun isDTTProductsEnabled(propertyId: String): Boolean = dttBookingUtils.isDTTEnabled(
            propertyId,
            FeatureFlagEntry.MRT_DTT_BOOKING_FEATURE
    )
}

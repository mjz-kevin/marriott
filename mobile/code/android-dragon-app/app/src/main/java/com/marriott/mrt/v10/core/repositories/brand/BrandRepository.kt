package com.marriott.mrt.v10.core.repositories.brand

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.util.DeviceUtils
import com.marriott.mrt.v10.core.persistence.daos.brand.BrandDao
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.brand.BrandModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.cachePolicyOneWeek
import com.marriott.mrt.v10.core.repositories.observeList
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Generic Policies for BrandRepository
 */
private val expirePolicy = cachePolicyNoExpire
private val refreshPolicy = cachePolicyOneWeek

/**
 * Observer for fetching brands
 */
fun <T : List<U>, U : BaseModel> MRTModelState<T>.observeBrands(
        expectedSize: Int? = null
): Flow<LoadingState<T>> = observeList(
        expirePolicy,
        refreshPolicy,
        expectedSize
)

@Singleton
class BrandRepository @Inject constructor(
        private val brandDao: BrandDao,
        private val brandBuilder: BrandBuilder,
        private val mrtModelStateManager: MRTModelStateManager
) {

    /**
     * Method fetches the brands in input locale which defaults to device locale.
     * Makes a network call to fetches the data in case of no cache/expired for a given locale.
     *
     * @return List<BrandModel>
     */
    suspend fun brands(locale: String = DeviceUtils.getDeviceLocale()): MRTModelState<List<BrandModel>> =
            mrtModelStateManager.mrtModelStateList(
                    sort = { it },
                    model = { brandDao.getPreLoadBrands(locale) },
                    modelBuilder = { brandBuilder.buildBrands() },
                    persist = { brandDao.insert(it) },
                    cacheKey = "BrandModel $locale"
            )
}

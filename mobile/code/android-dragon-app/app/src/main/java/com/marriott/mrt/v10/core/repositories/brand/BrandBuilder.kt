package com.marriott.mrt.v10.core.repositories.brand

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidBrandsQuery
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.util.DeviceUtils
import com.marriott.mrt.v10.core.networking.graphql_services.services.BrandGQLService
import com.marriott.mrt.v10.core.persistence.models.brand.BrandModel
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Builder to consume brands data for all existing brands.
 */
@Singleton
class BrandBuilder @Inject constructor(
        private val brandGQLService: BrandGQLService
) {

    /**
     * Method to fetch localised data of all brands.
     */
    suspend fun buildBrands(): Either<List<BrandModel>, ApiError> = withContext(Dispatchers.IO) {
        brandGQLService.fetchBrands().mapToEither("failed to fetch") {
            it?.brands?.edges?.let { edges ->
                buildBrandModel(edges)
            }.orEmpty()
        }
    }

    private fun buildBrandModel(edges: List<AndroidBrandsQuery.Edge?>, locale: String = DeviceUtils.getDeviceLocale()): List<BrandModel> =
            edges.filter {
                !it?.node?.id.isNullOrEmpty() && !it?.node?.name.isNullOrEmpty()
            }.mapNotNull { edge ->
                edge?.node?.id?.let { code ->
                    BrandModel(
                            brandCode = code,
                            locale = locale,
                            localizedBrandName = edge.node?.name.orEmpty()
                    )
                }
            }
}

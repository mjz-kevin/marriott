package com.marriott.mrt.v10.core.repositories.properties

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertiesByGeolocationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.PropertyGeolocationSearchInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.PropertySearchSort
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.PropertySearchSortField
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.PropertySearchSortOrder
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SortDirection
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.models.persistence.property.PreLoadPropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.dbRunOrNull
import com.marriott.mrt.v10.core.networking.graphql_services.services.PropertiesGQLService
import com.marriott.mrt.v10.core.repositories.search.SearchLocationBuilder
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.model.property.NearbyPropertyModel
import com.marriott.mrt.v10.model.property.PreLoadPropertyModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLPropertiesInfoBuilder @Inject constructor(
        private val propertiesAPIService: PropertiesGQLService,
        private val preLoadPropertyInfoDao: PreLoadPropertyInfoDao,
        private val propertyInfoDao: PropertyInfoDao,
) {

    /**
     * Query for properties near the given [latLng]
     */
    suspend fun findPropertiesByGeoLocation(
            latLng: Pair<Double, Double>
    ): Either<List<NearbyPropertyModel>, ApiError> = withContext(Dispatchers.IO) {
        val searchCriteria = PropertyGeolocationSearchInput(
                latitude = latLng.first,
                longitude = latLng.second,
                distance = SearchLocationBuilder.SMART_DESTINATION_ACTUAL_RADIUS.toOptional()
        )
        val sortArguments =
                PropertySearchSort(
                        listOf(
                                PropertySearchSortOrder(
                                        direction = SortDirection.ASC.toOptional(),
                                        field = PropertySearchSortField.DISTANCE.toOptional()
                                )
                        ).toOptional()
                )

        val searchResponse =
                propertiesAPIService.fetchPropertiesByGeolocation(search = searchCriteria, sort = sortArguments)

        if (searchResponse is Either.Success) {
            Either.Success(
                    searchResponse.value.response?.searchPropertiesByGeolocation?.edges?.let { edges ->
                        buildProperties(edges)
                    }.orEmpty()
            )
        } else {
            Either.Failure(ApiError("Failed to fetch properties by geolocation: $latLng"))
        }
    }

    private suspend fun buildProperties(edges: List<AndroidPropertiesByGeolocationQuery.Edge?>): List<NearbyPropertyModel> =
            edges.mapNotNull { edge ->
                val node = edge?.node

                //We will first try to get this from property info (GQL DB) and if that is empty we will use pre-loaded data
                val propInfo = node?.id?.let { propId ->
                    propertyInfoDao.getPropertyInfo(propId)
                            ?: dbRunOrNull { preLoadPropertyInfoDao.getPreLoadPropertyInfo(propId) }
                }

                val imageUrl = when (propInfo) {
                    is PreLoadPropertyModel -> propInfo.getDefaultImageURL().orEmpty()
                    is PropertyInfoModel -> propInfo.getPrimaryImage()?.imageUrl.orEmpty()
                    else -> null
                }

                val propertyName = when (propInfo) {
                    is PreLoadPropertyModel -> propInfo.getLocalizedPropertyName()
                    is PropertyInfoModel -> propInfo.getLocalizedPropertyName()
                    else -> ""
                }

                imageUrl?.let {
                    NearbyPropertyModel(
                            propertyName = propertyName,
                            propertyCode = node?.id.orEmpty(),
                            brandCode = node?.basicInformation?.brand?.id.orEmpty(),
                            imageUrl = it,
                            distance = edge?.distance,
                            latitude = node?.basicInformation?.latitude,
                            longitude = node?.basicInformation?.longitude
                    )
                }
            }
}

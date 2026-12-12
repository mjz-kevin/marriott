package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidPropertiesByGeolocationQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.PropertyGeolocationSearchInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.PropertySearchSort
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import javax.inject.Inject
import javax.inject.Named

/**
 * A GQL interface for all Properties related calls
 */
class PropertiesGQLService @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint
) {

    companion object {
        const val MAX_PROPERTY_QUERY = 10
        private const val PROPERTY_OFFSET = 0
    }

    suspend fun fetchPropertiesByGeolocation(limit: Int = MAX_PROPERTY_QUERY, offset: Int = PROPERTY_OFFSET, search: PropertyGeolocationSearchInput, sort: PropertySearchSort): Either<GQLResponse<AndroidPropertiesByGeolocationQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidPropertiesByGeolocationQuery(limit, offset, search, sort)
            )

}

package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGPCLookupsByTypesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupType
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import javax.inject.Inject
import javax.inject.Named

class GPCLookupsGQLService @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint
) {
    /**
     * Returns a response from [marriottEndPoint] for the given GPC lookups types.
     *
     * @param lookupTypes the list of GPC types to fetch
     *
     * @return the response
     */
    suspend fun fetchGPCLookups(
            lookupTypes: List<LookupType>
    ): Either<GQLResponse<AndroidGPCLookupsByTypesQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidGPCLookupsByTypesQuery(lookupTypes))
}

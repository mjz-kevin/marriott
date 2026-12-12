package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDynamicMboxContentV2Query
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DCADynamicContentV2Input
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import javax.inject.Inject
import javax.inject.Named

/**
 * Services to load dynamic content from Adobe/DCA.
 */
class DCAGQLService @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint
) {

    /**
     * UXL endpoint to retrieve DCAv2 content via MBoxes and Parameters.
     */
    suspend fun fetchDCAv2Content(
            input: DCADynamicContentV2Input
    ): Either<GQLResponse<AndroidDynamicMboxContentV2Query.Data>, GQLError> =
            marriottEndPoint.query(AndroidDynamicMboxContentV2Query(input))

}

package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAemContentQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.AemContentByQueryNameInput
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import javax.inject.Inject
import javax.inject.Named

/**
 * Contract to access AEM content
 * @property marriottEndPoint, the GQL end point
 */
class AemGQLService @Inject constructor(
    @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint
) {
    /**
     * Method to get AEM content by Input using query
     * @param input the AEM content query input
     * @return Either<GQLResponse<AndroidAemContentQuery.Data>, GQLError>
     */
    suspend fun getAemContentByInput(
        input: AemContentByQueryNameInput
    ): Either<GQLResponse<AndroidAemContentQuery.Data>, GQLError> {
        return marriottEndPoint.query(
            queryToExecute = AndroidAemContentQuery(
                input = input
            )
        )
    }
}

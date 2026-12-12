package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAmexPrefillQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidChasePrefillQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCobrandFOCMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCobrandPrequalQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.PrequalInput
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import javax.inject.Inject
import javax.inject.Named

/**
 * GQL Service for CoBrand Calls to GQL.
 */
class CoBrandGQLService @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint
) {

    /**
     * Return the Customer Prequal data
     *
     * @param customerId
     * @param offerIdentifier - random UUID String
     * @param placement - toString() of the adobe placement key.
     */
    suspend fun getCobrandPrequal(
            customerId: String,
            offerIdentifier: String,
            placement: String
    ): Either<GQLResponse<AndroidCobrandPrequalQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidCobrandPrequalQuery(
                            id = customerId,
                            input = PrequalInput(
                                    offerIdentifier = offerIdentifier,
                                    placementGroup = placement.toOptional()
                            )
                    )
            )

    /**
     * Fire and forget FOC call. Made only if the placement is a prequal ad
     */
    suspend fun makeCobrandFOC(
            customerId: String,
            offerIdentifier: String
    ): Either<GQLResponse<AndroidCobrandFOCMutation.Data>, GQLError> =
            marriottEndPoint.mutate(AndroidCobrandFOCMutation(id = customerId, offerId = offerIdentifier))

    /**
     * Return the url for an American Express credit card application that will have
     * customer data already filled in.
     *
     * @param customerId - logged in customer id
     * @param returnUrl
     */
    suspend fun getAmexPrefillUrl(
            customerId: String,
            returnUrl: String
    ): Either<GQLResponse<AndroidAmexPrefillQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidAmexPrefillQuery(customerId = customerId, returnUrl = returnUrl))

    /**
     * Return the url for a Chase credit card application that will have
     * customer data already filled in.
     *
     * @param customerId - logged in customer id
     * @param spid - unique string associated with a Chase card offer
     * @param returnUrl
     */
    suspend fun getChasePrefillUrl(
            customerId: String,
            spid: String,
            returnUrl: String
    ): Either<GQLResponse<AndroidChasePrefillQuery.Data>, GQLError> =
            marriottEndPoint.query(
                    AndroidChasePrefillQuery(
                            customerId = customerId,
                            spid = spid.toOptional(),
                            returnUrl = returnUrl.toOptional()
                    )
            )
}

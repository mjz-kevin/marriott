package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidGetExchangeRatesByDateQuery
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import javax.inject.Inject
import javax.inject.Named

/**
 * Service class for fetching exchange rate data using GraphQL queries.
 *
 * @property marriottEndPoint The GraphQL endpoint for Marriott's API, injected via dependency injection.
 */
class ExchangeRateGQLService @Inject constructor(
        @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint
) {

    /**
     * Fetches all exchange rates for a given date.
     *
     * This function uses the GraphQL `GetExchangeRatesByDateQuery` to retrieve exchange rates
     * for a specified date from the Marriott GraphQL endpoint. The response is wrapped in an
     * `Either` type, providing either a successful [GQLResponse] or a [GQLError].
     *
     * @return Either a [GQLResponse] containing the data or a [GQLError] in case of an error.
     */
    suspend fun fetchExchangeRates(): Either<GQLResponse<AndroidGetExchangeRatesByDateQuery.Data>, GQLError> =
            marriottEndPoint.query(AndroidGetExchangeRatesByDateQuery())
}

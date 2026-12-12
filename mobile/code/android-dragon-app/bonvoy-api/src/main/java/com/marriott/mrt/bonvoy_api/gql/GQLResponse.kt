package com.marriott.mrt.bonvoy_api.gql

/**
 * This class wraps the response from GraphQL query and headers.
 * If there is no header we received from the remote then it is an empty map
 */

data class GQLResponse<T>(
        val response: T?,
        val operationName: String?,
        val headers: Map<String, String> = emptyMap(),
        val hasError: Boolean = false,
        val error: List<ApolloError>? = listOf()
)

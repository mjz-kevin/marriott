package com.marriott.mrt.bonvoy_api.gql

import com.apollographql.apollo3.api.Error
import com.apollographql.apollo3.exception.ApolloHttpException
import com.marriott.mrt.bonvoy_api.network.ApiError

/**
 * This class holds the errors from GraphQL queries.[errors] holds the list of error messages
 * GrahphQL may return. Builders need to write the logic how to handle the errors
 */
data class GQLError(
        val errors: List<ApolloError>? = listOf(),
        val operationName: String?
) {

    /**
     * Transforms the [GQLError] to an [ApiError] object for easier handling in Builders.
     */
    fun toApiError(): ApiError = ApiError(
            message = this.errors?.firstOrNull()?.message,
            httpStatus = this.errors?.firstOrNull()?.getHttpStatusCode(),
            system = this.operationName
    )
}

typealias ApolloError = com.apollographql.apollo3.api.Error

/**
 * shortcut to build a new Apollo Error and providing defaults for non-required items.
 */
fun newApolloError(
        message: String,
        locations: List<Error.Location>? = null,
        path: List<Any>? = null,
        extensions: Map<String, Any?>? = null,
        nonStandardFields: Map<String, Any?>? = null,
) = ApolloError(
        message = message,
        locations = locations,
        path = path,
        extensions = extensions,
        nonStandardFields = nonStandardFields
)

/**
 * Apollo populates low-level errors as [ApolloError] instances that contain a Map of attributes
 * which include the http status / error code. Apollo returns top-level errors as an
 * [ApolloHttpException] that contains the error message and code. The app's [GQLError]
 * class that's used to handle errors treats these the same by only using the Apollo [ApolloError]
 * class.
 *
 * This method gets the error info from the Exception and creates an [Error] in the correct format.
 */
fun Exception.toApolloError(): ApolloError =
        (this as? ApolloHttpException)?.let { apolloHttpException ->
            newApolloError(
                    message = apolloHttpException.message.orEmpty(),
                    extensions = mapOf("httpStatus" to apolloHttpException.statusCode),
            )
        } ?: run {
            newApolloError(
                    message = message.orEmpty(),
            )
        }

/**
 * Get the HTTP status code for this [Error]
 */
fun ApolloError.getHttpStatusCode(): Int? = extensions?.get("httpStatus") as? Int

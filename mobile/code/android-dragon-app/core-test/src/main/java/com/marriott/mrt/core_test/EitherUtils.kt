package com.marriott.mrt.core_test

import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.newApolloError
import com.marriott.mrt.bonvoy_api.network.Either

/**
 * Utility functions for returning stubbed out Either responses.
 */
object EitherUtils {

    /**
     * Utility that takes the Data object returned by a GQL response and wraps it within
     * an Either and GQL Response wrapper.
     */
    fun <T> buildGQLSuccessEither(
            data: T,
            operationName: String = "name"
    ): Either.Success<GQLResponse<T>> {
        return Either.Success(
                GQLResponse(
                        response = data,
                        operationName = operationName
                )
        )
    }

    /**
     * Utility to quickly create an Either tht is a failure with a GQL Error inside.
     */
    fun buildGQLFailureError(
            errorMessage: String = "stubbed error",
            operationName: String = "name"
    ): Either.Failure<GQLError> {
        return Either.Failure(
                GQLError(
                        errors = listOf(newApolloError(message = errorMessage)),
                        operationName = operationName
                )
        )
    }
}

package com.marriott.mrt.v10.core.util

import com.apollographql.apollo3.api.Operation
import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.gql.getHttpStatusCode
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter

object NetworkExtensions {

    /**
     * As we don't receive 500 error where other error are embedded response
     * this can be used to handle at builders appropriately.
     */
    fun GQLError.toGenericError(stringResolver: MRTContentResolver): ApiError =
            ApiError(
                    message = stringResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE),
                    httpStatus = this.errors?.firstOrNull()?.getHttpStatusCode()
            )

    /**
     * Helper function to convert a [GQLResponse] to an [ApiError]. This can be used if we get a
     * successful response from GQL, but one or more elements from the query failed
     * (GQLResponse.hasError is true).
     */
    fun <T : Operation.Data> GQLResponse<T>.toApiError(): ApiError =
            ApiError(
                    message = this.error?.firstOrNull()?.message,
                    httpStatus = this.error?.firstOrNull()?.getHttpStatusCode(),
                    system = this.operationName
            )

    /**
     * Helper function converting a [NetworkResponse] to an [ApiError].
     */
    fun NetworkResponse.asApiError(fallback: String? = null, code: String? = null): ApiError =
            ApiError(
                    message = userFailureMessage ?: message ?: fallback,
                    code = code ?: "HTTP Status $httpStatusCode",
                    httpStatus = httpStatusCode,
                    system = requestUrl
            )

    /**
     * Helper function converting a [NetworkResponse] to an [ApiError].
     */
    fun NetworkResponse.asApiErrorWithField(fallback: String? = null, code: String? = null): ApiError {
        val userFailureMessage = userFailureMessageObject

        return ApiError(
            message = userFailureMessage?.message ?: message ?: fallback,
            code = code ?: "HTTP Status $httpStatusCode",
            httpStatus = httpStatusCode,
            system = requestUrl,
            field = userFailureMessage?.field,
        )
    }

    /**
     * Helper function converting a [NetworkResponse] to an [Either]: [Either.Success] if the response
     * is a 200 OK response, or [Either.Failure] if there was an HTTP error. Error value will be an [ApiError].
     */
    fun <T, R : NetworkResponse> R.mapToEither(
            fallback: String?,
            code: String? = null,
            ifSuccess: (R) -> T
    ): Either<T, ApiError> {
        return if (!isHttpStatusCodeSuccess) {
            Either.Failure(asApiError(fallback, code))
        } else {
            Either.Success(ifSuccess(this))
        }
    }

    /**
     * Helper function converting aggregator responses to Either<T, ApiError>
     */
    @JvmName("mapToEitherAnyTypeWithJavaException")
    fun <T, R> Either<R, java.lang.Exception>.mapToEither(
            fallback: String?,
            ifSuccess: (R) -> T
    ): Either<T, ApiError> = when (this) {
        is Either.Failure ->
            Either.Failure(ApiError(this.reason.message ?: fallback))

        is Either.Success ->
            Either.Success(ifSuccess(this.value))
    }

    /**
     * Helper function converting GraphQL responses to Either<T, ApiError>
     */
    @JvmName("mapToEitherGQLResponseWithGQLError")
    fun <T, R> Either<GQLResponse<R>, GQLError>.mapToEither(
            fallback: String?,
            ifSuccess: (R?) -> T
    ): Either<T, ApiError> = when (this) {
        is Either.Failure ->
            Either.Failure(
                    ApiError(
                            message = this.reason.errors?.firstOrNull()?.message ?: fallback,
                            httpStatus = this.reason.errors?.firstOrNull()?.getHttpStatusCode(),
                            system = this.reason.operationName
                    )
            )

        is Either.Success ->
            Either.Success(ifSuccess(this.value.response))
    }

    /**
     * Helper function converting a [NetworkResponse] to an [Either]: [Either.Success] if the response
     * is a 200 OK response, or [Either.Failure] if there was an HTTP error. Error value will be an [ApiError].
     */
    suspend fun <T, R : NetworkResponse> R.mapToEitherAsync(
            fallback: String?,
            ifSuccess: suspend (R) -> T
    ): Either<T, ApiError> {
        return if (!isHttpStatusCodeSuccess) {
            Either.Failure(asApiError(fallback))
        } else {
            Either.Success(ifSuccess(this))
        }
    }

    /**
     * Formats api error reason for embrace logging.
     * */
    fun ApiError.reason(fallback: String) = message ?: code ?: httpStatus?.toString() ?: fallback

    fun ApiError.gqlToEmbraceProperties(): Map<String, Any> = mapOf(
            CrashReporter.CrashReporterConstants.PROPERTY_STATUS_CODE to (this.httpStatus ?: 0),
            CrashReporter.CrashReporterConstants.PROPERTY_ERROR_MESSAGE to (this.message ?: "None")
    )

    /**
     * Utility to quickly turn an object or primitive to an Apollo Optional.
     * To be used in place of the legacy .toInput
     */
    fun <T> Any?.toOptional(): Optional<T> = Optional.presentIfNotNull(this as? T)
}

package com.marriott.mrt.v10.core.repositories.user

import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CompleteCustomerPasswordResetInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCodeSuccess
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import javax.inject.Inject

/**
 * Builder used to change the password in signed out state
 */
class GQLCompleteCustomerPasswordResetBuilder @Inject constructor(
        private val userGQLService: UserGQLService,
) {
    suspend fun build(
            password: String,
            resetToken: String,
    ): Either<String, ApiError> {
        return when (
            val data = userGQLService.completeCustomerPasswordReset(
                    CompleteCustomerPasswordResetInput(
                            newPassword = password,
                            token = Optional.presentIfNotNull(resetToken)
                    )
            )
        ) {
            is Either.Success -> {
                if (data.value.response?.completeCustomerPasswordReset?.status?.firstOrNull()?.responseStatus?.httpStatus == 200) {
                    Either.Success(data.value.response?.completeCustomerPasswordReset?.email ?: "")
                } else {
                    Either.Failure(
                            ApiError(
                                    data.value.response?.completeCustomerPasswordReset?.status?.firstOrNull()?.responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message
                            )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    /**
     * Changing the password by phone otp
     *
     * @param otpCode
     * @param token
     * @param password
     * @param transactionId
     */
    suspend fun build(
            otpCode: String,
            token: String,
            password: String,
            transactionId: String
    ): Either<String, ApiError> {
        return when (
            val data = userGQLService.completeCustomerPasswordReset(
                    CompleteCustomerPasswordResetInput(
                            otp = Optional.presentIfNotNull(otpCode),
                            token = Optional.presentIfNotNull(token),
                            newPassword = password,
                            transactionId = Optional.presentIfNotNull(transactionId),
                    )
            )
        ) {
            is Either.Success -> {
                val completeCustomerPasswordReset = data.value.response?.completeCustomerPasswordReset
                val responseStatus = completeCustomerPasswordReset?.status?.firstOrNull()?.responseStatus
                if (responseStatus?.httpStatus.isHttpStatusCodeSuccess()) {
                    Either.Success(completeCustomerPasswordReset?.email ?: "")
                } else {
                    Either.Failure(
                            ApiError(
                                    message = responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message,
                                    httpStatus = responseStatus?.httpStatus,
                                    code = responseStatus?.code
                            )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

}

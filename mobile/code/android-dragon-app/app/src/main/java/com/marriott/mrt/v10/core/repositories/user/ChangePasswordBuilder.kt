package com.marriott.mrt.v10.core.repositories.user

import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidHrtUpdateCustomerPasswordMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCustomerPasswordMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HrtUpdateCustomerPasswordInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateCustomerPasswordInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.SUCCESS_OK
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import javax.inject.Inject

/**
 * Use [ChangePasswordBuilder.changePassword] to fetch Change password information from GraphQL.
 */

class ChangePasswordBuilder @Inject constructor(private val userAPIService: UserGQLService) {

    suspend fun changePassword(
            newPassword: String,
            oldPassword: String,
            userName: String
    ): Either<AndroidUpdateCustomerPasswordMutation.Data, ApiError> {
        return when (
            val updateResponse =
                    userAPIService.changePassword(
                            UpdateCustomerPasswordInput(
                                    newPassword = newPassword,
                                    oldPassword = oldPassword,
                                    username = Optional.presentIfNotNull(userName)
                            )
                    )
        ) {
            is Either.Success -> {
                if (!updateResponse.value.hasError && updateResponse.value.response?.updateCustomerPassword?.email != null &&
                        updateResponse.value.response?.updateCustomerPassword?.status != null
                ) {
                    Either.Success(updateResponse.value.response!!)
                } else {
                    Either.Failure(
                            ApiError(
                                    message = updateResponse.value.response?.updateCustomerPassword?.status?.get(
                                            0
                                    )?.responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message,
                                    code = updateResponse.value.response?.updateCustomerPassword?.status?.get(
                                            0
                                    )?.responseStatus?.httpStatus.toString(),
                                    httpStatus = updateResponse.value.response?.updateCustomerPassword?.status?.get(
                                            0
                                    )?.responseStatus?.httpStatus
                            )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(updateResponse.reason.toApiError())
            }
        }
    }

    /**
     * Function to Change Password with HRT
     * @param userName Email id or rewards number
     * @param newPassword user enter new password
     * @param oldPassword user  holding the previous password
     * @return - Success or Error based on the OTP entered
     */
    suspend fun changePasswordWithHrt(
            newPassword: String,
            oldPassword: String,
            userName: String
    ): Either<String, ApiError> {
        return when (
            val updateResponse =
                    userAPIService.changePasswordWithHrt(
                            HrtUpdateCustomerPasswordInput(
                                    newPassword = newPassword,
                                    oldPassword = oldPassword,
                                    username = Optional.presentIfNotNull(userName),
                                    frontDoorCode = Optional.absent()
                            )
                    )
        ) {
            is Either.Success -> {
                onChangePasswordWithHrtSuccess(
                        updateResponse.value.response?.highRiskTransaction?.updateCustomerPassword,
                        updateResponse.value.hasError
                )
            }

            is Either.Failure -> {
                Either.Failure(updateResponse.reason.toApiError())
            }
        }
    }

    private fun onChangePasswordWithHrtSuccess(
            response: AndroidHrtUpdateCustomerPasswordMutation.UpdateCustomerPassword?,
            doesSuccessContainError: Boolean
    ): Either<String, ApiError> {
        return if (!doesSuccessContainError) {
            response?.let {
                val isResponseBodySuccess = it.onHrtUpdateCustomerPasswordSuccessResponse != null &&
                        it.onHrtUpdateCustomerPasswordSuccessResponse?.email.isNullOrBlank().not()
                val isResponseStatusSuccess = it.responseStatus != null && it.responseStatus?.httpStatus == SUCCESS_OK

                if (isResponseBodySuccess || isResponseStatusSuccess) {
                    Either.Success(
                            it.onHrtUpdateCustomerPasswordSuccessResponse?.email.getOrDefault()
                    )
                } else {
                    getFailureForChangePasswordWithHrt(it)
                }
            } ?: getFailureForChangePasswordWithHrt(response)
        } else {
            getFailureForChangePasswordWithHrt(response)
        }
    }

    private fun getFailureForChangePasswordWithHrt(
            response: AndroidHrtUpdateCustomerPasswordMutation.UpdateCustomerPassword?
    ): Either.Failure<ApiError> {
        return Either.Failure(
                ApiError(
                        message = response?.responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message,
                        code = response?.responseStatus?.code.toString(),
                        httpStatus = response?.responseStatus?.httpStatus
                )
        )
    }
}

package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HrtUpdateCustomerAuthPreferenceInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateCustomerAuthPreferenceInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.HttpResponseStatus
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLAuthPreferenceBuilder @Inject constructor(
        private val userGQLService: UserGQLService
) {

    /**
     * Builds and executes MFA auth preference.
     * @param customerId - Users Customer Id
     *  @param isMFAEnabled - User's auth preference is to be updated.
     * */

    suspend fun build(
            customerId: String,
            isMFAEnabled: Boolean,
    ): Either<Boolean, ApiError> = withContext(Dispatchers.IO) {
        return@withContext when (
            val data = userGQLService.updateCustomerAuthPreference(
                    UpdateCustomerAuthPreferenceInput(
                            customerId = customerId,
                            mfaOptIn = isMFAEnabled
                    )
            )
        ) {
            is Either.Success -> {
                if (data.value.response?.updateCustomerAuthPreference?.status?.firstOrNull()?.responseStatus?.httpStatus == HttpResponseStatus.SUCCESS_OK) {
                    Either.Success(
                            data.value.response?.updateCustomerAuthPreference?.mfaOptIn
                                    ?: false
                    )
                } else {
                    val error = data.value.response?.updateCustomerAuthPreference?.status?.firstOrNull()?.responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message
                            ?: ""
                    Either.Failure(ApiError(error))
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    /**
     * Builds and executes MFA auth preference for HRT.
     * @param customerId - Users Customer Id
     *  @param isMFAEnabled - User's auth preference is to be updated.
     * */

    suspend fun buildWithHrt(
            customerId: String,
            isMFAEnabled: Boolean,
    ): Either<Boolean, ApiError> = withContext(Dispatchers.IO) {
        return@withContext when (
            val data = userGQLService.updateCustomerAuthPreferenceWithHrt(
                    HrtUpdateCustomerAuthPreferenceInput(
                            customerId = customerId,
                            mfaOptIn = isMFAEnabled
                    )
            )
        ) {
            is Either.Success -> {
                val response = data.value.response?.highRiskTransaction?.updateCustomerAuthPreference
                val mfaOptIn = response?.onHrtUpdateCustomerAuthPreferenceSuccessResponse?.mfaOptIn.getOrDefault()
                if (response?.onHrtUpdateCustomerAuthPreferenceSuccessResponse != null ||
                        response?.responseStatus?.httpStatus == HttpResponseStatus.SUCCESS_OK
                ) {
                    Either.Success(mfaOptIn)
                } else {
                    val status = response?.responseStatus
                    Either.Failure(
                            ApiError(
                                    message = status?.messages?.firstOrNull()?.user?.responseMessage?.message,
                                    code = status?.code,
                                    httpStatus = status?.httpStatus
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

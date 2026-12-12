package com.marriott.mrt.v10.core.repositories.user

import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidResetCustomerPasswordMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OtpPreference
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ResetCustomerPasswordInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import javax.inject.Inject

class GQLResetPasswordBuilder @Inject constructor(
        private val userGQLService: UserGQLService,
) {
    suspend fun build(
            userName: String,
            firstName: String,
            lastName: String,
            countryCode: String,
            otpPreference: OtpPreference?
    ): Either<AndroidResetCustomerPasswordMutation.ResetCustomerPassword, ApiError> {
        return when (
            val data = userGQLService.resetCustomerPassword(
                    ResetCustomerPasswordInput(
                            country = countryCode,
                            givenName = firstName,
                            surname = lastName,
                            username = userName,
                            otpPreference = Optional.presentIfNotNull(otpPreference),
                            postalCode = Optional.presentIfNotNull("12345") // HACK: Zip code is not supposed to be
                            // required, but back end is throwing errors.so it is hard coded.
                    )
            )
        ) {
            is Either.Success -> {
                val resetCustomerPassword = data.value.response?.resetCustomerPassword
                val responseStatus = resetCustomerPassword?.status?.firstOrNull()?.responseStatus
                if (resetCustomerPassword != null && responseStatus?.httpStatus == 200) {
                    Either.Success(resetCustomerPassword)
                } else {
                    Either.Failure(
                        ApiError(
                            message = responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message.orEmpty(),
                            code = responseStatus?.httpStatus?.toString()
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

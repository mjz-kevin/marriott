package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidAccountActivationReadinessQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidActivateCustomerMutation
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.util.StringConstants
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.activate_account.ActivateCustomerModel
import javax.inject.Inject

class GQLActivateAccountBuilder @Inject constructor(
        private val userGQLService: UserGQLService,
) {

    suspend fun build(
            activationSource: String,
            country: String,
            givenName: String,
            postalCode: String,
            surname: String,
            username: String
    ): Either<AccountActivationReadinessModel, ApiError> {
        // We should not proceed if the customerId is empty.. This occurs if ViewModels hit the
        // builder when user is not signed in
        return when (
            val data = userGQLService.fetchAccountActivationReadiness(
                    activationSource,
                    country,
                    givenName,
                    postalCode,
                    surname,
                    username
            )
        ) {
            is Either.Success -> {
                if (!data.value.hasError && data.value.response?.accountActivationReadiness?.onAccountReadyForActivation != null) {
                    Either.Success(
                            mapResponseToCustomerActivationReadiness(data.value.response)
                    )
                } else {
                    Either.Failure(
                            ApiError(
                                    data.value.error?.firstOrNull()?.message
                                            ?: data.value.response?.accountActivationReadiness?.onAccountEmailAlreadyInUse?.messages?.firstOrNull()?.user?.message
                                            ?: data.value.response?.accountActivationReadiness?.onAccountPhoneAlreadyInUse?.messages?.firstOrNull()?.user?.message
                                            ?: data.value.response?.accountActivationReadiness?.onAccountAlreadyActive?.messages?.firstOrNull()?.user?.message
                                            ?: data.value.response?.accountActivationReadiness?.onInvalidAccountIdError?.messages?.firstOrNull()?.user?.message
                                            ?: data.value.response?.accountActivationReadiness?.onProfileMatchError?.messages?.firstOrNull()?.user?.message,
                                    code = data.value.response?.accountActivationReadiness?.onAccountEmailAlreadyInUse?.code
                                            ?: data.value.response?.accountActivationReadiness?.onAccountPhoneAlreadyInUse?.code
                                            ?: data.value.response?.accountActivationReadiness?.onAccountAlreadyActive?.code
                                            ?: data.value.response?.accountActivationReadiness?.onInvalidAccountIdError?.code
                                            ?: data.value.response?.accountActivationReadiness?.onProfileMatchError?.code
                            )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    @Suppress("LongParameterList")
    suspend fun build(
            activationSource: String,
            countryCode: String,
            givenName: String,
            surname: String,
            password: String,
            postalCode: String?,
            rewardsNumber: String,
            emailAddress: String,
    ): Either<ActivateCustomerModel, ApiError> {
        return when (
            val data = userGQLService.activateCustomer(
                    activationSource,
                    countryCode,
                    givenName,
                    surname,
                    password,
                    postalCode,
                    rewardsNumber,
                    emailAddress,
            )
        ) {
            is Either.Success -> {
                if (!data.value.hasError && data.value.response?.activateCustomer?.rewardsNumber != null) {
                    Either.Success(
                            mapResponseToActivateCustomer(data.value.response)
                    )
                } else {
                    Either.Failure(
                            ApiError(mapResponseToActivateCustomer(data.value.response).status)
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    /**
     * Activate customer with phone OTP code
     * @param activationSource Activation source code
     * @param countryCode Country code eg: CN, US...
     * @param givenName First name of customer
     * @param surname Last name of customer
     * @param password Password of the account
     * @param postalCode Postal code
     * @param rewardsNumber Member number
     * @param emailAddress Email address of customer
     * @param phoneNumber Phone number of customer
     * @param oneTimePassword One time password of user input
     * @param transactionId Transaction id from response of one time password API
     */
    @Suppress("LongParameterList")
    suspend fun build(
            activationSource: String,
            countryCode: String,
            givenName: String,
            surname: String,
            password: String,
            postalCode: String?,
            rewardsNumber: String,
            emailAddress: String,
            phoneNumber: String,
            oneTimePassword: String,
            transactionId: String,
    ): Either<ActivateCustomerModel, ApiError> {
        return when (
            val data = userGQLService.activateCustomerWithOtpCode(
                    activationSource,
                    countryCode,
                    givenName,
                    surname,
                    password,
                    postalCode,
                    rewardsNumber,
                    emailAddress,
                    phoneNumber,
                    oneTimePassword,
                    transactionId,
            )
        ) {
            is Either.Success -> {
                if (!data.value.hasError && data.value.response?.activateCustomer?.rewardsNumber != null) {
                    Either.Success(
                            mapResponseToActivateCustomer(data.value.response)
                    )
                } else if (data.value.hasError) {
                    Either.Failure(ApiError(data.value.error?.firstOrNull()?.message))
                } else {
                    Either.Failure(
                            ApiError(mapResponseToActivateCustomer(data.value.response).status)
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }

    /**
     * Method to map the response into model
     */
    private fun mapResponseToCustomerActivationReadiness(
            data: AndroidAccountActivationReadinessQuery.Data?,
    ) = AccountActivationReadinessModel(
            email = data?.accountActivationReadiness?.onAccountReadyForActivation?.emailAddress,
            number = data?.accountActivationReadiness?.onAccountReadyForActivation?.rewardsNumber,
            phone = data?.accountActivationReadiness?.onAccountReadyForActivation?.phoneNumber
    )

    private fun mapResponseToActivateCustomer(
            data: AndroidActivateCustomerMutation.Data?,
    ) = ActivateCustomerModel(
            rewardsNumber = data?.activateCustomer?.rewardsNumber,
            status = if (data?.activateCustomer?.status?.isNotEmpty() == true &&
                data.activateCustomer?.status?.firstOrNull()?.responseStatus?.messages?.isNotEmpty() == true
            ) {
                data.activateCustomer?.status?.firstOrNull()?.responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message
            } else {
                StringConstants.EMPTY_STRING
            }
    )
}

data class AccountActivationReadinessModel(
        val email: String?,
        val number: String?,
        val phone: String?
)

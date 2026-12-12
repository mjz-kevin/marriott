package com.marriott.mrt.v10.core.repositories.user

import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerContactInformationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CustomerPhoneInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateCustomerContactInformationInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.HttpResponseStatus
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GQLUpdateUserContactInformationBuilder @Inject constructor(
        private val userGQLService: UserGQLService
) {
    companion object {
        const val PHONE_CODE_MOBILE = "MT"
    }

    /**
     * Function to updatePhoneNumber
     * @param customerId - Users Customer Id
     * @param countryCode -  user selected country code
     * @param phoneNumber -  user entered Phone number
     * @return - Success or Error based on the response
     */
    suspend fun updatePhoneNumber(
            customerId: String,
            revisionToken: String,
            countryCode: String,
            phoneNumber: String,
            phoneType: String
    ): Either<String?, ApiError> = withContext(Dispatchers.IO) {
        if (customerId.isEmpty()) {
            Either.Failure(ApiError("Customer Id is NULL or blank"))
        } else {
            val customerPhone = CustomerPhoneInput(
                    Optional.presentIfNotNull(LookupInput(countryCode)),
                    Optional.presentIfNotNull(phoneNumber),
                    Optional.presentIfNotNull(LookupInput(phoneType))
            )
            val customer =
                    CustomerContactInformationInput(phones = Optional.presentIfNotNull(arrayListOf(customerPhone)))
            val input = UpdateCustomerContactInformationInput(
                    contactInformation = Optional.presentIfNotNull(customer),
                    id = customerId,
                    revisionToken = revisionToken
            )
            when (val data = userGQLService.updatePhoneNumber(input)) {
                is Either.Success -> {
                    if (data.value.response?.updateCustomerContactInformation?.status?.firstOrNull()?.responseStatus?.httpStatus == HttpResponseStatus.SUCCESS_OK) {
                        Either.Success("Success")
                    } else {
                        Either.Failure(
                                ApiError(
                                        data.value.response?.updateCustomerContactInformation?.status?.firstOrNull()?.responseStatus?.messages.toString()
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
}

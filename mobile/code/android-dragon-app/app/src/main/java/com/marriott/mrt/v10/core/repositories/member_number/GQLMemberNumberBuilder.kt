package com.marriott.mrt.v10.core.repositories.member_number

import com.apollographql.apollo3.api.Optional
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidLookupCustomerProfilesQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupCustomerProfilesInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.HttpResponseStatus
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.persistence.models.member_number.MemberNumberModel
import javax.inject.Inject

/**
 * Builder responsible for fetching member number.
 */
class GQLMemberNumberBuilder @Inject constructor(
        private val userGQLService: UserGQLService
) {
    /**
     * This function fetches member number for the given inputs
     *
     * @param emailId user email id
     * @param firstName first name
     * @param lastName last name
     * @param country country code
     */
    suspend fun build(
            emailId: String,
            firstName: String,
            lastName: String,
            country: String
    ): Either<MemberNumberModel, ApiError> {
        return when (
            val data = userGQLService.getLookupCustomerProfiles(
                    LookupCustomerProfilesInput(
                            email = emailId,
                            firstName = firstName,
                            lastName = lastName,
                            country = country,
                            sendEmail = Optional.presentIfNotNull(true)
                    )
            )
        ) {
            is Either.Success -> {
                if (!data.value.hasError) {
                    val status =
                            data.value.response?.lookupCustomerProfiles?.responseStatus?.httpStatus
                    if (status == HttpResponseStatus.SUCCESS_NO_CONTENT) {
                        Either.Success(mapToModel(data.value.response))
                    } else {
                        Either.Failure(ApiError("This information does not match your account."))
                    }
                } else {
                    Either.Failure(ApiError(data.value.error?.firstOrNull()?.message))
                }
            }

            is Either.Failure -> {
                Either.Failure(ApiError(data.reason.errors?.firstOrNull()?.message))
            }
        }
    }

    private fun mapToModel(response: AndroidLookupCustomerProfilesQuery.Data?): MemberNumberModel {
        val responseStatus = response?.lookupCustomerProfiles?.responseStatus
        return MemberNumberModel(
                message = responseStatus?.messages?.firstOrNull()?.user?.responseMessage?.message.getOrDefault(),
                code = responseStatus?.code.getOrDefault(),
                httpStatus = responseStatus?.httpStatus.getOrDefault()
        )
    }

}

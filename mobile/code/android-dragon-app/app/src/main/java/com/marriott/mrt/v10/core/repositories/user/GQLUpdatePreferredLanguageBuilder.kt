package com.marriott.mrt.v10.core.repositories.user

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.graphql_services.services.UserGQLService
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import javax.inject.Inject

class GQLUpdatePreferredLanguageBuilder @Inject constructor(
        private val userGQLService: UserGQLService
) {

    suspend fun postUserPreferredLanguage(
            customerId: String,
            preferredLanguageCode: String,
            eTag: String
    ): Either<String, ApiError> {
        return userGQLService.postUserPreferredLanguage(
                customerId,
                preferredLanguageCode,
                eTag
        )
                .mapToEither("Failed to update preferred language") {
                    it?.updateCustomerPersonalInformation?.personalInformation?.preferredLanguage?.code.getOrDefault()
                }
    }
}

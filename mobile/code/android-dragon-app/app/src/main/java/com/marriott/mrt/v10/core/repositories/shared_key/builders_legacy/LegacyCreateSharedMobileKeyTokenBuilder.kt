package com.marriott.mrt.v10.core.repositories.shared_key.builders_legacy

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.networking.shared_key.request.CreateSharedKeyTokenRequest
import com.marriott.mrt.v10.core.networking.shared_key.request.CreateSharedKeyTokenRequestBodyParams
import com.marriott.mrt.v10.core.networking.shared_key.request.CreateSharedKeyTokenRequestNetworkParams
import com.marriott.mrt.v10.core.networking.shared_key.response.CreateSharedKeyTokenResponse
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyTokenData
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible for creating a shared mobile key token during sender flow.
 */
@Deprecated("Use the CreateSharedMobileKeyTokenBuilder outside of the builders_legacy package")
class LegacyCreateSharedMobileKeyTokenBuilder @Inject constructor() {

    /**
     * Creates a shared key token.
     */
    suspend fun createSharedKeyToken(
            tripId: String,
            itemId: String,
            propertyCode: String,
            startDate: String,
            endDate: String
    ): Either<SharedKeyTokenData, ApiError> = withContext(Dispatchers.IO) {
        val createSharedKeyTokenResponse = postCreateSharedKeyTokenRequest(
                tripId = tripId,
                itemId = itemId,
                propertyCode = propertyCode,
                startDate = startDate,
                endDate = endDate
        )
        createSharedKeyTokenResponse.mapToEither(null) {
            SharedKeyTokenData(
                    token = it.sharedToken,
                    expiryTime = it.sharedKeyTokenExpiryTime
            )
        }
    }

    private suspend fun postCreateSharedKeyTokenRequest(
            tripId: String,
            itemId: String,
            propertyCode: String,
            startDate: String,
            endDate: String
    ): CreateSharedKeyTokenResponse {
        val request = CreateSharedKeyTokenRequest(
                CreateSharedKeyTokenRequestNetworkParams(
                        bodyParams = CreateSharedKeyTokenRequestBodyParams(
                                tripId = tripId,
                                itemId = itemId,
                                propertyCode = propertyCode,
                                startDate = startDate,
                                endDate = endDate
                        )
                )
        )
        return fetchRequest(request)
    }
}

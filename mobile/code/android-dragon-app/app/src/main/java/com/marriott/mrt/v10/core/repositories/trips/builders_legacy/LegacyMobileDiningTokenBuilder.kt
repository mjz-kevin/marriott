package com.marriott.mrt.v10.core.repositories.trips.builders_legacy

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.network.services.consumers.request.ConsumersTokenRequest
import com.marriott.mrt.core.network.services.consumers.response.ConsumersTokenResponse
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Deprecated("Use MobileDiningTokenBuilder to fetch the mobile dining token with DTT")
class LegacyMobileDiningTokenBuilder @Inject constructor(
        private val authManager: AuthManager
) {

    suspend fun build(): Either<String, ApiError> = withContext(Dispatchers.IO) {
        // create and fire off enterprise api to create mobile dining token
        val tokenRequest = ConsumersTokenRequest.Builder(null)
                .setConsumerId(authManager.customerId)
                .setFlush(true)
                .setTypes(ConsumersTokenRequest.TYPE_MOBILE_DINING)
                .build()

        return@withContext fetchRequest<ConsumersTokenResponse>(
                tokenRequest
        ).mapToEither("failed to retrieve new token") {
            it.tokenInfoList?.firstOrNull()?.let { tokenInfo ->
                tokenInfo.accessToken.orEmpty()
            }.orEmpty()
        }
    }
}

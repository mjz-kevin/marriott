package com.marriott.mrt.v10.core.repositories.shared_key.builders_legacy

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.networking.shared_key.request.GetValidateSharedKeyTokenRequest
import com.marriott.mrt.v10.core.networking.shared_key.request.ValidateSharedKeyTokenRequestNetworkParams
import com.marriott.mrt.v10.core.networking.shared_key.response.RecipientSharedKeyTokenResponse
import com.marriott.mrt.v10.core.networking.shared_key.response.toRecipientSharedKey
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKey
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Legacy builder responsible for validating a shared mobile key token and returning order details needed
 * during the recipient flow.
 */
@Deprecated("Use the ValidateSharedKeyTokenBuilder outside of the builders_legacy package")
class LegacyValidateSharedKeyTokenBuilder @Inject constructor() {

    /**
     * Validates a shared key token during recipient flow.
     *
     * @param sharedKeyToken the shared key token.
     * @param deviceId - the device id for MPG
     */
    suspend fun validateToken(
            sharedKeyToken: String,
            deviceId: String
    ): Either<RecipientSharedKey, ApiError> = withContext(Dispatchers.IO) {
        val request = GetValidateSharedKeyTokenRequest(
                ValidateSharedKeyTokenRequestNetworkParams(
                        sharedKeyToken = sharedKeyToken,
                        deviceId = deviceId
                )
        )

        fetchRequest<RecipientSharedKeyTokenResponse>(request).mapToEither(null) {
            it.toRecipientSharedKey()
        }
    }
}

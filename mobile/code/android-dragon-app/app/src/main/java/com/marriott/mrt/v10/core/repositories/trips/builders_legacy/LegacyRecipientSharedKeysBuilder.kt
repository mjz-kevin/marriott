package com.marriott.mrt.v10.core.repositories.trips.builders_legacy

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.networking.shared_key.request.GetRecipientSharedKeysRequest
import com.marriott.mrt.v10.core.networking.shared_key.response.GetRecipientSharedKeysResponse
import com.marriott.mrt.v10.core.networking.shared_key.response.toRecipientSharedKeysModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeysModel
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible getting Shared Mobile Keys for a recipient
 */
@Deprecated("Use the RecipientSharedKeyTokensBuilder inside shared_key package")
class LegacyRecipientSharedKeysBuilder @Inject constructor(private val dateResolver: MRTDateResolver) {

    /**
     * Fetches shared key for recipient.
     *
     * @param deviceId - the device id for MPG
     */
    suspend fun build(deviceId: String): Either<RecipientSharedKeysModel, ApiError> = withContext(
            Dispatchers.IO
    ) {
        val response: GetRecipientSharedKeysResponse = fetchRequest(
                GetRecipientSharedKeysRequest.Builder()
                        .setDeviceId(deviceId)
                        .build()
        )

        response.mapToEither(null) {
            it.toRecipientSharedKeysModel(dateResolver)
        }
    }
}

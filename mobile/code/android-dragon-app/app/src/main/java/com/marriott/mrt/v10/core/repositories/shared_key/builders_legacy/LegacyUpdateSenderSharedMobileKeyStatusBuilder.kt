package com.marriott.mrt.v10.core.repositories.shared_key.builders_legacy

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.networking.shared_key.request.PostSharedKeyStatusRequest
import com.marriott.mrt.v10.core.networking.shared_key.request.SharedKeyRequestBodyParams
import com.marriott.mrt.v10.core.networking.shared_key.request.SharedKeyRequestNetworkParams
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible for updating shared mobile key status during the sender flow.
 */
@Deprecated("Use UpdateSharedKeyStatusBuilder outside of the builders_legacy package")
class LegacyUpdateSenderSharedMobileKeyStatusBuilder @Inject constructor() {

    /**
     * Updates the status of an individual shared key.
     *
     * @param tripId the trip id
     * @param itemId the trip's item id
     * @param sharedKeyToken the token of the shared key
     * @param sharedKeyStatus the status to update the shared key to
     */
    suspend fun postSharedKeyStatus(
            tripId: String,
            itemId: String,
            sharedKeyToken: String,
            sharedKeyStatus: SharedKeyStatus
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        val request = PostSharedKeyStatusRequest(
                SharedKeyRequestNetworkParams(
                        tripId = tripId,
                        itemId = itemId,
                        bodyParams = SharedKeyRequestBodyParams(
                                sharedKeyToken = sharedKeyToken,
                                sharedKeyStatus = sharedKeyStatus.value
                        )
                )
        )
        // TODO: Once API is ready, determine if we need anything from the response FSD-51427 / FSD-54785
        fetchRequest<NetworkResponse>(request).mapToEither(null) {}
    }
}

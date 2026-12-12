package com.marriott.mrt.v10.core.repositories.mobile_key.builders_legacy

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.networking.mobile_key.MobileKeyUsedRequest
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * API Builder that reports that mobile key was used to MPG.
 */
@Deprecated("Use ReportMobileKeyUsedBuilder inside mobile_key package to report mobile key used")
class LegacyMPGKeyUsedBuilder @Inject constructor() {

    suspend fun build(
            tripId: String,
            keyUsed: Boolean = true,
            itemId: String,
            keyUsedTime: String
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        val response: NetworkResponse = fetchRequest(
                MobileKeyUsedRequest.Builder()
                        .setTripId(tripId)
                        .setKeyUsed(keyUsed)
                        .setItemId(itemId)
                        .setKeyUsedTime(keyUsedTime)
                        .build()
        )

        response.mapToEither("Failed to report to Key Used to MPG") {}
    }

}

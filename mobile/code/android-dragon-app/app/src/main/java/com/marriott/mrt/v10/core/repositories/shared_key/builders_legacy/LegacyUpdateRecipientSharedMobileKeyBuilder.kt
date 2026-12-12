package com.marriott.mrt.v10.core.repositories.shared_key.builders_legacy

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.networking.shared_key.request.AcceptSharedMobileKeyInvitationUpdateBodyParams
import com.marriott.mrt.v10.core.networking.shared_key.request.DownloadedSharedMobileKeyUpdateBodyParams
import com.marriott.mrt.v10.core.networking.shared_key.request.PostSharedMobileKeyUpdateRequest
import com.marriott.mrt.v10.core.networking.shared_key.request.SharedMobileKeyUpdateBodyParam
import com.marriott.mrt.v10.core.networking.shared_key.request.UpdateSharedMobileKeyNetworkParams
import com.marriott.mrt.v10.core.networking.shared_key.request.UsedSharedMobileKeyUpdateBodyParams
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKey
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible for updating shared mobile key status during the recipient flow.
 */
@Deprecated(
    "This builder is deprecated and should only be used when DTT is turned off. " +
            "Please see individual member function deprecation messages for replace with information."
)
class LegacyUpdateRecipientSharedMobileKeyBuilder @Inject constructor() {

    /**
     * Updates the status of an individual shared key to accepted.
     *
     * @param sharedKey the shared key to accept.
     * @param deviceId the device id for MPG
     * @param recipientGivenName recipient name
     * @param recipientRewardsLevel recipient rewards level
     * @param recipientRewardsNumber recipient rewards number
     * @param recipientSurname recipient surname
     */
    @Deprecated(
        "Use AcceptSharedKeyInvitationBuilder outside of the builders_legacy package to accept shared key invitation"
    )
    suspend fun postAcceptSharedMobileKey(
            sharedKey: RecipientSharedKey,
            deviceId: String,
            recipientGivenName: String,
            recipientRewardsLevel: String,
            recipientRewardsNumber: String,
            recipientSurname: String
    ): Either<Unit, ApiError> = updateRecipientSharedMobileKey(
            tripId = sharedKey.tripId,
            itemId = sharedKey.itemId,
            bodyParams = AcceptSharedMobileKeyInvitationUpdateBodyParams(
                    deviceId = deviceId,
                    sharedKeyToken = sharedKey.sharedKeyToken,
                    sharedKeyStatus = SharedKeyStatus.ACCEPTED.value,
                    recipientGivenName = recipientGivenName,
                    recipientRewardsLevel = recipientRewardsLevel,
                    recipientRewardsNumber = recipientRewardsNumber,
                    recipientSurname = recipientSurname
            )
    )

    /**
     * Updates the shared mobile key used status.
     *
     * @param tripId the trip id
     * @param itemId the trip's item id
     * @param sharedKeyToken shared key token used
     * @param usedDateTime date time string when the shared key was used (format: 2022-01-12T15:15:00Z)
     */
    @Deprecated("Use ReportMobileKeyUsedBuilder inside mobile_key package to report shared key used")
    suspend fun postUsedSharedMobileKey(
            tripId: String,
            itemId: String,
            deviceId: String,
            sharedKeyToken: String,
            usedDateTime: String
    ): Either<Unit, ApiError> = updateRecipientSharedMobileKey(
            tripId = tripId,
            itemId = itemId,
            bodyParams = UsedSharedMobileKeyUpdateBodyParams(
                    deviceId = deviceId,
                    sharedKeyToken = sharedKeyToken,
                    sharedKeyFirstUseDateTime = usedDateTime
            )
    )

    /**
     * Updates the shared mobile key download status
     *
     * @param tripId the trip id
     * @param itemId the trip's item id
     * @param deviceId - the device id for MPG
     * @param sharedKeyToken shared key token used
     * @param downloadDateTime date time string when the shared key was downloaded (format: 2022-01-12T15:15:00Z)
     */
    @Deprecated("Use ReportMobileKeyDownloadBuilder inside mobile_key package to report shared key download")
    suspend fun postDownloadedSharedMobileKey(
            tripId: String,
            itemId: String,
            deviceId: String,
            sharedKeyToken: String,
            downloadDateTime: String
    ): Either<Unit, ApiError> = updateRecipientSharedMobileKey(
            tripId = tripId,
            itemId = itemId,
            bodyParams = DownloadedSharedMobileKeyUpdateBodyParams(
                    deviceId = deviceId,
                    sharedKeyToken = sharedKeyToken,
                    sharedKeyFirstDownloadDateTime = downloadDateTime
            )
    )

    private suspend fun updateRecipientSharedMobileKey(
            tripId: String,
            itemId: String,
            bodyParams: SharedMobileKeyUpdateBodyParam
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        val request = PostSharedMobileKeyUpdateRequest(
                UpdateSharedMobileKeyNetworkParams(
                        tripId = tripId,
                        itemId = itemId,
                        bodyParams = bodyParams
                )
        )
        fetchRequest<NetworkResponse>(request).mapToEither(null) {}
    }
}

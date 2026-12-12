package com.marriott.mrt.v10.core.repositories.shared_key.builders_legacy

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.networking.shared_key.request.UpdateMpgWithSharedKeyTokenRequest
import com.marriott.mrt.v10.core.networking.shared_key.request.UpdateMpgWithSharedKeyTokenRequestBodyParams
import com.marriott.mrt.v10.core.networking.shared_key.request.UpdateMpgWithSharedKeyTokenRequestNetworkParams
import com.marriott.mrt.v10.core.networking.shared_key.response.UpdateMpgWithSharedKeyTokenResponse
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible for assigning a recipient to a share mobile key token during sender flow.
 */
@Deprecated("Use ConfirmSharedKeyInvitationSentBuilder outside of the builders_legacy package")
class LegacyAssignRecipientSharedMobileKeyTokenBuilder @Inject constructor() {

    /**
     * Updates Mpg with the shared key token
     */
    suspend fun assignSharedMobileKeyToken(
            tripId: String,
            itemId: String,
            acceptedSharedKeyTermsAndConditions: Boolean,
            recipientNickName: String,
            sharedKeyToken: String,
            tokenExpiryTime: String
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        val updateMpgWithSharedKeyTokenResponse = postUpdateMpgWithSharedKeyTokenRequest(
                tripId = tripId,
                itemId = itemId,
                acceptedSharedKeyTermsAndConditions = acceptedSharedKeyTermsAndConditions,
                recipientNickName = recipientNickName,
                sharedKeyToken = sharedKeyToken,
                sharedKeyTokenExpiryTime = tokenExpiryTime
        )

        updateMpgWithSharedKeyTokenResponse.mapToEither(null) {}
    }

    private suspend fun postUpdateMpgWithSharedKeyTokenRequest(
            tripId: String,
            itemId: String,
            acceptedSharedKeyTermsAndConditions: Boolean,
            sharedKeyToken: String,
            recipientNickName: String,
            sharedKeyTokenExpiryTime: String
    ): UpdateMpgWithSharedKeyTokenResponse {
        val request = UpdateMpgWithSharedKeyTokenRequest(
                UpdateMpgWithSharedKeyTokenRequestNetworkParams(
                        tripId = tripId,
                        itemId = itemId,
                        bodyParams = UpdateMpgWithSharedKeyTokenRequestBodyParams(
                                acceptedSharedKeyTermsAndConditions = acceptedSharedKeyTermsAndConditions,
                                sharedKeyToken = sharedKeyToken,
                                recipientNickName = recipientNickName,
                                sharedKeyTokenExpiryTime = sharedKeyTokenExpiryTime
                        )
                )
        )
        return fetchRequest(request)
    }
}

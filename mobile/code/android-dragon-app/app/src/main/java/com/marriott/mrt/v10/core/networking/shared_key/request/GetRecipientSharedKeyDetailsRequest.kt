package com.marriott.mrt.v10.core.networking.shared_key.request

import android.content.Context
import com.marriott.mrt.core.network.request.NetworkParams
import com.marriott.mrt.core.network.services.trips.response.item_stay.DigitalKeyStatus
import com.marriott.mrt.core.network.services.trips.response.item_stay.DigitalKeyStatus.KEY_STATUS_DEVICE_UNKNOWN
import com.marriott.mrt.core.network.v3.DSAPV3NetworkRequest
import com.marriott.mrt.v10.core.networking.shared_key.SharedKeyLegacyService
import com.marriott.mrt.v10.core.networking.shared_key.response.GetRecipientSharedKeyDetailsResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import java.io.IOException

/**
 * Request details of individual shared key during recipient flow.
 */
@Deprecated("Use sharedDigitalKeyTokens inside SharedKeyService to fetch recipient shared keys with DTT")
class GetRecipientSharedKeyDetailsRequest constructor(
        params: RecipientSharedKeyDetailsNetworkParams
) : DSAPV3NetworkRequest(null, null, false, false, 0L, 0L, params),
        Callback<GetRecipientSharedKeyDetailsResponse> {

    override fun makeNetworkRequest(restAdapter: Retrofit, context: Context) {
        super.makeNetworkRequest(restAdapter, context)
        val networkParams = networkParams as RecipientSharedKeyDetailsNetworkParams
        val call = restAdapter.create(SharedKeyLegacyService::class.java)
                .getRecipientSharedKeyDetails(
                        deviceId = networkParams.deviceId,
                        rewardsNumber = networkParams.rewardsNumber,
                        sharedKeyToken = networkParams.sharedKeyToken,
                        tripId = networkParams.tripId,
                        itemId = networkParams.itemId
                )

        if (isAsync) {
            call.enqueue(this)
        } else {
            try {
                val response = call.execute() as Response<GetRecipientSharedKeyDetailsResponse>
                onResponse(call, response)
            } catch (e: IOException) {
                onFailure(call, e)
            }
        }
    }

    override fun getNetworkResponseClass() = GetRecipientSharedKeyDetailsResponse::class.java

    override fun onResponse(
            call: Call<GetRecipientSharedKeyDetailsResponse>,
            response: Response<GetRecipientSharedKeyDetailsResponse>
    ) {
        super.onResponse(response)
    }

    override fun onFailure(call: Call<GetRecipientSharedKeyDetailsResponse>, t: Throwable) {
        super.onFailure(
                GetRecipientSharedKeyDetailsResponse(
                        photoIdCheckRequired = false,
                        digitalKeyStatus = DigitalKeyStatus(KEY_STATUS_DEVICE_UNKNOWN),
                        roomInformationList = emptyList(),
                        sharedKeyRegistrationStatus = DigitalKeyStatus(KEY_STATUS_DEVICE_UNKNOWN),
                        sharedKeyStatus = "",
                        nonRoomAccessInfo = emptyList()
                )
        )
    }
}

/**
 * Network params sent when fetching recipient shared key details.
 *
 * @param deviceId the recipient's device id.
 * @param rewardsNumber the rewards number of the user
 * @param sharedKeyToken the shared key token.
 * @param tripId the trip's confirmation number.
 * @param itemId the trip's item ID.
 */
@Deprecated("Use sharedDigitalKeyTokens inside SharedKeyService to fetch recipient shared keys with DTT")
data class RecipientSharedKeyDetailsNetworkParams(
        val deviceId: String,
        val rewardsNumber: String,
        val sharedKeyToken: String,
        val tripId: String,
        val itemId: String
) : NetworkParams()

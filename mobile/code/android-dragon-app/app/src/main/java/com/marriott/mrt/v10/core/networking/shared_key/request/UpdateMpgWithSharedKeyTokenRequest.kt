package com.marriott.mrt.v10.core.networking.shared_key.request

import android.content.Context
import com.marriott.mrt.core.network.request.DSAPNetworkRequest
import com.marriott.mrt.core.network.request.NetworkParams
import com.marriott.mrt.v10.core.networking.shared_key.SharedKeyLegacyService
import com.marriott.mrt.v10.core.networking.shared_key.response.UpdateMpgWithSharedKeyTokenResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import java.io.IOException

/**
 * Request to update Mpg wit the created shared key token
 */
@Deprecated(
    "Use confirmDigitalKeyInvitationSent inside SharedKeyService to confirm the shared key token was sent with DTT"
)
class UpdateMpgWithSharedKeyTokenRequest constructor(
        params: UpdateMpgWithSharedKeyTokenRequestNetworkParams
) : DSAPNetworkRequest(null, null, false, false, 0L, 0L, params),
        Callback<UpdateMpgWithSharedKeyTokenResponse> {

    override fun makeNetworkRequest(restAdapter: Retrofit, context: Context) {
        super.makeNetworkRequest(restAdapter, context)
        val networkParams = networkParams as UpdateMpgWithSharedKeyTokenRequestNetworkParams
        val call = restAdapter.create(SharedKeyLegacyService::class.java)
                .updateMpgWithSharedKeyToken(
                        tripId = networkParams.tripId,
                        itemId = networkParams.itemId,
                        bodyParams = networkParams.bodyParams
                )

        if (isAsync) {
            call.enqueue(this)
        } else {
            try {
                val response = call.execute() as Response<UpdateMpgWithSharedKeyTokenResponse>
                onResponse(call, response)
            } catch (e: IOException) {
                onFailure(call, e)
            }
        }
    }

    override fun getNetworkResponseClass() = UpdateMpgWithSharedKeyTokenResponse::class.java

    override fun onResponse(
            call: Call<UpdateMpgWithSharedKeyTokenResponse>,
            response: Response<UpdateMpgWithSharedKeyTokenResponse>
    ) {
        super.onResponse(response)
    }

    override fun onFailure(call: Call<UpdateMpgWithSharedKeyTokenResponse>, t: Throwable) {
        super.onFailure(UpdateMpgWithSharedKeyTokenResponse("", false, emptyList(), emptyList()))
    }
}

@Deprecated(
    "Use confirmDigitalKeyInvitationSent inside SharedKeyService to confirm the shared key token was sent with DTT"
)
data class UpdateMpgWithSharedKeyTokenRequestNetworkParams(
        val tripId: String,
        val itemId: String,
        val bodyParams: UpdateMpgWithSharedKeyTokenRequestBodyParams
) : NetworkParams()

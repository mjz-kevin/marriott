package com.marriott.mrt.v10.core.networking.shared_key.request

import android.content.Context
import com.marriott.mrt.core.network.request.NetworkParams
import com.marriott.mrt.core.network.v3.DSAPV3NetworkRequest
import com.marriott.mrt.v10.core.networking.shared_key.SharedKeyLegacyService
import com.marriott.mrt.v10.core.networking.shared_key.response.RecipientSharedKeyTokenResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import java.io.IOException

/**
 * Request to validate a shared mobile key token during recipient flow.
 */
@Deprecated("Use digitalKeyShareToken inside SharedKeyService to validate a shared key token with DTT")
class GetValidateSharedKeyTokenRequest constructor(
        params: ValidateSharedKeyTokenRequestNetworkParams
) : DSAPV3NetworkRequest(null, null, false, false, 0L, 0L, params),
        Callback<RecipientSharedKeyTokenResponse> {

    override fun makeNetworkRequest(restAdapter: Retrofit, context: Context) {
        super.makeNetworkRequest(restAdapter, context)
        val networkParams = networkParams as ValidateSharedKeyTokenRequestNetworkParams
        val call = restAdapter.create(SharedKeyLegacyService::class.java)
                .validateSharedKeyToken(
                        deviceId = networkParams.deviceId,
                        sharedKeyToken = networkParams.sharedKeyToken
                )

        if (isAsync) {
            call.enqueue(this)
        } else {
            try {
                val response = call.execute() as Response<RecipientSharedKeyTokenResponse>
                onResponse(call, response)
            } catch (e: IOException) {
                onFailure(call, e)
            }
        }
    }

    override fun getNetworkResponseClass() = RecipientSharedKeyTokenResponse::class.java

    override fun onResponse(
            call: Call<RecipientSharedKeyTokenResponse>,
            response: Response<RecipientSharedKeyTokenResponse>
    ) {
        super.onResponse(response)
    }

    override fun onFailure(call: Call<RecipientSharedKeyTokenResponse>, t: Throwable) {
        super.onFailure(RecipientSharedKeyTokenResponse("", "", "", "", "", ""))
    }
}

/**
 * Network params sent in header of validate request.
 *
 * @param deviceId the recipient device id.
 * @param sharedKeyToken the shared key token.
 */
@Deprecated("Use digitalKeyShareToken inside SharedKeyService to validate a shared key token with DTT")
data class ValidateSharedKeyTokenRequestNetworkParams(
        val deviceId: String,
        val sharedKeyToken: String
) : NetworkParams()

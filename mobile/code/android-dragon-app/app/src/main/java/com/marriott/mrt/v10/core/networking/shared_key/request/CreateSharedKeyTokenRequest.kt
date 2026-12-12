package com.marriott.mrt.v10.core.networking.shared_key.request

import android.content.Context
import com.marriott.mrt.core.network.request.NetworkParams
import com.marriott.mrt.core.network.v3.DSAPV3NetworkRequest
import com.marriott.mrt.v10.core.networking.shared_key.SharedKeyLegacyService
import com.marriott.mrt.v10.core.networking.shared_key.response.CreateSharedKeyTokenResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import java.io.IOException

/**
 * Request to create a shared token.
 */
@Deprecated("Use createDigitalKeyShareToken inside SharedKeyService to create a shared key token with DTT")
class CreateSharedKeyTokenRequest constructor(
        params: CreateSharedKeyTokenRequestNetworkParams
) : DSAPV3NetworkRequest(null, null, false, false, 0L, 0L, params),
        Callback<CreateSharedKeyTokenResponse> {

    override fun makeNetworkRequest(restAdapter: Retrofit, context: Context) {
        super.makeNetworkRequest(restAdapter, context)
        val networkParams = networkParams as CreateSharedKeyTokenRequestNetworkParams
        val call = restAdapter.create(SharedKeyLegacyService::class.java)
                .createMobileKeyShareToken(
                        bodyParams = networkParams.bodyParams
                )

        if (isAsync) {
            call.enqueue(this)
        } else {
            try {
                val response = call.execute() as Response<CreateSharedKeyTokenResponse>
                onResponse(call, response)
            } catch (e: IOException) {
                onFailure(call, e)
            }
        }
    }

    override fun getNetworkResponseClass() = CreateSharedKeyTokenResponse::class.java

    override fun onResponse(
            call: Call<CreateSharedKeyTokenResponse>,
            response: Response<CreateSharedKeyTokenResponse>
    ) {
        super.onResponse(response)
    }

    override fun onFailure(call: Call<CreateSharedKeyTokenResponse>, t: Throwable) {
        super.onFailure(CreateSharedKeyTokenResponse("", ""))
    }
}

@Deprecated("Use createDigitalKeyShareToken inside SharedKeyService to create a shared key token with DTT")
data class CreateSharedKeyTokenRequestNetworkParams(
        val bodyParams: CreateSharedKeyTokenRequestBodyParams
) : NetworkParams()

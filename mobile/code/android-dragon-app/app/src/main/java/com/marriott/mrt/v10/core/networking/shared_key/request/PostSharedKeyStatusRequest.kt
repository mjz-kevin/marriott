package com.marriott.mrt.v10.core.networking.shared_key.request

import android.content.Context
import com.marriott.mrt.core.network.request.DSAPNetworkRequest
import com.marriott.mrt.core.network.request.NetworkParams
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.v10.core.networking.shared_key.SharedKeyLegacyService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import java.io.IOException

/**
 * Request to update the status of a shared key.
 */
@Deprecated(
        "Use updateSharedKeyStatus inside SharedKeyService to update the shared key status with DTT"
)
class PostSharedKeyStatusRequest constructor(
        params: SharedKeyRequestNetworkParams
) : DSAPNetworkRequest(null, null, false, false, 0L, 0L, params),
        Callback<NetworkResponse> {

    override fun makeNetworkRequest(restAdapter: Retrofit, context: Context) {
        super.makeNetworkRequest(restAdapter, context)
        val networkParams = networkParams as SharedKeyRequestNetworkParams
        val call = restAdapter.create(SharedKeyLegacyService::class.java)
                .postSharedKeyStatus(
                        tripId = networkParams.tripId,
                        itemId = networkParams.itemId,
                        bodyParams = networkParams.bodyParams
                )

        if (isAsync) {
            call.enqueue(this)
        } else {
            try {
                val response = call.execute() as Response<NetworkResponse>
                onResponse(call, response)
            } catch (e: IOException) {
                onFailure(call, e)
            }
        }
    }

    override fun getNetworkResponseClass() = NetworkResponse::class.java

    override fun onResponse(
            call: Call<NetworkResponse>,
            response: Response<NetworkResponse>
    ) {
        super.onResponse(response)
    }

    override fun onFailure(call: Call<NetworkResponse>, t: Throwable) {
        super.onFailure(NetworkResponse())
    }
}

@Deprecated(
        "Use updateSharedKeyStatus inside SharedKeyService to update the shared key status with DTT"
)
data class SharedKeyRequestNetworkParams(
        val tripId: String,
        val itemId: String,
        val bodyParams: SharedKeyRequestBodyParams
) : NetworkParams()

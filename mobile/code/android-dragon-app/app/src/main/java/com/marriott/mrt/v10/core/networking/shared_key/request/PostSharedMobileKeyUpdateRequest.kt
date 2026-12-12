package com.marriott.mrt.v10.core.networking.shared_key.request

import android.content.Context
import com.marriott.mrt.core.network.request.NetworkParams
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.core.network.v3.DSAPV3NetworkRequest
import com.marriott.mrt.v10.core.networking.shared_key.SharedKeyLegacyService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import java.io.IOException

@Deprecated("Use updateDigitalKeyStatus inside SharedKeyService to accept a shared key invitation with DTT")
class PostSharedMobileKeyUpdateRequest constructor(
        params: UpdateSharedMobileKeyNetworkParams
) : DSAPV3NetworkRequest(null, null, false, false, 0L, 0L, params),
        Callback<Void> {

    override fun makeNetworkRequest(restAdapter: Retrofit, context: Context?) {
        super.makeNetworkRequest(restAdapter, context)
        val networkParams = networkParams as UpdateSharedMobileKeyNetworkParams
        val call = restAdapter.create(SharedKeyLegacyService::class.java)
                .postUpdateSharedKey(
                        tripId = networkParams.tripId,
                        itemId = networkParams.itemId,
                        bodyParams = networkParams.bodyParams
                )
        if (isAsync) {
            call.enqueue(this)
        } else {
            try {
                val response = call.execute() as Response<Void>
                onResponse(call, response)
            } catch (e: IOException) {
                onFailure(call, e)
            }
        }
    }

    override fun getNetworkResponseClass() = NetworkResponse::class.java

    override fun onResponse(call: Call<Void>, response: Response<Void>) {
        super.onResponse(response)
    }

    override fun onFailure(call: Call<Void>, t: Throwable) {
        super.onFailure(NetworkResponse())
    }
}

@Deprecated("Use updateDigitalKeyStatus inside SharedKeyService to accept a shared key invitation with DTT")
data class UpdateSharedMobileKeyNetworkParams(
        val tripId: String,
        val itemId: String,
        val bodyParams: SharedMobileKeyUpdateBodyParam
) : NetworkParams()

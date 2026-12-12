package com.marriott.mrt.core.network.services.rate_types.request

import android.content.Context
import com.marriott.mrt.core.network.request.DSAPNetworkRequest
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.core.network.services.rate_types.RatesService
import com.marriott.mrt.core.network.services.rate_types.response.DefaultRateTypesResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import java.io.IOException

/**
 * Request to get the default rate types for a trip - used on the rate code options screen.
 */
class DefaultRateTypesRequest :
    DSAPNetworkRequest(
        null,
        null,
        false,
        false,
        0L,
        0L,
        null
),
    Callback<DefaultRateTypesResponse> {

    override fun makeNetworkRequest(restAdapter: Retrofit, context: Context) {
        super.makeNetworkRequest(restAdapter, context)
        val call = restAdapter.create(RatesService::class.java).defaultRateTypes

        if (isAsync) {
            call.enqueue(this)
        } else {
            try {
                val response = call.execute() as Response<DefaultRateTypesResponse>
                onResponse(call, response)
            } catch (e: IOException) {
                onFailure(call, e)
            }
        }
    }

    override fun getNetworkResponseClass() = DefaultRateTypesResponse::class.java

    override fun onResponse(call: Call<DefaultRateTypesResponse>, response: Response<DefaultRateTypesResponse>) {
        super.onResponse(response)
    }

    override fun onFailure(call: Call<DefaultRateTypesResponse>, t: Throwable) {
        super.onFailure(NetworkResponse())
    }
}

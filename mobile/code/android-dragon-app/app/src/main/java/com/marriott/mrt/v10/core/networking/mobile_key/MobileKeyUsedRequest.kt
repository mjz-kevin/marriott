package com.marriott.mrt.v10.core.networking.mobile_key

import android.content.Context
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder
import com.marriott.mrt.core.network.request.DSAPNetworkRequest
import com.marriott.mrt.core.network.request.NetworkParams
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.core.network.services.trips.TripsService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import java.io.IOException

@Deprecated("Use ReportMobileKeyUsedBuilder to report digital key used with DTT")
class MobileKeyUsedRequest private constructor(
        sender: String?,
        priority: Priority?,
        isAsync: Boolean?,
        cacheResponse: Boolean?,
        cacheExpiration: Long = 0L,
        cacheUpdateExpiration: Long = 0L,
        mobileKeyUsedRequestNetworkParams: MobileKeyUsedRequestNetworkParams
) : DSAPNetworkRequest(
        sender,
        priority,
        isAsync,
        cacheResponse,
        cacheExpiration,
        cacheUpdateExpiration,
        mobileKeyUsedRequestNetworkParams
),
        Callback<Void> {

    override fun makeNetworkRequest(restAdapter: Retrofit, context: Context) {
        super.makeNetworkRequest(restAdapter, context)
        val request = (networkParams as MobileKeyUsedRequestNetworkParams)
        val call = restAdapter.create(TripsService::class.java)
                .postKeyUsedSuccess(
                        request.tripId,
                        request.itemId,
                        request.bodyRequest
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

    override fun getNetworkResponseClass(): Class<*> {
        return NetworkResponse::class.java
    }

    override fun onResponse(call: Call<Void>, response: Response<Void>) {
        super.onResponse(response)
    }

    override fun onFailure(call: Call<Void>, t: Throwable) {
        super.onFailure(NetworkResponse())
    }

    class Builder : BaseNetworkRequestBuilder<Builder>() {
        private val keyUsedRequestNetworkParams = MobileKeyUsedRequestNetworkParams()

        override fun getThis(): Builder {
            return this
        }

        override fun build(): MobileKeyUsedRequest {
            return MobileKeyUsedRequest(
                    senderTag,
                    priority,
                    isAsync,
                    cacheResponse,
                    cacheExpiration,
                    updateCacheExpiration,
                    keyUsedRequestNetworkParams
            )
        }

        fun setTripId(tripId: String): Builder {
            keyUsedRequestNetworkParams.tripId = tripId
            return this
        }

        fun setItemId(itemId: String): Builder {
            keyUsedRequestNetworkParams.itemId = itemId
            return this
        }

        fun setKeyUsed(keyUsed: Boolean): Builder {
            keyUsedRequestNetworkParams.bodyRequest.keyUsedSuccess = keyUsed
            return this
        }

        fun setKeyUsedTime(keyUsedTimestamp: String): Builder {
            keyUsedRequestNetworkParams.bodyRequest.keyUsedTimestamp = keyUsedTimestamp
            return this
        }
    }

    @Deprecated("Use ReportMobileKeyUsedBuilder to report digital key used with DTT")
    private class MobileKeyUsedRequestNetworkParams : NetworkParams() {
        var tripId: String = ""
        var itemId: String = ""
        val bodyRequest = MobileKeyUsedRequestBody(keyUsedTimestamp = "")
    }
}

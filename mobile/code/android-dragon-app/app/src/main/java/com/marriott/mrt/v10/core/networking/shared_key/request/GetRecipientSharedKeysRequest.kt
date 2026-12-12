package com.marriott.mrt.v10.core.networking.shared_key.request

import android.content.Context
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder
import com.marriott.mrt.core.network.request.NetworkParams
import com.marriott.mrt.core.network.v3.DSAPV3NetworkRequest
import com.marriott.mrt.v10.core.networking.shared_key.SharedKeyLegacyService
import com.marriott.mrt.v10.core.networking.shared_key.response.GetRecipientSharedKeysResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import java.io.IOException

/**
 * Request shared keys for recipient
 */
@Deprecated("Use sharedDigitalKeyTokens inside SharedKeyService to fetch recipient shared keys with DTT")
class GetRecipientSharedKeysRequest private constructor(
        sender: String?,
        priority: Priority?,
        isAsync: Boolean?,
        cacheResponse: Boolean?,
        cacheExpiration: Long = 0L,
        cacheUpdateExpiration: Long = 0L,
        params: RecipientSharedKeysNetworkParams
) : DSAPV3NetworkRequest(sender, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration, params),
        Callback<GetRecipientSharedKeysResponse> {

    override fun makeNetworkRequest(restAdapter: Retrofit, context: Context) {
        super.makeNetworkRequest(restAdapter, context)
        val networkParams = networkParams as RecipientSharedKeysNetworkParams
        val call = restAdapter.create(SharedKeyLegacyService::class.java)
                .getRecipientSharedKeys(
                        deviceId = networkParams.deviceId
                )

        if (isAsync) {
            call.enqueue(this)
        } else {
            try {
                val response = call.execute() as Response<GetRecipientSharedKeysResponse>
                onResponse(call, response)
            } catch (e: IOException) {
                onFailure(call, e)
            }
        }
    }

    override fun getNetworkResponseClass() = GetRecipientSharedKeysResponse::class.java

    override fun onResponse(
            call: Call<GetRecipientSharedKeysResponse>,
            response: Response<GetRecipientSharedKeysResponse>
    ) {
        super.onResponse(response)
    }

    override fun onFailure(call: Call<GetRecipientSharedKeysResponse>, t: Throwable) {
        super.onFailure(
                GetRecipientSharedKeysResponse(
                        keys = emptyList(),
                        count = 0
                )
        )
    }

    class Builder : BaseNetworkRequestBuilder<Builder>() {
        private val keyUsedRequestNetworkParams = RecipientSharedKeysNetworkParams()

        override fun getThis(): Builder {
            return this
        }

        override fun build(): GetRecipientSharedKeysRequest {
            return GetRecipientSharedKeysRequest(
                    senderTag,
                    priority,
                    isAsync,
                    cacheResponse,
                    cacheExpiration,
                    updateCacheExpiration,
                    keyUsedRequestNetworkParams
            )
        }

        fun setDeviceId(deviceId: String): Builder {
            keyUsedRequestNetworkParams.deviceId = deviceId
            return this
        }
    }

    /**
     * Network params sent when fetching recipient shared keys.
     *
     * @param deviceId the recipient's device id.
     */
    private data class RecipientSharedKeysNetworkParams(
            var deviceId: String = ""
    ) : NetworkParams()
}

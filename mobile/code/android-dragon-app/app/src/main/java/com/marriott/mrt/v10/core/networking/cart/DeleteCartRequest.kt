package com.marriott.mrt.v10.core.networking.cart

import android.content.Context
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder
import com.marriott.mrt.core.network.request.DSAPNetworkRequest
import com.marriott.mrt.core.network.request.NetworkParams
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.core.network.services.carts.CartsService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import java.io.IOException

/**
 * request to delete the cart for a specific cart id.
 * An empty response is expected and returned.
 */
class DeleteCartRequest private constructor(
        sender: String?,
        priority: Priority?,
        isAsync: Boolean?,
        cacheResponse: Boolean?,
        cacheExpiration: Long = 0L,
        cacheUpdateExpiration: Long = 0L,
        params:
        DeleteCartRequestParams
) :
        DSAPNetworkRequest(
                sender,
                priority,
                isAsync,
                cacheResponse,
                cacheExpiration,
                cacheUpdateExpiration,
                params
        ),
        Callback<NetworkResponse> {

    private class DeleteCartRequestParams : NetworkParams() {
        var cartId: String = ""
    }

    class Builder : BaseNetworkRequestBuilder<Builder>() {

        private val deleteCartRequestParams = DeleteCartRequestParams()

        override fun getThis(): Builder {
            return this
        }

        override fun build(): DeleteCartRequest {
            return DeleteCartRequest(
                    senderTag,
                    priority,
                    isAsync,
                    cacheResponse,
                    cacheExpiration,
                    updateCacheExpiration,
                    deleteCartRequestParams
            )
        }

        fun setCartId(cartId: String): Builder {
            deleteCartRequestParams.cartId = cartId
            return this
        }
    }

    override fun makeNetworkRequest(restAdapter: Retrofit, context: Context) {
        super.makeNetworkRequest(restAdapter, context)

        val call = restAdapter.create(CartsService::class.java)
                .deleteCart((networkParams as DeleteCartRequestParams).cartId)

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

    override fun getNetworkResponseClass(): Class<*> {
        return NetworkResponse::class.java
    }

    override fun onResponse(call: Call<NetworkResponse>, response: Response<NetworkResponse>) {
        super.onResponse(response)
    }

    override fun onFailure(call: Call<NetworkResponse>, t: Throwable) {
        super.onFailure(NetworkResponse())
    }
}

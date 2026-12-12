package com.marriott.mrt.network.monitoring.sdk_adapters

import android.content.Context
import com.adobe.marketing.mobile.services.NetworkCallback
import com.adobe.marketing.mobile.services.NetworkRequest
import com.adobe.marketing.mobile.services.Networking
import com.marriott.mrt.network.monitoring.api.NetworkMonitoringInfoCollector
import io.branch.referral.network.BranchRemoteInterface
import okhttp3.OkHttpClient
import org.json.JSONObject

/**
 * This file contain stub classes for Gold build. Most of the class are empty. They dont do anything
 * except compiling the application.
 */

class AdobeCallsInterceptor(
        context: Context,
        collector: NetworkMonitoringInfoCollector,
) {

    fun intercept(
            networkRequest: NetworkRequest?,
            networking: Networking,
            callback: NetworkCallback?,
    ) {
        networking.connectAsync(networkRequest, callback)
    }
}

class AdobeNetworkInterceptor(okHttpClient: OkHttpClient) {

    fun executeRequest(networkRequest: NetworkRequest, networkCallback: NetworkCallback?) {
        // No-op
    }

}

class BranchNetworkInterceptor(
        okHttpClient: OkHttpClient,
) : BranchRemoteInterface() {

    override fun doRestfulGet(url: String?): BranchResponse {
        throw NotImplementedError("Method not implemented")
    }

    override fun doRestfulPost(url: String?, payload: JSONObject?): BranchResponse {
        throw NotImplementedError("Method not implemented")
    }
}

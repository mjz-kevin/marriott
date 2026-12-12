package com.marriott.mrt.network.monitoring.sdk_adapters

import io.branch.referral.network.BranchRemoteInterface
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

/**
 * This call is a wrapper around the original implementation of [BranchRemoteInterface]. We need
 * this wrapper class to intercept the Branch SDK calls and display the request and response
 * in On-device network monitoring tool.
 * This wrapper  calls the Branch APIs through [okHttpClient] for test builds. In production and
 * if the Network Monitoring is disabled, we just call the original network implementation of Branch SDK.
 */
class BranchNetworkInterceptor(
        private val okHttpClient: OkHttpClient
) : BranchRemoteInterface() {

    companion object {
        const val TAG = "BranchNetworkInterceptor"
        private const val HTTP_HEADER_CONTENT_TYPE = "Content-Type"
        private const val HTTP_HEADER_CONTENT_TYPE_VALUE = "application/json; charset=utf-8"
        private const val HTTP_POST = "POST"
        private const val HTTP_GET = "GET"

    }

    override fun doRestfulGet(url: String?): BranchResponse {
        // make a branch call through OkHttp to intercept network calls
        val response = okHttpClient.newCall(
                Request.Builder().url(url!!)
                        .header(HTTP_HEADER_CONTENT_TYPE, HTTP_HEADER_CONTENT_TYPE_VALUE)
                        .method(HTTP_GET, null)
                        .build()
        ).execute()
        return BranchResponse(response.body?.string(), response.code)
    }

    override fun doRestfulPost(url: String?, payload: JSONObject?): BranchResponse {
        // make a branch call through OkHttp to intercept network calls
        val response = okHttpClient.newCall(
                Request.Builder().url(url!!).method(HTTP_POST, payload.toString().toRequestBody())
                        .header(HTTP_HEADER_CONTENT_TYPE, HTTP_HEADER_CONTENT_TYPE_VALUE)
                        .build()
        ).execute()
        return BranchResponse(response.body?.string(), response.code)
    }
}

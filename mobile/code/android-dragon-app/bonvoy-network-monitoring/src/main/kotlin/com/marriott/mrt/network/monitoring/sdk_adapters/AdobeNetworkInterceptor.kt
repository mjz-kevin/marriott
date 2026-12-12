package com.marriott.mrt.network.monitoring.sdk_adapters

import com.adobe.marketing.mobile.services.HttpConnecting
import com.adobe.marketing.mobile.services.NetworkCallback
import com.adobe.marketing.mobile.services.NetworkRequest
import com.adobe.marketing.mobile.services.ServiceProvider
import okhttp3.Headers
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.ByteArrayInputStream
import java.io.InputStream

/**
 * This class is used by On-Device Monitoring tool if it enabled. We dont use it otherwise.
 *
 * This class implements a custom network interface for all Adobe calls to be called by [okHttpClient].
 * OKHttpClient allows us better intercept the calls and display in on-device monitoring tool.
 *
 * This class is only available in test builds and active only when on-device monitoring is enabled.
 * This class doesn't ship with gold build.
 *
 */
class AdobeNetworkInterceptor(private val okHttpClient: OkHttpClient) {

    private companion object {
        const val ACCEPT_LANGUAGE = "Accept-Language"
        const val USER_AGENT = "User-Agent"
    }

    /**
     * Method to execute the given network request : [networkRequest]. Response is sent to the callback : [networkCallback]
     */
    fun executeRequest(networkRequest: NetworkRequest, networkCallback: NetworkCallback?) {
        executeNetworkRequest(networkRequest, networkCallback)
    }

    //Execute the network request and send the response to the callback
    private fun executeNetworkRequest(
            networkRequest: NetworkRequest?,
            networkCallback: NetworkCallback?,
    ) {
        //Build ok http request
        val response = networkRequest?.let { request ->
            val headers = Headers.Builder().apply {
                request.headers.forEach {
                    add(it.key, it.value)
                }
                //Set required headers for Adobe calls
                ServiceProvider.getInstance()?.deviceInfoService?.let {
                    add(ACCEPT_LANGUAGE, it.localeString)
                    add(USER_AGENT, it.defaultUserAgent)
                }
            }.build()
            val newRequest = Request.Builder()
                    .url(request.url)
                    .method(request.method.name, request.body?.toRequestBody())
                    .headers(headers).build()
            okHttpClient.newCall(newRequest).execute()
        }
        networkCallback?.call(wrapResponse(response))
    }

    private fun wrapResponse(
            response: Response?,
    ) = object : HttpConnecting {
        override fun getInputStream(): InputStream {
            return ByteArrayInputStream(response?.body?.bytes())
        }

        override fun getErrorStream(): InputStream {
            return ByteArrayInputStream(response?.body?.bytes())
        }

        override fun getResponseCode(): Int {
            return response?.code ?: -1
        }

        override fun getResponseMessage(): String {
            return response?.message ?: ""
        }

        override fun getResponsePropertyValue(p0: String?): String {
            return response?.headers?.get(p0!!) ?: ""
        }

        override fun close() {
            //Nothing to do here
        }

    }
}

package com.marriott.mrt.bonvoy_api.network

import com.marriott.mrt.bonvoy_api.gql.GQLAppInterface
import okhttp3.Authenticator
import okhttp3.CertificatePinner
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Converter
import javax.net.ssl.SSLContext
import javax.net.ssl.X509TrustManager

/**
 * Base Endpoint class to be used by both the GQLEndpoint and the RetrofitEndpoint classes
 */
open class Endpoint(
        private val endpointConfigAction: EndpointConfig.() -> Unit
) {
    internal val endpointConfig = EndpointConfig().apply { endpointConfigAction() }

    internal suspend fun prepareOkhttpClient(): OkHttpClient {
        return endpointConfig.okHttpClient!!.newBuilder()
                .apply {
                    //Authenticator
                    endpointConfig.authenticator?.let { authenticator(it) }

                    //cert pinner and SSL Context
                    endpointConfig.certPinProvider?.invoke()?.let { certPinner ->
                        certificatePinner(certPinner)
                        endpointConfig.trustManager?.let {
                            sslSocketFactory(SSLContext.getDefault().socketFactory, it)
                        }
                    }

                    endpointConfig.networkInterceptors.forEach {
                        addNetworkInterceptor(it)
                    }

                    //Interceptors
                    endpointConfig.interceptors.forEach {
                        addInterceptor(it)
                    }
                }.build()
    }
}

/**
 * Class that holds onto the config of the GQL ore Netwrok Endpoint for use to construct the endpoint and
 * make REST calls.
 */
class EndpointConfig internal constructor() {

    //required
    var endpoint: String? = null
    var okHttpClient: OkHttpClient? = null

    //required for GQL
    var appCallback: GQLAppInterface? = null

    //required for Retrofit
    var converterFactory: Converter.Factory? = null

    //optional
    val networkInterceptors = mutableListOf<Interceptor>()
    val interceptors = mutableListOf<Interceptor>()
    var authenticator: Authenticator? = null
    var trustManager: X509TrustManager? = null
    var certPinProvider: (suspend () -> CertificatePinner?)? = null

    fun addInterceptor(interceptor: Interceptor) {
        interceptors.add(interceptor)
    }

    fun addNetworkInterceptor(interceptor: Interceptor) {
        networkInterceptors.add(interceptor)
    }
}

package com.marriott.mrt.bonvoy_api.network

import retrofit2.Retrofit

/**
 * An abstraction for our RESTful Network interactions through Retrofit
 *
 * Takes in an EndpointConfigAction block that lets you set the endpoint, okhttpClient, base url, interceptors, and more.
 *
 * @property endPoint(Required) - the url endpoint for the service we are calling.
 * @property okHttpClient(Required) - the OkHttpClient that is to be used for network calls
 * @property interceptors - a list of interceptors to be applied to this endpoint only
 * @property authenticator - an Authenticator to be used for this okhttp client
 * @property certPinner - a cert pinner to be applied to the client only if it is provided.
 */
class RetrofitEndpoint(
        endpointConfigAction: EndpointConfig.() -> Unit
) : Endpoint(endpointConfigAction) {
    private var _retrofitAdapter: Retrofit? = null

    /**
     * Responsible for taking the endpointConfig function and building our RetrofitAdapter
     * and client to work with it appropriately.
     */
    suspend fun retrofitAdapter(): Retrofit {
        if (_retrofitAdapter == null) {
            _retrofitAdapter = Retrofit.Builder().apply {
                baseUrl(endpointConfig.endpoint!!)
                addConverterFactory(endpointConfig.converterFactory!!)
                client(prepareOkhttpClient())
            }.build()
        }

        return _retrofitAdapter!!//guaranteed non-null here.
    }

    /**
     * Builds the retrofit service to be used to make Retrofit Calls
     */
    suspend inline fun <reified T : Any> service(): T {
        return retrofitAdapter().create(T::class.java)
    }

    /**
     * Creates a new RetrofitEndpoint based on this endpoint's configuration,
     * allowing additional configuration to be applied.
     *
     * This is useful for creating variants of an endpoint with additional interceptors
     * or modified configuration while inheriting the base configuration.
     *
     * @param additionalConfigAction additional configuration to apply on top of the base config
     * @return a new RetrofitEndpoint with the combined configuration
     */
    fun copyWith(additionalConfigAction: EndpointConfig.() -> Unit): RetrofitEndpoint = RetrofitEndpoint {
        // Copy base configuration
        this.endpoint = endpointConfig.endpoint
        this.okHttpClient = endpointConfig.okHttpClient
        this.converterFactory = endpointConfig.converterFactory
        this.appCallback = endpointConfig.appCallback
        this.authenticator = endpointConfig.authenticator
        this.trustManager = endpointConfig.trustManager
        this.certPinProvider = endpointConfig.certPinProvider

        // Copy interceptors
        endpointConfig.networkInterceptors.forEach { addNetworkInterceptor(it) }
        endpointConfig.interceptors.forEach { addInterceptor(it) }

        // Apply additional configuration
        additionalConfigAction()
    }
}

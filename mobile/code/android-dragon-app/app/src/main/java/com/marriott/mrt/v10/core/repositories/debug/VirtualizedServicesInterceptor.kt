package com.marriott.mrt.v10.core.repositories.debug

import android.content.Context
import com.marriott.mrt.v10.features.common.debug.sub_features.virtualized.view_model.shouldVirtualize
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

/**
 * When the Debug Menu is disabled, this interceptor does nothing. When the
 * Debug Menu is enabled, the interceptor will check the debug repo to see if the
 * virtualized services are enabled. If they are, then the interceptor will attempt
 * to swap the url with the newly provided host and port.
 */
class VirtualizedServicesInterceptor @Inject constructor(
    private val debugRepository: DebugRepository,
    @ApplicationContext private val context: Context,
) : Interceptor {

    private val tag by lazy { VirtualizedServicesInterceptor::class.java.simpleName }
    private val enabled by lazy { debugRepository.isDebugActivityEnabled() }

    companion object {
        private const val VIRTUAL_SERVICE_URL_PARAM = "/sv"
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        return if (enabled && debugRepository.isVirtualizedServicesEnabled()) {
            val originalRequest = chain.request()
            val urlString = originalRequest.url.toString()
            val url = if (urlString.contains("gatewaydsap")) {
                originalRequest.url.newBuilder()
                    .scheme("http")//runs on non-https
                    .host(debugRepository.getVirtualizedServiceURL().toString())
                    .port(debugRepository.getVirtualizedServicePort() ?: 9010)
                    .build()
            } else {
                originalRequest.url
            }

            val newRequest = originalRequest.newBuilder()
                .url(url)
                .build()

            chain.proceed(newRequest)
        } else if (enabled && debugRepository.isPartialVirtualizedServicesEnabled()) {
            val originalRequest = chain.request()
            val originalUrl = chain.request().url

            //Add sv to beginning if should virtualize
            val url = if (shouldVirtualize(debugRepository, originalRequest)) {
                val modifiedPath = "$VIRTUAL_SERVICE_URL_PARAM${originalUrl.encodedPath}"

                originalUrl.newBuilder().encodedPath(modifiedPath).build()
            } else {
                originalRequest.url
            }

            val newRequest = originalRequest.newBuilder()
                .url(url)
                .build()

            chain.proceed(newRequest)
        } else {
            //do nothing
            chain.proceed(chain.request())
        }
    }
}

package com.marriott.mrt.core.network.interceptors

import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.networking.v3.interceptors.DSAPBaseInterceptor
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import javax.inject.Inject

/**
 * Request interceptor that attaches global headers for all [com.marriott.mrt.core.network.request.DSAPNetworkRequest]
 * sent with NetworkService.
 *
 */
class SeamlessAuthPartnerRequestInterceptor @Inject constructor(
    private val authManager: AuthManager,
    debugRepository: DebugRepository
) : DSAPBaseInterceptor(debugRepository) {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original: Request = chain.request()
        val requestBuilder: Request.Builder = original.newBuilder().apply {
            addHeader(HeaderKeys.ACCEPT, InterceptorUtils.HeaderValues.ACCEPT_APPLICATION_JSON)
            addHeader(HeaderKeys.CONTENT_TYPE, InterceptorUtils.HeaderValues.ACCEPT_APPLICATION_JSON)
            addHeader(HeaderKeys.X_REQUEST_ID, InterceptorUtils.HeaderValues.getXRequestId())
            addHeader(
                HeaderKeys.AUTHORIZATION,
                InterceptorUtils.getAuthorization(
                    authManager,
                    authManager.getBasicToken(),
                    false
                )
            )
            appendDSAPClusterCodeToRequest(original, this)
        }
        return chain.proceed(requestBuilder.build())
    }
}

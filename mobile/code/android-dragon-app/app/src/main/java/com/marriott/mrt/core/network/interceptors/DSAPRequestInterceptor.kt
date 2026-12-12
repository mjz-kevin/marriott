package com.marriott.mrt.core.network.interceptors

import android.content.Context
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.v3.interceptors.DSAPBaseInterceptor
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import dagger.Lazy
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import javax.inject.Inject

/**
 * Request interceptor that attaches global headers for all [com.marriott.mrt.core.network.request.DSAPNetworkRequest]
 * sent with NetworkService.
 *
 */
class DSAPRequestInterceptor @Inject constructor(
        @param:ApplicationContext private val context: Context,
        private val authManager: AuthManager,
        private val lazyBookingRepository: Lazy<BookingRepository>,
        debugRepo: DebugRepository
) : DSAPBaseInterceptor(debugRepo) {

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val original: Request = chain.request()
        val requestBuilder: Request.Builder = original.newBuilder().apply {
            addHeader(HeaderKeys.ACCEPT, InterceptorUtils.HeaderValues.ACCEPT_APPLICATION_JSON)
            addHeader(HeaderKeys.CONTENT_TYPE, getContentTypeValue(original))
            addHeader(HeaderKeys.X_REQUEST_ID, InterceptorUtils.HeaderValues.getXRequestId())
            addHeader(HeaderKeys.X_DEVICE_ID, InterceptorUtils.HeaderValues.getXDeviceIdAndroid(context))
            addHeader(HeaderKeys.MESSAGE_ID, InterceptorUtils.HeaderValues.MESSAGE_ID_DEBUG)
            addHeader(HeaderKeys.ACCEPT_LANGUAGE, InterceptorUtils.getLanguageLocale())
            addHeader(HeaderKeys.USER_AGENT, InterceptorUtils.getAppUserAgent())
            addHeader(HeaderKeys.X_PRIVACY_IGNORE, true.toString())
            lazyBookingRepository.get().getCurrentBookingModel()?.propertyCode?.let { propertyCode ->
                addHeader(HeaderKeys.X_PROPERTY_CODE, propertyCode)
            }

            if (original.isHttps) {
                addHeader(
                        HeaderKeys.AUTHORIZATION,
                        InterceptorUtils.getAuthorization(
                                authManager,
                                if (isSonderRequest(original)) {
                                    null
                                } else {
                                    authManager.getBasicToken()
                                },
                                shouldUseBearerToken(original)
                        )
                )
            } else {
                CrashReporter.leaveBreadCrumb(
                    DSAPRequestInterceptor::class.java,
                    "intercept(Chain)",
                        "HTTP Request: " + original.url.toString()
                )
            }

            // If the debug options are enabled, and a DSAP cluster is set, append it to the request
            appendDSAPClusterCodeToRequest(original, this)
        }
        return chain.proceed(requestBuilder.build())
    }

    /**
     * Utility that takes in the request and responds with whether it should provide a bearer token or not.
     * @param originalRequest
     * @return boolean, true(default) if bearer token should be provided.
     */
    private fun shouldUseBearerToken(originalRequest: Request): Boolean {
        val url = originalRequest.url.toString()
        return !(
            url.contains("/cts/v1/lookups/") ||
                url.contains("/ecommerce") ||
                url.contains("/v2/oauth2/token") ||
                url.contains("/v3/properties/contactless-features/query") ||
                url.contains("v2/rate-types") ||
                isHvmbRequest(originalRequest)
        )
    }

    private fun getContentTypeValue(request: Request): String {
        return if (isHvmbRequest(request)) {
            InterceptorUtils.HeaderValues.ACCEPT_APPLICATION_FORM_URL_ENCODED
        } else {
            InterceptorUtils.HeaderValues.ACCEPT_APPLICATION_JSON
        }
    }

    private fun isHvmbRequest(request: Request): Boolean {
        val url = request.url.toString()
        return url.contains("v3/auth/token-auth") ||
                url.contains("v1/sso-auth/par")
    }

    private fun isSonderRequest(request: Request): Boolean {
        val url = request.url.toString()
        return url.contains("v1/par/request")
    }
}

package com.marriott.mrt.v10.core.networking.v3.interceptors

import com.marriott.mrt.core.network.interceptors.InterceptorUtils
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys
import com.marriott.mrt.core.network.v3.services.payment_methods.PaymentMethodsV3Service
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.v3.oauth2.OAuth2V3Service
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import dagger.Lazy
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import org.apache.commons.lang3.StringUtils
import javax.inject.Inject

class DSAPV3RequestInterceptor @Inject constructor(
    private val mAuthManager: AuthManager,
    debugRepository: DebugRepository,
    private val lazyBookingRepository: Lazy<BookingRepository>,
) : DSAPBaseInterceptor(debugRepository) {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original: Request = chain.request()
        val requestBuilder: Request.Builder = original.newBuilder().apply {
            addHeader(
                HeaderKeys.ACCEPT_LANGUAGE,
                InterceptorUtils.getLanguageLocale()
            )
            addHeader(HeaderKeys.USER_AGENT, InterceptorUtils.getAppUserAgent())
            //Additional headers for V3
            addHeader(
                HeaderKeys.SOURCE_SYSTEM,
                InterceptorUtils.HeaderValues.SOURCE_SYSTEM_VALUE
            )
            addHeader(
                HeaderKeys.SUB_SOURCE_SYSTEM,
                InterceptorUtils.HeaderValues.SUB_SOURCE_SYSTEM_VALUE
            )
            addHeader(
                HeaderKeys.VERSION,
                InterceptorUtils.HeaderValues.VERSION_VALUE
            )
            addHeader(HeaderKeys.X_PRIVACY_IGNORE, true.toString())
            lazyBookingRepository.get().getCurrentBookingModel()?.propertyCode?.let { propertyCode ->
                addHeader(HeaderKeys.X_PROPERTY_CODE, propertyCode)
            }
            // only include basic and bearer tokens on encrypted requests
            if (original.isHttps) {
                //For V3 auth login and chase url, pass only basic key as authorization and for all
                // other V3 request pass only bearer key as authorization
                val authorizationValue = getAuthHeaderValue(original)
                if (authorizationValue.isNotEmpty()) {
                    addHeader(HeaderKeys.AUTHORIZATION, authorizationValue)
                }
            } else {
                CrashReporter.leaveBreadCrumb(
                        DSAPV3RequestInterceptor::class.java,
                    "intercept(Chain)",
                        "HTTP Request: " + original.url
                )
            }
        }
        appendDSAPClusterCodeToRequest(original, requestBuilder)
        return chain.proceed(requestBuilder.build())
    }

    private fun getAuthHeaderValue(original: Request): String = when {
        StringUtils.contains(original.url.toString(), OAuth2V3Service.V3_OAUTH2_TOKEN_URL) ||
                StringUtils.isEmpty(mAuthManager.accessToken) ||
                StringUtils.contains(
                original.url.toString(), PaymentMethodsV3Service.V3_PAYMENT_METHODS_URL
        ) -> {
            InterceptorUtils.getAuthorization(
                    mAuthManager,
                mAuthManager.getBasicToken(),
                false
            )
        }

        else -> {
            InterceptorUtils.getAuthorization(mAuthManager, null, true)
        }
    }
}

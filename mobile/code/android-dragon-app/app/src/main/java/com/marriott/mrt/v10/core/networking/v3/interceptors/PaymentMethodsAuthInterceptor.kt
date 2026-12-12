package com.marriott.mrt.v10.core.networking.v3.interceptors

import com.marriott.mrt.core.network.interceptors.InterceptorUtils
import com.marriott.mrt.core.network.v3.services.payment_methods.PaymentMethodsV3Service
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.networking.payments.DTT_PAYMENT_METHODS_URL
import com.marriott.mrt.v10.core.networking.v3.oauth2.GuestTokenManager
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import org.apache.commons.lang3.StringUtils
import javax.inject.Inject

class PaymentMethodsAuthInterceptor @Inject constructor(
    private val mAuthManager: AuthManager,
    private val guestTokenManager: GuestTokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()

        if (!isPaymentMethodsEndpoint(original) || isUserSignedIn()) {
            return chain.proceed(original)
        }

        // Only process payment methods endpoints, for unsigned users, add guest token
        val requestWithGuestAuth = addGuestTokenToRequest(original)
        val response = chain.proceed(requestWithGuestAuth)

        if (!response.isSuccessful) {
            guestTokenManager.clearToken()
        }

        return response
    }

    private fun isPaymentMethodsEndpoint(request: Request): Boolean {
        val url = request.url.toString()
        return StringUtils.contains(url, PaymentMethodsV3Service.V3_PAYMENT_METHODS_URL) ||
            StringUtils.contains(url, DTT_PAYMENT_METHODS_URL)
    }

    private fun isUserSignedIn(): Boolean = StringUtils.isNotBlank(mAuthManager.accessToken)

    private fun addGuestTokenToRequest(original: Request): Request {
        val guestToken = guestTokenManager.getGuestBearerToken()

        return if (guestToken != null) {
            original.newBuilder()
                .header(InterceptorUtils.HeaderKeys.AUTHORIZATION, guestToken)
                .build()
        } else {
            original
        }
    }
}

package com.marriott.mrt.v10.core.glide

import com.marriott.mrt.core.logging.TLogger
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

/**
 * OKHttp [Interceptor] provided to Glide app-wide through [MarriottGlideModule].
 *
 * This interceptor is currently just used to log image fetches and as an easy place to debug image load issues.
 */
class GlideImageInterceptor @Inject constructor() : Interceptor {

    private val tag by lazy { GlideImageInterceptor::class.java.simpleName }

    override fun intercept(chain: Interceptor.Chain): Response {
        TLogger.d(tag, "Loading Image URL: ${chain.request().url}")
        return chain.proceed(chain.request())
    }
}

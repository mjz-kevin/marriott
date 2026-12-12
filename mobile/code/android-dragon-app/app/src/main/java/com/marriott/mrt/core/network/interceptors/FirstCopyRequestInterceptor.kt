package com.marriott.mrt.core.network.interceptors

import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.util.DateUtils
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import javax.inject.Inject

/**
 * Request interceptor that adds specific headers to First Copy Services for Great Landing Project
 * https://confluence.marriott.com/display/GLCDT/API+Specifications+for+Mobile
 */
class FirstCopyRequestInterceptor @Inject constructor(
        private val debugRepository: DebugRepository
) : Interceptor {

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val original: Request = chain.request()
        val url: String = original.url.toString()
        val apiName = url.substring(url.lastIndexOf("/") + 1, url.length)
        val requestBuilder: Request.Builder = original.newBuilder()

        // Add in static headers
        requestBuilder.addHeader(
            InterceptorUtils.HeaderKeys.CONTENT_TYPE,
            InterceptorUtils.HeaderValues.ACCEPT_APPLICATION_JSON
        )
        requestBuilder.addHeader(
            InterceptorUtils.HeaderKeys.X_CORRELATION_ID,
            InterceptorUtils.HeaderValues.GREAT_LANDING_CLIENT_NAME +
                DateUtils.getCurrentDateTimeInChineseTimezone().toString() + "_" + apiName
        )

        // Add in dynamic headers
        requestBuilder.addHeader(InterceptorUtils.HeaderKeys.ACCEPT_LANGUAGE, InterceptorUtils.getLanguageLocale())

        // Add DSAP Cluster Code if set
        val dsapClusterCode = debugRepository.getDSAPClusterCode()
        if (dsapClusterCode?.isNotEmpty() == true) {
            val httpUrl: HttpUrl = original.url.newBuilder()
                    .addQueryParameter(InterceptorUtils.QueryParamKeys.DSAP_CLUSTER, dsapClusterCode)
                    .build()
            requestBuilder.url(httpUrl)
        }

        return chain.proceed(requestBuilder.build())
    }

}

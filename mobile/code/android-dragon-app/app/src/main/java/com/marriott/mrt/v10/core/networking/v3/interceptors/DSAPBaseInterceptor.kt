package com.marriott.mrt.v10.core.networking.v3.interceptors

import com.marriott.mrt.core.network.interceptors.InterceptorUtils
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import okhttp3.Interceptor
import okhttp3.Request

/**
 * Super class for all DSAP interceptors
 */
abstract class DSAPBaseInterceptor(val debugRepository: DebugRepository) : Interceptor {

    protected fun appendDSAPClusterCodeToRequest(original: Request, requestBuilder: Request.Builder) {
        val dsapClusterCode = debugRepository.getDSAPClusterCode()
        if (dsapClusterCode?.isNotEmpty() == true) {
            val url = original.url
                    .newBuilder()
                    .addQueryParameter(InterceptorUtils.QueryParamKeys.DSAP_CLUSTER, dsapClusterCode)
                    .build()
            requestBuilder.url(url)
        }
    }
}

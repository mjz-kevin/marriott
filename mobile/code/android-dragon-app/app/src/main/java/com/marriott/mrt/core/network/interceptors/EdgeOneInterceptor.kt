package com.marriott.mrt.core.network.interceptors

import com.marriott.mrt.core.network.edgeone.EDGE_ONE_CHALLENGE_CODE
import com.marriott.mrt.core.network.edgeone.EdgeOneService
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys
import com.tc.eo.clientattestation.ClientAttestation
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class EdgeOneInterceptor @Inject constructor(private val edgeOneService: EdgeOneService) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()
        val attestationToken = ClientAttestation.getInstance().attestationToken
        request = request.newBuilder()
            .addHeader(HeaderKeys.X_ATTEST_TOKEN, attestationToken.orEmpty())
            .build()

        var response = chain.proceed(request)
        if (response.code == EDGE_ONE_CHALLENGE_CODE) {
            val attestId = response.header(HeaderKeys.X_ATTEST_CHALLENGE)
            runBlocking {
                val result = edgeOneService.doAttest(attestId, attestationToken)

                if (result == true) {
                    response.close()
                    val newRequest = request.newBuilder()
                        .header(HeaderKeys.X_ATTEST_TOKEN, ClientAttestation.getInstance().attestationToken)
                        .build()
                    response = chain.proceed(newRequest)
                }
            }
        }
        return response
    }
}

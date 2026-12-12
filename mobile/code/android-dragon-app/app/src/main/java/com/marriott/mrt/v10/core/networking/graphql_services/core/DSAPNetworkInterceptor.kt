package com.marriott.mrt.v10.core.networking.graphql_services.core

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderValues
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.v10.core.config.EndpointConstants.GQL.GQL_PATH
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.HttpResponseStatus
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import okhttp3.Headers
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.IOException
import java.net.SocketException
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

/**
 * This [Interceptor] is intended to be used as an OKHttp Network Interceptor. This differs from a
 * standard interceptor in several ways:
 *
 * 1. A network interceptor is hit last, after all standard interceptors, as the last step before
 * the request is sent to the network.
 * 2. A network interceptor is hit first, before all standard interceptors, as the first step when
 * the response is received.
 * 3. A network interceptor MUST call chain.proceed() exactly once.
 *
 * This gives us an opportunity to modify/hold/inspect a request just before it leaves the device
 * and to modify/hold/inspect a response before anything else in OKHttp/the app sees it.
 *
 * [DSAPNetworkInterceptor] does the following:
 *
 * 1. If a request contains a bearer/access token that is expired based on its "expiresIn" value,
 * this will use [DSAPRefreshAuthenticator] to attempt to get a new bearer/access token using the
 * refresh token before proceeding with the request. This should avoid a 401 response for the
 * original request, which will improve overall network performance and reduce backend load.
 * 2. If a UXL/GQL response has a 200 http status code but contains a 401 error in the body of the
 * response, this will modify the response to elevate the 401 to the http status code. This will
 * result in [DSAPRefreshAuthenticator] receiving the response so it can attempt to use the refresh
 * token to get a new access/bearer token and retry the original request with the new token.
 */
@Singleton
class DSAPNetworkInterceptor @Inject constructor(
        private val signInRepository: Provider<SignInRepository>,
        private val authManager: AuthManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        var request: Request = chain.request()
        val headers = request.headers
        val dsapURLPath = request.dsapUrlPath()

        if (chain.request().hasBearerToken() &&
            authManager.isAccessTokenExpired &&
            authManager.signInStatusFlow.value !is AuthStatus.SignInRequired &&
            !request.isEAARefreshAccessTokenRequest()
        ) {
            // request contains a bearer/access token and it's already considered expired based on
            // the "ExpiresIn" value that was provided with the token - attempt to get a new
            // access/bearer token using the refresh token before proceeding with the call to reduce
            // the back-and-forth of 401 error handling
            // this is synchronized to ensure only one call at a time is processed through here to
            // prevent duplicate refresh token calls
            synchronized(this) {
                CrashReporter.leaveBreadCrumb(
                        currentClass = DSAPNetworkInterceptor::class.java,
                        methodName = "intercept",
                        details = "Token is expired - attempting to use refresh token"
                )
                val updatedRequest = modifyRequestWithNewAccessToken(
                        chain.request(),
                        signInRepository.get(),
                        authManager
                )
                if (updatedRequest == null) {
                    // refresh token call failed - user must sign in again
                    CrashReporter.leaveBreadCrumb(
                            currentClass = DSAPNetworkInterceptor::class.java,
                            methodName = "intercept",
                            details = "Refresh token failed - prompting user to sign in again"
                    )
                    authManager.postSignInStatus(AuthStatus.SignInRequired)
                } else {
                    CrashReporter.leaveBreadCrumb(
                            currentClass = DSAPNetworkInterceptor::class.java,
                            methodName = "intercept",
                            details = "Refresh token successful - continuing with updated request"
                    )
                    request = updatedRequest
                }
            }
        }

        var response = try {
            chain.proceed(request)
        } catch (e: Exception) {
            // OKHttp experienced an unexpected exception
            // Rather than crashing the app or thread, send a failed response and log details
            when(e) {
                is SocketException,
                is IOException -> {
                    CrashReporter.logWarning(
                        title = "DSAPNetworkInterceptor timeout",
                        message = e.message,
                        throwable = e,
                    )
                }

                else -> {
                    CrashReporter.logWarning(
                        title = "Request Failed Exception",
                        message = e.message,
                        throwable = e,
                    )
                }
            }

            getExceptionResponse(request, e)
        }

        if (response.isUXL401BodyResponse() && !request.isEAARefreshAccessTokenRequest()) {
            // this UXL response contains a 401 in the body but not in the response status code,
            // so modify the response to elevate the 401 to the response status code to ensure
            // our DSAPRefreshAuthenticator receives it
            CrashReporter.leaveBreadCrumb(
                    currentClass = DSAPNetworkInterceptor::class.java,
                    methodName = "intercept",
                    details = "UXL response contains 401 in body - elevate to http status code"
            )
            response = response.newBuilder().code(HttpResponseStatus.ERROR_UNAUTHORIZED).build()
        }

        logData(headers, dsapURLPath, response)

        return response
    }

    /**
     * Log any data based on the request headers and/or response.
     */
    private fun logData(headers: Headers, dsapUrlPath: String, response: Response) {
        // log data to monitor for Akamai issues
        if (headers[HeaderKeys.AKAMAI_BMP_HEADER_NAME].isNullOrEmpty().not()) {
            when (response.code) {
                HttpResponseStatus.ERROR_REQUEST_ENTITY_TOO_LARGE,
                HttpResponseStatus.ERROR_HEADER_TOO_LARGE -> {
                    CrashReporter.logWarning(
                            title = "Header/Request Too Large",
                            properties = mapOf(
                                    CrashReporter.CrashReporterConstants.Akamai.KEY_LOG_PROPERTY_RESPONSE_CODE to response.code.toString(),
                                    CrashReporter.CrashReporterConstants.Akamai.KEY_LOG_PROPERTY_ENDPOINT to dsapUrlPath,
                                    CrashReporter.CrashReporterConstants.Akamai.KEY_LOG_PROPERTY_HEADER_BYTES to headers.byteCount()
                            )
                    )
                }
            }
        }
    }

    /**
     * @return a custom built 500 [Response] to return when an OKHttp exception happens
     */
    private fun getExceptionResponse(request: Request, e: Exception): Response =
            Response.Builder()
            .code(HttpResponseStatus.ERROR_INTERNAL_SERVER_ERROR)
            .body("".toResponseBody(null))
            .protocol(Protocol.HTTP_2)
            .message(e.message.getOrDefault("Request failed with exception."))
            .request(request)
            .build()

    /**
     * @return True if this [Response] is for a UXL request (determined by endpoint) and it doesn't
     * have a 401 status code but does contain a 401 httpStatus somewhere in the body and the
     * [Request] has a Bearer/Access token in its Authorization header. In this scenario, we want
     * to elevate the 401 in the body to the actual response status code so our
     * DSAPRefreshAuthenticator will have an opportunity to handle the 401 error using the refresh
     * token.
     */
    private fun Response.isUXL401BodyResponse(): Boolean =
            code != HttpResponseStatus.ERROR_UNAUTHORIZED &&
                    request.hasBearerToken() &&
                    request.startWithPath(GQL_PATH) &&
                    peekBody(Long.MAX_VALUE).string().contains("\"httpStatus\": 401")
}

fun Request.startWithPath(path: String): Boolean =
    url.encodedPath.startsWith(path, ignoreCase = true)

/**
 * @return True if this [Request] contains a Bearer/Access token in its Authorization header
 */
fun Request.hasBearerToken(): Boolean =
        header(HeaderKeys.AUTHORIZATION).orEmpty().contains(HeaderValues.BEARER)

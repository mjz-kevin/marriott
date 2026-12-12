package com.marriott.mrt.v10.core.networking

import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.network.interceptors.InterceptorUtils
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter

/**
 * Utility functions and values for network requests/responses.
 */
object NetworkUtils {

    private const val REGEX_AUTH_BASIC = ".*(${InterceptorUtils.HeaderValues.BASIC}\\s.*),\\s"
    private const val REGEX_AUTH_BEARER = "${InterceptorUtils.HeaderValues.BEARER}\\s(\\S+)"
    private val tag by lazy { NetworkUtils::class.java.simpleName }

    /**
     * Parse and return any Basic token out of the provided [authorizationHeader]. This will be in
     * the format: "Basic ####". If no Basic token exists, this will return null.
     */
    fun getAuthorizationBasicToken(authorizationHeader: String, hasBearer: Boolean): String? = try {
        if (hasBearer) {
            // header also has bearer token - parse Basic out separately
            Regex(REGEX_AUTH_BASIC).find(authorizationHeader)?.groupValues?.get(1)
        } else {
            // header only has the Basic token
            authorizationHeader
        }
    } catch (e: Exception) {
        CrashReporter.logError(
                title = "Exception in getAuthorizationBasicToken()",
                message = e.message,
                throwable = e
        )
        TLogger.e(tag, "No Basic token found in header: $authorizationHeader")
        null
    }

    /**
     * Parse and return the Bearer/Access token out of the provided [authorizationHeader]. This will
     * be just the Bearer/Access token value without the word "Bearer" before it. If not bearer token
     * can be found, this will return null.
     */
    fun getAuthorizationBearerToken(authorizationHeader: String): String? = try {
        Regex(REGEX_AUTH_BEARER).find(authorizationHeader)?.groupValues?.get(1)
    } catch (e: Exception) {
        CrashReporter.logError(
                title = "Exception in getAuthorizationBearerToken()",
                message = e.message,
                throwable = e
        )
        TLogger.e(tag, "No Bearer token found in header: $authorizationHeader")
        null
    }
}

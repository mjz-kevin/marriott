package com.marriott.mrt.v10.core.networking.graphql_services.core

import com.google.gson.JsonParser
import com.marriott.mrt.core.extensions.toBooleanIgnoreCase
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.network.GsonObject
import com.marriott.mrt.core.network.interceptors.InterceptorUtils
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderValues
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.v10.core.config.EndpointConstants.GQL.GQL_PATH
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.HighRiskTransaction
import com.marriott.mrt.v10.core.networking.HttpResponseStatus
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCodeSuccess
import com.marriott.mrt.v10.core.networking.NetworkUtils
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.hrt.HrtRequiredModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import javax.inject.Inject

/**
 * This interceptor checks DSAP (EAPI and UXL) responses for high-risk transaction 403 errors. These
 * indicate that an elevated bearer token is required for the failing request.
 *
 * EAPI HRT 403's are identified by two values. The first value is the hrt-403 header, which will be
 * populated as "true" when a 403 response is coming from an HRT endpoint. The second is the error
 * message.
 *
 * UXL HRT 403's are identified by the "ElevatedTokenRequiredError" element in their response body.
 * This provides the MFA option details and session ID required to fetch the elevated token.
 *
 * When an HRT 403 error is identified, this will update the [AuthManager.signInStatusFlow] value to
 * be [AuthStatus.ElevatedTokenRequired]. The status will be received by AuthViewModel, which
 * will tell the app to prompt the user to authenticate for an elevated token. The elevated token UI
 * should update [AuthManager.signInStatusFlow] with a value of either [AuthStatus.ElevatedTokenSuccess]
 * or [AuthStatus.ElevatedTokenFailure] depending on if the elevated token request is successful.
 * If the request is successful, the new elevated token should be persisted using
 * [AuthManager.setAccessToken]. This interceptor will retry the original HRT 403 request with the
 * new elevated token when [AuthStatus.ElevatedTokenSuccess] is received.
 */
class HRTInterceptor @Inject constructor(
        private val featureFlagRepository: FeatureFlagRepository,
        private val authManager: AuthManager
) : Interceptor {

    private val tag by lazy { HRTInterceptor::class.java.simpleName }
    private val hrtEapiFaultMessage by lazy { "You do not have permission to access the resource" }
    private val hrtUXLErrorType by lazy { "ElevatedTokenRequiredError" }
    private val isHrtFeatureFlagOn: Boolean by lazy {
        runBlocking {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HRT_403_HANDLING)
        }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        var response = chain.proceed(originalRequest)
        logEaaTokenErrors(originalRequest, response)

        if (!isHrtFeatureFlagOn) {
            return response
        }

        val isHrt403 = response.isHrt403()
        if (isHrt403.first) {
            // received hrt 403 - notify app we need an elevated token and wait for response
            TLogger.d(tag, "HRT 403 response received from: ${originalRequest.url}")
            val propertiesMap = mapOf("path" to originalRequest.dsapUrlPath())
            CrashReporter.logInfo("HRT Started", propertiesMap)
            CrashReporter.startTransaction(HighRiskTransaction.TRANSACTION, propertiesMap)

            val shouldRetryRequest = awaitElevatedToken(isHrt403.second)
            if (shouldRetryRequest) {
                // retry call with updated elevated bearer token
                response = retryHRTRequest(chain, originalRequest)
                val isRetryHrt403 = response.isHrt403()

                if (isRetryHrt403.first) {
                    // retried call still results in HRT 403 - shouldn't happen
                    TLogger.d(tag, "HRT retry failure: ${originalRequest.url}")
                    CrashReporter.logInfo("HRT Complete - Failed", propertiesMap)
                    CrashReporter.endTransaction(
                            HighRiskTransaction.TRANSACTION,
                            CrashReporterConstants.TRANSACTION_FAILED
                    )
                } else {
                    // retried call was successful
                    TLogger.d(tag, "HRT retry success: ${originalRequest.url}")
                    CrashReporter.logInfo("HRT Complete - Success")
                    CrashReporter.endTransaction(HighRiskTransaction.TRANSACTION)
                }

            } else {
                // user failed or abandoned HRT prompt
                TLogger.d(tag, "HRT failed or abandoned: ${originalRequest.url}")
                CrashReporter.logInfo("HRT Complete - Blocked", propertiesMap)
                CrashReporter.endTransaction(
                        HighRiskTransaction.TRANSACTION,
                        CrashReporterConstants.TRANSACTION_CANCELLED
                )
            }
        }

        return response
    }

    /**
     * Check for an log any EAA access token errors to Embrace for tracking.
     */
    private fun logEaaTokenErrors(request: Request, response: Response) {
        if (
            response.code == HttpResponseStatus.ERROR_UNAUTHORIZED ||
            response.code == HttpResponseStatus.ERROR_FORBIDDEN ||
            response.code == HttpResponseStatus.ERROR_UNPROCESSABLE_REQUEST
        ) {
            CrashReporter.logWarning(
                    title = "Failed request using EAA tokens",
                    message = "Failed request using EAA tokens",
                    properties = mapOf(
                            "path" to request.dsapUrlPath(),
                            "statusCode" to response.code.toString()
                    )
            )
        }
    }

    /**
     * Notify the app that an elevated token is required by updating [AuthManager.signInStatusFlow]
     * and await a response. If [AuthManager.signInStatusFlow] is changed to
     * [AuthStatus.ElevatedTokenSuccess], this method will return true to indicate that the
     * HRT request should now be retried.
     *
     * @return true if the HRT request should be retried using the new elevated access token
     */
    private fun awaitElevatedToken(uxlHrtRequiredModel: HrtRequiredModel?): Boolean {
        authManager.postSignInStatus(AuthStatus.ElevatedTokenRequired(uxlHrtRequiredModel))

        CrashReporter.startTransactionTimerProperty(
                HighRiskTransaction.TRANSACTION,
                HighRiskTransaction.PROPERTY_TIMER_ELEVATED_TOKEN_PROMPT
        )
        val shouldRetryRequest: Boolean = runBlocking {
            val elevatedTokenStatus = authManager.signInStatusFlow
                    .filter { it !is AuthStatus.ElevatedTokenRequired }
                    .first()
            elevatedTokenStatus is AuthStatus.ElevatedTokenSuccess
        }
        authManager.postSignInStatus(AuthStatus.UserSignedIn)
        CrashReporter.endTransactionTimerProperty(
                HighRiskTransaction.TRANSACTION,
                HighRiskTransaction.PROPERTY_TIMER_ELEVATED_TOKEN_PROMPT
        )

        return shouldRetryRequest
    }

    /**
     * Modify the [originalRequest] with the new elevated access token and retry the request.
     *
     * @return The [Response] of the retried HRT request
     */
    private fun retryHRTRequest(chain: Interceptor.Chain, originalRequest: Request): Response {
        TLogger.d(tag, "HRT retrying request: ${originalRequest.url}")
        CrashReporter.startTransactionTimerProperty(
                HighRiskTransaction.TRANSACTION,
                HighRiskTransaction.PROPERTY_TIMER_RETRY_CALL
        )

        val newRequest = originalRequest.newBuilder().apply {
            val authorizationHeader = originalRequest.header(HeaderKeys.AUTHORIZATION).orEmpty()
            val hasBearer = authorizationHeader.contains(HeaderValues.BEARER)
            val basic = NetworkUtils.getAuthorizationBasicToken(authorizationHeader, hasBearer)

            removeHeader(HeaderKeys.AUTHORIZATION)
            addHeader(
                    HeaderKeys.AUTHORIZATION,
                    InterceptorUtils.getAuthorization(authManager, basic, hasBearer)
            )
        }.build()
        val newResponse = chain.proceed(newRequest)

        CrashReporter.endTransactionTimerProperty(
                HighRiskTransaction.TRANSACTION,
                HighRiskTransaction.PROPERTY_TIMER_RETRY_CALL
        )

        return newResponse
    }

    /**
     * Check the [Response] to determine if this is an EAPI or UXL HRT 403 response.
     *
     * @return A [Pair] where the first value is a Boolean indicating if this is an HRT 403 response.
     * If this is a UXL HRT 403, the pair's second value will be the [HrtRequiredModel] from the
     * UXL response body, otherwise it will be null.
     */
    private fun Response.isHrt403(): Pair<Boolean, HrtRequiredModel?> {
        val responseBody = peekBody(Long.MAX_VALUE).string()
        var isHrt403 = isEapiHrt403(responseBody)
        var uxlHrtRequiredModel: HrtRequiredModel? = null

        if (!isHrt403) {
            // not an EAPI HRT 403 - check if it's a UXL HRT 403
            uxlHrtRequiredModel = isUxlHrt403(responseBody)
            isHrt403 = uxlHrtRequiredModel != null
        }
        return Pair(isHrt403, uxlHrtRequiredModel)
    }

    /**
     * Check the [Response] headers for the hrt-403 value and the provided [responseBody] for the
     * HRT error message.
     *
     * @return True if this [Response] indicates an HRT elevated token is required
     */
    private fun Response.isEapiHrt403(responseBody: String): Boolean {
        // check for the hrt-403 header value
        val isHRT403 = headers(HeaderKeys.HRT_403_HEADER_NAME).firstOrNull()
                ?.toBooleanIgnoreCase() == true
        if (isHRT403) {
            // hrt-403 header value is true - check for the hrt fault message
            return responseBody.contains(hrtEapiFaultMessage, true)
        }
        return false
    }

    /**
     * Check the [Response] for a successful status code and the provided [responseBody] for the
     * "ElevatedTokenRequiredError" element.
     *
     * @return
     */
    private fun Response.isUxlHrt403(responseBody: String): HrtRequiredModel? {
        if (code.isHttpStatusCodeSuccess() && responseBody.contains(hrtUXLErrorType, true)) {
            return getUxlHrtRequiredModel(responseBody)
        }
        // if not a UXL request, there's no HRT info to find
        return null
    }

    /**
     * Iterate over the provided UXL [responseBody] to find the "ElevatedTokenRequiredError" element.
     *
     * @return The [HrtRequiredModel] populated from the "ElevatedTokenRequiredError" element in the
     * [responseBody] if found, or null if not found.
     */
    private fun getUxlHrtRequiredModel(responseBody: String): HrtRequiredModel? {
        try {
            val json = JsonParser.parseString(responseBody)
            val jsonMap = json.asJsonObject.asMap()
            var hrtRequiredModel: HrtRequiredModel? = null

            jsonMap.values.map { it.toString() }.forEach { valueJsonString ->
                if (valueJsonString.equals("\"$hrtUXLErrorType\"", true)) {
                    // this Json Object contains the HRT error - parse the HrtRequiredModel
                    hrtRequiredModel = GsonObject.fromJson(
                            jsonMap.toString(), HrtRequiredModel::class.java
                    )
                } else if (valueJsonString.isJsonObject()) {
                    // if this value is a Json object, traverse into it to find HrtRequiredModel
                    hrtRequiredModel = getUxlHrtRequiredModel(valueJsonString)
                }

                if (hrtRequiredModel != null) {
                    // HrtRequiredModel was found - return it
                    return hrtRequiredModel
                }
            }
            CrashReporter.logWarning("HRT Parsing Failed", "No $hrtUXLErrorType value found.")
        } catch (e: Exception) {
            CrashReporter.logWarning("HRT Parsing Exception", e.message)
        }
        return null
    }

    /**
     * Safely parse any String to check if it's a valid Json object.
     *
     * @return true if this String is a valid Json object
     */
    private fun String.isJsonObject(): Boolean =
            try {
                JsonParser.parseString(this).isJsonObject
            } catch (e: Exception) {
                CrashReporter.logWarning("HRT JsonObject Parsing Exception", e.message)
                false
            }
}

/**
 * Returns [okhttp3.HttpUrl.encodedPath] only (no scheme, host, query, or fragment).
 * When the path starts with [GQL_PATH], that prefix is removed (GraphQL operation suffix remains).
 */
fun Request.dsapUrlPath(): String {
    val path = url.encodedPath
    if (!path.startsWith(GQL_PATH, ignoreCase = true)) {
        return path
    }
    return path.substring(GQL_PATH.length)
}

package com.marriott.mrt.v10.core.networking.v3.oauth2

import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.networking.v3.oauth2.response.SSOTokenResponse
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

private const val BEARER_PREFIX = "Bearer "
private const val GRANT_TYPE_CLIENT_CREDENTIALS = "client_credentials"
private const val SCOPE_OPENID = "openid"
private const val TIMEOUT_MILLIS = 30_000L // 30 seconds

@Singleton
class GuestTokenManager @Inject constructor(
    private val guestTokenCache: GuestTokenCache,
    @Named(NetworkEndpointModule.DSAPV3_ENDPOINT)
    private val dsap3Endpoint: RetrofitEndpoint
) {

    fun getGuestBearerToken(): String? = guestTokenCache.getToken() ?: fetchAndCacheGuestToken()

    fun clearToken() {
        guestTokenCache.clearToken()
    }

    private fun fetchAndCacheGuestToken(): String? {
        return runCatching {
            runBlocking {
                withTimeout(TIMEOUT_MILLIS) {
                    val service = dsap3Endpoint.service<SSOTokenV3Service>()
                    val tokenResponse = service.getToken(
                        grantType = GRANT_TYPE_CLIENT_CREDENTIALS,
                        scope = SCOPE_OPENID
                    )
                    handleSSOTokenResponse(tokenResponse)
                }
            }
        }.getOrElse { exception ->
            handleSSOTokenException(exception)
        }
    }

    private fun handleSSOTokenResponse(tokenResponse: SSOTokenResponse?): String? {
        return if (tokenResponse?.accessToken != null && tokenResponse.expiresIn != null) {
            val tokenPrefix = tokenResponse.tokenType?.let { "$it " } ?: BEARER_PREFIX
            val accessToken = tokenPrefix + tokenResponse.accessToken
            guestTokenCache.setToken(accessToken, tokenResponse.expiresIn)
            accessToken
        } else {
            guestTokenCache.clearToken()
            null
        }
    }

    private fun handleSSOTokenException(exception: Throwable): String? {
        CrashReporter.leaveBreadCrumb(
            GuestTokenManager::class.java,
            "fetchAndCacheGuestToken",
            "Failed to fetch SSO token: ${exception.message}"
        )
        guestTokenCache.clearToken()
        return null
    }
}

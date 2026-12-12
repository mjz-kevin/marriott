package com.marriott.mrt.v10.core.repositories.program_partner

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.networking.executeModelProviderRequest
import com.marriott.mrt.v10.core.networking.program_partner.MiDidiAuthBodyParams
import com.marriott.mrt.v10.core.networking.program_partner.PartnerSessionService
import com.marriott.mrt.v10.core.networking.program_partner.SonderBodyParams
import com.marriott.mrt.v10.core.networking.program_partner.session_response.toPartnerSession
import com.marriott.mrt.v10.core.persistence.models.hvmb.PartnerSession
import com.marriott.mrt.v10.core.persistence.models.hvmb.PartnerSessionRedirect
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthPartner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class PartnerSessionBuilder @Inject constructor(
        val authManager: AuthManager,
        @Named(NetworkEndpointModule.PARTNER_ENDPOINT)
        val partnerSessionEndpoint: RetrofitEndpoint,
        @Named(NetworkEndpointModule.MCOM_ENDPOINT)
        val mcomSessionEndpoint: RetrofitEndpoint,
        @Named(NetworkEndpointModule.QRV_CORPORATE_ENDPOINT)
        val qrvCorporateSessionEndpoint: RetrofitEndpoint,
        @Named(NetworkEndpointModule.MIDIDI_ENDPOINT)
        val miDidiSessionEndpoint: RetrofitEndpoint,
        private val signInRepository: SignInRepository
) {
    companion object {
        private const val SESSION_CHANNEL = "MOBILE"
        private const val HEADER_KEY_LOCATION = "location"
        private const val EMPTY_STRING = ""
        private const val SESSION_ERROR_MESSAGE = "Failed to initialize session"
    }

    suspend fun buildAuthenticateUserForPartner(
            requestUri: String,
            destinationUrl: String? = null,
            seamlessAuthPartner: SeamlessAuthPartner
    ): Either<PartnerSessionRedirect, ApiError> = executeModelProviderRequest {
        val xTraceId = if (seamlessAuthPartner == SeamlessAuthPartner.MI_DIDI) "" else UUID.randomUUID().toString()
        val redirectUrl = when (seamlessAuthPartner) {
            SeamlessAuthPartner.MI_DIDI -> {
                // MI-DIDI uses combined API (PAR + Token-Auth in one call)
                val webPageRedirectionUrl = destinationUrl ?: ""
                val clientId = seamlessAuthPartner.getClientId()

                // Get valid access token (refresh if expired)
                val accessToken = getValidAccessTokenForMiDidi()

                val response = miDidiSessionEndpoint.service<PartnerSessionService>().authenticateMiDidiSession(
                    bodyParams = MiDidiAuthBodyParams(
                        webPageRedirectionUrl = webPageRedirectionUrl,
                        clientId = clientId,
                        accessToken = accessToken
                    )
                )
                // Extract redirectUrl from response body
                response.body()?.redirectUrl
            }

            SeamlessAuthPartner.HVMB,
            SeamlessAuthPartner.SONDER,
            SeamlessAuthPartner.MCOM,
            SeamlessAuthPartner.QRV_CORPORATE -> {
                // Other partners use standard Token-Auth API
                partnerSessionEndpoint.service<PartnerSessionService>().authenticateUserForPartnerSession(
                    xTraceId = xTraceId,
                    requestUri = requestUri,
                    clientId = seamlessAuthPartner.getClientId(),
                    accessToken = authManager.accessToken ?: EMPTY_STRING
                ).headers()[HEADER_KEY_LOCATION] ?: EMPTY_STRING
            }
        }

        PartnerSessionRedirect(
            xTraceId,
            redirectUrl = redirectUrl ?: ""
        )
    }

    suspend fun buildPartnerSession(
            seamlessAuthPartner: SeamlessAuthPartner,
            destinationUrl: String
    ): Either<PartnerSession, ApiError> =
        when (seamlessAuthPartner) {
            SeamlessAuthPartner.HVMB -> getHvmbParResponse()
            SeamlessAuthPartner.SONDER -> getSonderParResponse()
            SeamlessAuthPartner.MCOM -> getMcomParResponse(destinationUrl)
            SeamlessAuthPartner.QRV_CORPORATE -> getQrvCorporatePartnerResponse()
            SeamlessAuthPartner.MI_DIDI -> Either.Failure(null) as Either<PartnerSession, ApiError>
        }

    /**
     * Get a valid access token for MI-DIDI seamless auth.
     * If the current token is expired, attempt to refresh it.
     *
     * @return A valid access token, or empty string if refresh failed
     */
    private suspend fun getValidAccessTokenForMiDidi(): String {
        var accessToken = authManager.accessToken.orEmpty()

        if (accessToken.isNotEmpty() &&
            authManager.isAccessTokenExpired &&
            authManager.signInStatusFlow.value !is AuthStatus.SignInRequired
        ) {
            // Check if token was already updated by another request
            val currentToken = authManager.accessToken.orEmpty()
            val refreshTokenLoadingState = when {
                currentToken != accessToken -> {
                    // Token already updated by a previous request
                    CrashReporter.leaveBreadCrumb(
                        currentClass = PartnerSessionBuilder::class.java,
                        methodName = "getValidAccessTokenForMiDidi",
                        details = "MI-DIDI: Access token already updated"
                    )
                    com.marriott.mrt.bonvoy_api.network.LoadingState.Success(Unit)
                }
                authManager.signInStatusFlow.value is AuthStatus.SignInRequired -> {
                    // User already prompted to sign in
                    CrashReporter.leaveBreadCrumb(
                        currentClass = PartnerSessionBuilder::class.java,
                        methodName = "getValidAccessTokenForMiDidi",
                        details = "MI-DIDI: Sign in required - skip refresh"
                    )
                    com.marriott.mrt.bonvoy_api.network.LoadingState.Error()
                }
                else -> {
                    // Attempt to refresh the token
                    CrashReporter.leaveBreadCrumb(
                        currentClass = PartnerSessionBuilder::class.java,
                        methodName = "getValidAccessTokenForMiDidi",
                        details = "MI-DIDI: Starting token refresh"
                    )

                    // Expire the token to prevent other requests from using stale token
                    authManager.setExpiresIn(0)

                    withContext(Dispatchers.IO) {
                        signInRepository.signInWithRefreshToken()
                    }
                }
            }

            accessToken = if (refreshTokenLoadingState is com.marriott.mrt.bonvoy_api.network.LoadingState.Success) {
                authManager.accessToken.orEmpty()
            } else {
                CrashReporter.leaveBreadCrumb(
                    currentClass = PartnerSessionBuilder::class.java,
                    methodName = "getValidAccessTokenForMiDidi",
                    details = "MI-DIDI: Token refresh failed - user must sign in"
                )
                authManager.postSignInStatus(AuthStatus.SignInRequired)
                EMPTY_STRING
            }
        }

        return accessToken
    }

    private suspend fun getHvmbParResponse(): Either<PartnerSession, ApiError> {
        val response = executeModelProviderRequest {
            partnerSessionEndpoint.service<PartnerSessionService>().getHvmbSession(
                traceId = UUID.randomUUID().toString(),
                channel = SESSION_CHANNEL
            )
        }
        return if (response is Either.Success) {
            response.value.body()?.let {
                Either.Success(it.toPartnerSession())
            } ?: Either.Failure(ApiError("Failed to initialize session"))
        } else {
            Either.Failure(ApiError("Failed to initialize session"))
        }
    }

    private suspend fun getSonderParResponse(): Either<PartnerSession, ApiError> {
        val response = executeModelProviderRequest {
            partnerSessionEndpoint.service<PartnerSessionService>().getSonderSession(
                traceId = UUID.randomUUID().toString(),
                bodyParams = SonderBodyParams(
                    channel = SESSION_CHANNEL
                )
            )
        }
        return if (response is Either.Success) {
            response.value.body()?.let {
                Either.Success(it.toPartnerSession())
            } ?: Either.Failure(ApiError("Failed to initialize session"))
        } else {
            Either.Failure(ApiError("Failed to initialize session"))
        }
    }

    private suspend fun getMcomParResponse(
        destinationUrl: String
    ): Either<PartnerSession, ApiError> {
        val response = executeModelProviderRequest {
            mcomSessionEndpoint.service<PartnerSessionService>().getMcomSession(
                redirectUrl = destinationUrl
            )
        }
        return if (response is Either.Success) {
            response.value.body()?.let {
                Either.Success(it.toPartnerSession())
            } ?: Either.Failure(ApiError("Failed to initialize session"))
        } else {
            Either.Failure(ApiError("Failed to initialize session"))
        }
    }

    private suspend fun getQrvCorporatePartnerResponse(): Either<PartnerSession, ApiError> {
        val response = executeModelProviderRequest {
            qrvCorporateSessionEndpoint.service<PartnerSessionService>().getQrvCorporateSession()
        }

        return (response as? Either.Success)?.value?.body()?.let {
            val requestUri = it.requestUri
            val expiresIn = it.expiresIn
            if (requestUri != null && expiresIn != null) {
                Either.Success(
                    value = PartnerSession(
                        requestUri = requestUri,
                        expiresIn = expiresIn,
                    ),
                )
            } else {
                null
            }
        } ?: Either.Failure(ApiError(SESSION_ERROR_MESSAGE))
    }
}

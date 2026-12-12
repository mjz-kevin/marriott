package com.marriott.mrt.v10.features.web

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.persistence.models.hvmb.PartnerSession
import com.marriott.mrt.v10.core.persistence.models.hvmb.PartnerSessionRedirect
import com.marriott.mrt.v10.core.repositories.program_partner.PartnerSessionRepository
import com.marriott.mrt.v10.core.repositories.program_partner.observeResponse
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthPartner
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private const val SESSION_MAX_RETRY_COUNT = 0

sealed class SeamlessAuthResult {
    data class Success(val url: String) : SeamlessAuthResult()
    data class Failure(val fallbackUrl: String) : SeamlessAuthResult()
}

/**
 * Handles token exchange for seamless auth partner web views.
 * Invoked from WebView ViewModels after navigation; [WebController] navigates immediately.
 */
@Singleton
class SeamlessAuthController @Inject constructor(
    private val partnerSessionRepository: PartnerSessionRepository,
) {

    suspend fun exchangeToken(
        destinationUrl: String,
        seamlessAuthPartner: SeamlessAuthPartner,
        onProgress: (Int) -> Unit,
    ): SeamlessAuthResult = exchangeTokenWithRetry(
        destinationUrl = destinationUrl,
        seamlessAuthPartner = seamlessAuthPartner,
        onProgress = onProgress,
        retryCount = 0,
    )

    private suspend fun exchangeTokenWithRetry(
        destinationUrl: String,
        seamlessAuthPartner: SeamlessAuthPartner,
        onProgress: (Int) -> Unit,
        retryCount: Int,
    ): SeamlessAuthResult {
        onProgress(PROGRESS_START)

        if (seamlessAuthPartner == SeamlessAuthPartner.MI_DIDI) {
            onProgress(PROGRESS_PAR_COMPLETE)
            return resolveRedirectUri(
                partnerSession = null,
                destinationUrl = destinationUrl,
                seamlessAuthPartner = seamlessAuthPartner,
                onProgress = onProgress,
            )
        }

        val sessionLoadingState = partnerSessionRepository.getPartnerSession(
            seamlessAuthPartner,
            destinationUrl,
        ).observeResponse().filterTerminalValues().first()

        return when {
            sessionLoadingState.isSuccess -> {
                onProgress(PROGRESS_PAR_COMPLETE)
                sessionLoadingState.value()?.let { partnerSession ->
                    resolveRedirectUri(
                        partnerSession = partnerSession,
                        destinationUrl = destinationUrl,
                        seamlessAuthPartner = seamlessAuthPartner,
                        onProgress = onProgress,
                    )
                } ?: handleFailure(
                    destinationUrl = destinationUrl,
                    seamlessAuthPartner = seamlessAuthPartner,
                    onProgress = onProgress,
                    retryCount = retryCount,
                )
            }

            else -> handleFailure(
                destinationUrl = destinationUrl,
                seamlessAuthPartner = seamlessAuthPartner,
                onProgress = onProgress,
                retryCount = retryCount,
            )
        }
    }

    private suspend fun resolveRedirectUri(
        partnerSession: PartnerSession?,
        destinationUrl: String,
        seamlessAuthPartner: SeamlessAuthPartner,
        onProgress: (Int) -> Unit,
    ): SeamlessAuthResult {
        val redirectLoadingState = partnerSessionRepository.getRedirectUri(
            requestUri = partnerSession?.requestUri.orEmpty(),
            destinationUrl = destinationUrl,
            seamlessAuthPartner = seamlessAuthPartner,
        ).observeResponse().filterTerminalValues().first()

        return when {
            redirectLoadingState.isSuccess -> {
                val redirectUrl = redirectLoadingState.value()?.redirectUrl
                if (redirectUrl.isNullOrEmpty()) {
                    SeamlessAuthResult.Failure(
                        fallbackUrl = seamlessAuthPartner.getFailureUrl(destinationUrl),
                    )
                } else {
                    onProgress(PROGRESS_TOKEN_AUTH_COMPLETE)
                    SeamlessAuthResult.Success(
                        url = buildFinalUrl(
                            partnerSessionRedirect = redirectLoadingState.value(),
                            destinationUrl = destinationUrl,
                            seamlessAuthPartner = seamlessAuthPartner,
                        ),
                    )
                }
            }

            else -> SeamlessAuthResult.Failure(
                fallbackUrl = seamlessAuthPartner.getFailureUrl(destinationUrl),
            )
        }
    }

    private suspend fun handleFailure(
        destinationUrl: String,
        seamlessAuthPartner: SeamlessAuthPartner,
        onProgress: (Int) -> Unit,
        retryCount: Int,
    ): SeamlessAuthResult {
        return if (retryCount >= SESSION_MAX_RETRY_COUNT) {
            SeamlessAuthResult.Failure(seamlessAuthPartner.getFailureUrl(destinationUrl))
        } else {
            exchangeTokenWithRetry(
                destinationUrl = destinationUrl,
                seamlessAuthPartner = seamlessAuthPartner,
                onProgress = onProgress,
                retryCount = retryCount + 1,
            )
        }
    }

    private fun buildFinalUrl(
        partnerSessionRedirect: PartnerSessionRedirect?,
        destinationUrl: String,
        seamlessAuthPartner: SeamlessAuthPartner,
    ): String {
        return if (seamlessAuthPartner == SeamlessAuthPartner.MI_DIDI) {
            partnerSessionRedirect?.redirectUrl.getOrDefault()
        } else {
            seamlessAuthPartner.getRedirectUrl(
                redirectUrl = partnerSessionRedirect?.redirectUrl.getOrDefault(),
                destinationUrl = destinationUrl,
                seamlessAuthPartner = seamlessAuthPartner
            )
        }
    }
}

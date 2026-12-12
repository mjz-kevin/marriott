package com.marriott.mrt.v10.features.web.seamless_auth

import androidx.annotation.VisibleForTesting
import com.marriott.mrt.v10.features.web.SeamlessAuthController
import com.marriott.mrt.v10.features.web.SeamlessAuthResult
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

interface SeamlessAuthFlowHost {
    val coroutineScope: CoroutineScope
    var isWebViewLoadingTracked: Boolean

    fun shouldAbortUrlLoad(url: String): Boolean = false
    fun resolveAuthHeaders(url: String): Map<String, String> = emptyMap()

    fun onPendingAuthStarted(destinationUrl: String, title: String)
    fun onTokenAuthProgress(progress: Int)
    fun onResolvedUrlDeferred(resolvedUrl: String, headers: Map<String, String>)
    fun onResolvedUrlApplied(resolvedUrl: String, headers: Map<String, String>)
    fun onShowPartnerLoadingAnimation(destinationUrl: String) = Unit
    fun onDismissPartnerLoadingAnimation() = Unit
}

class SeamlessAuthFlowCoordinator @AssistedInject constructor(
    private val seamlessAuthController: SeamlessAuthController,
    @Assisted private val host: SeamlessAuthFlowHost,
) {
    private var isWebViewReady = false
    private var pendingResolvedUrl: String? = null
    private var pendingResolvedHeaders: Map<String, String>? = null

    /**
     * Dispatcher the token exchange runs on. Tests replace this with an eager dispatcher so
     * the exchange completes synchronously instead of racing the test scheduler on Dispatchers.IO.
     */
    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    var workDispatcher: CoroutineDispatcher = Dispatchers.IO

    private var lastDestinationUrl: String? = null
    private var lastPartner: SeamlessAuthPartner? = null
    private var lastTitle: String = ""

    fun onWebViewReady() {
        isWebViewReady = true
        val resolvedUrl = pendingResolvedUrl ?: return
        val resolvedHeaders = pendingResolvedHeaders ?: emptyMap()
        pendingResolvedUrl = null
        pendingResolvedHeaders = null
        applyResolvedUrl(resolvedUrl, resolvedHeaders)
    }

    fun startPendingSeamlessAuth(
        destinationUrl: String,
        partner: SeamlessAuthPartner,
        title: String,
    ) {
        lastDestinationUrl = destinationUrl
        lastPartner = partner
        lastTitle = title
        host.onPendingAuthStarted(destinationUrl = destinationUrl, title = title)
        host.onShowPartnerLoadingAnimation(destinationUrl)

        host.coroutineScope.launch(workDispatcher) {
            val result = seamlessAuthController.exchangeToken(
                destinationUrl = destinationUrl,
                seamlessAuthPartner = partner,
                onProgress = { progress ->
                    if (!host.isWebViewLoadingTracked) {
                        host.coroutineScope.launch(Dispatchers.Main.immediate) {
                            host.onTokenAuthProgress(progress)
                        }
                    }
                },
            )
            withContext(Dispatchers.Main.immediate) {
                when (result) {
                    is SeamlessAuthResult.Success -> loadResolvedUrl(result.url)
                    is SeamlessAuthResult.Failure -> loadResolvedUrl(result.fallbackUrl)
                }
            }
        }
    }

    fun retrySeamlessAuth() {
        val destinationUrl = lastDestinationUrl ?: return
        val partner = lastPartner ?: return
        startPendingSeamlessAuth(
            destinationUrl = destinationUrl,
            partner = partner,
            title = lastTitle,
        )
    }

    private fun loadResolvedUrl(resolvedUrl: String) {
        host.isWebViewLoadingTracked = false
        if (host.shouldAbortUrlLoad(resolvedUrl)) return

        val resolvedHeaders = host.resolveAuthHeaders(resolvedUrl)

        if (!isWebViewReady) {
            pendingResolvedUrl = resolvedUrl
            pendingResolvedHeaders = resolvedHeaders
            host.onResolvedUrlDeferred(resolvedUrl, resolvedHeaders)
            return
        }

        applyResolvedUrl(
            resolvedUrl = resolvedUrl,
            resolvedHeaders = resolvedHeaders,
        )
    }

    private fun applyResolvedUrl(
        resolvedUrl: String,
        resolvedHeaders: Map<String, String>,
    ) {
        host.onResolvedUrlApplied(
            resolvedUrl = resolvedUrl,
            headers = resolvedHeaders,
        )
        host.onDismissPartnerLoadingAnimation()
    }
}

@AssistedFactory
interface SeamlessAuthFlowCoordinatorFactory {
    fun create(host: SeamlessAuthFlowHost): SeamlessAuthFlowCoordinator
}

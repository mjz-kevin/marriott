package com.marriott.mrt.v10.features.web.base.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.features.web.PROGRESS_COMPLETE
import com.marriott.mrt.v10.features.web.PROGRESS_TOKEN_AUTH_COMPLETE
import com.marriott.mrt.v10.features.web.PendingSeamlessAuthStore
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthFlowCoordinator
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthFlowCoordinatorFactory
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthFlowHost
import com.marriott.mrt.v10.features.web.seamless_auth.getSeamlessAuthPartner
import com.marriott.mrt.v10.features.web.seamless_auth.isMiDidiWebViewUrl
import com.marriott.mrt.v10.features.web.toWebLoadingProgress
import kotlinx.coroutines.CoroutineScope

private const val ABOUT_BLANK_URL = "about:blank"

abstract class SeamlessAuthWebViewModel(
    protected val authManager: AuthManager,
    private val pendingSeamlessAuthStore: PendingSeamlessAuthStore,
    seamlessAuthFlowCoordinatorFactory: SeamlessAuthFlowCoordinatorFactory,
) : BaseWebViewModel(), SeamlessAuthFlowHost {

    override val coroutineScope: CoroutineScope
        get() = viewModelScope

    override var isWebViewLoadingTracked: Boolean = false

    private val seamlessAuthFlowCoordinator: SeamlessAuthFlowCoordinator by lazy {
        seamlessAuthFlowCoordinatorFactory.create(this)
    }

    protected fun consumePendingSeamlessAuthOr(
        title: String,
        onNormalLoad: () -> Unit,
    ) {
        if (!isUrlInitialized()) {
            this.title = title
            pendingSeamlessAuthStore.consume()?.let { pending ->
                seamlessAuthFlowCoordinator.startPendingSeamlessAuth(
                    destinationUrl = pending.destinationUrl,
                    partner = pending.partner,
                    title = title,
                )
            } ?: onNormalLoad()
        }
    }

    fun onWebViewReady() {
        seamlessAuthFlowCoordinator.onWebViewReady()
    }

    override fun onWebViewStartLoading(url: String) {
        if (this.url.isEmpty() || url.isBlank() || url == ABOUT_BLANK_URL) return
        isWebViewLoadingTracked = true
        dismissSeamlessLoadingOverlay()
    }

    override fun onWebViewLoadingProgress(progress: Int) {
        if (this.url.isEmpty()) return
        isWebViewLoadingTracked = true
        val mapped = if (progress >= PROGRESS_COMPLETE) PROGRESS_COMPLETE else progress.toWebLoadingProgress()
        updateState {
            copy(
                loadingProgress = mapped,
                showLoadingProgress = progress < PROGRESS_COMPLETE,
            )
        }
    }

    override fun resolveAuthHeaders(url: String): Map<String, String> =
        getSeamlessAuthPartner(url)
            ?.getAuthHeader(authManager = authManager)
            ?.let(::mapOf)
            ?: emptyMap()

    open override fun shouldAbortUrlLoad(url: String): Boolean = false

    override fun onPendingAuthStarted(destinationUrl: String, title: String) {
        url = ""
        headers = emptyMap()
        updateState {
            copy(
                url = "",
                headers = emptyMap(),
                title = title.ifEmpty { destinationUrl },
                loadingProgress = 0,
                showLoadingProgress = true,
            )
        }
    }

    override fun onTokenAuthProgress(progress: Int) {
        updateState {
            copy(
                loadingProgress = progress,
                showLoadingProgress = true,
            )
        }
    }

    override fun onResolvedUrlDeferred(resolvedUrl: String, headers: Map<String, String>) {
        updateState {
            copy(
                loadingProgress = PROGRESS_TOKEN_AUTH_COMPLETE,
                showLoadingProgress = true,
            )
        }
    }

    override fun onResolvedUrlApplied(resolvedUrl: String, headers: Map<String, String>) {
        url = resolvedUrl
        this.headers = headers
        updateState {
            copy(
                url = resolvedUrl,
                headers = headers,
                loadingProgress = PROGRESS_TOKEN_AUTH_COMPLETE,
                showLoadingProgress = true,
            )
        }
    }

    override fun onShowPartnerLoadingAnimation(destinationUrl: String) {
        applyLoadingAnimation(destinationUrl)
    }

    override fun onDismissPartnerLoadingAnimation() {
        dismissSeamlessLoadingOverlay()
    }

    override fun onWebViewLoadFailed(url: String) {
        if (!isMiDidiWebViewLoadFailure(url)) return
        updateState {
            copy(
                showGeneralError = true,
                showLoadingProgress = false,
            )
        }
    }

    override fun retryWebLoad() {
        val state = viewState.value
        if (state?.showGeneralError == true && isMiDidiWebViewUrl(url)) {
            updateState {
                copy(
                    showGeneralError = false,
                    showLoadingProgress = true,
                )
            }
            seamlessAuthFlowCoordinator.retrySeamlessAuth()
            return
        }
        super.retryWebLoad()
    }

    private fun isMiDidiWebViewLoadFailure(failedUrl: String): Boolean =
        isMiDidiWebViewUrl(url) || isMiDidiWebViewUrl(failedUrl)

    protected fun applyLoadingAnimation(destinationUrl: String) {
        sendEvent(
            BaseWebViewEvents.ApplyLoadingAnimation(
                programPartner = getSeamlessAuthPartner(destinationUrl),
                isVisible = true,
            ),
        )
    }

    private fun dismissSeamlessLoadingOverlay() {
        sendEvent(
            BaseWebViewEvents.ApplyLoadingAnimation(
                isVisible = false,
                programPartner = null,
            ),
        )
    }
}

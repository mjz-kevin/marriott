package com.marriott.mrt.v10.features.web.base.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.analytics.BaseAnalyticsContract
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.features.web.PROGRESS_COMPLETE
import com.marriott.mrt.v10.features.web.PROGRESS_TOKEN_AUTH_COMPLETE
import com.marriott.mrt.v10.features.web.PendingSeamlessAuthStore
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthFlowCoordinator
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthFlowCoordinatorFactory
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthFlowHost
import com.marriott.mrt.v10.features.web.seamless_auth.getSeamlessAuthPartner
import com.marriott.mrt.v10.features.web.toWebLoadingProgress
import kotlinx.coroutines.CoroutineScope

private const val ABOUT_BLANK_URL = "about:blank"

abstract class SeamlessAuthComposeWebViewModel<VS : HasSeamlessAuthState, E : Any, I : Any>(
    protected val authManager: AuthManager,
    private val pendingSeamlessAuthStore: PendingSeamlessAuthStore,
    seamlessAuthFlowCoordinatorFactory: SeamlessAuthFlowCoordinatorFactory,
    analytics: BaseAnalyticsContract? = null,
) : MarriottBaseComposeViewModel<VS, E, I>(analytics),
    SeamlessAuthFlowHost {

    override val coroutineScope: CoroutineScope
        get() = viewModelScope

    override var isWebViewLoadingTracked: Boolean = false

    protected var resolvedUrl: String = ""
    protected var resolvedHeaders: Map<String, String> = emptyMap()
    protected var lastFailedUrl: String? = null

    protected var recoveringFromError = false
    private var recoveryLoadStarted = false

    private var isSeamlessAuthInitialized = false

    private val seamlessAuthFlowCoordinator: SeamlessAuthFlowCoordinator by lazy {
        seamlessAuthFlowCoordinatorFactory.create(this)
    }

    protected abstract fun copySeamlessAuthState(
        state: VS,
        url: String? = state.url,
        headers: Map<String, String> = state.headers,
        title: String? = state.title,
        loadingProgress: Int = state.loadingProgress,
        showLoadingProgress: Boolean = state.showLoadingProgress,
        showGeneralError: Boolean = state.showGeneralError,
        showPartnerLoadingAnimation: Boolean = state.showPartnerLoadingAnimation,
        partnerLoadingAnimationRes: Int? = state.partnerLoadingAnimationRes,
    ): VS

    protected open fun partnerLoadingAnimationRes(destinationUrl: String): Int? = null

    protected fun consumePendingSeamlessAuthOr(
        title: String,
        onNormalLoad: () -> Unit,
    ) {
        if (isSeamlessAuthInitialized) return
        isSeamlessAuthInitialized = true
        pendingSeamlessAuthStore.consume()?.let { pending ->
            seamlessAuthFlowCoordinator.startPendingSeamlessAuth(
                destinationUrl = pending.destinationUrl,
                partner = pending.partner,
                title = title,
            )
        } ?: onNormalLoad()
    }

    fun onWebViewReady() {
        seamlessAuthFlowCoordinator.onWebViewReady()
    }

    override fun resolveAuthHeaders(url: String): Map<String, String> =
        getSeamlessAuthPartner(url)
            ?.getAuthHeader(authManager = authManager)
            ?.let(::mapOf)
            ?: emptyMap()

    open override fun shouldAbortUrlLoad(url: String): Boolean = false

    override fun onPendingAuthStarted(destinationUrl: String, title: String) {
        resolvedUrl = ""
        resolvedHeaders = emptyMap()
        updateState {
            copySeamlessAuthState(
                state = this,
                url = null,
                headers = emptyMap(),
                title = title.ifEmpty { destinationUrl },
                loadingProgress = 0,
                showLoadingProgress = true,
                showGeneralError = if (recoveringFromError) showGeneralError else false,
            )
        }
    }

    override fun onTokenAuthProgress(progress: Int) {
        updateState {
            copySeamlessAuthState(
                state = this,
                loadingProgress = progress,
                showLoadingProgress = true,
            )
        }
    }

    override fun onResolvedUrlDeferred(resolvedUrl: String, headers: Map<String, String>) {
        this.resolvedUrl = resolvedUrl
        this.resolvedHeaders = headers
        updateState {
            copySeamlessAuthState(
                state = this,
                loadingProgress = PROGRESS_TOKEN_AUTH_COMPLETE,
                showLoadingProgress = true,
            )
        }
    }

    override fun onResolvedUrlApplied(resolvedUrl: String, headers: Map<String, String>) {
        this.resolvedUrl = resolvedUrl
        this.resolvedHeaders = headers
        updateState {
            copySeamlessAuthState(
                state = this,
                url = resolvedUrl,
                headers = headers,
                loadingProgress = PROGRESS_TOKEN_AUTH_COMPLETE,
                showLoadingProgress = true,
            )
        }
    }

    override fun onShowPartnerLoadingAnimation(destinationUrl: String) {
        val animationRes = partnerLoadingAnimationRes(destinationUrl)
        updateState {
            copySeamlessAuthState(
                state = this,
                showPartnerLoadingAnimation = animationRes != null,
                partnerLoadingAnimationRes = animationRes,
                showGeneralError = if (animationRes != null) false else showGeneralError,
            )
        }
    }

    override fun onDismissPartnerLoadingAnimation() {
        updateState {
            copySeamlessAuthState(
                state = this,
                showPartnerLoadingAnimation = false,
                partnerLoadingAnimationRes = null,
            )
        }
    }

    protected fun markRecoveringFromError() {
        recoveringFromError = true
        recoveryLoadStarted = false
    }

    protected fun handleWebViewStartLoading(url: String) {
        if (currentState.url.isNullOrBlank() || url.isBlank() || url == ABOUT_BLANK_URL) return
        isWebViewLoadingTracked = true
        if (recoveringFromError) {
            recoveryLoadStarted = true
        }
        onDismissPartnerLoadingAnimation()
        updateState {
            copySeamlessAuthState(
                state = this,
                showLoadingProgress = true,
                loadingProgress = maxOf(loadingProgress, PROGRESS_TOKEN_AUTH_COMPLETE),
            )
        }
    }

    protected fun handleWebViewLoadingProgress(progress: Int) {
        if (currentState.url.isNullOrBlank()) return
        isWebViewLoadingTracked = true
        if (progress >= PROGRESS_COMPLETE) {
            updateState {
                copySeamlessAuthState(
                    state = this,
                    loadingProgress = PROGRESS_COMPLETE,
                    showLoadingProgress = false,
                )
            }
        } else {
            updateState {
                copySeamlessAuthState(
                    state = this,
                    loadingProgress = progress.toWebLoadingProgress(),
                    showLoadingProgress = true,
                )
            }
        }
    }

    protected fun handleWebViewFinishLoading() {
        onDismissPartnerLoadingAnimation()
    }

    protected fun handleWebViewLoadFailed(url: String) {
        recoveringFromError = false
        recoveryLoadStarted = false
        lastFailedUrl = url
        updateState {
            copySeamlessAuthState(
                state = this,
                showGeneralError = true,
                showLoadingProgress = false,
            )
        }
    }

    protected fun handleWebViewPageCommitVisible(url: String) {
        if (url == ABOUT_BLANK_URL) return

        val shouldDismissError = when {
            recoveringFromError && recoveryLoadStarted -> {
                recoveringFromError = false
                recoveryLoadStarted = false
                currentState.showGeneralError
            }
            currentState.showGeneralError && url != lastFailedUrl -> true
            else -> false
        }
        if (shouldDismissError) {
            lastFailedUrl = null
            updateState {
                copySeamlessAuthState(
                    state = this,
                    showGeneralError = false,
                )
            }
        }
    }

    protected fun shouldRetryViaSeamlessAuth(): Boolean {
        val candidateUrls = listOfNotNull(
            currentState.url?.takeIf { it.isNotBlank() },
            resolvedUrl.takeIf { it.isNotBlank() },
            lastFailedUrl?.takeIf { it.isNotBlank() },
        )
        return candidateUrls.any { getSeamlessAuthPartner(it) != null }
    }

    protected fun handleSeamlessAuthRetry(onNormalRetry: () -> Unit) {
        if (currentState.showGeneralError && shouldRetryViaSeamlessAuth()) {
            markRecoveringFromError()
            updateState {
                copySeamlessAuthState(
                    state = this,
                    showLoadingProgress = true,
                )
            }
            seamlessAuthFlowCoordinator.retrySeamlessAuth()
            return
        }
        onNormalRetry()
    }
}

package com.marriott.mrt.v10.features.web.base.jsbridge

import androidx.lifecycle.SavedStateHandle
import com.marriott.mrt.R
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.features.web.PendingSeamlessAuthStore
import com.marriott.mrt.v10.features.web.base.view.WebViewNavigationCommand
import com.marriott.mrt.v10.features.web.base.view_model.HasSeamlessAuthState
import com.marriott.mrt.v10.features.web.base.view_model.SeamlessAuthComposeWebViewModel
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthFlowCoordinatorFactory
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthPartner
import com.marriott.mrt.v10.features.web.seamless_auth.authErrorUrlWithFreshTimestamp
import com.marriott.mrt.v10.features.web.seamless_auth.getSeamlessAuthPartner
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

private const val ABOUT_BLANK_URL = "about:blank"

data class JsBridgeWebViewState(
    override val url: String? = null,
    override val headers: Map<String, String> = emptyMap(),
    override val title: String? = null,
    override val loadingProgress: Int = 0,
    override val showLoadingProgress: Boolean = false,
    override val showGeneralError: Boolean = false,
    val reloadKey: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val navigationCommand: WebViewNavigationCommand? = null,
    val navigationCommandId: Int = 0,
    override val showPartnerLoadingAnimation: Boolean = false,
    override val partnerLoadingAnimationRes: Int? = null,
    val showShareButton: Boolean = false,
) : HasSeamlessAuthState

sealed class JsBridgeWebViewEvent {
    data object NavigateBackEvent : JsBridgeWebViewEvent()
    data class OnJsBridgeHandlerCreated(val jsBridgeHandler: JsBridgeHandler) : JsBridgeWebViewEvent()
    data class OpenThirdPartyAppEvent(val url: String) : JsBridgeWebViewEvent()
    data class ShareUrlEvent(val url: String, val title: String) : JsBridgeWebViewEvent()
}

sealed class JsBridgeWebViewIntent {
    data object CloseIntent : JsBridgeWebViewIntent()
    data object GoBackIntent : JsBridgeWebViewIntent()
    data object GoForwardIntent : JsBridgeWebViewIntent()
    data object ShareIntent : JsBridgeWebViewIntent()
    data object RefreshIntent : JsBridgeWebViewIntent()
    data object RetryLoadIntent : JsBridgeWebViewIntent()
    data class OpenThirdPartyAppIntent(val url: String) : JsBridgeWebViewIntent()
    data class OnJsBridgeHandlerCreated(val jsBridgeHandler: JsBridgeHandler) : JsBridgeWebViewIntent()
    data class OnWebViewLoadingProgress(val progress: Int) : JsBridgeWebViewIntent()
    data class OnWebViewStartLoading(val url: String) : JsBridgeWebViewIntent()
    data object OnWebViewFinishLoading : JsBridgeWebViewIntent()
    data object OnWebViewReady : JsBridgeWebViewIntent()
    data class OnWebViewLoadFailed(val url: String) : JsBridgeWebViewIntent()
    data class OnWebViewPageCommitVisible(val url: String) : JsBridgeWebViewIntent()
    data class OnWebViewNavigationStateChanged(
        val canGoBack: Boolean,
        val canGoForward: Boolean,
    ) : JsBridgeWebViewIntent()
    data class OnWebViewTitleReceived(val title: String) : JsBridgeWebViewIntent()
    data object NavigationCommandConsumed : JsBridgeWebViewIntent()
}

@HiltViewModel
class JsBridgeWebViewViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    authManager: AuthManager,
    pendingSeamlessAuthStore: PendingSeamlessAuthStore,
    seamlessAuthFlowCoordinatorFactory: SeamlessAuthFlowCoordinatorFactory,
    analytics: JsBridgeWebViewAnalytics,
) : SeamlessAuthComposeWebViewModel<JsBridgeWebViewState, JsBridgeWebViewEvent, JsBridgeWebViewIntent>(
    authManager = authManager,
    pendingSeamlessAuthStore = pendingSeamlessAuthStore,
    seamlessAuthFlowCoordinatorFactory = seamlessAuthFlowCoordinatorFactory,
    analytics = analytics,
) {

    private var externalTitle: String? = null
    private var preferPageTitle: Boolean = false // whether to use HTML page title
    private var hasCompletedInitialLoad: Boolean = false // whether the first content load, include redirect.

    init {
        val args = JsBridgeWebViewFragmentArgs.fromSavedStateHandle(savedStateHandle)
        initializeFromArgs(
            url = args.url,
            title = args.title,
            showShareButton = args.showShareButton,
        )
    }

    private fun initializeFromArgs(
        url: String,
        title: String,
        showShareButton: Boolean,
    ) {
        externalTitle = title.takeIf { it.isNotEmpty() }
        preferPageTitle = externalTitle == null
        hasCompletedInitialLoad = false
        updateState { copy(showShareButton = showShareButton) }
        consumePendingSeamlessAuthOr(title = title) {
            resolvedUrl = url
            resolvedHeaders = resolveAuthHeaders(url)
            updateState {
                copy(
                    url = url,
                    headers = resolvedHeaders,
                    title = externalTitle ?: "",
                    loadingProgress = 0,
                    showLoadingProgress = url.isNotEmpty(),
                )
            }
            onShowPartnerLoadingAnimation(url)
        }
    }

    override fun buildInitialState() = JsBridgeWebViewState()

    override fun copySeamlessAuthState(
        state: JsBridgeWebViewState,
        url: String?,
        headers: Map<String, String>,
        title: String?,
        loadingProgress: Int,
        showLoadingProgress: Boolean,
        showGeneralError: Boolean,
        showPartnerLoadingAnimation: Boolean,
        partnerLoadingAnimationRes: Int?,
    ): JsBridgeWebViewState = state.copy(
        url = url,
        headers = headers,
        title = title,
        loadingProgress = loadingProgress,
        showLoadingProgress = showLoadingProgress,
        showGeneralError = showGeneralError,
        showPartnerLoadingAnimation = showPartnerLoadingAnimation,
        partnerLoadingAnimationRes = partnerLoadingAnimationRes,
    )

    override fun partnerLoadingAnimationRes(destinationUrl: String): Int? =
        when (getSeamlessAuthPartner(destinationUrl)) {
            SeamlessAuthPartner.HVMB -> R.raw.hvmb_loading
            else -> null
        }

    override fun processIntent(intent: JsBridgeWebViewIntent) {
        when (intent) {
            JsBridgeWebViewIntent.CloseIntent -> sendEvent(JsBridgeWebViewEvent.NavigateBackEvent)
            JsBridgeWebViewIntent.GoBackIntent -> setNavigationCommand(WebViewNavigationCommand.GoBack)
            JsBridgeWebViewIntent.GoForwardIntent -> setNavigationCommand(WebViewNavigationCommand.GoForward)
            JsBridgeWebViewIntent.ShareIntent -> handleShare()
            JsBridgeWebViewIntent.RefreshIntent -> handleRefresh()
            JsBridgeWebViewIntent.RetryLoadIntent -> handleRetryLoad()
            is JsBridgeWebViewIntent.OpenThirdPartyAppIntent -> sendEvent(
                JsBridgeWebViewEvent.OpenThirdPartyAppEvent(intent.url),
            )
            is JsBridgeWebViewIntent.OnJsBridgeHandlerCreated -> sendEvent(
                JsBridgeWebViewEvent.OnJsBridgeHandlerCreated(intent.jsBridgeHandler),
            )
            is JsBridgeWebViewIntent.OnWebViewLoadingProgress -> handleWebViewLoadingProgress(intent.progress)
            is JsBridgeWebViewIntent.OnWebViewStartLoading -> handleJsBridgeWebViewStartLoading(intent.url)
            is JsBridgeWebViewIntent.OnWebViewTitleReceived -> handleWebViewTitleReceived(intent.title)
            JsBridgeWebViewIntent.OnWebViewFinishLoading -> handleJsBridgeWebViewFinishLoading()
            JsBridgeWebViewIntent.OnWebViewReady -> onWebViewReady()
            is JsBridgeWebViewIntent.OnWebViewLoadFailed -> handleWebViewLoadFailed(intent.url)
            is JsBridgeWebViewIntent.OnWebViewPageCommitVisible -> handleWebViewPageCommitVisible(intent.url)
            is JsBridgeWebViewIntent.OnWebViewNavigationStateChanged -> updateState {
                copy(
                    canGoBack = intent.canGoBack,
                    canGoForward = intent.canGoForward,
                )
            }
            JsBridgeWebViewIntent.NavigationCommandConsumed -> updateState {
                copy(navigationCommand = null)
            }
        }
    }

    override fun onPendingAuthStarted(destinationUrl: String, title: String) {
        hasCompletedInitialLoad = false
        if (title.isNotEmpty()) {
            externalTitle = title
        }
        preferPageTitle = externalTitle == null
        resolvedUrl = ""
        resolvedHeaders = emptyMap()
        updateState {
            copySeamlessAuthState(
                state = this,
                url = null,
                headers = emptyMap(),
                title = externalTitle ?: "",
                loadingProgress = 0,
                showLoadingProgress = true,
                showGeneralError = if (recoveringFromError) showGeneralError else false,
            )
        }
    }

    override fun onResolvedUrlApplied(resolvedUrl: String, headers: Map<String, String>) {
        hasCompletedInitialLoad = false
        super.onResolvedUrlApplied(resolvedUrl, headers)
    }

    private fun handleJsBridgeWebViewStartLoading(url: String) {
        if (hasCompletedInitialLoad && url.isNotBlank() && url != ABOUT_BLANK_URL) {
            val currentUrl = currentState.url.orEmpty().ifBlank { resolvedUrl }
            if (url != currentUrl) {
                preferPageTitle = true
            }
        }
        handleWebViewStartLoading(url)
    }

    private fun handleJsBridgeWebViewFinishLoading() {
        if (!hasCompletedInitialLoad) {
            hasCompletedInitialLoad = true
        }
        handleWebViewFinishLoading()
    }

    private fun handleWebViewTitleReceived(title: String) {
        if (!preferPageTitle) return
        val normalizedTitle = title.trim()
        if (normalizedTitle.isBlank() || normalizedTitle == currentState.url) return
        updateState { copy(title = normalizedTitle) }
    }

    private fun setNavigationCommand(command: WebViewNavigationCommand) {
        updateState {
            copy(
                navigationCommand = command,
                navigationCommandId = navigationCommandId + 1,
            )
        }
    }

    private fun handleShare() {
        val shareUrl = currentState.url.orEmpty().ifBlank { resolvedUrl }
        if (shareUrl.isBlank()) return
        sendEvent(
            JsBridgeWebViewEvent.ShareUrlEvent(
                url = shareUrl,
                title = currentState.title.orEmpty(),
            ),
        )
    }

    private fun handleRefresh() {
        if (!currentState.showGeneralError) {
            setNavigationCommand(WebViewNavigationCommand.Refresh)
            return
        }
        val currentUrl = currentState.url.orEmpty().ifBlank { resolvedUrl }
        if (currentUrl.isBlank()) return
        markRecoveringFromError()
        updateState {
            copy(
                showLoadingProgress = true,
                reloadKey = reloadKey + 1,
            )
        }
    }

    private fun handleRetryLoad() {
        handleSeamlessAuthRetry {
            val currentUrl = currentState.url.orEmpty().ifBlank { resolvedUrl }
            if (currentUrl.isBlank()) return@handleSeamlessAuthRetry
            val retryUrl = authErrorUrlWithFreshTimestamp(currentUrl)
            resolvedUrl = retryUrl
            markRecoveringFromError()
            updateState {
                copy(
                    url = retryUrl,
                    headers = resolvedHeaders,
                    showLoadingProgress = true,
                    reloadKey = reloadKey + 1,
                )
            }
        }
    }
}

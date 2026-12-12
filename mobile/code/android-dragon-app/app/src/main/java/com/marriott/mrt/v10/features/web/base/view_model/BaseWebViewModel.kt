package com.marriott.mrt.v10.features.web.base.view_model

import android.net.Uri
import android.webkit.HttpAuthHandler
import androidx.annotation.VisibleForTesting
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.features.web.seamless_auth.authErrorUrlWithFreshTimestamp

abstract class BaseWebViewModel :
    MarriottBaseViewModel<BaseWebViewState, BaseWebViewEvents>(),
    WebViewEventCallback {

    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    val authRequiredHosts = listOf("swi-bpv.marriott", "uat02.marriott.com", "uat05.marriott.com")

    lateinit var url: String
    lateinit var title: String
    var headers: Map<String, String> = emptyMap()

    override fun buildInitialState(): BaseWebViewState =
            BaseWebViewState(
                    url = url,
                    headers = headers,
                    // If title is empty then use URL as title
                    title = if (title.isEmpty()) {
                        url
                    } else {
                        title
                    }
            )

    override fun onWebViewStartLoading(url: String) {
        // no-op
    }

    override fun onWebViewFinishLoading(url: String) {
        // This is still needed so other webviews like cobrand webview
        // Remove Lottie animation's visibility
        sendEvent(
                BaseWebViewEvents.ApplyLoadingAnimation(
                        isVisible = false,
                        programPartner = null
                )
        )
    }

    override fun onWebViewLoadingProgress(progress: Int) {
        // no-op
    }

    override fun onWebViewHistoryChanged(url: String, title: String?) {
        //no-op
    }

    override fun shouldOverrideUrlLoading(url: Uri): Boolean {
        return false
    }

    override fun onReceivedHttpAuthRequest(
            handler: HttpAuthHandler,
            host: String,
            realm: String
    ) {
        authRequiredHosts.forEach { authRequiredHost ->
            if (host.contains(authRequiredHost, true)) {
                handler.proceed("marriott", "!\$kD2bF7(f57#Y")
                return@forEach
            }
        }
    }

    override fun onWebViewLoadFailed(url: String) {
        // no-op
    }

    open fun retryWebLoad() {
        if (!isUrlInitialized() || url.isEmpty()) return
        url = authErrorUrlWithFreshTimestamp(url)
        updateState {
            copy(
                showGeneralError = false,
                showLoadingProgress = true,
                reloadKey = reloadKey + 1,
                url = url,
            )
        }
        sendEvent(BaseWebViewEvents.RetryWebLoad(url = url, headers = headers))
    }

    open fun close() {
        sendEvent(BaseWebViewEvents.Close)
    }

    open fun setData(url: String, title: String = "") {
        if (!isUrlInitialized()) {
            this.url = url
            this.title = title
        }
    }

    // This is needed for override of setData in StandardWebViewModel
    protected fun isUrlInitialized(): Boolean = this::url.isInitialized

}

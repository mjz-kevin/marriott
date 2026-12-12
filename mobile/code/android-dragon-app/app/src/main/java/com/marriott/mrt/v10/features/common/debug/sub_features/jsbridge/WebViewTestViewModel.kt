package com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge

import androidx.lifecycle.SavedStateHandle
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.v10.features.web.base.jsbridge.JsBridgeHandler
import com.marriott.mrt.v10.features.web.base.jsbridge.JsBridgeWebViewIntent

data class WebViewTestState(
    val url: String? = null,
    val title: String? = null,
)

sealed class WebViewTestEvent {
    object NavigateBackEvent : WebViewTestEvent()
    data class OnJsBridgeHandlerCreated(val jsBridgeHandler: JsBridgeHandler) : WebViewTestEvent()
}

class WebViewTestViewModel(private val savedStateHandle: SavedStateHandle) :
    MarriottBaseComposeViewModel<WebViewTestState, WebViewTestEvent, JsBridgeWebViewIntent>() {

    init {
        val args = WebViewTestFragmentArgs.fromSavedStateHandle(savedStateHandle)
        updateWebViewTestState(args)
    }

    private fun updateWebViewTestState(args: WebViewTestFragmentArgs) {
        updateState {
            copy(
                url = args.url,
                title = args.title
            )
        }
    }

    override fun buildInitialState() = WebViewTestState()

    override fun processIntent(
        intent: JsBridgeWebViewIntent
    ) {
        when (intent) {
            JsBridgeWebViewIntent.CloseIntent -> sendEvent(WebViewTestEvent.NavigateBackEvent)
            is JsBridgeWebViewIntent.OnJsBridgeHandlerCreated -> sendEvent(
                WebViewTestEvent.OnJsBridgeHandlerCreated(intent.jsBridgeHandler)
            )
            is JsBridgeWebViewIntent.OnWebViewLoadingProgress,
            is JsBridgeWebViewIntent.OnWebViewStartLoading,
            is JsBridgeWebViewIntent.OnWebViewTitleReceived,
            JsBridgeWebViewIntent.OnWebViewFinishLoading,
            JsBridgeWebViewIntent.OnWebViewReady -> Unit
            else -> Unit
        }
    }
}

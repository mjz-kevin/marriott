package com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.v10.features.web.base.jsbridge.JsBridgeWebViewIntent
import com.marriott.mrt.v10.features.web.base.view.ComposeWebView

object WebViewTestUI : BaseComposeUI<WebViewTestState, JsBridgeWebViewIntent>() {

    @Composable
    override fun BuildUI(
        state: WebViewTestState,
        processIntent: (JsBridgeWebViewIntent) -> Unit
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (state.url.isNullOrBlank()) {
                Text(
                    text = "web view url is invalid",
                    textSize = Text.Size.LARGE,
                    type = Text.Type.TITLE
                )
            } else {
                ComposeWebView(state.url, processIntent = processIntent)
            }
        }
    }
}

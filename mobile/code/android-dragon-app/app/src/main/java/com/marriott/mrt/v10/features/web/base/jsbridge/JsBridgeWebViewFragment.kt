package com.marriott.mrt.v10.features.web.base.jsbridge

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.core.extensions.startShareIntent
import com.marriott.mrt.v10.core.actionable_share.ActionableShareReceiver
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.web.base.WebViewStorageCleaner
import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.AATrackingPlugin
import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.OpenDeeplinkPlugin
import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.OpenWebPlugin
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class JsBridgeWebViewFragment : MarriottBaseViewModelComposableFragmentV2<JsBridgeWebViewViewModel>() {

    override val viewModel: JsBridgeWebViewViewModel by viewModels()

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    @Inject
    lateinit var webController: WebController

    @Inject
    lateinit var webViewStorageCleaner: WebViewStorageCleaner

    @Composable
    override fun Content() {
        JsBridgeWebViewUI.BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        webViewStorageCleaner.clearAll()
        addOnBackPressedDispatcher()
        viewModel.observeEvents(lifecycle) { event ->
            when (event) {
                JsBridgeWebViewEvent.NavigateBackEvent -> close()
                is JsBridgeWebViewEvent.OnJsBridgeHandlerCreated -> onJsBridgeHandlerCreated(event.jsBridgeHandler)
                is JsBridgeWebViewEvent.OpenThirdPartyAppEvent -> webController.openThirdPartyApp(
                    fragment = this,
                    urlStr = event.url,
                )
                is JsBridgeWebViewEvent.ShareUrlEvent -> requireContext().startShareIntent(
                    text = event.url,
                    subject = event.title,
                    broadcastReceiver = ActionableShareReceiver(),
                )
            }
        }
    }

    private fun addOnBackPressedDispatcher() {
        requireActivity().onBackPressedDispatcher.addCallback(
            owner = viewLifecycleOwner,
            onBackPressedCallback = object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (viewModel.currentState.canGoBack) {
                        viewModel.processIntent(JsBridgeWebViewIntent.GoBackIntent)
                    } else {
                        close()
                    }
                }
            },
        )
    }

    private fun close() {
        findNavController().popBackStack()
    }

    private fun onJsBridgeHandlerCreated(jsBridgeHandler: JsBridgeHandler) {
        jsBridgeHandler.registerPlugin(
            OpenDeeplinkPlugin(
                fragment = this,
                webController = webController,
                needPopBack = true,
            )
        )
        jsBridgeHandler.registerPlugin(
            OpenWebPlugin(
                fragment = this,
                webController = webController,
                needPopBack = true,
            )
        )
        jsBridgeHandler.registerPlugin(AATrackingPlugin(viewModel.baseAnalytics as? BaseAnalytics, webController))
    }
}

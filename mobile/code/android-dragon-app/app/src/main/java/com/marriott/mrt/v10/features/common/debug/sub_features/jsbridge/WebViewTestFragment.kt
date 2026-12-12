package com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge.plugins.GetDeviceInfoPlugin
import com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge.plugins.GetLocationPlugin
import com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge.plugins.GetStoragePlugin
import com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge.plugins.OpenCameraPlugin
import com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge.plugins.SetStoragePlugin
import com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge.plugins.SharePlugin
import com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge.plugins.ShowToastPlugin
import com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge.plugins.VibratePlugin
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.web.base.jsbridge.JsBridgeHandler
import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.AATrackingPlugin
import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.OpenDeeplinkPlugin
import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.OpenWebPlugin
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class WebViewTestFragment : MarriottBaseViewModelComposableFragmentV2<WebViewTestViewModel>() {
    override val viewModel: WebViewTestViewModel by viewModels()

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    @Inject
    lateinit var webController: WebController

    @Composable
    override fun Content() {
        WebViewTestUI.BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycle) {
            when (it) {
                is WebViewTestEvent.NavigateBackEvent -> navigateBack()
                is WebViewTestEvent.OnJsBridgeHandlerCreated -> onJsBridgeHandlerCreated(it.jsBridgeHandler)
            }
        }
    }

    private fun onJsBridgeHandlerCreated(jsBridgeHandler: JsBridgeHandler) {
        val plugins = listOf(
            GetDeviceInfoPlugin(context),
            GetLocationPlugin(),
            GetStoragePlugin(context),
            OpenCameraPlugin(),
            SetStoragePlugin(context),
            SharePlugin(context),
            ShowToastPlugin(context),
            VibratePlugin(context),
            OpenDeeplinkPlugin(
                fragment = this,
                webController = webController,
                needPopBack = true,
            ),
            OpenWebPlugin(
                fragment = this,
                webController = webController,
                needPopBack = true,
            ),
            AATrackingPlugin(viewModel.baseAnalytics as? BaseAnalytics, webController)
        )

        plugins.forEach {
            jsBridgeHandler.registerPlugin(it)
        }
    }
}

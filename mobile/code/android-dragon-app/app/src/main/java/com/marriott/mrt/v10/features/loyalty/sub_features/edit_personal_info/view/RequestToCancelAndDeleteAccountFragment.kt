package com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.RequestToCancelAndDeleteAccountView
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model.RequestToCancelAndDeleteAccountViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model.RequestToCancelAndDeleteEvents
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.web.standard.view.StandardWebViewFragmentArgs
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class RequestToCancelAndDeleteAccountFragment :
        MarriottBaseComposeFragment<RequestToCancelAndDeleteAccountViewModel>() {

    override val viewModel: RequestToCancelAndDeleteAccountViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    override fun getSignInDestinationId() = R.id.myAccountSignedOutFragment

    @Composable
    override fun Content() {
        RequestToCancelAndDeleteAccountView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                RequestToCancelAndDeleteEvents.NavigateBackEvent -> navigateBack()
                is RequestToCancelAndDeleteEvents.NavigateToVisitHelpCenter -> openLinkInWebView(event.url)
                is RequestToCancelAndDeleteEvents.NavigateToCancelAccount -> openLinkInWebView(event.url)
                is RequestToCancelAndDeleteEvents.NavigateToDeleteAccount -> openLinkInWebView(event.url)
                is RequestToCancelAndDeleteEvents.NavigateToDialer -> safeNavigateToDialer(event.phoneNumber)
            }
        }
    }

    private fun openLinkInWebView(url: String) {
        webController.openWeb(url, activity) { destinationUrl ->
            findNavController().navigateSafeNestedGraph(
                    R.id.sign_in,
                    R.id.webViewFragment,
                    StandardWebViewFragmentArgs(
                            url = destinationUrl
                    ).toBundle()
            )
        }
    }
}

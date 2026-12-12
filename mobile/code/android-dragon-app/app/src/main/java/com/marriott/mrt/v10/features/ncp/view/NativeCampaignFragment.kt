package com.marriott.mrt.v10.features.ncp.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.ncp.view_model.NativeCampaignEvent
import com.marriott.mrt.v10.features.ncp.view_model.NativeCampaignViewModel
import com.marriott.mrt.v10.features.web.WebController
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class NativeCampaignFragment : MarriottBaseComposeFragment<NativeCampaignViewModel>() {

    override val viewModel: NativeCampaignViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    @Composable
    override fun Content() {
        NativeCampaignPage(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                NativeCampaignEvent.NavigateBackEvent -> navigateBack()
                is NativeCampaignEvent.NavigateToWeb -> navigateToWeb(event.url, event.title)
                is NativeCampaignEvent.DisplayErrorMessage -> displayErrorMessage(
                        errorMessage = event.message,
                        dismissButtonTextResId = R.string.GENERAL_IGNORE_BUTTON
                )
            }
        }
    }

    private fun navigateToWeb(url: String, title: String? = null) {
        webController.openWeb(urlStr = url, fragment = this, title = title.orEmpty())
    }

    override fun getSignInDestinationId(): Int = DESTINATION_NO_SIGN_IN_REQUIRED

}
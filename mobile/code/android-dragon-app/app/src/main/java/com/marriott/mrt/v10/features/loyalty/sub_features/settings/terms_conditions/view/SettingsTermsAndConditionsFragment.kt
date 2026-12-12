package com.marriott.mrt.v10.features.loyalty.sub_features.settings.terms_conditions.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.terms_conditions.view_model.SettingsTermsAndConditionsEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.terms_conditions.view_model.SettingsTermsAndConditionsViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SettingsTermsAndConditionsFragment :
        MarriottBaseComposeFragment<SettingsTermsAndConditionsViewModel>() {

    override val viewModel: SettingsTermsAndConditionsViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    @Composable
    override fun Content() {
        SettingsTermsAndConditionsView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                SettingsTermsAndConditionsEvents.NavigateBack -> navigateBack()
                is SettingsTermsAndConditionsEvents.NavigateToTermsAndConditions -> {
                    event.url.let {
                        webController.openWeb(event.url, activity) { url ->
                            findNavController().navigateSafe(
                                    SettingsTermsAndConditionsFragmentDirections.actionTermsAndConditionsFragmentToWebViewFragment(
                                            url
                                    )
                            )
                        }
                    }
                }
            }
        }
    }

    override fun getSignInDestinationId(): Int = DESTINATION_NO_SIGN_IN_REQUIRED

}

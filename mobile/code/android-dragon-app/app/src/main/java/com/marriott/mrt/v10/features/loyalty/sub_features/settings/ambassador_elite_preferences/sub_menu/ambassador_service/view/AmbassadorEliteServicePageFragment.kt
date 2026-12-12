package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.ambassador_service.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.ambassador_service.view_model.AmbassadorEliteServicePageEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.ambassador_service.view_model.AmbassadorEliteServicePageViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view.AmbassadorElitePreferencesLandingFragment
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment contains the UI for [AmbassadorEliteServicePageFragment] screen
 * Invision Link : @see [this](https://marriott.invisionapp.com/console/N.App-Redesign---Loyalty-ckqn0bnyt7gzh01v2q5lyyey3/clbeib1b600f2011w4p3lec1t/inspect)
 *
 */
@AndroidEntryPoint
class AmbassadorEliteServicePageFragment :
    MarriottBaseComposeFragment<AmbassadorEliteServicePageViewModel>() {

    override val viewModel: AmbassadorEliteServicePageViewModel by viewModels()

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    @Composable
    override fun Content() {
        AmbassadorEliteServicePageView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is AmbassadorEliteServicePageEvent.BackEvent -> findNavController().navigateUp()
                is AmbassadorEliteServicePageEvent.ShowErrorEvent -> displayErrorMessage(
                        errorMessage = it.errorMessage,
                        navigateBack = false
                )

                is AmbassadorEliteServicePageEvent.ShowSuccessEvent -> displaySuccessMessage()
            }
        }

        // For Jetpack Compose conversion: This cannot be removed until Compose navigation is used.
        // Reason: A composable BackHandler would be triggered by calling navigateBack() (implemented in onViewCreated)
        activity?.onBackPressedDispatcher?.addCallback(
                viewLifecycleOwner,
                object : androidx.activity.OnBackPressedCallback(true) {
                    override fun handleOnBackPressed() {
                        isEnabled = false
                        viewModel.onBackClicked()
                    }
                }
        )
    }

    private fun displaySuccessMessage() {
        findNavController().setNavigationResult(
                AmbassadorElitePreferencesLandingFragment.AMBASSADOR_PREFERENCES_UPDATE_RESULT,
                true
        )
        findNavController().navigateUp()
    }
}

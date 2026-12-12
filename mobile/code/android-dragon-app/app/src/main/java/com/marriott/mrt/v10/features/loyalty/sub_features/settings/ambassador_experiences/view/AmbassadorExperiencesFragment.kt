package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_experiences.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view.AmbassadorElitePreferencesLandingFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_experiences.view_model.AmbassadorExperiencesEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_experiences.view_model.AmbassadorExperiencesViewModel
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment which contains the UI for Ambassador Experiences Screen
 *
 * https://marriott.invisionapp.com/console/N.App-Redesign---Loyalty-ckqn0bnyt7gzh01v2q5lyyey3/clb2br8in05iw013a5ps46n83/play
 */
@AndroidEntryPoint
class AmbassadorExperiencesFragment : MarriottBaseComposeFragment<AmbassadorExperiencesViewModel>() {

    override val viewModel: AmbassadorExperiencesViewModel by viewModels()

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    @Composable
    override fun Content() {
        AmbassadorExperiencesView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(
                lifecycleScope
        ) { event ->
            when (event) {
                AmbassadorExperiencesEvent.NavigateBackEvent -> findNavController().navigateUp()
                AmbassadorExperiencesEvent.ShowSuccessEvent -> sendSuccessStatus()
                is AmbassadorExperiencesEvent.ShowErrorEvent -> displayErrorMessage(errorMessage = event.errorMessage)
                AmbassadorExperiencesEvent.NavigateBackWhenNoPrefsSelectedEvent -> findNavController().navigateUp()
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

    private fun sendSuccessStatus() {
        findNavController().setNavigationResult(
                AmbassadorElitePreferencesLandingFragment.AMBASSADOR_PREFERENCES_UPDATE_RESULT,
                true
        )
        findNavController().navigateUp()
    }

}

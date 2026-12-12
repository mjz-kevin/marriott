package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.res.stringResource
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.CPOptedOutPersonalizationViewModel.Companion.AMBASSADOR_ELITE_PAGE_SOURCE
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view_model.AmbassadorElitePreferencesEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view_model.AmbassadorElitePreferencesLandingViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view.GPCPreferencesView
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment contains the UI for [AmbassadorElitePreferencesLandingFragment] screen
 * Invision Link : @see [this](https://marriott.invisionapp.com/console/N.App-Redesign---Loyalty-ckqn0bnyt7gzh01v2q5lyyey3/cla76ve2t01bk01116rr7djwp/inspect)
 *
 */
@AndroidEntryPoint
class AmbassadorElitePreferencesLandingFragment :
        MarriottBaseComposeFragment<AmbassadorElitePreferencesLandingViewModel>() {

    companion object {
        const val AMBASSADOR_PREFERENCES_UPDATE_RESULT = "AMBASSADOR_PREFERENCES_UPDATE_RESULT"
    }

    override val viewModel: AmbassadorElitePreferencesLandingViewModel by viewModels()

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    @Composable
    override fun Content() {
        val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

        GPCPreferencesView(
                title = stringResource(R.string.PROFILE_HEADER_AMBASSADOR_ELITE_PREFERENCES),
                subTitle = stringResource(R.string.AMBASSADOR_ELITE_PREFERENCES_SUB_TITLE),
                preferences = state.preferenceList,
                skeletonLoadingPreferences = if (state.showSkeletonLoader) state.preferenceList else null,
                onUpClicked = { viewModel.onBackNavigation() }
        ) {
            viewModel.onAmbassadorElitePreferencesItemClick(it.labelResId)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is AmbassadorElitePreferencesEvent.BackEvent -> {
                    findNavController().navigateUp()
                }

                is AmbassadorElitePreferencesEvent.NavigateToAmbassadorElitePersonalInfoPreferences -> navigateToAmbassadorElitePersonalInfoPreferences()
                is AmbassadorElitePreferencesEvent.NavigateToAmbassadorEliteAmbassadorServicesPreferences -> navigateToAmbassadorEliteAmbassadorServicesPreferences()
                is AmbassadorElitePreferencesEvent.NavigateToAmbassadorEliteExperiencesPreferences -> navigateToAmbassadorEliteExperiencesPreferences()
                is AmbassadorElitePreferencesEvent.NavigateToOptOutPersonalizationNudgeDialog -> navigateToOptOutPersonalizationNudgeDialog()
            }
        }

        findNavController().getNavigationResult<Boolean>(AMBASSADOR_PREFERENCES_UPDATE_RESULT)
                ?.observe(viewLifecycleOwner) { isUpdated ->
                    if (isUpdated) {
                        showMessageSnackbarWithUserDismiss(resources.getString(
                                R.string.AMBASSADOR_PREFERENCES_SUCCESS_MESSAGE
                        ))
                    }
                    findNavController().removeNavigationResult<Boolean>(AMBASSADOR_PREFERENCES_UPDATE_RESULT)
                }
    }

    /**
     * This function responsible for Navigate to Ambassador Elite [Personal Info Preferences Screen]
     */
    private fun navigateToAmbassadorElitePersonalInfoPreferences() {
        findNavController().navigateSafe(
                AmbassadorElitePreferencesLandingFragmentDirections.actionAmbassadorElitePreferencesLandingFragmentToAmbassadorPersonalInfoFragment()
        )
    }

    /**
     * This function responsible for Navigate to Ambassador Elite [Ambassador Services Preferences Screen]
     */
    private fun navigateToAmbassadorEliteAmbassadorServicesPreferences() {
        findNavController().navigateSafe(
                AmbassadorElitePreferencesLandingFragmentDirections.actionAmbassadorElitePreferencesLandingFragmentToAmbassadorEliteServicePageFragment()
        )
    }

    /**
     * This function responsible for Navigate to Ambassador Elite [Experiences Preferences Screen]
     */
    private fun navigateToAmbassadorEliteExperiencesPreferences() {
        findNavController().navigateSafe(
                AmbassadorElitePreferencesLandingFragmentDirections.actionAmbassadorElitePreferencesLandingFragmentToAmbassadorExperiencesFragment()
        )
    }

    private fun navigateToOptOutPersonalizationNudgeDialog() {
        findNavController().navigateSafe(
                AmbassadorElitePreferencesLandingFragmentDirections.actionAmbassadorElitePreferencesLandingFragmentToCpOptOutPersonalizationBottomSheetFragment(
                        pageSource = AMBASSADOR_ELITE_PAGE_SOURCE
                )
        )
    }

}

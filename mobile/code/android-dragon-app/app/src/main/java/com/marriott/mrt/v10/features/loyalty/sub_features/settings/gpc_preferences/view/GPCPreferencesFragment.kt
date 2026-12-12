package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.res.stringResource
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.CPOptedOutPersonalizationViewModel.Companion.GPC_PREFERENCES_PAGE_SOURCE
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GPCPreferencesFragment : MarriottBaseComposeFragment<GPCPreferencesViewModel>() {

    override val viewModel: GPCPreferencesViewModel by viewModels()

    val args: GPCPreferencesFragmentArgs by navArgs()

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    @Composable
    override fun Content() {
        val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
        GPCPreferencesView(
                state.title, state.list, state.subTitle.let { stringResource(it) }, onUpClicked = {
                    viewModel.onBackClicked()
        }) {
            viewModel.onPickerTileClicked(it.labelResId)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //Set labelResId when we deeplink using uri based on fid
        val deepLinkQuery = activity?.intent?.data?.query
        val labelResId = when {
            deepLinkQuery?.contains(DeepLinkConstants.Param.INTEREST_AND_HOBBIES) == true -> {
                R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES
            }

            deepLinkQuery?.contains(DeepLinkConstants.Param.FOOD_AND_BEVERAGES) == true -> {
                R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES
            }

            else -> args.labelResId
        }

        viewModel.getLabel(labelResId)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                GPCPreferencesEvent.BackEvent -> {
                    navigateBack()
                }

                is GPCPreferencesEvent.NavigateToSubScreen -> {
                    navigateToRespectiveGPCSubScreen(it.labelResId)
                }

                is GPCPreferencesEvent.NavigateToOptOutPersonalizationNudgeDialog -> navigateToOptOutPersonalizationNudgeDialog()
                is GPCPreferencesEvent.ShowErrorEvent -> it.errorMessage?.let { showAlertSnackbarWithUserDismiss(it) }
            }
        }
    }

    /**
     * Navigate to respective GPC SubScreen by using
     * @param labelResId to check the condition
     */
    private fun navigateToRespectiveGPCSubScreen(labelResId: Int) {
        when (labelResId) {
            R.string.GPC_SPA_TITLE, R.string.GPC_GOLF_TITLE, R.string.GPC_SPA_WELLNESS_TITLE -> {
                findNavController().navigateSafe(
                        GPCPreferencesFragmentDirections.actionGpcPreferencesFragmentToGpcPreferencesRadioFragment(
                                titleRes = labelResId
                        )
                )
            }

            R.string.GPC_ACTIVITIES_TITLE, R.string.GPC_FITNESS_TITLE, R.string.GPC_DIETARY_TITLE, R.string.GPC_HOBBIES_TITLE,
            R.string.GPC_FOOD_TITLE, R.string.GPC_DIETARY_PREFERENCES_TITLE, R.string.GPC_BEVERAGE_TITLE, R.string.GPC_ALCO_BEVERAGE_TITLE -> {
                findNavController().navigateSafe(
                        GPCPreferencesFragmentDirections.actionGpcPreferencesFragmentToGpcPreferencesGridFragment(
                                titleRes = labelResId
                        )
                )
            }
        }
    }

    private fun navigateToOptOutPersonalizationNudgeDialog() {
        findNavController().navigateSafe(
                GPCPreferencesFragmentDirections.actionGpcPreferencesFragmentToCpOptOutPersonalizationBottomSheetFragment(
                        pageSource = GPC_PREFERENCES_PAGE_SOURCE
                )
        )
    }
}

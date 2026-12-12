package com.marriott.mrt.v10.features.loyalty.account_hub.preferences.view

import android.os.Bundle
import android.view.View
import androidx.compose.material3.SnackbarDuration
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
import com.marriott.mrt.v10.features.loyalty.account_hub.preferences.view_model.AccountHubPreferencesEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.preferences.view_model.AccountHubPreferencesViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.view.AccountHubFragmentDirections
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view.GPCPreferencesView
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesItem
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AccountHubPreferencesFragment :
    MarriottBaseComposeFragment<AccountHubPreferencesViewModel>() {
    companion object {
        const val PREFERENCES_SAVED_RESULT = "PREFERENCES_SAVED_RESULT"
    }

    override val viewModel: AccountHubPreferencesViewModel by viewModels()

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    @Composable
    override fun Content() {
        val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

        GPCPreferencesView(
                title = stringResource(R.string.PROFILE_HEADER_PREFERENCE),
                preferences = state.preferenceItems,
                onUpClicked = { viewModel.onBackButtonClicked() }
        ) {
            viewModel.onPreferencesItemClicked(it)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is AccountHubPreferencesEvent.PreferencesTileClicked -> {
                    navigateToPreferenceDetailPage(it.item)
                }

                is AccountHubPreferencesEvent.OnBackClicked -> {
                    navigateBack()
                }

                is AccountHubPreferencesEvent.NavigateToKrPreferences -> navigateToKrPreferences(
                        it.navigateTo,
                        it.labelResId
                )
            }
        }
        handleResultListeners()
    }

    private fun navigateToKrPreferences(navigateTo: String, labelResId: Int) {
        findNavController().navigateSafe(
                AccountHubFragmentDirections.actionPreferencesFragmentToKrPreferenceConsentDialogFragment(
                        navigateTo = navigateTo,
                        labelResId = labelResId
                )
        )
    }

    private fun navigateToPreferenceDetailPage(preferencesItem: GPCPreferencesItem) {
        when (preferencesItem.labelResId) {
            R.string.PROFILE_HEADER_ITEM_EARN_REWARDS -> {
                findNavController().navigateSafe(
                        AccountHubFragmentDirections.actionPreferencesFragmentToEarnPreferencesFragment()
                )
            }

            R.string.PROFILE_HEADER_ITEM_AMBASSADOR -> {
                findNavController().navigateSafe(
                        AccountHubFragmentDirections.actionPreferencesFragmentToAmbassadorElitePreferencesLandingFragment()
                )
            }

            R.string.FOLIO_DELIVERY_MENU_ITEM -> {
                findNavController().navigateSafe(
                        AccountHubPreferencesFragmentDirections.actionGpcPreferencesFragmentToGpcPreferencesRadioFragment(titleRes = preferencesItem.labelResId)
                )
            }

            R.string.PROFILE_HEADER_ITEM_COMMUNICATIONS -> {
                findNavController().navigateSafe(
                        AccountHubFragmentDirections.actionPreferencesFragmentToCommunicationPreferencesFragment()
                )
            }

            R.string.PROFILE_HEADER_ITEM_ROOM_STAY -> {
                findNavController().navigateSafe(
                        AccountHubFragmentDirections.actionPreferencesFragmentToRoomPreferencesFragment()
                )
            }

            else -> {
                findNavController().navigateSafe(
                        AccountHubFragmentDirections.actionPreferencesFragmentToGpcPreferencesFragment(
                                labelResId = preferencesItem.labelResId
                        )
                )
            }
        }
    }

    private fun handleResultListeners() {
        findNavController().getNavigationResult<String>(PREFERENCES_SAVED_RESULT)?.observe(
                viewLifecycleOwner
        ) { displayMessage ->
            findNavController().removeNavigationResult<String>(PREFERENCES_SAVED_RESULT)
            showMessageSnackbarWithUserDismiss(displayMessage, SnackbarDuration.Short)
        }
    }

}

package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.grid_component.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.res.stringResource
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.grid_component.view_model.GPCPreferencesGridItemEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.grid_component.view_model.GPCPreferencesGridViewModel
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GPCPreferencesGridFragment : MarriottBaseComposeFragment<GPCPreferencesGridViewModel>() {

    private val args by navArgs<GPCPreferencesGridFragmentArgs>()

    override val viewModel: GPCPreferencesGridViewModel by viewModels()

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    @Composable
    override fun Content() {
        val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
        GPCPreferencesGridView(
                stringResource(state.titleResId),
                state.list,
                state.subTitleResId?.let { stringResource(it) },
                isLoading = state.isSaveButtonLoading,
                onUpClicked = { viewModel.onBackClicked() },
                onItemClicked = {
                    viewModel.onTileItemSelected(it)
                },
                onSaveClicked = {
                    viewModel.onSaveButtonClicked()
                }
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is GPCPreferencesGridItemEvents.BackEvents -> navigateBack()
                is GPCPreferencesGridItemEvents.GridTileListEvents -> {
                    /**
                     * After selecting multiple items and once saved then
                     * all selected items list will return here as `it.gridTileList`
                     * this list could be required during GQL integration to save the multiple preferences into the server.
                     */
                }

                is GPCPreferencesGridItemEvents.ShowErrorEvent -> it.errorMessage?.let { message ->
                    showAlertSnackbarWithUserDismiss(message)
                }

                is GPCPreferencesGridItemEvents.ShowSuccessEvent -> displaySuccessMessage(
                        it.successMessage
                )
            }
        }
        viewModel.buildScreenDetails(args.titleRes)
    }

    private fun displaySuccessMessage(msg: String?) {
        navigateBack()
        msg?.let {
            (activity as? MainActivity)?.mainCoordinatorLayout?.let { view ->
                MRTSnackbar.makeMessageWithUserDismiss(view, msg).show()
            }
        }
    }

}

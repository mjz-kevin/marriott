package com.marriott.mrt.v10.features.loyalty.sub_features.settings.earn_preferences.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.earn_preferences.view_model.EarnPreferencesEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.earn_preferences.view_model.EarnPreferencesViewModel
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EarnPreferencesFragment :
        MarriottBaseComposeFragment<EarnPreferencesViewModel>() {

    override val viewModel: EarnPreferencesViewModel by viewModels()

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    @Composable
    override fun Content() {
        EarnPreferencesView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                EarnPreferencesEvents.NavigateBack -> navigateBack()
                is EarnPreferencesEvents.ShowErrorEvent -> it.errorMessage?.let { message ->
                    showAlertSnackbarWithUserDismiss(message)
                }
                is EarnPreferencesEvents.ShowSuccessEvent -> displaySuccessMessage(it.successMessage)
            }
        }

    }

    private fun displaySuccessMessage(msg: String?) {
        navigateBack()
        msg?.let {
            (activity as? MainActivity)?.mainCoordinatorLayout?.let { view ->
                MRTSnackbar.makeMessageWithUserDismiss(view, msg, Snackbar.LENGTH_SHORT).show()
            }
        }
    }
}

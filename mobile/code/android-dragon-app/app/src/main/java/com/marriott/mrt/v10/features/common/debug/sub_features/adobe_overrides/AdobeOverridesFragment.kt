package com.marriott.mrt.v10.features.common.debug.sub_features.adobe_overrides

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.FragmentAdobeOverrideMenu10Binding
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.features.common.debug.sub_features.adobe_overrides.view_model.AdobeOverrideEvents
import com.marriott.mrt.v10.features.common.debug.sub_features.adobe_overrides.view_model.AdobeOverridesViewModel
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AdobeOverridesFragment : MarriottBaseViewDataBindingFragment<FragmentAdobeOverrideMenu10Binding, AdobeOverridesViewModel>() {

    override val viewModel: AdobeOverridesViewModel by viewModels()

    override fun bindingInflater(): Inflater<FragmentAdobeOverrideMenu10Binding> =
            FragmentAdobeOverrideMenu10Binding::inflate

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                AdobeOverrideEvents.NavigateBack -> navigateBack()
                AdobeOverrideEvents.ShowRestartApp -> MRTSnackbar.makeMessageWithUserDismiss(
                        binding.root,
                        "Configurations Updated. Restart to Apply.",
                )
                        .addAction("Restart") { restartApp() }
                        .show()
            }
        }
    }

    private fun restartApp() {
        context?.let { context ->
            context.packageManager.getLaunchIntentForPackage(context.packageName)?.let { intent ->
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                context.startActivity(intent)
                Runtime.getRuntime().exit(0)
            }
        }
    }
}

package com.marriott.mrt.v10.features.common.kill_switch

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.PlatformFragmentKillSwitch10Binding
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.core.util.DeviceUtils.Intents
import com.marriott.mrt.v10.features.common.splash_screen.MainSplashScreenActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * Screen the user will be navigated to when the kill switch it turned on.
 */
@AndroidEntryPoint
class KillSwitchFragment :
        MarriottBaseViewDataBindingFragment<PlatformFragmentKillSwitch10Binding, KillSwitchViewModel>() {

    override val viewModel: KillSwitchViewModel by viewModels()

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun bindingInflater(): Inflater<PlatformFragmentKillSwitch10Binding> =
            PlatformFragmentKillSwitch10Binding::inflate

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is KillSwitchEvents.NavigateToApp -> {
                    activity?.finishAffinity()
                    startActivity(Intent(context, MainSplashScreenActivity::class.java))
                }

                is KillSwitchEvents.NavigateToBookOnWeb ->
                    startActivity(Intents.openLink(it.url))
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshKillSwitchStatus()
    }
}

package com.marriott.mrt.v10.features.common.kill_switch

import android.os.Bundle
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * Screen the user will be navigated to when the kill switch it turned on. This just shows
 * KillSwitchFragment.
 */
@AndroidEntryPoint
class KillSwitchActivity : MarriottBaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.platform_activity_kill_switch_10)
        enableFullScreen(window.decorView)
    }
}

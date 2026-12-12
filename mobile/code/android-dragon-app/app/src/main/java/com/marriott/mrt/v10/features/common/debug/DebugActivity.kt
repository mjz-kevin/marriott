package com.marriott.mrt.v10.features.common.debug

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.fragment.NavHostFragment
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * Activity the user will be navigated to when opening the Debug Menu. This shows the debug_10.xml
 * navigation graph.
 */
@AndroidEntryPoint
class DebugActivity : MarriottBaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.platform_activity_debug_10)
    }

    @SuppressLint("MissingSuperCall")
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        (supportFragmentManager.findFragmentById(R.id.debug_fragment_container_view) as NavHostFragment)
                .navController.handleDeepLink(intent)
    }
}

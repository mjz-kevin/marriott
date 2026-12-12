package com.marriott.mrt.v10.features.common.splash_screen

import android.app.ActivityOptions
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.branch.BranchSDKManager
import com.marriott.mrt.v10.core.branch.BranchSDKUtils
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.LaunchScreen
import com.marriott.mrt.v10.ui.common.navigation.MRTBottomNavigationController
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import dagger.hilt.android.AndroidEntryPoint
import io.branch.referral.Branch
import javax.inject.Inject

@AndroidEntryPoint
class SplashScreenFragment : Fragment() {

    companion object {
        val TAG = SplashScreenFragment::class.java.simpleName

        fun newInstance(): SplashScreenFragment {
            return SplashScreenFragment()
        }
    }

    @Inject
    lateinit var branchSDKManager: BranchSDKManager
    private val viewModel: SplashScreenViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashReporter.startTransaction(LaunchScreen.TRANSACTION)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is SplashScreenEvents.NavigateToApp -> navigateToApp(it)

                is SplashScreenEvents.CheckBranchIOData ->
                    BranchSDKUtils.getBranchParamsJson(
                        activity = activity,
                        uri = activity?.intent?.data,
                        branchSDKManager = branchSDKManager,
                        hasBranchDeepLink = it.hasBranchDeepLink
                    ) { referringParams ->
                        viewModel.handleDeepLinks(
                            activity?.intent?.data,
                            referringParams,
                            activity?.intent?.extras
                        )
                    }

                SplashScreenEvents.NavigateToKillSwitch -> {
                    CrashReporter.endTransaction(LaunchScreen.TRANSACTION)
                    getSplashActivity()?.navigateToKillSwitch()
                }

                SplashScreenEvents.OnInitialRefreshComplete -> getSplashActivity()?.onCoreDataRefreshComplete()

                SplashScreenEvents.RunDefaultCoreDataFlow -> {
                    CrashReporter.endTransaction(LaunchScreen.TRANSACTION)
                    getSplashActivity()?.runDefaultCoreDataFlow()
                }
            }
        }
    }

    private fun getSplashActivity() = activity as? MainSplashScreenActivity

    override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                ContentScaffold()
            }
        }
    }

    @Composable
    fun ContentScaffold() {
        BonvoyTheme {
            Scaffold { contentPadding ->
                MLogoRevealView(viewModel)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        /*
        Wait until any required consents, SDK initializations, and the core data refresh are
        completed before initializing. Details about how delaying works can be found here:
        https://help.branch.io/developers-hub/docs/android-advanced-features#section-delay-session-initialization
         */
        Branch.expectDelayedSessionInitialization(true)
    }

    override fun onResume() {
        super.onResume()
        // Move the logic from MainSplashScreenActivity
        // since SplashScreenViewModel move from MainSplashScreenActivity to here.
        // And removed the check on whether the user agrees to the consent,
        // because user has agreed to the consent before entering SplashFragment.
        viewModel.splashCoreDataRefresh(getSplashActivity()?.intent?.dataString)
    }

    // to handle the onCoreDataRefreshComplete callback of MainSplashScreenActivity
    fun onCoreDataRefreshComplete(intent: Intent) {
        viewModel.startSplashScreen(intent.data, intent.extras)
    }

    override fun onPause() {
        super.onPause()
        // if the user backgrounds the app during launch, track that as cancelled/abandoned to avoid
        // tracking moments/traces that can throw off the true duration averages
        CrashReporter.cancelledTransaction(LaunchScreen.TRANSACTION)
    }

    /**
     * Handle [SplashScreenEvents.NavigateToApp] event.
     */
    private fun navigateToApp(navigateToAppEvent: SplashScreenEvents.NavigateToApp) {
        activity?.run {
            CrashReporter.endTransactionTimerProperty(
                    LaunchScreen.TRANSACTION,
                    LaunchScreen.PROPERTY_TIMER_DEEP_LINK_HANDLING
            )
            if (navigateToAppEvent.isTimeout) {
                CrashReporter.leaveBreadCrumb(
                        MainSplashScreenActivity::class.java,
                        "NavigateToApp",
                        "Launch screen timed out."
                )
                CrashReporter.failTransaction(LaunchScreen.TRANSACTION)
            } else {
                CrashReporter.leaveBreadCrumb(
                        MainSplashScreenActivity::class.java,
                        "NavigateToApp",
                        "Launch screen completed."
                )
                CrashReporter.endTransaction(LaunchScreen.TRANSACTION)
            }

            val options = ActivityOptions.makeCustomAnimation(
                    this,
                    0,
                    0
            )
            startActivity(
                    MRTNavigationBuilder(navigateToAppEvent.data, navigateToAppEvent.deepLinkGraphId)
                            .skipTabBackStack(
                                    intent.getBooleanExtra(
                                            MRTBottomNavigationController.KEY_SKIP_TAB_BACK_STACK,
                                            true
                                    )
                            )
                            .buildIntent(this),
                    options.toBundle()
            )
            finish()
        }
    }
}

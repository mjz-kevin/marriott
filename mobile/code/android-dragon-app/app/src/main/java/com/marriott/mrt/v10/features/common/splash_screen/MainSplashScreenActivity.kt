package com.marriott.mrt.v10.features.common.splash_screen

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentTransaction
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelActivity
import com.marriott.mrt.v10.core.repositories.startup_consent.StartUpConsentRepository
import com.marriott.mrt.v10.features.common.splash_screen.consent.ConsentFragment
import com.marriott.mrt.v10.features.common.splash_screen.consent.StartUpConsentViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Acts as the Launcher activity for the Marriott app to ensure that all external launches of the
 * app begin here. This allows the app to verify config and kill switch status before allowing
 * the user to continue forward. This screen will also decorate the launch Intent with a Branch.io
 * or an active Trip deep link if available when no other deep link is specified.
 */
@AndroidEntryPoint
class MainSplashScreenActivity :
    MarriottBaseViewModelActivity<StartUpConsentViewModel>() {

    private val coreDataRefreshTimeout: Long = 5000

    private val consentRepo by lazy { StartUpConsentRepository.getInstance(this) }
    val factory by lazy {
        StartUpConsentViewModelFactory(consentRepo)
    }
    override val viewModel: StartUpConsentViewModel by viewModels { factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        if (isDuplicateLauncherInstance()) {
            finish()
            return
        }
        enableEdgeToEdge()
        setContentView(R.layout.platform_activity_splash_screen_10)
        supportFragmentManager.beginTransaction()
                .add(R.id.container, ConsentFragment.newInstance(), ConsentFragment.TAG)
                .commit()
    }

    override fun adobeLifecycleStart() {
        if (viewModel.isConsentRequired().not()) {
            super.adobeLifecycleStart()
        }
    }

    override fun adobeLifecyclePause() {
        if (viewModel.isConsentRequired().not()) {
            super.adobeLifecyclePause()
        }
    }

    fun gotoSplashFragment(firstTime: Boolean) {
        if (firstTime) {
            super.adobeLifecycleStart()
        }
        supportFragmentManager.beginTransaction()
                .replace(R.id.container, SplashScreenFragment.newInstance(), SplashScreenFragment.TAG)
                .addToBackStack(null)
                .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE)
                .commit()
    }

    // Do nothing here, the refresh core data logic move to SplashFragment's onResume.
    // But this callback must exist, otherwise it will execute the implementation of super.
    override fun refreshCoreData(timeout: Long) = Unit

    fun runDefaultCoreDataFlow() {
        super.refreshCoreData(coreDataRefreshTimeout)
    }

    /**
     * This is called once core app data has been refreshed and handled.
     *
     * From here, we resume app launch by checking for deep link data. When this completes, the
     * [SplashScreenEvents.NavigateToApp] event will be triggered, which may provide deep link Uri
     * data for the app to use.
     */
    override fun onCoreDataRefreshComplete() {
        super.onCoreDataRefreshComplete()
        findSplashFragment()?.onCoreDataRefreshComplete(intent)
    }

    private fun findSplashFragment(): SplashScreenFragment? {
        return (supportFragmentManager.findFragmentByTag(SplashScreenFragment.TAG) as? SplashScreenFragment)
    }

    /**
     * Modified from: http://stackoverflow.com/questions/4341600
     * Launching from Google Play, device launcher, and side-loading may yield new instances
     * of the activity on top of the current task that was started from a different launch
     * method, so check if this matches a launcher intent but is not the task root.
     *
     * @return true if this is a duplicate SplashScreen started by the device's Launcher
     */
    @Suppress("ReturnCount")
    private fun isDuplicateLauncherInstance(): Boolean {
        if (isTaskRoot) {
            // can't be a duplicate if this is the first Activity in our task
            return false
        }

        if (!intent.hasCategory(Intent.CATEGORY_LAUNCHER)) {
            // not started from launcher, so can't be a launcher duplicate
            return false
        }

        val action = intent.action
        if (action == null || action != Intent.ACTION_MAIN) {
            // not started as main entry point, so shouldn't be a launcher duplicate
            return false
        }

        // On pre-Lollipop devices, isTaskRoot() above returns false when coming here via a child
        // Activity using the Up button (i.e. this is the parent set in the manifest for that
        // Activity), so at this point also check the flags which will be 0 in that case, but
        // should not be if coming from launcher, Google Play, etc.
        return intent.flags != 0
    }

}

/**
 * Private VM factory for use in China builds without instantiating DI yet.
 */
class StartUpConsentViewModelFactory(
        private val startUpConsentRepository: StartUpConsentRepository,
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return StartUpConsentViewModel(startUpConsentRepository) as T
    }
}

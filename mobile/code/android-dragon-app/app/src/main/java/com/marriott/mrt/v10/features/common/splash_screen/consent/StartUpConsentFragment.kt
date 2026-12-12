package com.marriott.mrt.v10.features.common.splash_screen.consent

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.huawei.hms.framework.common.ContextCompat.unregisterReceiver
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry.MRT_CN_BROWSE_MODE_FEATURE
import com.marriott.mrt.v10.features.common.cn_browse_mode.view.CnBrowseModeActivity
import com.marriott.mrt.v10.features.common.splash_screen.MainSplashScreenActivity
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Fragment used for where NOTHING can be instantiated before
 * consent is given. This is a bare bones fragment that doesn't use Marriott standard patterns
 * to ensure that nothing is accidentally instantiated that would break the rules of the Chinese
 * App Stores.
 */
private const val APP_DOME_INITIALIZATION_TIMEOUT = 500L
private const val APP_DOME_INITIALIZATION_COMPLETED = "onAccelerometerInitialized"

class ConsentFragment : Fragment() {

    companion object {
        val TAG = ConsentFragment::class.java.simpleName

        fun newInstance(): ConsentFragment {
            return ConsentFragment()
        }
    }

    private val isBrowseModeFeatureOn = MRT_CN_BROWSE_MODE_FEATURE.defaultValueAsBoolean
    val viewModel: StartUpConsentViewModel by activityViewModels {
        (activity as MainSplashScreenActivity).factory
    }

    private val appDomeInitializationCompletedDeferred = CompletableDeferred<Boolean>()
    private val appDomeInitializationReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val message = "AppDome Accelerometer Enabled"
            TLogger.d(TAG, message)
            CrashReporter.logInfo(message = message)
            appDomeInitializationCompletedDeferred.complete(true)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ContextCompat.registerReceiver(
                requireContext(), appDomeInitializationReceiver,
                IntentFilter(APP_DOME_INITIALIZATION_COMPLETED),
                ContextCompat.RECEIVER_NOT_EXPORTED
        )

        viewModel.observeEvents(lifecycle) {
            when (it) {
                StartUpConsentEvents.AgreeButtonClicked -> {
                    acceptConsent()
                }

                StartUpConsentEvents.RejectButtonClicked -> {
                    if (isBrowseModeFeatureOn) {
                        showBrowseModeReminder()
                    } else {
                        reminder()
                    }
                }

                is StartUpConsentEvents.GoToSplashFragment -> {
                    getSplashActivity()?.gotoSplashFragment(it.firstTime)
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
                BonvoyTheme {
                    ConsentView(viewModel)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(requireContext(), appDomeInitializationReceiver)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (!viewModel.isConsentRequired()) {
            initAppDomeIfNeeded()
            lifecycleScope.launch {
                waitAppDomeInitialization()
                viewModel.gotoSplashFragment(false)
            }
        }
    }

    private fun initAppDomeIfNeeded() {
        //send consent accepted broadcast to AppDome
        if (BuildConfig.IS_APPDOME_APPLIED) {
            TLogger.d(TAG, "AppDome Initialization Start")
            Intent("onConsentFinished")
                    .setPackage(activity?.packageName)
                    .run {
                        activity?.sendBroadcast(this)
                    }
        } else {
            appDomeInitializationCompletedDeferred.complete(false)
        }
    }

    private suspend fun waitAppDomeInitialization() =
            withTimeoutOrNull(APP_DOME_INITIALIZATION_TIMEOUT) {
                appDomeInitializationCompletedDeferred.await()
            }

    private fun reminder() {
        activity?.simpleDialog(
                getString(R.string.START_UP_CONSENT_REMINDER_CN_TITLE),
                getString(R.string.START_UP_CONSENT_REMINDER_CN_CONTENT),
                getString(R.string.CONTINUE_BUTTON_TITLE),
                getString(R.string.STARTUP_CONSENT_REMINDER_CN_QUIT),
                false
        ) {
            if (it == DialogSelection.Negative) {
                activity?.finish()
            }
        }
    }

    private fun showBrowseModeReminder() {
        activity?.simpleDialog(
                getString(R.string.BROWSE_MODE_REMINDER),
                getString(R.string.BROWSE_MODE_REMINDER_CONTENT),
                getString(R.string.BROWSE_MODE_ACCEPT_POLICY),
                getString(R.string.BROWSE_MODE_VIEW_ONLY),
                false
        ) {
            when (it) {
                DialogSelection.Positive -> acceptConsent()
                DialogSelection.Negative -> startActivity(
                        Intent(activity, CnBrowseModeActivity::class.java)
                )

                else -> TLogger.w(TAG, "unhandled action")
            }
        }
    }

    private fun acceptConsent() {
        viewModel.agreeConsent()
        initAppDomeIfNeeded()
        lifecycleScope.launch {
            waitAppDomeInitialization()
            MainApplication.instance.initializeSDKs()?.await()
            viewModel.gotoSplashFragment(true)
        }
    }
}
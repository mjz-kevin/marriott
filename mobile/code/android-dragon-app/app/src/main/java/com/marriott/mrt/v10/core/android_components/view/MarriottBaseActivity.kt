package com.marriott.mrt.v10.core.android_components.view

import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.adobe.marketing.mobile.MobileCore
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants

/**
 * Base activity for all activities in the Marriott app.
 */
abstract class MarriottBaseActivity : AppCompatActivity() {

    override fun onResume() {
        super.onResume()
        adobeLifecycleStart()
    }

    protected open fun adobeLifecycleStart() {
        // lifecycle method for Adobe SDK
        // We need to pass context data to discriminate between the data flowing through
        // Edge or legacy channel (Analytics extension)
        val contextData = buildMap {
            put(
                    MarriottAnalyticsConstants.Common.Key.CONTEXT_DATA_EDGE,
                    MarriottAnalytics.getEdgeContextData()
            )
        }
        MobileCore.lifecycleStart(contextData)
    }

    override fun onPause() {
        super.onPause()
        adobeLifecyclePause()
    }

    protected open fun adobeLifecyclePause() {
        // lifecycle method for Adobe SDK
        MobileCore.lifecyclePause()
    }

    protected fun enableFullScreen(rootView: View) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        EdgeToEdgeUtils.setupNavigationBarEdgeToEdge(window, rootView)
    }

    protected fun setupNavigationBarEdgeToEdge(rootView: View) {
        enableEdgeToEdge()
        EdgeToEdgeUtils.setupNavigationBarEdgeToEdge(window, rootView)
    }
}

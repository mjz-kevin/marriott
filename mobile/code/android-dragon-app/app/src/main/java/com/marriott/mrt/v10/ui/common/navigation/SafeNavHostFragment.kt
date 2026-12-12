package com.marriott.mrt.v10.ui.common.navigation

import android.os.Bundle
import androidx.navigation.fragment.NavHostFragment
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter

/**
 * A custom NavHostFragment that swallows a known IllegalStateException thrown by
 * SpecialEffectsController during rapid tab switching and animations.
 *
 * This prevents the "does not have a NavController set" crash when a fragment transition
 * animation is forcibly cancelled by another incoming transaction.
 */
class SafeNavHostFragment : NavHostFragment() {

    override fun onDestroyView() {
        try {
            super.onDestroyView()
        } catch (e: IllegalStateException) {
            TLogger.e(
                "SafeNavHostFragment",
                "Swallowed expected IllegalStateException during rapid tab switch: ${e.message.orEmpty()}"
            )
            CrashReporter.leaveBreadCrumb(
                SafeNavHostFragment::class.java,
                "onDestroyView",
                "Swallowed exception: ${e.message.orEmpty()}"
            )
        }
    }

    companion object {
        private const val KEY_GRAPH_ID = "android-support-nav:fragment:graphId"
        private const val KEY_START_DESTINATION_ARGS =
            "android-support-nav:fragment:startDestinationArgs"

        fun create(
            graphResId: Int,
            startDestinationArgs: Bundle? = null
        ): SafeNavHostFragment {
            var b: Bundle? = null
            if (graphResId != 0) {
                b = Bundle()
                b.putInt(KEY_GRAPH_ID, graphResId)
            }
            if (startDestinationArgs != null) {
                if (b == null) {
                    b = Bundle()
                }
                b.putBundle(KEY_START_DESTINATION_ARGS, startDestinationArgs)
            }
            val result = SafeNavHostFragment()
            if (b != null) {
                result.arguments = b
            }
            return result
        }
    }
}

package com.marriott.mrt.v10.core.deep_links

import android.content.Intent
import android.os.Bundle
import com.marriott.mrt.v10.ui.common.navigation.MRTBottomNavigationController.Companion.KEY_DEEP_LINK_DESTINATION_ID
import com.marriott.mrt.v10.ui.common.navigation.MRTBottomNavigationController.Companion.KEY_DEEP_LINK_GRAPH_ID

sealed interface AppRoute {
    data class OpenWeb(
        val url: String,
        val title: String,
    ) : AppRoute

    /** Later fid migrations: Handler builds XxxFragmentArgs(...).toBundle(). */
    data class NativeDestination(
        val graphId: Int,
        val destinationId: Int,
        val args: Bundle,
    ) : AppRoute {
        fun toDeepLinkIntent(base: Intent? = null): Intent =
            Intent(base ?: Intent()).apply {
                putExtra(KEY_DEEP_LINK_GRAPH_ID, graphId)
                putExtra(KEY_DEEP_LINK_DESTINATION_ID, destinationId)
                putExtras(args)
            }
    }

    data object Unhandled : AppRoute
}

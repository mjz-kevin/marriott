package com.marriott.mrt.v10.core.deep_links

import android.content.Intent
import android.net.Uri
import androidx.fragment.app.FragmentActivity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeepLinkCoordinator @Inject constructor(
    private val deepLinkDispatcher: DeepLinkDispatcher,
    private val deepLinkNavigator: DeepLinkNavigator,
) {

    /**
     * Resolves [uri] with the new deep link flow.
     *
     * [handleTabDeepLink] is invoked for [AppRoute.NativeDestination] (typically
     * [com.marriott.mrt.v10.ui.common.navigation.MRTBottomNavigationHost.handleDeepLinks]).
     */
    fun handle(
        uri: Uri,
        activity: FragmentActivity,
        baseIntent: Intent?,
        handleTabDeepLink: (Intent) -> Unit,
    ) {
        val route = deepLinkDispatcher.dispatch(uri)
        when (route) {
            is AppRoute.OpenWeb -> deepLinkNavigator.execute(route, activity)
            is AppRoute.NativeDestination -> handleTabDeepLink(route.toDeepLinkIntent(baseIntent))
            is AppRoute.Unhandled -> Unit
        }
    }
}

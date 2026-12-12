package com.marriott.mrt.v10.core.deep_links

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import androidx.navigation.fragment.NavHostFragment
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.web.WebController
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeepLinkNavigator @Inject constructor(
    private val webController: WebController,
) {
    fun execute(
        route: AppRoute,
        activity: FragmentActivity,
    ) = when (route) {
        is AppRoute.OpenWeb -> executeOpenWeb(route, activity)
        else -> Unit
    }

    fun execute(
        route: AppRoute,
        fragment: Fragment,
    ) = when (route) {
        is AppRoute.OpenWeb -> {
            webController.openWeb(
                urlStr = route.url,
                fragment = fragment,
                title = route.title,
            )
        }

        else -> Unit
    }

    private fun executeOpenWeb(route: AppRoute.OpenWeb, activity: FragmentActivity) {
        activity.lifecycleScope.launch {
            activity.lifecycle.withResumed {
                activity.currentTabFragment()
                    ?.takeIf { it.isAdded }
                    ?.let { execute(route, it) }
            }
        }
    }

    private fun FragmentActivity.currentTabFragment(): Fragment? {
        val navHost = supportFragmentManager.primaryNavigationFragment as? NavHostFragment
            ?: supportFragmentManager.findFragmentById(R.id.content_layout) as? NavHostFragment
        val childFragmentManager = navHost?.childFragmentManager ?: return null
        return childFragmentManager.primaryNavigationFragment
            ?: childFragmentManager.fragments.lastOrNull { it.isVisible }
    }
}

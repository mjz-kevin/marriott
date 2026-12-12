package com.marriott.mrt.v10.ui.common.navigation

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.annotation.IdRes
import androidx.navigation.NavAction
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDirections
import androidx.navigation.NavGraph
import androidx.navigation.NavOptions
import androidx.navigation.Navigator
import androidx.navigation.navOptions
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger

private val TAG: String? by lazy { NavController::class.simpleName }

/**
 * Safe navigation to catch bad navigation requests - which can happen when the user double clicks
 * or a navigation is inadvertently fired twice by the user.
 *
 * @param resId an action id or a destination id to navigate to
 * @param args (nullable) arguments to pass to the destination
 * @param navOptions (nullable) special options for this navigation operation
 * @param launchSingleTop if not set by the optional [navOptions], this will set the single-top launch behavior
 * @param navigatorExtras (nullable) extras to pass to the Navigator
 *
 * @return boolean - true if navigation was successful, false otherwise.
 */
fun NavController.navigateSafe(
        @IdRes resId: Int,
        args: Bundle? = null,
        navOptions: NavOptions? = null,
        launchSingleTop: Boolean = true,
        navigatorExtras: Navigator.Extras? = null
): Boolean = try {
    navigate(
            resId = resId,
            args = args,
            navOptions = buildDefaultNavOptions(resId, navOptions, launchSingleTop),
            navigatorExtras = navigatorExtras
    )
    true
} catch (e: IllegalArgumentException) {
    TLogger.e(TAG, e.message)
    false
}

/**
 * Safe navigation to catch bad navigation requests - which can happen when the user double clicks
 * or a navigation is inadvertently fired twice by the user.
 *
 * @param directions directions that describe this navigation operation
 * @param navOptions (nullable) special options for this navigation operation
 * @param launchSingleTop if not set by the optional [navOptions], this will set the single-top launch behavior
 *
 * @return boolean - true if navigation was successful, false otherwise.
 */
@SuppressLint("RestrictedApi")
fun NavController.navigateSafe(
        directions: NavDirections,
        navOptions: NavOptions? = null,
        launchSingleTop: Boolean = true
): Boolean = try {
    navigate(
            directions = directions,
            navOptions = buildDefaultNavOptions(directions.actionId, navOptions, launchSingleTop)
    )
    true
} catch (e: IllegalArgumentException) {
    TLogger.e(TAG, e.message)
    false
}

/**
 * Safe navigation to catch bad navigation requests - which can happen when the user double clicks
 * or a navigation is inadvertently fired twice by the user.
 *
 * @param directions directions that describe this navigation operation
 * @param navigatorExtras (nullable) extras to pass to the Navigator
 * @param launchSingleTop if not set by the optional [navOptions], this will set the single-top launch behavior
 *
 * @return boolean - true if navigation was successful, false otherwise.
 */
fun NavController.navigateSafe(
        directions: NavDirections,
        navigatorExtras: Navigator.Extras?,
        launchSingleTop: Boolean = true
): Boolean = try {
    navigate(
            resId = directions.actionId,
            args = directions.arguments,
            navOptions = buildDefaultNavOptions(directions.actionId, null, launchSingleTop),
            navigatorExtras = navigatorExtras
    )
    true
} catch (e: IllegalArgumentException) {
    TLogger.e(TAG, e.message)
    false
}

/**
 * Safe navigation when navigating to a nested graph. We aren't able to navigate to specific
 * destinations of graphs that have been nested with an <include> tag. To support this functionality,
 * this method changes the startDestination of the nested graph prior to navigating to it.
 *
 * @param nestedGraphId the ID of the nested graph
 * @param resId the destination ID we want to navigate to inside of the nested graph
 * @param args (nullable) arguments to pass to the destination
 * @param navOptions (nullable) special options for this navigation operation
 * @param navigatorExtras (nullable) extras to pass to the Navigator
 * @param launchSingleTop if not set by the optional [navOptions], this will set the single-top launch behavior
 *
 * @return boolean - true if navigation was successful, false otherwise.
 */
fun NavController.navigateSafeNestedGraph(
        @IdRes nestedGraphId: Int,
        @IdRes resId: Int,
        args: Bundle? = null,
        navOptions: NavOptions? = null,
        navigatorExtras: Navigator.Extras? = null,
        launchSingleTop: Boolean = true
): Boolean = try {
    val graph = graph.findNode(nestedGraphId)
    if (graph is NavGraph) {
        graph.setStartDestination(resId)
        navigateSafe(
                resId = nestedGraphId,
                args = args,
                navOptions = buildDefaultNavOptions(resId, navOptions, launchSingleTop),
                navigatorExtras = navigatorExtras
        )
    } else {
        false
    }
} catch (e: IllegalArgumentException) {
    false
}

/**
 * Get navigation result from another fragment via the [key]. The
 * extension function will return a LiveData object.
 *
 * String const should be the same set from receiving Fragment.
 *
 * @param T Parcelable Object or other Accepted Type(String, Int)
 * @param key String const
 */
fun <T> NavController.getNavigationResult(key: String) =
        currentBackStackEntry?.savedStateHandle?.getLiveData<T>(key)

/**
 * Set navigation [result] from current fragment to be retrieve by another
 * fragment.
 *
 * String const will be the [key] used by receiving fragment to retrieve the
 * object.
 *
 * @param T Parcelable Object or other Accepted Bundle Type(String, Int)
 * @param key String const
 * @param result Parcelable Object or other Accepted Type(String, Int)
 * @param destinationFragmentId The ID of a specific destination in the back stack.
 * If null, the result is set on the [previousBackStackEntry] (the immediate caller).
 */
fun <T> NavController.setNavigationResult(
    key: String,
    result: T,
    destinationFragmentId: Int? = null,
) {
    (destinationFragmentId?.let { getBackStackEntry(it) } ?: previousBackStackEntry)
        ?.savedStateHandle?.set(key, result)
}

fun <T> NavController.setNavigationResultForEntry(@IdRes destinationId: Int, key: String, result: T) {
    try {
        getBackStackEntry(destinationId).savedStateHandle[key] = result
    } catch (e: IllegalArgumentException) {
        TLogger.e(TAG, e.message)
    }
}

fun <T> NavController.getNavigationResultForEntry(@IdRes destinationId: Int, key: String) = try {
    getBackStackEntry(destinationId).savedStateHandle.getLiveData<T>(key)
} catch (e: IllegalArgumentException) {
    null
}


/**
 * Remove navigation result will clear the object [T] of a certain [key] from the save state
 * handle within the navigation. Good practice to use if you want to retrieve
 * the data just once. (single callback)
 *
 * good practice to call this function on the onDestroyView from the sending fragment.
 *
 * @param T
 * @param key
 */
fun <T> NavController.removeNavigationResult(key: String) {
    currentBackStackEntry?.savedStateHandle?.remove<T>(key)
}

/**
 * Get the [NavOptions] for the provided [resId]. The resId can be either a [NavDirections] actionId
 * or a destination id from the nav graph (fragment, dialog, etc.). This is using the same pattern
 * that Android's NavController uses internally to access the destination's NavOptions.
 *
 * This can be used when we want to modify the NavOptions specified in the nav graph for a specific
 * navigation event.
 */
@SuppressLint("RestrictedApi")
fun NavController.getDestinationNavOptions(@IdRes resId: Int): NavOptions? {
    val currentNode: NavDestination = if (currentBackStack.value.isEmpty()) graph else currentBackStack.value.last().destination
    val navAction: NavAction? = currentNode.getAction(resId)
    return navAction?.navOptions
}

/**
 * Takes in the [navOptions] and returns it if its not null. If the provided navOptions is null,
 * this will get the navOptions specified by the nav graph using the provided [resId] and apply a
 * default animation if one isn't already specified.
 *
 * @param resId The [NavDirections] actionId or destination ID (fragment, dialog, etc.)
 * @param navOptions Optional overriding [NavOptions].
 * @param singleTopLaunch if not set by the optional [navOptions], this will set the single-top launch behavior
 *
 * @return the optional [navOptions] if specified, otherwise the [NavOptions] from the nav graph
 * with a default animation applied
 */
private fun NavController.buildDefaultNavOptions(
        @IdRes resId: Int,
        navOptions: NavOptions?,
        singleTopLaunch: Boolean
): NavOptions {
    val defaultNavOptions = if (navOptions == null) {
        val destinationNavOptions: NavOptions? = getDestinationNavOptions(resId)

        navOptions {
            launchSingleTop = destinationNavOptions?.shouldLaunchSingleTop().getOrDefault(singleTopLaunch)
            popUpTo(destinationNavOptions?.popUpToId.getOrDefault(-1)) {
                inclusive = destinationNavOptions?.isPopUpToInclusive().getOrDefault(false)
            }
            anim {
                enter = getNavOptionAnim(destinationNavOptions?.enterAnim, R.anim.navigation_fade_in)
                exit = getNavOptionAnim(destinationNavOptions?.exitAnim, R.anim.navigation_fade_out)
                popEnter = getNavOptionAnim(destinationNavOptions?.popEnterAnim, R.anim.navigation_fade_in)
                popExit = getNavOptionAnim(destinationNavOptions?.popExitAnim, R.anim.navigation_fade_out)
            }
        }
    } else {
        navOptions
    }

    //if single top and the current destination matches the resID (desired destination) then block.
    if (defaultNavOptions.shouldLaunchSingleTop() && this.currentDestination?.id == resId) {
        throw IllegalArgumentException("Destination is already launched and is currently top in stack")
    }

    return defaultNavOptions
}

/**
 * @return the provided [anim] value if non-null and not -1 or the [defaultAnim]
 */
private fun getNavOptionAnim(anim: Int?, defaultAnim: Int) =
        if (anim == null || anim == -1) defaultAnim else anim

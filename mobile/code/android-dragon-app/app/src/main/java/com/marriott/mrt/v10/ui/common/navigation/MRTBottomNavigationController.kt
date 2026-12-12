package com.marriott.mrt.v10.ui.common.navigation

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.SparseIntArray
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.core.util.forEach
import androidx.core.util.set
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavGraph
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseFragment
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.extensions.safeDetach
import com.marriott.mrt.v10.features.common.main.MainActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Coordinates multi-backstack tab navigation for the Marriott app bottom bar.
 * Works with [MRTBottomNavigation] composable for the UI layer.
 */
class MRTBottomNavigationController {

    private lateinit var navGraphIds: List<Int>
    private lateinit var fragmentManager: FragmentManager
    private var containerId: Int = View.NO_ID
    private val itemIdToGraphIdMap = SparseIntArray()
    private val selectedNavController = MutableLiveData<Pair<NavController, Boolean>>()

    private var activity: FragmentActivity? = null

    // We need to differentiate between tab click navigation and all other navigation events for
    // analytics. This setSelectedItemId() method is called for deep link and other manual
    // navigation events, but is not called for tab clicks. We set navigateFromTabClick to false
    // here and reset it in out setOnItemSelectedListener() callback.
    private var navigateFromTabClick: Boolean = true
    private var onBackPressedCallback: OnBackPressedCallback? = null
    private var selectedNavGraphId: Int = View.NO_ID

    private val _uiState = MutableStateFlow(MRTBottomNavigationUiState())
    val uiState: StateFlow<MRTBottomNavigationUiState> = _uiState.asStateFlow()

    var selectedItemId: Int
        get() = _uiState.value.selectedItemId
        set(value) {
            navigateFromTabClick = false
            navigateToTab(value)
        }

    fun hide() {
        _uiState.update { it.copy(isExpanded = false) }
    }

    fun show() {
        _uiState.update { it.copy(isExpanded = true) }
    }

    fun setShowNavigationBarSpacer(visible: Boolean) {
        _uiState.update { it.copy(showNavigationBarSpacer = visible) }
    }

    fun toggleBadgeOnItem(itemId: Int, isVisible: Boolean) {
        updateNavItem(itemId) { copy(showBadge = isVisible) }
    }

    fun showUpIcon(itemId: Int, showUpIcon: Boolean) {
        updateNavItem(itemId) { copy(showUpIcon = showUpIcon) }
    }

    fun onItemSelected(itemId: Int): Boolean {
        navigateFromTabClick = true
        return navigateToTab(itemId)
    }

    private fun navigateToTab(itemId: Int): Boolean {
        if (!::fragmentManager.isInitialized) {
            selectItem(itemId)
        }
        if (!::fragmentManager.isInitialized || fragmentManager.isStateSaved) {
            navigateFromTabClick = true
            return false
        }
        val newlySelectedItemNavGraphId = itemIdToGraphIdMap[itemId]
        return if (selectedNavGraphId != newlySelectedItemNavGraphId) {
            val selectedFragment = obtainNavHostFragment(newlySelectedItemNavGraphId)
            performItemSelectedNavigation(
                selectedFragment = selectedFragment,
                newlySelectedItemNavGraphId = newlySelectedItemNavGraphId,
            )
            selectedNavGraphId = newlySelectedItemNavGraphId
            selectedNavController.value = Pair(selectedFragment.navController, navigateFromTabClick)
            onBackPressedCallback?.let { callback ->
                callback.remove()
                activity?.onBackPressedDispatcher?.addCallback(selectedFragment, callback)
            }
            selectItem(itemId)
            navigateFromTabClick = true
            true
        } else {
            navigateFromTabClick = true
            false
        }
    }

    fun onItemReselected(itemId: Int) {
        if (!::fragmentManager.isInitialized || fragmentManager.isStateSaved) {
            return
        }
        val newlySelectedItemNavGraphId = itemIdToGraphIdMap[itemId]
        val selectedFragment = obtainNavHostFragment(newlySelectedItemNavGraphId)
        if (!selectedFragment.isOnSignInDestination()) {
            resetNavigationArguments(selectedFragment)
            val navController = selectedFragment.navController
            navController.popBackStack(navController.graph.startDestinationId, false)
        }
        (selectedFragment.childFragmentManager.primaryNavigationFragment as? MarriottBaseFragment)?.onTabReselected()
    }

    /**
     * Call to set up the BottomNavigationView. Should be called in onCreate() if it's a new
     * instance and in onRestoreInstanceState() if it's a restored instance.
     *
     * @param navGraphIds The list of nav graph IDs the view should display for each tab/menu item.
     * Ensure the navigation IDs and menu item IDs match.
     * @param fragmentManager The FragmentManager responsible for transactions.
     * @param containerId The ID of the FragmentContainerView that will hold the Fragments.
     * @param intent The Activity's Intent to be checked for deep link data.
     * @param activity The Activity holding this View. Used to handle back press events.
     *
     * @return LiveData that can be observed to determine when tabs change and to access the current
     * NavController
     */
    @Suppress("LongMethod")
    fun setupWithNavController(
        selectedItemId: Int?,
        navGraphIds: List<Int>,
        fragmentManager: FragmentManager,
        containerId: Int,
        intent: Intent?,
        activity: FragmentActivity,
    ): LiveData<Pair<NavController, Boolean>> {
        this.activity = activity
        selectedItemId?.let { selectItem(it) }
        this.navGraphIds = navGraphIds
        this.fragmentManager = fragmentManager
        this.containerId = containerId
        itemIdToGraphIdMap.clear()

        //remove any back pressed listener that already exists - shouldn't exist.
        onBackPressedCallback?.remove()
        //create new listener. Let's be sure the anonymous inner class has the references we need.
        onBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                try {
                    if (!handleBackPressed(fragmentManager, activity)) {
                        isEnabled = false
                        activity.onBackPressedDispatcher.onBackPressed()
                        isEnabled = true
                    }
                } catch (e: IllegalStateException) {
                    CrashReporter.logWarning(title = "Handle Back Press", message = e.message)
                }
            }
        }

        // Create a NavHostFragment for each NavGraph ID
        navGraphIds.forEach { navGraphId ->
            val navHostFragment = obtainNavHostFragment(navGraphId)
            val itemId = navHostFragment.navController.graph.id
            itemIdToGraphIdMap[itemId] = navGraphId

            // Attach the initially selected navHostFragment and Detach all others
            if (this.selectedItemId == itemId) {
                selectedNavController.value = Pair(navHostFragment.navController, false)
                attachNavHostFragment(navHostFragment)
                onBackPressedCallback?.let { callback ->
                    callback.remove()
                    activity.onBackPressedDispatcher.addCallback(navHostFragment, callback)
                }
            } else {
                detachNavHostFragment(navHostFragment)
            }
        }

        selectedNavGraphId = itemIdToGraphIdMap[this.selectedItemId]
        selectItem(this.selectedItemId)
        setupDeepLinks(intent)

        fragmentManager.addOnBackStackChangedListener {
            selectedNavController.value?.first?.let { controller ->
                if (controller.currentDestination == null) {
                    controller.navigate(controller.graph.id)
                }
            }
        }

        return selectedNavController
    }

    /**
     * This method should be called from the Activity's onNewIntent() method to handle deep links in
     * a SINGLE_TOP Activity. In addition to navigating based on the deep link, this can also
     * provide data to the destination NavHostFragment to support navigating backwards between tabs.
     */
    fun handleDeepLinks(intent: Intent) {
        try {
            // Adding these flags to trick NavController's handleDeepLink() method into retaining state
            // for multiple backstack navigation
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)

            val deepLinkUri = intent.data
            val deepLinkGraphId = intent.getIntExtra(KEY_DEEP_LINK_GRAPH_ID, -1)
            val deepLinkDestinationId = intent.getIntExtra(KEY_DEEP_LINK_DESTINATION_ID, -1)
            val graphIdsToClear = intent.getIntArrayExtra(KEY_GRAPH_IDS_TO_CLEAR)?.toMutableList()
            val skipTabBackStack = intent.getBooleanExtra(KEY_SKIP_TAB_BACK_STACK, false)

            /*
            Check if the currently visible NavHostFragment/Tab is in the list of graph IDs to clear.
            If so, we must ensure that we remove it from the FragmentManager first and then add
            it after all other fragment transactions are done for the detached NavHostFragments.

            When any NavHostFragment is detached and/or removed from the FragmentManager, it's
            onDestroyView() method removes the NavController from it's parent (our
            FragmentContainerLayout). A visible fragment can only be removed when it's parent has a
            NavController, so we must remove the visible fragment first.

            To ensure the parent has a NavController once all graph IDs are cleared, a new instance of
            the visible NavHostFragment must be created and added last.
             */
            val sortedNavGraphIds: MutableList<Int> = navGraphIds.toMutableList()
            val selectedGraphId = itemIdToGraphIdMap[selectedItemId]

            clearRequestedGraph(
                deepLinkGraphId = deepLinkGraphId,
                deepLinkDestinationId = deepLinkDestinationId,
                selectedGraphId = selectedGraphId,
                sortedNavGraphIds = sortedNavGraphIds,
                graphIdsToClear = graphIdsToClear
            )

            /*
             * Loop through our NavHostFragments (tabs) and clear/reset them if requested. If a deep
             * link is provided, this will also check each NavHostFragment to determine if it should
             * handle the deep link.
             */
            var foundDeepLink = false
            sortedNavGraphIds.forEach { navGraphId ->
                var navHostFragment = if (foundDeepLink ||
                    !isAllowedToHandleDeepLink(navGraphId, deepLinkGraphId)
                ) {
                    obtainNavHostFragment(navGraphId)
                } else {
                    obtainNavHostFragment(
                        navGraphId = navGraphId,
                        deepLinkGraphId = deepLinkGraphId,
                        deepLinkUri = deepLinkUri
                    )
                }

                // Reset any specified graphs/NavHostFragments
                // Example use: reset booking flow after completing a reservation
                if (graphIdsToClear?.contains(navGraphId) == true) {
                    fragmentManager.beginTransaction().remove(navHostFragment).commitNow()
                    navHostFragment = obtainNavHostFragment(navGraphId)
                    detachNavHostFragment(navHostFragment)
                }

                if (!foundDeepLink && isAllowedToHandleDeepLink(navGraphId, deepLinkGraphId)) {
                    foundDeepLink = checkDeepLinkForMatch(
                        navHostFragment = navHostFragment,
                        deepLinkGraphId = deepLinkGraphId,
                        navGraphId = navGraphId,
                        deepLinkDestinationId = deepLinkDestinationId,
                        intent = intent,
                        skipTabBackStack = skipTabBackStack
                    )
                }
            }
        } catch (e: Exception) {
            //At times, the NavController is inexplicably not attached. This catches those issues and reports others
            CrashReporter.leaveBreadCrumb(
                MRTBottomNavigationController::class.java,
                "handleDeepLink",
                e.message.orEmpty(),
            )
        }
    }

    private fun selectItem(itemId: Int) {
        _uiState.update { state ->
            state.copy(
                selectedItemId = itemId,
                items = state.items.map { item ->
                    item.copy(selected = item.itemId == itemId)
                },
            )
        }
    }

    private fun updateNavItem(itemId: Int, update: NavItem.() -> NavItem) {
        _uiState.update { state ->
            state.copy(
                items = state.items.map { item ->
                    if (item.itemId == itemId) item.update() else item
                },
            )
        }
    }

    // added commitImmediately
    private fun performItemSelectedNavigation(
        selectedFragment: NavHostFragment,
        newlySelectedItemNavGraphId: Int
    ) {
        fragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.navigation_fade_in,
                R.anim.navigation_fade_out,
                R.anim.navigation_fade_in,
                R.anim.navigation_fade_out,
            )
            .attach(selectedFragment)
            .setPrimaryNavigationFragment(selectedFragment)
            .apply {
                itemIdToGraphIdMap.forEach { _, itemNavGraphId ->
                    if (itemNavGraphId != newlySelectedItemNavGraphId) {
                        safeDetach(
                            fragment = getExistingNavHostFragment(itemNavGraphId),
                            tag = MRTBottomNavigationController::class.simpleName
                        )
                    }
                }
            }
            .setReorderingAllowed(true)
            .commit()
    }

    private fun isAllowedToHandleDeepLink(navGraphId: Int, deepLinkGraphId: Int): Boolean =
        deepLinkGraphId == -1 || navGraphId == deepLinkGraphId

    private fun clearRequestedGraph(
        deepLinkDestinationId: Int,
        selectedGraphId: Int,
        deepLinkGraphId: Int,
        sortedNavGraphIds: MutableList<Int>,
        graphIdsToClear: MutableList<Int>?
    ) {
        if (graphIdsToClear?.contains(selectedGraphId) == true) {
            // The currently visible NavHostFragment needs to be cleared.
            // Get it and remove it from the FragmentManager.
            getExistingNavHostFragment(selectedGraphId)?.let {
                fragmentManager.beginTransaction().remove(it).commitNow()
            }
            // We've handled clearing the selected graph ID, so remove it from the list
            graphIdsToClear.remove(selectedGraphId)
            // Move the destination graph ID to the end of the list so the last fragment transaction
            // will be to add it - this gives the parent view a NavController to use
            if (deepLinkDestinationId == -1) {
                // not changing tabs - move current destination to the end so it'll be added last
                sortedNavGraphIds.remove(selectedGraphId)
                sortedNavGraphIds.add(selectedGraphId)
            } else {
                // move the destination graph to the end so it'll be added last
                sortedNavGraphIds.remove(deepLinkGraphId)
                sortedNavGraphIds.add(deepLinkGraphId)
            }
        }
    }

    private fun checkDeepLinkForMatch(
        navHostFragment: NavHostFragment,
        deepLinkGraphId: Int,
        navGraphId: Int,
        deepLinkDestinationId: Int,
        intent: Intent,
        skipTabBackStack: Boolean
    ): Boolean {
        var foundDeepLink = false

        if (deepLinkGraphId == navGraphId &&
            navHostFragment.navController.graph.findNode(deepLinkDestinationId) != null
        ) {
            // Handle deep link using graph id and destination id
            navHostFragment.navController.navigateSafe(
                deepLinkDestinationId,
                intent.extras
            )
            foundDeepLink = true
        } else if (hasMatchingDeepLink(navHostFragment.navController.graph, intent.data)) {
            // if has deeplink matched and item id not match , in obtainNavHostFragment already done the navigation
            // only same item id , need to do manual navigation
            // or you will find target fragment being created twice
            if (selectedItemId == navHostFragment.navController.graph.id) {
                intent.data?.apply {
                    navHostFragment.navController.navigate(
                        this,
                        navOptions {
                            launchSingleTop = true
                        }
                    )
                }
            }
            // Handled deep link using Uri
            foundDeepLink = true
        }

        if (foundDeepLink && selectedItemId != navHostFragment.navController.graph.id) {
            // Deep linking to another tab
            if (!skipTabBackStack) {
                // Add back press item ID so we'll know where to navigate back to
                if (navHostFragment.arguments == null) {
                    navHostFragment.arguments = Bundle()
                }
                navHostFragment.requireArguments()
                    .putInt(KEY_BACK_PRESS_SELECTED_ITEM_ID, selectedItemId)
                navHostFragment.navController.currentDestination?.id?.let {
                    navHostFragment.requireArguments()
                        .putInt(KEY_DEEP_LINK_STARTING_DESTINATION_ID, it)
                }
            }
            selectedItemId = navHostFragment.navController.graph.id
        }

        return foundDeepLink
    }

    private fun hasMatchingDeepLink(navGraph: NavGraph, uri: Uri?): Boolean = uri?.let {
        checkDestination(navGraph, uri)
    } ?: false

    private fun checkDestination(destination: NavDestination, uri: Uri): Boolean = when {
        destination.hasDeepLink(uri) -> true
        destination is NavGraph -> destination.any { checkDestination(it, uri) }
        else -> false
    }

    private fun setupDeepLinks(intent: Intent?) {
        // loop through each NavHostFragment/tab to see if any of them recognize a deep link in the intent
        val deepLinkGraphId = intent?.getIntExtra(KEY_DEEP_LINK_GRAPH_ID, -1).getOrDefault(-1)
        navGraphIds.forEach { navGraphId ->
            val navHostFragment = obtainNavHostFragment(navGraphId)
            if (isAllowedToHandleDeepLink(navGraphId, deepLinkGraphId) &&
                hasMatchingDeepLink(navHostFragment.navController.graph, intent?.data)
            ) {
                if (selectedItemId != navHostFragment.navController.graph.id) {
                    navigateFromTabClick = false
                    navigateToTab(navHostFragment.navController.graph.id)
                }
                return@forEach
            }
        }
    }

    private fun handleBackPressed(
        fragmentManager: FragmentManager,
        activity: FragmentActivity
    ): Boolean {
        val navHostFragment = fragmentManager.findFragmentById(R.id.content_layout) as? NavHostFragment
        val navController = try {
            navHostFragment?.navController
        } catch (_: IllegalStateException) {
            null
        }

        if (navHostFragment == null || navController == null) {
            return false
        }

        val backPressHelper = BackPressHelper(navHostFragment, navController)
        return when {
            backPressHelper.isHomeBackPress -> {
                resetNavigationArguments(navHostFragment)
                (activity as? MainActivity)?.handleHomeBackPress()
                true
            }

            backPressHelper.isDeepLinkToNonHomeFirstLayer -> {
                resetNavigationArguments(navHostFragment)
                activity.startActivity(
                    MRTNavigationBuilder(
                        R.navigation.home_10,
                        R.id.homeFragment
                    ).buildIntent(activity)
                )
                true
            }

            backPressHelper.isDeepLinkToFirstLayerWithChild -> {
                navController.popBackStack()
                true
            }

            backPressHelper.isCrossTabReturn -> {
                resetNavigationArguments(navHostFragment)
                // Pop the backstack of the tab we're leaving BEFORE switching tabs.
                navController.popBackStack(
                    navController.graph.startDestinationId,
                    false
                )
                selectedItemId = backPressHelper.backPressSelectedItemId
                true
            }

            backPressHelper.isExitSignIn -> {
                activity.finish()
                true
            }

            else -> false
        }
    }

    private fun detachNavHostFragment(navHostFragment: NavHostFragment) {
        if (fragmentManager.isStateSaved) return
        fragmentManager.beginTransaction()
            .detach(navHostFragment)
            .commitNow()
    }

    private fun attachNavHostFragment(navHostFragment: NavHostFragment) {
        if (fragmentManager.isStateSaved) return
        fragmentManager.beginTransaction()
            .attach(navHostFragment)
            .setPrimaryNavigationFragment(navHostFragment)
            .commitNow()
    }

    private fun getExistingNavHostFragment(navGraphId: Int) =
        fragmentManager.findFragmentByTag(navGraphId.toString()) as? NavHostFragment

    private fun obtainNavHostFragment(
        navGraphId: Int,
        deepLinkGraphId: Int = -1,
        deepLinkUri: Uri? = null
    ): NavHostFragment {
        // If the Nav Host fragment exists, return it
        val existingFragment = getExistingNavHostFragment(navGraphId)
        val transaction by lazy { fragmentManager.beginTransaction() }
        existingFragment?.let {
            if ((navGraphId == deepLinkGraphId || hasMatchingDeepLink(it.navController.graph, deepLinkUri)) &&
                selectedItemId != existingFragment.navController.graph.id
            ) {
                /*
                Looks like we're deep linking into a different NavHostFragment/tab. Remove it so it
                can be recreated in the correct deep link state.
                We do this because Navigation Component expects NavDeepLinkBuilder to start a new
                instance of the Activity when deep linking, but that won't work for our app with
                multiple backstacks because we lose all state. If we don't manually remove the
                NavHostFragment and recreate it, Navigation Component won't deep link correctly into
                the NavHostFragment/tab.
                 */
                transaction.remove(existingFragment)
            } else {
                return it
            }
        }

        // Otherwise, create it and return it.
        val navHostFragment = SafeNavHostFragment.create(navGraphId)
        transaction.add(containerId, navHostFragment, navGraphId.toString())
        if (navGraphId == itemIdToGraphIdMap[this.selectedItemId]) {
            // this is the currently shown NavHostFragment, so make sure it's the primary navigation
            // fragment so the backstack works correctly
            transaction.setPrimaryNavigationFragment(navHostFragment)
        } else {
            // this NavHostFragment is for a backgrounded tab, so lets detach it before committing
            // this transaction. That will avoid inflating the View and the ViewModel until the user
            // navigates to that tab.
            transaction.detach(navHostFragment)
        }
        transaction.commitNow()
        return navHostFragment
    }

    private fun resetNavigationArguments(navHostFragment: NavHostFragment) {
        navHostFragment.arguments?.putInt(KEY_BACK_PRESS_SELECTED_ITEM_ID, -1)
        navHostFragment.arguments?.putInt(KEY_DEEP_LINK_STARTING_DESTINATION_ID, -1)
        navHostFragment.arguments?.putInt(KEY_DEEP_LINK_STARTING_SIGN_IN_DESTINATION_ID, -1)
    }

    /**
     * Check if this [NavHostFragment] is currently showing a sign in destination. Whenever
     * MarriottBaseViewModelFragment navigates to a sign in destination, the
     * [KEY_SIGN_IN_SOURCE_DESTINATION_ID] is set so we'll know where to navigate the user to after
     * successful sign in. This method checks for that flag.
     *
     * @return true if the [NavHostFragment] is currently showing a sign in destination
     */
    private fun NavHostFragment.isOnSignInDestination(): Boolean =
        arguments?.getInt(KEY_SIGN_IN_SOURCE_DESTINATION_ID, -1)?.getOrDefault(-1) != -1

    companion object {
        /**
         * Provides the graph ID to deep link to.
         */
        const val KEY_DEEP_LINK_GRAPH_ID = "deep_link_graph_id"

        /**
         * Provides the destination ID to deep link to within the graph ID.
         */
        const val KEY_DEEP_LINK_DESTINATION_ID = "deep_link_destination_id"

        /**
         * Whether or not the tab we are leaving should be part of the backstack.
         */
        const val KEY_SKIP_TAB_BACK_STACK = "skip_tab_back_stack"

        /**
         * Provide IDs for graphs that should be reset to their starting IDs.
         */
        const val KEY_GRAPH_IDS_TO_CLEAR = "graph_ids_to_clear"

        /**
         * Tracks the ID of the sign in destination we were navigated to after deep linking across
         * tabs. This tells us when we should intercept the back press to navigate back to the tab
         * we deep linked from.
         */
        const val KEY_DEEP_LINK_STARTING_SIGN_IN_DESTINATION_ID =
            "deep_link_starting_sign_in_destination_id"

        /**
         * Tracks the ID of the destination that navigated us to the sign in tombstone. This tells
         * us where to pop the stack back to after a successful sign in.
         */
        const val KEY_SIGN_IN_SOURCE_DESTINATION_ID = "sign_in_source_destination_id"

        /**
         * Tracks the tab/item ID we should navigate back to after deep linking across tabs.
         */
        const val KEY_BACK_PRESS_SELECTED_ITEM_ID = "back_press_selected_item_id"

        /**
         * Tracks the ID of the destination we deep link to. This tells us when we should intercept
         * the back press to navigate back to the tab we deep linked from.
         */
        const val KEY_DEEP_LINK_STARTING_DESTINATION_ID = "deep_link_starting_destination_id"
    }
}

private class BackPressHelper(
    navHostFragment: NavHostFragment,
    navController: NavController
) {
    val deepLinkStartingDestinationId =
        navHostFragment.arguments?.getInt(MRTBottomNavigationController.KEY_DEEP_LINK_STARTING_DESTINATION_ID, -1)
    val deepLinkStartingSignInDestinationId =
        navHostFragment.arguments?.getInt(
            MRTBottomNavigationController.KEY_DEEP_LINK_STARTING_SIGN_IN_DESTINATION_ID,
            -1
        )
    val backPressSelectedItemId =
        navHostFragment.arguments?.getInt(MRTBottomNavigationController.KEY_BACK_PRESS_SELECTED_ITEM_ID, -1) ?: -1
    val currentDestinationId = navController.currentDestination?.id

    val currentHostFragmentStartDestinationId = navController.graph.startDestinationId
    val backstackCount = navHostFragment.childFragmentManager.backStackEntryCount

    val hasStartDestinationInCurrentNavHost = deepLinkStartingDestinationId?.let {
        navController.graph.findNode(resId = deepLinkStartingDestinationId) != null
    } ?: false

    val isDeeplinkToFirstLayer = deepLinkStartingDestinationId == currentHostFragmentStartDestinationId

    // at home page , if target is locationInputDialog , will open home page first
    // so ignore locationInputDialog
    // in this case will show “再按一次退出万豪旅享家” toast
    val isHomeBackPress: Boolean
        get() = currentDestinationId == R.id.homeFragment &&
            deepLinkStartingDestinationId != R.id.locationInputDialogFragment

    // at discover / trip / account , will back to home
    val isDeepLinkToNonHomeFirstLayer: Boolean
        get() = currentDestinationId == currentHostFragmentStartDestinationId &&
            currentDestinationId != R.id.homeFragment

    // like A (1st layer) -> B (1st Layer) -> B1 (2nd layer )
    // should back to B
    val isDeepLinkToFirstLayerWithChild: Boolean
        get() = backstackCount == 1 && isDeeplinkToFirstLayer

    // regular case
    val isCrossTabReturn: Boolean
        get() = backPressSelectedItemId != -1 &&
            backstackCount < 2 &&
            (
                deepLinkStartingDestinationId == currentDestinationId ||
                    deepLinkStartingSignInDestinationId == currentDestinationId ||
                    hasStartDestinationInCurrentNavHost
                )

    // ExitSignIn case
    val isExitSignIn: Boolean
        get() = backPressSelectedItemId == -1 &&
            deepLinkStartingSignInDestinationId == currentDestinationId
}

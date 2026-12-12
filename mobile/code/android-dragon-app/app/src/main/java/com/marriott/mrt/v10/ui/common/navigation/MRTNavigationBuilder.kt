package com.marriott.mrt.v10.ui.common.navigation

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.common.splash_screen.MainSplashScreenActivity
import com.marriott.mrt.v10.ui.common.navigation.MRTBottomNavigationController.Companion.KEY_DEEP_LINK_DESTINATION_ID
import com.marriott.mrt.v10.ui.common.navigation.MRTBottomNavigationController.Companion.KEY_DEEP_LINK_GRAPH_ID
import com.marriott.mrt.v10.ui.common.navigation.MRTBottomNavigationController.Companion.KEY_GRAPH_IDS_TO_CLEAR
import com.marriott.mrt.v10.ui.common.navigation.MRTBottomNavigationController.Companion.KEY_SKIP_TAB_BACK_STACK

/**
 * This is a builder for generating deep link Intents and PendingIntents that work with
 * MRTBottomNavigationController. This follows the same pattern as Android's NavDeepLinkBuilder, but
 * works correctly with tabs that provide multiple backstacks and retain state.
 *
 * This should be used to create Intents for navigating between tabs
 * (ex. Account Saved Hotels -> Booking Property). It should also be used to create PendingIntents
 * for things like notifications.
 *
 * Example Intent to navigate by graph and destination:
 * MRTNavigationBuilder(R.navigation.someNavGraph, R.id.someDestination).buildIntent(context)
 */
class MRTNavigationBuilder {

    private var deepLinkUri: Uri? = null
    private var deepLinkGraphId: Int? = null
    private var deepLinkDestinationId: Int? = null
    private var skipTabBackStack = false
    private var extras = Bundle()
    private val graphIdsToClear = ArrayList<Int>()

    /**
     * Don't deep link anywhere, but you can use this to clear graphs/tabs
     */
    constructor() {
    }

    /**
     * Deep link using the specified Uri.
     * Optionally provide a specific graph Id. This can be used when multiple graphs can handle the
     * same Uri, like when a shared 'include' graph has a deep link.
     */
    constructor(deepLinkUri: Uri?, deepLinkGraphId: Int? = null) {
        this.deepLinkUri = deepLinkUri
        this.deepLinkGraphId = deepLinkGraphId
    }

    /**
     * Deep link using the specified graph and destination within that graph
     */
    constructor(deepLinkGraphId: Int, deepLinkDestinationId: Int) {
        this.deepLinkGraphId = deepLinkGraphId
        this.deepLinkDestinationId = deepLinkDestinationId
    }

    /**
     * If deep linking across tabs, set whether or not pressing back should bring the user back to
     * the source tab they left
     */
    fun skipTabBackStack(skipTabBackStack: Boolean = true): MRTNavigationBuilder {
        this.skipTabBackStack = skipTabBackStack
        return this
    }

    /**
     * Graph IDs provided here will have their backstack cleared, bringing that tab back to it's
     * starting destination
     */
    fun addGraphIdsToClear(vararg graphId: Int): MRTNavigationBuilder {
        graphId.toCollection(graphIdsToClear)
        return this
    }

    /**
     * Add extras to the Intent's Bundle. This can be called multiple times to add additional values
     * to the same Bundle.
     */
    fun addExtras(extras: Bundle): MRTNavigationBuilder {
        this.extras.putAll(extras)
        return this
    }

    /**
     * Build the Intent populated with the data provided to the Builder.
     */
    fun buildIntent(
            context: Context?,
            flags: Int = Intent.FLAG_ACTIVITY_SINGLE_TOP,
            clazz: Class<*> = MainActivity::class.java
    ): Intent {
        val intent = Intent(context, clazz)
        intent.addFlags(flags)
        intent.data = deepLinkUri
        intent.putExtra(KEY_DEEP_LINK_DESTINATION_ID, deepLinkDestinationId)
        intent.putExtra(KEY_DEEP_LINK_GRAPH_ID, deepLinkGraphId)
        intent.putExtra(KEY_SKIP_TAB_BACK_STACK, skipTabBackStack)
        intent.putExtra(KEY_GRAPH_IDS_TO_CLEAR, graphIdsToClear.toIntArray())
        intent.putExtras(extras)
        return intent
    }

    /**
     * Build the PendingIntent populated with the data provided to the Builder.
     */
    fun buildPendingIntent(
            context: Context?,
            requestCode: Int = 0,
            flags: Int = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            intentFlags: Int = Intent.FLAG_ACTIVITY_SINGLE_TOP
    ): PendingIntent {
        return PendingIntent.getActivity(
                context,
                requestCode,
                buildIntent(
                        context,
                        intentFlags,
                        MainSplashScreenActivity::class.java
                ),
                flags
        )
    }
}

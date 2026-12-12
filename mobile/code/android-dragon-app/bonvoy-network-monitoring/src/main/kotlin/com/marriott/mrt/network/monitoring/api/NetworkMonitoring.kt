package com.marriott.mrt.network.monitoring.api

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import androidx.core.content.getSystemService
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.network.monitoring.R
import com.marriott.mrt.network.monitoring.internal.support.NotificationHelper
import com.marriott.mrt.network.monitoring.internal.ui.NetworkMonitoringActivity

/**
 * Methods and utilities to interact with the library.
 */
public object NetworkMonitoring {
    private const val tag = "NetworkMonitoring"

    private const val SHORTCUT_ID = "networkMonitoringShortcutId"

    /**
     * Keep track of latest show notifications value from [NetworkMonitoringInfoCollector].
     */
    internal var showNotifications: Boolean = true

    /**
     * Check if this instance is the operation one or no-op.
     * @return `true` if this is the operation instance.
     */
    @Suppress("MayBeConst ")
    public val isOp: Boolean = true

    /**
     * Get an Intent to launch the Network Monitoring UI directly.
     * @param context An Android [Context].
     * @return An Intent for the main Activity that can be started with [Context.startActivity].
     */
    @JvmStatic
    public fun getLaunchIntent(context: Context): Intent {
        return Intent(context, NetworkMonitoringActivity::class.java)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    /**
     * Create a shortcut to launch Chucker UI.
     * @param context An Android [Context].
     */
    internal fun createShortcut(context: Context) {
        val shortcutManager = context.getSystemService<ShortcutManager>() ?: return
        if (shortcutManager.dynamicShortcuts.any { it.id == SHORTCUT_ID }) {
            return
        }

        val shortcut =
                ShortcutInfo.Builder(context, SHORTCUT_ID)
                        .setShortLabel(context.getString(R.string.networkmonitoring_shortcut_label))
                        .setLongLabel(context.getString(R.string.networkmonitoring_shortcut_label))
                        .setIcon(
                                Icon.createWithResource(
                                        context,
                                    R.drawable.networkmonitoring_ic_launcher_new
                                )
                        )
                        .setIntent(getLaunchIntent(context).setAction(Intent.ACTION_VIEW))
                        .build()
        try {
            shortcutManager.addDynamicShortcuts(listOf(shortcut))
        } catch (e: IllegalArgumentException) {
            TLogger.e(tag, "ShortcutManager addDynamicShortcuts failed ", e)
        } catch (e: IllegalStateException) {
            TLogger.e(tag, "ShortcutManager addDynamicShortcuts failed ", e)
        }
    }

    /**
     * Dismisses all previous notifications.
     */
    @JvmStatic
    fun dismissNotifications(context: Context) {
        NotificationHelper(context).dismissNotifications()
    }
}

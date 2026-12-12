package com.marriott.mrt.v10.features.web

import android.app.Activity
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.net.Uri
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.browser.customtabs.CustomTabsCallback
import androidx.browser.customtabs.CustomTabsClient
import androidx.browser.customtabs.CustomTabsIntent
import androidx.browser.customtabs.CustomTabsService.ACTION_CUSTOM_TABS_CONNECTION
import androidx.browser.customtabs.CustomTabsServiceConnection
import androidx.browser.customtabs.CustomTabsSession
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Param.DEBUG_CREATE_WEB_OVERRIDE_URL
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Param.FUNCTION_ID
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.DEBUG_CREATE_WEBSITE_OVERRIDE
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Value.SCHEME_MARRIOTT_DEBUG_FULL
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils.isNCPDeeplink
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils.isNewDeepLinkFlow
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.DeviceUtils.Intents
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.common.debug.DebugActivity
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.web.base.jsbridge.JsBridgeWebViewFragmentArgs
import com.marriott.mrt.v10.features.web.seamless_auth.SeamlessAuthPartner
import com.marriott.mrt.v10.features.web.seamless_auth.getSeamlessAuthPartner
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * This component manages all web activities
 */

@Singleton
class WebController @Inject constructor(
        @ApplicationContext val context: Context,
        private val bookingRepository: BookingRepository,
        private val debugRepository: DebugRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val authManager: AuthManager,
        private val pendingSeamlessAuthStore: PendingSeamlessAuthStore,
        applicationScope: CoroutineScope
) {
    private val tag: String? by lazy { WebController::class.simpleName }

    private var isHvmbEnabled: Boolean = FeatureFlagEntry.MRT_HVMB_FEATURE.defaultValueAsBoolean
    private var isSonderEnabled: Boolean = FeatureFlagEntry.MRT_SONDER_SEAMLESS_AUTH.defaultValueAsBoolean
    private var isMcomEnabled: Boolean = FeatureFlagEntry.MRT_MCOM_SEAMLESS_AUTH.defaultValueAsBoolean

    init {
        applicationScope.launch {
            isHvmbEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HVMB_FEATURE)
            isSonderEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_SONDER_SEAMLESS_AUTH)
            isMcomEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_MCOM_SEAMLESS_AUTH)
        }
    }

    /**
     * Method initializes the service for Custom tab. Service is bound only if the device supports the
     * [CustomTabsClient]
     */
    fun launchCustomTabService() {
        //Should not initialize the service if custom tab is not supported by the device
        if (!isCustomTabSupported) {
            return
        }
        //Start the service if custom tab is supported
        CustomTabsClient.bindCustomTabsService(
                context,
                "com.android.chrome",
                object : CustomTabsServiceConnection() {
                    override fun onCustomTabsServiceConnected(
                            name: ComponentName,
                            client: CustomTabsClient
                    ) {
                        TLogger.d(tag, "WARMUP = ${client.warmup(0)}")
                        val session: CustomTabsSession? = client.newSession(CustomTabsCallback())
                        session?.apply {
                            mayLaunchUrl("https://www.marriott.com".toUri(), null, null)
                        }
                    }

                    override fun onServiceDisconnected(name: ComponentName?) {
                        //No-Op
                    }
                }
        )
    }

    //Check if custom tab supported
    private val isCustomTabSupported: Boolean by lazy {
        val isSupported = checkIfCustomTabSupported(context = context)
        isSupported
    }

    /**
     * Method launches the given URL in the appropriate container.
     *  if the URL is an deeplink URL then, method launches the deeplink using the NavGraph component.
     *  If the URL is an HTTP URL then,the URL is opened in [CustomTabsClient] if device supports it otherwise
     *  it is launched in StandardWebViewFragment
     *
     *  [CustomTabsClient] may not be supported by Chinese devices so the URLs would be launched in StandardWebViewFragment
     *
     *  [urlStr] - URL
     *  [activity] - an activity instance
     *  [useChromeTab] - Use Chrome Tab
     *  [navigate] - a function to open the URL in standard web view if custom tab is not supported
     *
     */
    @Deprecated(
        "If calling openWeb from a fragment, use the openWeb method that requires a fragment instead of an activity"
    )
    fun openWeb(
            urlStr: String?,
            activity: Activity?,
            useChromeTab: Boolean = true,
            navigate: (url: String) -> Boolean
    ) {
        /**
         * Before the web controller opens the standard chrome tab,
         * we need to check if seamless auth is needed and redirect
         * to our custom web view accordingly. Otherwise go to chrome tab
         *
         * We put this here rather than sprinkle this same logic around
         * anytime you want to navigate to a web view
         */
        try {
            when {
                urlStr.isNullOrEmpty() -> {
                    TLogger.w(tag, "URL is empty or null: $urlStr")
                }
                DeepLinkUtils.isDeepLink(urlStr) -> {
                    processDeepLink(urlStr, activity)
                }
                DeepLinkUtils.isThirdPartyAppDeepLink(urlStr) -> {
                    openThirdPartyApp(activity, urlStr)
                }
                seamlessAuthDomainRequired(urlStr) -> {
                    getSeamlessAuthPartner(urlStr)?.let { partner ->
                        pendingSeamlessAuthStore.set(urlStr, partner)
                        navigate("")
                    }
                }
                else -> {
                    checkIfCustomChromeTab(
                        urlStr,
                        activity,
                        useChromeTab,
                        navigate
                    )
                }
            }
        } catch (e: Exception) {
            CrashReporter.logWarning("WebController", throwable = e)
        }
    }

    /**
     * Method launches the given URL in the appropriate container.
     *  if the URL is an deeplink URL then, method launches the deeplink using the NavGraph component.
     *  If the URL is an HTTP URL then,the URL is opened in [CustomTabsClient] if device supports it otherwise
     *  it is launched in StandardWebViewFragment
     *
     *  [CustomTabsClient] may not be supported by Chinese devices so the URLs would be launched in StandardWebViewFragment
     *
     *  [urlStr] - URL
     *  [fragment] - a fragment instance
     *  [useChromeTab] - Use Chrome Tab
     *  [navigate] - a function to open the URL in standard web view if custom tab is not supported
     *
     */
    fun openWeb(
        urlStr: String?,
        fragment: Fragment,
        useChromeTab: Boolean = true,
        onNavigateComplete: (() -> Unit)? = null,
        navigate: (url: String) -> Boolean,
    ) {
        /**
         * Before the web controller opens the standard chrome tab,
         * we need to check if seamless auth is needed and redirect
         * to our custom web view accordingly. Otherwise go to chrome tab
         *
         * We put this here rather than sprinkle this same logic around
         * anytime you want to navigate to a web view
         */

        try {
            when {
                urlStr.isNullOrEmpty() -> {
                    TLogger.w(tag, "URL is empty or null: $urlStr")
                }
                DeepLinkUtils.isDeepLink(urlStr) -> {
                    processDeepLink(urlStr, fragment.requireActivity())
                }
                DeepLinkUtils.isThirdPartyAppDeepLink(urlStr) -> {
                    openThirdPartyApp(fragment.requireActivity(), urlStr)
                }
                seamlessAuthDomainRequired(urlStr) -> {
                    getSeamlessAuthPartner(urlStr)?.let { partner ->
                        pendingSeamlessAuthStore.set(urlStr, partner)
                        navigate("")
                    }
                }
                else -> {
                    checkIfCustomChromeTab(
                        urlStr,
                        fragment,
                        useChromeTab,
                        navigate
                    )
                }
            }
        } catch (e: Exception) {
            CrashReporter.logWarning(
                "WebController",
                properties = mapOf(
                    "errorMessage" to e.message.getOrDefault("No Message")
                )
            )
        } finally {
            onNavigateComplete?.invoke()
        }
    }

    fun openWeb(
        urlStr: String?,
        fragment: Fragment,
        title: String? = null,
        showShareButton: Boolean = false, // currently there is no requirement to show share button
    ) {
        openWeb(urlStr, fragment, false) {
            fragment.findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_components_10,
                resId = R.id.jsBridgeWebViewFragment,
                args = JsBridgeWebViewFragmentArgs(
                    url = it,
                    title = title.orEmpty(),
                    showShareButton = showShareButton,
                ).toBundle(),
            )
        }
    }

    private fun checkIfCustomChromeTab(
        url: String,
        fragment: Fragment,
        useChromeTab: Boolean = true,
        navigate: (url: String) -> Boolean
    ) {
        val overrideUrl: String = debugRepository.getWebsiteOverride(url).let { foundOverrideUrl ->
            if (foundOverrideUrl == null) {
                url.requireHttpScheme()
            } else {
                Toast.makeText(context, "Overriding Url", Toast.LENGTH_SHORT).show()
                foundOverrideUrl.requireHttpScheme()
            }
        }
        // Check if Custom Tab supported; If supported we would like to launch the HTTP URLs
        // in Custom tabs; CN devices usually does not support the custom tabs so they should
        // launch the URLs in standard web view
        if (useChromeTab && isCustomTabSupported) {
            openChromeTab(overrideUrl, url.requireHttpScheme(), fragment.requireActivity())
        } else {
            navigate(overrideUrl)
        }
    }

    fun openThirdPartyApp(fragment: Fragment, urlStr: String) {
        openThirdPartyApp(fragment.activity, urlStr)
    }

    private fun openThirdPartyApp(activity: Activity?, urlStr: String) {
        activity?.let {
            val intent = Intents.openLink(urlStr)
            if (intent.resolveActivity(it.packageManager) != null) {
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                it.startActivity(intent)
            } else {
                (it as MainActivity).mainCoordinatorLayout?.run {
                    DeepLinkUtils.getErrorMessageResId(urlStr)?.let { resId ->
                        MRTSnackbar.makeAlertAutoDismiss(this, resId)
                                .setIcon(R.drawable.ic_alert_large_10)
                                .addAction(R.string.CLOSE_BUTTON).show()
                    }
                }
            }
        }
    }

    private fun checkIfCustomChromeTab(
            url: String,
            activity: Activity?,
            useChromeTab: Boolean = true,
            navigate: (url: String) -> Boolean
    ) {
        val overrideUrl: String = debugRepository.getWebsiteOverride(url).let { foundOverrideUrl ->
            if (foundOverrideUrl == null) {
                url.requireHttpScheme()
            } else {
                Toast.makeText(context, "Overriding Url", Toast.LENGTH_SHORT).show()
                foundOverrideUrl.requireHttpScheme()
            }
        }
        // Check if Custom Tab supported; If supported we would like to launch the HTTP URLs
        // in Custom tabs; CN devices usually does not support the custom tabs so they should
        // launch the URLs in standard web view
        if (useChromeTab && isCustomTabSupported) {
            openChromeTab(overrideUrl, url.requireHttpScheme(), activity)
        } else {
            navigate(overrideUrl)
        }
    }

    private fun openChromeTab(url: String, originalUrl: String, activity: Activity?) = activity?.let {
        CustomTabsIntent.Builder()
                .setShowTitle(true)
                .setUrlBarHidingEnabled(false)
                .setStartAnimations(
                        context,
                        R.anim.navigation_fade_in,
                        R.anim.navigation_fade_out
                )
                .setExitAnimations(
                        context,
                        R.anim.navigation_fade_in,
                        R.anim.navigation_fade_out
                )
                .optionallyAddDebugMenu(originalUrl)
                .build().apply {
                    intent.putExtra(
                            Intent.EXTRA_REFERRER,
                            ("android-app://" + context.packageName).toUri()
                    )
                    launchUrl(it, url.toUri())
                }
    }

    private fun CustomTabsIntent.Builder.optionallyAddDebugMenu(originalUrl: String) = apply {
        // when debug menu is enabled, add option to manage override urls
        if (debugRepository.isDebugMenuEnabled.value) {
            val createWebsiteOverrideIntent = Intent(context, DebugActivity::class.java).apply {
                data = "$SCHEME_MARRIOTT_DEBUG_FULL?$FUNCTION_ID=$DEBUG_CREATE_WEBSITE_OVERRIDE".toUri()
                putExtra(DEBUG_CREATE_WEB_OVERRIDE_URL, originalUrl)
            }
            addMenuItem(
                    "Override Url",
                    PendingIntent.getActivity(
                            context,
                            0,
                            createWebsiteOverrideIntent,
                            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                    )
            )
        }
    }

    /**
     * Method checks if the custom tab is supported by the device
     */
    private fun checkIfCustomTabSupported(context: Context): Boolean {
        val pm = context.packageManager
        // Get default VIEW intent handler.
        val activityIntent = Intent()
                .setAction(Intent.ACTION_VIEW)
                .addCategory(Intent.CATEGORY_BROWSABLE)
                .setData(Uri.fromParts("http", "", null))

        // Get all apps that can handle VIEW intents.
        val resolvedActivityList = pm.queryIntentActivities(activityIntent, 0)
        val packagesSupportingCustomTabs: ArrayList<ResolveInfo> = ArrayList()
        for (info in resolvedActivityList) {
            val serviceIntent = Intent()
            serviceIntent.action = ACTION_CUSTOM_TABS_CONNECTION
            serviceIntent.setPackage(info.activityInfo.packageName)
            // Check if this package also resolves the Custom Tabs service.
            if (pm.resolveService(serviceIntent, 0) != null) {
                packagesSupportingCustomTabs.add(info)
            }
        }
        return packagesSupportingCustomTabs.isNotEmpty()
    }

    private fun processDeepLink(url: String, activity: Activity?) {
        val uri = url.toUri()
        val normalizedUrl = if (uri.isNCPDeeplink() || uri.isNewDeepLinkFlow()) {
            url
        } else {
            url.lowercase()
        }
        val parameters = DeepLinkUtils.parseUri(normalizedUrl)
        val navigate = {
            activity?.startActivity(
                    MRTNavigationBuilder(normalizedUrl.toUri())
                            .buildIntent(context)
            )
        }

        //If DeepLinking to Booking, must initialize Booking Model.
        if (DeepLinkUtils.isBooking(parameters)) {
            (activity as? AppCompatActivity)?.let {
                it.lifecycleScope.launch {
                    //create booking model
                    bookingRepository.createDeepLinkBookingModel(parameters)
                            .filterTerminalValues().first()
                    //after booking model is created, await until activity is at least resumed and then navigate
                    it.lifecycle.withResumed {
                        navigate.invoke()
                    }
                }
            }
        } else {
            navigate.invoke()
        }
    }

    private fun String.requireHttpScheme(): String =
            if (this.toUri().scheme.isNullOrBlank()) {
                "http://$this"
            } else {
                this
            }

    private fun seamlessAuthDomainRequired(url: String): Boolean {
        if (!authManager.isUserSignedIn()) {
            return false
        }

        val seamlessAuthPartnerDomain = getSeamlessAuthPartner(url)

        return seamlessAuthPartnerDomain?.isSeamlessAuthEnabled(
            isHvmbEnabled = isHvmbEnabled,
            isSonderEnabled = isSonderEnabled,
            isMcomEnabled = isMcomEnabled,
        )
        ?: false
    }

    /**
     * Check if seamless auth is enabled for the given partner.
     * QRV_CORPORATE and MI_DIDI are always enabled (no feature flag).
     */
    private fun SeamlessAuthPartner.isSeamlessAuthEnabled(
        isHvmbEnabled: Boolean,
        isSonderEnabled: Boolean,
        isMcomEnabled: Boolean
    ): Boolean = when (this) {
        SeamlessAuthPartner.HVMB -> isHvmbEnabled
        SeamlessAuthPartner.SONDER -> isSonderEnabled
        SeamlessAuthPartner.MCOM -> isMcomEnabled
        SeamlessAuthPartner.MI_DIDI -> true
        SeamlessAuthPartner.QRV_CORPORATE -> true // Always enabled
    }

}

package com.marriott.mrt.v10.features.common.splash_screen

import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import androidx.core.net.toUri
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.push.NotificationTypes
import com.marriott.mrt.core.util.AJOBlock
import com.marriott.mrt.core.util.AdobeUtils
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.service.MarketingService
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.LaunchScreen
import com.marriott.mrt.v10.core.deep_links.BookingDeeplinkUtils
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.BranchIO
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Param
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.COBRAND_WEB_VIEW
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.FIND_HOTEL
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.FIND_HOTEL_YOUR_SEARCH
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Value
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils.isNCPDeeplink
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils.isNewDeepLinkFlow
import com.marriott.mrt.v10.core.networking.HttpResponseStatus
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.ApplicationStatePrefs
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoining
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.feature_highlights.FeatureHighlightsRepository
import com.marriott.mrt.v10.core.repositories.iata.IATARepository
import com.marriott.mrt.v10.core.repositories.kill_switch.KillSwitchRepository
import com.marriott.mrt.v10.core.repositories.kill_switch.observeKillSwitch
import com.marriott.mrt.v10.core.repositories.launch_ads.LaunchAdsRepository
import com.marriott.mrt.v10.core.repositories.properties.PreLoadPropertyRepository
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.repositories.startup_consent.StartUpConsentRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.AdsPageUtils
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view.SearchResultsFragment
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Named

/**
 * ViewModel for [MainSplashScreenActivity]. Handles deep link data, analytics, and anything else that
 * should be done as part of app launch.
 */
@HiltViewModel
class SplashScreenViewModel @Inject constructor(
        private val authManager: AuthManager,
        private val tripsRepository: TripsRepository,
        private val bookingRepository: BookingRepository,
        private val iataRepository: IATARepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val startUpConsentRepository: StartUpConsentRepository,
        private val signInRepository: SignInRepository,
        private val analytics: SplashScreenAnalytics,
        private val killSwitchRepository: KillSwitchRepository,
        private val configRepository: ConfigRepository,
        private val applicationScope: CoroutineScope,
        private val featureHighlightsRepository: FeatureHighlightsRepository,
        @Named(ApplicationStatePrefs.NAME) private val applicationStatePrefs: SharedPreferences,
        private val preLoadPropertyRepository: PreLoadPropertyRepository,
        private val userRepository: UserRepository,
        private val dateResolver: MRTDateResolver,
        @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME)
        private val loyaltySharedPrefs: SharedPreferences,
        private val adsPageUtils: AdsPageUtils,
        private val launchAdsRepository: LaunchAdsRepository,
        private val marketingService: MarketingService,
) : MarriottBaseViewModel<SplashScreenState, SplashScreenEvents>(analytics) {

    private val tag = SplashScreenViewModel::class.java.simpleName
    private val adsImageLoadTimeout: Long = 3000
    private val splashScreenTimeout: Long = 4000
    private var splashScreenTimeoutJob: Job? = null

    override fun buildInitialState(): SplashScreenState = SplashScreenState()

    init {
        updateAppOpenedVersion()
        featureHighlightsRepository.resetBypassInterrupt()
    }

    /**
     * Runs logic special to the Splash Screen for refreshing Core Data
     *
     * First checks Kill Switch - if necessary, user will be blocked.
     *
     * After kill switch passes, we will check cached config for forced/soft upgrades.
     *
     * If those don't exist, we will request that config and feature flags be updated in the
     * background as the rest of the Splash Flow completes.
     */
    fun splashCoreDataRefresh(dataString: String? = null) = viewModelScope.launch {
        MainApplication.getInstance().sdkInitialization?.await()
        CrashReporter.startTransactionTimerProperty(
                LaunchScreen.TRANSACTION,
                LaunchScreen.PROPERTY_TIMER_KILL_SWITCH_CHECK,
                trackWithTrace = true
        )
        val killSwitchOn = killSwitchRepository.killSwitch()
                .observeKillSwitch().filterTerminalValues()
                .first().value()?.isKillSwitchOn() ?: false
        CrashReporter.endTransactionTimerProperty(
                LaunchScreen.TRANSACTION,
                LaunchScreen.PROPERTY_TIMER_KILL_SWITCH_CHECK
        )

        if (killSwitchOn) {
            sendEvent(SplashScreenEvents.NavigateToKillSwitch)
            return@launch
        }

        CrashReporter.startTransactionTimerProperty(
                LaunchScreen.TRANSACTION,
                LaunchScreen.APP_CONFIG,
                trackWithTrace = true
        )
        //  We need to make this call synchronous for the new Client Secret
        featureFlagRepository.refreshAllFeatureFlags()

        if (checkForCachedUpgrade(configRepository.lastKnownConfig())) {
            CrashReporter.endTransactionTimerProperty(
                    LaunchScreen.TRANSACTION,
                    LaunchScreen.APP_CONFIG
            )
            sendEvent(SplashScreenEvents.RunDefaultCoreDataFlow)
            return@launch
        }

        //wait here until refresh tokens complete.
        val job1 = launch {
            refreshAppSession()
        }
        val job2 = launch(Dispatchers.IO) {
            if (adsPageUtils.shouldShowAdsScreen(dataString.orEmpty())) {
                val functionDone = withTimeoutOrNull(adsImageLoadTimeout) {
                    loadLaunchAdsContent()
                    true
                }
                if (functionDone != true) {
                    CrashReporter.logWarning(
                            title = "Preload ADs timeout",
                            message = "Preload ADs and images for more than $adsImageLoadTimeout milliseconds"
                    )
                }
            }
        }
        joinAll(job1, job2)

        //run on app scope so that they finish even if VM navigates forward.
        //these calls are non-blocking and are made here as a jumpstart for MainActivity.
        applicationScope.launch {
            launch {
                configRepository.refreshConfig()
            }
            launch {
                if (authManager.customerId?.isNotEmpty() == true) {
                    tripsRepository.getTrips(
                            TripStatus.ACTIVE
                    ).observeTrips().filterTerminalValues().first()
                }
            }
        }
        //Register Analytics and Target Extensions base on Feature Flag state
        AdobeUtils.registerAnalyticsAndTargetExtension(featureFlagRepository)
        CrashReporter.endTransactionTimerProperty(
                LaunchScreen.TRANSACTION,
                LaunchScreen.APP_CONFIG
        )
        sendEvent(SplashScreenEvents.OnInitialRefreshComplete)
    }

    private suspend fun loadLaunchAdsContent() {
        // Fetch User info from cache
        val userInfo = userRepository.getUserInfoFromDB(authManager.customerIdOrEmpty)
        // Fetch User's rewards info from cache
        val userRewards = userRepository.getRewardsFromDB(authManager.customerIdOrEmpty)
        // Fetch User's promotions info from cache
        val promotionsFlow = userRepository.getPromotionsFromDB(authManager.customerIdOrEmpty)
        val daysSinceJoining = userRewards?.daysSinceJoining(dateResolver).getOrDefault()
        val promotionId = loyaltySharedPrefs.getString(
                SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION,
                null
        )
        val demParameter = DEMParameter.Builder()
                .setMbox(TargetMbox.LaunchAds.TARGET_KEY_LAUNCH_ADS)
                .addTargetParams(daysSinceJoining, userRewards, promotionId)
                .addPromotionsParams(userPromotionsModel = promotionsFlow)
                .addAddressProperty(userInfo)
                .loadCustomizeSourceContent(true)
                .build()
        val result = launchAdsRepository.fetchLaunchAdsContent(demParameter)
        result?.adsContent?.let { content ->
            content.image?.nullIfEmpty()?.let { url ->
                // Need to ensure that the url should be completed
                // Logo and darkModeLogo just asynchronous request, no need to wait for it to complete.
                content.logo.nullIfEmpty()?.let { logo ->
                    adsPageUtils.preloadLogo(logo)
                }
                content.darkModeLogo.nullIfEmpty()?.let { darkModeLogo ->
                    adsPageUtils.preloadLogo(darkModeLogo)
                }

                // Refresh the glide cache every launching the app
                adsPageUtils.preloadImage(url)?.let { cachedImagePath ->
                    adsPageUtils.updateCachedAdsResource(url, cachedImagePath)
                    launchAdsRepository.saveLaunchAdsContent(result.originalDEMModel)
                }
            }
        }
    }

    /**
     * Start splash screen logic. This will start a timeout while the app checks for Branch.io,
     * Active Trip, and other deep links. If the logic doesn't complete before the timeout (slow
     * network connection), the NavigateToApp event will fire to continue the user into the app
     * within a reasonable amount of time.
     */
    fun startSplashScreen(deepLinkData: Uri?, deeplinkExtras: Bundle?) {
        // starting splash screen logic - start timeout
        splashScreenTimeoutJob?.cancel()
        splashScreenTimeoutJob = viewModelScope.launch {
            delay(splashScreenTimeout)
            TLogger.w(tag, "Splash screen timed out - continuing to app.")
            sendEvent(
                    SplashScreenEvents.NavigateToApp(
                            isTimeout = true,
                            data = null
                    )
            )
        }

        viewModelScope.launch {
            preLoadPropertyRepository.warmUpPreloadData()
        }

        viewModelScope.launch {
            val isBranchIOFlagEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.BRANCH_DEEP_LINK
            )
            if (isBranchIOFlagEnabled && DeviceUtils.isDeviceConnected(
                        MainApplication.getInstance()
                )
            ) {
                // Branch.io is enabled - Branch SDK requires Activity so send event to check it
                sendEvent(
                        SplashScreenEvents.CheckBranchIOData(
                                DeepLinkUtils.isBranchIODeepLink(deepLinkData?.toString().orEmpty())
                        )
                )
            } else {
                // Branch.io is disabled - continue with any deep link handling without Branch data
                handleDeepLinks(
                        deepLinkData = deepLinkData,
                        branchParamsJson = null,
                        deeplinkExtras = deeplinkExtras
                )
            }
        }
    }

    /**
     * Handle deep link data as part of the app launch process. This methods ensures that deep link
     * Uri data is normalized so all schema matching will work. This handles deep links in the
     * follow sequence:
     *
     * IF deepLinkData exists: user has selected a deep link - use it
     *
     * ELSE-IF Branch.io deep link exists: turn into marriott:// deep link and use it
     *
     * ELSE-IF there is an active Trip: create marriott:// Trip deep link and use it
     *
     * ELSE: no deep link, open app normally
     */
    @Suppress("detekt:LongMethod", "detekt:CyclomaticComplexMethod")
    fun handleDeepLinks(
            deepLinkData: Uri?,
            branchParamsJson: JSONObject?,
            deeplinkExtras: Bundle?
    ) {
        viewModelScope.launch {
            CrashReporter.startTransactionTimerProperty(
                    LaunchScreen.TRANSACTION,
                    LaunchScreen.PROPERTY_TIMER_DEEP_LINK_HANDLING,
                    trackWithTrace = true
            )

            // create and normalize deep link Uri so schema matching will work everywhere
            var deepLinkDataNormalized: Uri? = getNormalizedDeepLink(
                    deepLinkData,
                    branchParamsJson,
                    deeplinkExtras
            )

            // optionally specify the deep link graph Id
            // needed when multiple graphs can handle the same Uri, such as the sign in screen
            var deepLinkGraphId: Int? = null

            if (deepLinkDataNormalized != null) {
                marketingService.extractGlobalAttributesFromDeeplink(deepLinkDataNormalized.toString())

                // prep for and modify deep link as needed based on feature flags, destination, etc.
                val modifiedDeepLinkData = prepareForDeepLink(deepLinkDataNormalized)
                deepLinkDataNormalized = modifiedDeepLinkData.first
                deepLinkGraphId = modifiedDeepLinkData.second
                val deepLinkParams = modifiedDeepLinkData.third

                deepLinkParams[Param.BYPASS_INTERRUPTS]?.let {
                    featureHighlightsRepository.updateBypassInterrupt(it)
                }

                // store IATA # in repo
                deepLinkParams[Param.IATA_ID]?.let { iataRepository.storeIataNumber(it) }

                trackDeepLinkAnalytics(deepLinkParams)

                // for this session of the app, we will block all AJO events to ensure it
                // doesn't interfere with critical flows.
                MarriottAnalytics.AJO_BLOCK_STATUS = AJOBlock.BlockAll
            }

            // splash screen logic completed - cancel timeout
            splashScreenTimeoutJob?.cancel()

            if (deepLinkDataNormalized?.path?.startsWith(
                        Value.PATH_PREFIX_RESET_PASSWORD, true
                ) == true
            ) {
                // reset token should not be converted to lower case
                sendEvent(
                        SplashScreenEvents.NavigateToApp(
                                false,
                                deepLinkData,
                                deepLinkGraphId
                        )
                )
            } else {
                sendEvent(
                        SplashScreenEvents.NavigateToApp(
                                false,
                                deepLinkDataNormalized,
                                deepLinkGraphId
                        )
                )
            }
        }
    }

    /**
     * This method modifies the deep link and/or app based on the deep link. For example, if a deep
     * link should be changed based on a feature flag or if the app needs to successfully prep some
     * data before following the deep link (such as BookingModel), that logic should be done here.
     *
     * @return a [Triple] where:
     *   First = modified deep link Uri
     *   Second = optional deep link graph id
     *   Third = modified deep link params map
     */
    private suspend fun prepareForDeepLink(
            originalDeepLinkDataNormalized: Uri
    ): Triple<Uri?, Int?, Map<String, String?>> {
        var deepLinkDataNormalized: Uri? = originalDeepLinkDataNormalized
        // optionally specify the deep link graph Id
        // needed when multiple graphs can handle the same Uri, such as the sign in screen
        var deepLinkGraphId: Int? = null
        var deepLinkParams = DeepLinkUtils.parseUri(originalDeepLinkDataNormalized)

        when {
            Screen.isBooking(deepLinkParams[Param.FUNCTION_ID]) -> {
                val bookingDeepLinkTriple =
                        prepareForBookingDeepLink(
                                originalDeepLinkDataNormalized = originalDeepLinkDataNormalized
                        )
                deepLinkDataNormalized = bookingDeepLinkTriple.first
                deepLinkGraphId = bookingDeepLinkTriple.second
                deepLinkParams = bookingDeepLinkTriple.third
            }

            Screen.isSignIn(deepLinkParams[Param.FUNCTION_ID]) -> {
                if (authManager.customerId.isNullOrEmpty()) {
                    // require the discover graph to handle this nested sign in graph deep link
                    // all other graphs require authentication before viewing deep links
                    deepLinkGraphId = R.navigation.discover_10
                } else {
                    deepLinkDataNormalized = null
                }
            }
        }

        return Triple(deepLinkDataNormalized, deepLinkGraphId, deepLinkParams)
    }

    private suspend fun prepareForBookingDeepLink(
            originalDeepLinkDataNormalized: Uri
    ): Triple<Uri?, Int?, Map<String, String?>> {
        var deepLinkDataNormalized: Uri? = originalDeepLinkDataNormalized
        // optionally specify the deep link graph Id
        // needed when multiple graphs can handle the same Uri, such as the sign in screen
        var deepLinkParams = BookingDeeplinkUtils.normalizeDeeplinkData(
            DeepLinkUtils.parseUri(originalDeepLinkDataNormalized)
        )

        /**
         * Update the URI if Your Search Redesign feature flag is enabled
         * and if it is a search options deep link.
         * This code is only needed until search options is retired
         * The deeplink adds a parameter to let Search Results VM to show Your Search
         * this will be needed even after APP-17821 is completed.
         */
        val isYourSearchFlagEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN
        )
        if (isYourSearchFlagEnabled && deepLinkParams[Param.FUNCTION_ID] == FIND_HOTEL) {
            deepLinkDataNormalized = DeepLinkUtils
                    .createDeepLinkUri(
                            url = deepLinkDataNormalized.toString().replace(
                                    "${Param.FUNCTION_ID}=$FIND_HOTEL",
                                    "${Param.FUNCTION_ID}=$FIND_HOTEL_YOUR_SEARCH"
                            ),
                            map = mapOf(
                                    Pair(
                                            SearchResultsFragment.SHOW_YOUR_SEARCH_ARGS_KEY,
                                            true.toString()
                                    )
                            )
                    )
            deepLinkParams = DeepLinkUtils.parseUri(deepLinkDataNormalized)
        }

        // must populate BookingModel before navigating to deep link
        if (bookingRepository.createDeepLinkBookingModel(deepLinkParams)
                    .filterTerminalValues().first().isError
        ) {
            // populating BookingModel failed - abandon deep link
            deepLinkDataNormalized = null
        }

        return Triple(deepLinkDataNormalized, null, deepLinkParams)
    }

    /**
     * Create a normalized deep link Uri so schema matching will work everywhere
     */
    private fun getNormalizedDeepLink(
        deepLinkData: Uri?,
        branchParamsJson: JSONObject?,
        deeplinkExtras: Bundle?
    ): Uri? =
        if (deepLinkData == null ||
            DeepLinkUtils.isBranchIODeepLink(deepLinkData.toString()) ||
            DeepLinkUtils.isAdobeGriffonDeepLink(deepLinkData.toString())
        ) {
            // no deep link or possible Branch.io link - check if we should create one
            // if this is an Adobe Griffon deep link we want to ignore it since it's handled by the Adobe SDK
            getBranchIODeepLink(branchParamsJson)
        } else {
            generateUri(deepLinkData, deeplinkExtras)
        }

    /**
     *  For the Co brand web view deeplink
     *  The Destination Url can not be converted to lower case or the url will not load in the web view
     */
    private fun generateUri(deepLinkData: Uri, deeplinkExtras: Bundle?): Uri {
        return when {
            deepLinkData.authority.equals(BuildConfig.CN_PUSH_HOST_NAME, true) -> {
                generateUriCnDeepLink(deepLinkData, deeplinkExtras)
            }

            deepLinkData.toString().contains(COBRAND_WEB_VIEW) -> {
                DeepLinkUtils.createDeepLinkUri(deepLinkData.toString())
            }
            // We dont want to lowercase the URI if the deeplink type is DL. Simply recreate the deeplink
            deepLinkData.isDLTypeDeepLinkUri() -> {
                DeepLinkUtils.createDeepLinkUri(
                    url = deepLinkData.buildUpon().clearQuery().toString(),
                    map = buildMap {
                        deepLinkData.queryParameterNames.forEach { name ->
                            deepLinkData.getQueryParameter(name)?.let {
                                if (name.equals(Param.FUNCTION_ID, true)) {
                                    this[name] = NotificationTypes.DeeplinkNotification.type
                                } else {
                                    this[name] = it
                                }
                            }
                        }
                    }
                )
            }

            else -> when {
                deepLinkData.isNCPDeeplink() || deepLinkData.isNewDeepLinkFlow() -> deepLinkData
                // Could be removed if all FIDs are migrated, always keep original link
                else -> DeepLinkUtils.createDeepLinkUri(deepLinkData.toString().lowercase())
            }
        }
    }

    private fun Uri.isDLTypeDeepLinkUri() =
        getQueryParameter(Param.FUNCTION_ID).equals(NotificationTypes.DeeplinkNotification.type, true)

    private fun generateUriCnDeepLink(deepLinkData: Uri, deeplinkExtras: Bundle?): Uri {
        val uri = DeepLinkUtils.createDeepLinkUri(
            deepLinkData.toString().replace(
                BuildConfig.CN_PUSH_HOST_NAME,
                Value.DEEP_LINK_AUTHORITY
            ).lowercase(),
            mapOf(
                Param.TURL to deeplinkExtras?.getString(
                    PushConstants.KEY_TURL
                ).orEmpty()

            )
        )

        return if (NotificationTypes.DeeplinkNotification.type.equals(
                uri.getQueryParameter(Param.FUNCTION_ID),
                true
            )
        ) {
            deeplinkExtras?.let { bundle ->
                bundle.getString(PushConstants.KEY_DESTINATION_URL)?.let {
                    DeepLinkUtils.createDeepLinkUri(
                        it,
                        mapOf(
                            Param.TURL to deeplinkExtras.getString(
                                PushConstants.KEY_TURL
                            ).orEmpty()
                        )
                    )
                }
            } ?: uri
        } else {
            uri
        }
    }

    /**
     * Check for a Branch.io deep link using the params JSON returned by the Branch.io SDK. When
     * a Branch.io deep link is found, build the marriott:// scheme deep link Uri from the params in
     * the Branch.io JSON. This doesn't use the "marriottDeepLink" value from the Branch.io JSON
     * because we may need other params provided in the Branch.io JSON that aren't included with
     * that value (IATA, analytics, etc.).
     */
    private fun getBranchIODeepLink(branchParamsJson: JSONObject?): Uri? =
        if (branchParamsJson != null &&
            !branchParamsJson.has(BranchIO.JSON_NAME_NON_BRANCH_LINK) &&
            branchParamsJson.has(BranchIO.JSON_NAME_CLICKED_BRANCH_LINK) &&
            branchParamsJson.getString(BranchIO.JSON_NAME_CLICKED_BRANCH_LINK).toBoolean()
        ) {
            getDeepLinkFromBranchPayload(branchParamsJson)
        } else {
            null
        }

    private fun getDeepLinkFromBranchPayload(branchParamsJson: JSONObject): Uri? =
        // Check if we have deeplink_path in the payload
        if (branchParamsJson.has(BranchIO.KEY_DEEPLINK_PATH) &&
            branchParamsJson.getString(BranchIO.KEY_DEEPLINK_PATH).isNotEmpty()
        ) {
            val deeplink = branchParamsJson.getString(BranchIO.KEY_DEEPLINK_PATH)
            deeplink.toUri()
        } else {
            /// deeplink_path is not set, then create the branch deeplink
            // also do not add branch params into new deeplink
            val marriottDeepLinkUriBuilder = Value.SCHEME_MARRIOTT_CN_FULL.toUri().buildUpon()
            branchParamsJson.keys().filterOutBranchKeys().forEach { key ->
                (branchParamsJson[key] as? String)?.let { value ->
                    marriottDeepLinkUriBuilder.appendQueryParameter(
                        key.lowercase(),
                        value.lowercase()
                    )
                }
            }
            marriottDeepLinkUriBuilder.build()
        }

    /**
     * Method filters out the keys that are Branch specific in the payload.
     *
     * Branch payload has multiple parameters starting with a special character - [+,~,$]. These parameters
     * are specific to Branch SDK, we do not use in our app. therefore, we are removing
     * these while we construct a new deep link from branch payload.
     *
     * For more information about these params please visit :
     * [ https://help.branch.io/using-branch/docs/creating-a-deep-link#section-configure-deep-links]
     *
     */
    private fun Iterator<String>.filterOutBranchKeys() = buildList {
        val pattern = Regex("^[+~\$].*")
        while (hasNext()) {
            val key = next()
            if (pattern.containsMatchIn(key).not()) {
                add(key)
            }
        }
    }

    /**
     * Check the deep link params to determine the type of deep link and call any necessary
     * analytics.
     */
    private fun trackDeepLinkAnalytics(deepLinkParams: Map<String, String?>) {
        // track shortcuts
        if (deepLinkParams[Param.LINK_TYPE] == Value.LINK_TYPE_SHORTCUT) {
            when (deepLinkParams[Param.FUNCTION_ID]) {
                Screen.HOME_PAGE -> analytics.trackDLHomeShortcut()
                Screen.MY_RESERVATIONS -> analytics.trackDLTripsShortcut()
                Screen.MY_ACCOUNT -> analytics.trackDLAccountShortcut()
            }
        }

        //if Source Id is from adobe, then track adobe campaign push notifications
        if (deepLinkParams[Param.SOURCE_ID] == Value.ADOBE_CAMPAIGN) {
            trackAdobeCampaignPushNotificationClick(deepLinkParams)
        }
    }

    /**
     * Analytics tracking when push notifications from adobe is tapped.
     */
    private fun trackAdobeCampaignPushNotificationClick(deepLinkParams: Map<String, String?>) {
        val deliveryId: String = deepLinkParams[Param.DELIVERY_ID].orEmpty()
        val broadLogId: String = deepLinkParams[Param.BROAD_LOG_ID].orEmpty()
        val customerKey: String = deepLinkParams[Param.CUSTOMER_KEY].orEmpty()
        val campaignKey: String = deepLinkParams[Param.CAMPAIGN_KEY].orEmpty()
        val actionId: String = deepLinkParams[Param.ACTION_ID].orEmpty()
        val trackActionId: String = deepLinkParams[Param.ANALYTICS_ACTION_NAME].orEmpty()

        // Send NCK and CK values to Adobe Analytics
        analytics.trackCampaignInformation(campaignKey, customerKey)
        //if TURL value is 0 , the push is transactional, if 1 , push is a marketing push.
        // Right now, only marketing push URL is configured into the Adobe Launch, so calling
        // following code for transactional push is irrelevant. In future, if we have all configurations
        // in place, then we may need to remove following if check

        if (deepLinkParams[Param.TURL].equals(PushConstants.TURL_MARKETING_PUSH, true)) {
            // Let Adobe know the user opened the push
            analytics.trackMarketingPush(
                    broadLogId = broadLogId,
                    deliveryId = deliveryId,
                    actionId = actionId
            )
        } else if (deepLinkParams[Param.TURL].equals(PushConstants.TURL_TRANSACTIONAL_PUSH, true)) {
            analytics.trackTransactionalPush(
                    trackActionId = trackActionId,
                    broadLogId = broadLogId,
                    deliveryId = deliveryId,
                    actionId = actionId
            )
        }
    }

    /**
     * Store which version of the app the user has opened most recently. This can be used to
     * determine if the user is opening the app after a fresh install or if they've upgraded from
     * some previous version that they previously opened. For users below 10.3.0, it will always
     * appear to be a fresh install because nothing was tracked before that version.
     */
    private fun updateAppOpenedVersion() {
        val applicationStatePrefsEditor = applicationStatePrefs.edit()
        val currentAppVersion = DeviceUtils.Versions.getSimpleVersionName()
        val lastOpenedAppVersion = applicationStatePrefs.getString(
                ApplicationStatePrefs.Keys.APP_VERSION_OPENED_LATEST,
                null
        )
        if (lastOpenedAppVersion?.isNotEmpty() == true && lastOpenedAppVersion != currentAppVersion) {
            applicationStatePrefsEditor.putString(
                    ApplicationStatePrefs.Keys.APP_VERSION_OPENED_PREVIOUS,
                    lastOpenedAppVersion
            )
        }
        applicationStatePrefsEditor.putString(
                ApplicationStatePrefs.Keys.APP_VERSION_OPENED_LATEST,
                DeviceUtils.Versions.getSimpleVersionName()
        )
                .apply()
    }

    /**
     * checks for cached upgrade and returns true if found.
     */
    @Suppress("ReturnCount")
    private fun checkForCachedUpgrade(configModel: ConfigModel?): Boolean {
        configModel?.let {
            configModel.enhancedUrgentUpdate?.let { enhancedUrgentUpdateModel ->
                if (DeviceUtils.Versions.isNewerVersion(enhancedUrgentUpdateModel.minAppVersion)) {
                    return true
                }
            }

            configModel.urgentUpdate?.let { urgentUpdateModel ->
                if (DeviceUtils.Versions.isNewerVersion(urgentUpdateModel.minAppVersion)) {
                    return true
                }
            }

            configModel.softUpdate?.let { softUpdateModel ->
                if (DeviceUtils.Versions.isNewerVersion(softUpdateModel.minAppVersion) &&
                    DeviceUtils.Versions.isNewerVersion(
                            softUpdateModel.minAppVersion,
                            configModel.lastShownSoftUpdateVersion
                    )
                ) {
                    return true
                }
            }

            configModel.notification?.let { notificationModel ->
                if (DeviceUtils.Versions.isNewerVersion(
                            notificationModel.messageVersion,
                            configModel.lastShownNotificationVersion
                    ) &&
                    !notificationModel.message.isNullOrEmpty()
                ) {
                    return true
                }
            }
        }
        return false
    }

    /**
     * If the user is signed in, this will attempt to refresh their access token before letting them proceed.
     * If they are not signed in, this will do nothing.
     */
    private suspend fun refreshAppSession() {
        if (!authManager.refreshToken.isNullOrEmpty()) {
            //user is signed in... attempt to refresh the access token.
            val response = signInRepository.signInWithRefreshToken()

            //We only want to force sign in if its an error from the back end - ignore connection and network errors.
            val isRefreshFailure = response.isError && (
                    response.getApiError()?.httpStatus
                            ?: 0
                    ) >= HttpResponseStatus.ERROR_BAD_REQUEST

            if (isRefreshFailure) {
                authManager.postSignInStatus(AuthStatus.SignInRequired)
            }
        }
    }
}

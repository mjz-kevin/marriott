package com.marriott.mrt

import android.app.Application
import android.content.Context
import android.webkit.WebView
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.bazaarvoice.bvandroidsdk.BVConfig
import com.bazaarvoice.bvandroidsdk.BVLogLevel
import com.bazaarvoice.bvandroidsdk.BVSDK
import com.google.mlkit.common.MlKit
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.network.AkamaiBMPInterceptor
import com.marriott.mrt.core.network.edgeone.EdgeOneService
import com.marriott.mrt.core.push.PushHostComponent
import com.marriott.mrt.core.push.PushNotificationProvider
import com.marriott.mrt.core.util.AdobeUtils
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.service.MarketingService
import com.marriott.mrt.v10.core.analytics.service.TrackingService
import com.marriott.mrt.v10.core.branch.BranchSDKManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.dependency_injection.NetworkModule
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.networking.DynamicEndpointResolver
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.core.push_notification.config.PushNotificationConfig
import com.marriott.mrt.v10.core.repositories.accertify.AccertifyRepository
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.startup_consent.StartUpConsentRepository
import com.marriott.mrt.v10.core.util.KeyFlagUtils
import com.marriott.mrt.v10.core.util.WorkDatabaseUtils
import com.marriott.mrt.v10.features.web.base.manager.WebViewManager
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.ui.common.map_view.initializeMap
import com.marriott.mrt.wxapi.WeChatSdkManager
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import okhttp3.OkHttpClient
import javax.inject.Inject
import javax.inject.Named

@HiltAndroidApp
class MainApplication : Application(), PushHostComponent, Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    /**
     * Note, the below injected dependencies are lazy injected. This is to ensure that
     * they don't inject before we need them and to keep us compliant with CN where they can't
     * be injected/instantiated until we accept the terms and conditions
     */
    @Inject
    lateinit var _okHttpClient: dagger.Lazy<OkHttpClient>
    val okHttpClient: OkHttpClient by lazy { _okHttpClient.get() }

    @Inject
    lateinit var _pushNotificationProvider: dagger.Lazy<PushNotificationProvider>
    val pushNotificationProvider: PushNotificationProvider by lazy { _pushNotificationProvider.get() }

    @Inject
    lateinit var _pushNotificationRepository: dagger.Lazy<PushNotificationRepository>
    val pushNotificationRepository: PushNotificationRepository by lazy { _pushNotificationRepository.get() }

    @Inject
    lateinit var _marriottAnalytics: dagger.Lazy<MarriottAnalytics>
    val marriottAnalytics: MarriottAnalytics by lazy { _marriottAnalytics.get() }

    @Inject
    lateinit var _brandInfo: dagger.Lazy<BrandInfo>
    val brandInfo: BrandInfo by lazy { _brandInfo.get() }

    @Inject
    lateinit var _debugRepository: dagger.Lazy<DebugRepository>
    val debugRepository: DebugRepository by lazy { _debugRepository.get() }

    @Inject
    lateinit var _keyFlagUtils: dagger.Lazy<KeyFlagUtils>
    val keyFlagUtils: KeyFlagUtils by lazy { _keyFlagUtils.get() }

    @Inject
    lateinit var _accertifyRepository: dagger.Lazy<AccertifyRepository>
    val accertifyRepository: AccertifyRepository by lazy { _accertifyRepository.get() }

    @Inject
    lateinit var _applicationScope: dagger.Lazy<CoroutineScope>
    val applicationScope: CoroutineScope by lazy { _applicationScope.get() }

    @Inject
    lateinit var _ffRepository: dagger.Lazy<FeatureFlagRepository>
    val featureFlagRepository: FeatureFlagRepository by lazy { _ffRepository.get() }

    @Inject
    lateinit var _dynamicEndpointResolver: dagger.Lazy<DynamicEndpointResolver>
    val dynamicEndpointResolver: DynamicEndpointResolver by lazy { _dynamicEndpointResolver.get() }

    @Inject
    lateinit var _branchSDKManager: dagger.Lazy<BranchSDKManager>
    val branchSdkManager: BranchSDKManager by lazy { _branchSDKManager.get() }

    /**
     * This was added specifically to get around a cyclical dependency for adding headers needed
     * for DTT TODO Remove with APP-38529
     */
    @Inject
    lateinit var _bookingRepository: dagger.Lazy<BookingRepository>
    val bookingRepository: BookingRepository by lazy { _bookingRepository.get() }

    @Inject
    @Named(NetworkModule.OKHTTP_NETWORK_MONITORING)
    lateinit var _networkMonitoringOkHttpClient: dagger.Lazy<OkHttpClient>

    @Inject
    lateinit var _trackingService: dagger.Lazy<TrackingService>
    private val trackingService: TrackingService by lazy { _trackingService.get() }

    @Inject
    lateinit var _marketingService: dagger.Lazy<MarketingService>
    private val marketingService: MarketingService by lazy { _marketingService.get() }

    val networkMonitoringOkHttpClient: OkHttpClient by lazy { _networkMonitoringOkHttpClient.get() }

    @Inject
    lateinit var weChatSdkManager: WeChatSdkManager

    private val startupConsentRepository by lazy {
        StartUpConsentRepository.getInstance(this)
    }

    private val localeManager by lazy {
        LocaleManager.INSTANCE
    }

    companion object {
        @JvmStatic
        lateinit var instance: MainApplication

        @JvmName("getInstanceJvm")
        fun getInstance(): MainApplication = instance
    }

    init {
        instance = this
    }

    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        try {
            localeManager.updateLocale(this)
        } catch (e: Exception) {
            CrashReporter.logError(
                title = "Locale Update",
                message = e.message,
                throwable = e.cause
            )
        }
    }

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)
        if (isMainProcess()) {
            // This is required by the official document. refer to https://cloud.tencent.com/document/product/548/57361
            // The provider will initiate automatically when the [XGPushManager.registerPush] method is called.
            PushNotificationConfig.setAutoInit(true)
        }
    }

    override fun onCreate() {
        super.onCreate()
        if (!isMainProcess()) {
            // China build: Tencent SDK starts a secondary process that may init WebView.
            // Android does not allow multiple processes to share the same WebView data directory.
            // If process is not a main process then set the data directory name
            WebView.setDataDirectorySuffix("_WebView_${getProcessName()}")
        } else if (!isStartUpConsentRequired()) {
            initializeSDKs()?.start()
        }
    }

    override fun providePushNotificationProvider(): PushNotificationProvider =
        pushNotificationProvider

    override val workManagerConfiguration: Configuration
        get() {
            return Configuration.Builder()
                .setWorkerFactory(workerFactory)
                .setDefaultProcessName(packageName)
                .setInitializationExceptionHandler { throwable ->
                    WorkDatabaseUtils.deleteDatabase(this, throwable)
                }
                .build()
        }

    /**
     * Call to initialize SDKs. This should only be called after any required startup consents are
     * accepted.
     */
    var sdkInitialization: Deferred<Unit>? = null

    fun initializeSDKs(): Deferred<Unit>? {
        if (sdkInitialization != null) return sdkInitialization

        //Called to force the instantiation of the LocaleManager.
        localeManager.getApplicationLocale()

        //because we lazily start up the items, we need to call these manually here to ensure the observation has started.
        pushNotificationProvider
        pushNotificationRepository

        // Initialize Embrace first to support crash reporting
        CrashReporter.initialize()

        // Akamai BMP SDK
        AkamaiBMPInterceptor.initializeAkamaiBMP()
        EdgeOneService.init(this, dynamicEndpointResolver.gqlEndpoint())

        // QT
        initTrackingService()

        // UM
        initMarketingService()

        // BazaarVoice must be initialized synchronously before any Activity can be restored after
        // process death. Other SDKs continue on a background coroutine.
        initBazaarVoiceSdk()

        // Initialize Baidu Map SDK
        applicationContext.initializeMap()

        sdkInitialization = applicationScope.async(Dispatchers.IO) {
            listOf(
                async {
                    // Register all Adobe extensions (i.e. Analytics, Target, Campaign, etc.)
                    AdobeUtils.registerAdobeExtensions(debugRepository)
                },
                async {
                    // Branch.io
                    branchSdkManager.initialize()
                },
                async {
                    // Initialize MlKit
                    MlKit.initialize(this@MainApplication)
                },
                async {
                    accertifyRepository.initializeAccertifySDK()
                },
                async {
                    weChatSdkManager.regToWx()
                },
            ).awaitAll()
        }
        return sdkInitialization
    }

    private fun initTrackingService() {
        trackingService.init()
    }

    private fun initMarketingService() {
        marketingService.init()
    }

    /**
     * Wrapper around StartUpConsent Repo to allow us to quickly check if consent is needed.
     * False if non CN build. False, if consent already given.
     */
    fun isStartUpConsentRequired(): Boolean =
        startupConsentRepository.isConsentRequiredToStartSDKs()

    private fun isMainProcess(): Boolean = getProcessName() == packageName

    private fun initBazaarVoiceSdk() {
        BVSDK.builderWithConfig(
            this,
            AppConfig.BAZAAR_ENVIRONMENT_FOR_REGISTERING,
            BVConfig.Builder().clientId(AppConfig.BAZAAR_VOICE_CLIENT_NAME)
                .apiKeyConversations(AppConfig.BAZAAR_VOICE_PASSKEY)
                .build()
        )
            .okHttpClient(okHttpClient)
            .logLevel(BVLogLevel.ERROR)
            .build()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        when (level) {
            TRIM_MEMORY_UI_HIDDEN,
            TRIM_MEMORY_RUNNING_MODERATE,
            TRIM_MEMORY_RUNNING_LOW -> WebViewManager.trimToSpare()

            TRIM_MEMORY_RUNNING_CRITICAL,
            TRIM_MEMORY_BACKGROUND,
            TRIM_MEMORY_MODERATE,
            TRIM_MEMORY_COMPLETE -> WebViewManager.destroy()

            else -> Unit
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        WebViewManager.destroy()
    }
}

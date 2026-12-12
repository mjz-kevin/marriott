package com.marriott.mrt.v10.core.dependency_injection

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.work.WorkManager
import com.bazaarvoice.bvandroidsdk.BVConversationsClient
import com.bazaarvoice.bvandroidsdk.BVSDK
import com.marriott.lockframework.v2.KeyManager
import com.marriott.lockframework.v2.delegate.OnityDelegate
import com.marriott.lockframework.v2.delegate.SaflokDelegate
import com.marriott.lockframework.v2.delegate.VingDelegate
import com.marriott.lockframework.v2.vendor_manager.SaflokManager.SaflokConfig
import com.marriott.mrt.MainApplication
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.network.edgeone.EdgeOneService
import com.marriott.mrt.core.push.PushNotificationProvider
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.resolver.MRTContentResolverImpl
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.analytics.AnalyticsBatcher
import com.marriott.mrt.v10.core.analytics.AnalyticsBatcherImpl
import com.marriott.mrt.v10.core.config.EndpointConstants
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.location.LocationManager
import com.marriott.mrt.v10.core.location.LocationManagerImpl
import com.marriott.mrt.v10.core.models.persistence.property.PreLoadPropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.push_notification.impl.PushNotificationProviderImpl
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.brand.BrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.util.KeyFlagUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl
import com.marriott.mrt.v10.features.web.base.DefaultWebViewStorageCleaner
import com.marriott.mrt.v10.features.web.base.WebViewStorageCleaner
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.ui.common.brands.BrandInfoImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import javax.inject.Named
import javax.inject.Singleton

/**
 * General Dependencies to be injected by Hilt for the application. Items should only
 * be placed here if they shouldn't live within Data, Network, or Preference Modules.
 *
 * Scoped as SingletonComponent which ensures that instances can be shared across ViewModels/Activities.
 * Dependencies must still declare @Singleton on the providerFunction.
 *
 * See https://dagger.dev/hilt/components.html for more details on Component Lifecycles and other options
 */
@Module
@InstallIn(SingletonComponent::class)
object CoreModule {

    const val DISPATCHER_IO = "DispatcherIO"

    @Singleton
    @Provides
    fun provideAuthManager(
        @ApplicationContext context: Context,
        @Named(SharedPreferenceConstants.AuthPrefs.NAME) authSharedPrefs: SharedPreferences,
        @Named(SharedPreferenceConstants.RewardsNumberPrefs.NAME)
        mRewardSharedPrefs: SharedPreferences,
        applicationScope: CoroutineScope
    ): AuthManager {
        return AuthManager(context, authSharedPrefs, mRewardSharedPrefs, applicationScope)
    }

    @Singleton
    @Provides
    fun provideLocationManager(@ApplicationContext context: Context): LocationManager {
        return LocationManagerImpl(context)
    }

    @Singleton
    @Provides
    fun provideContentResolver(@ApplicationContext context: Context): MRTContentResolver {
        return MRTContentResolverImpl(context)
    }

    @Singleton
    @Provides
    fun provideDateResolver(@ApplicationContext context: Context): MRTDateResolver {
        return MRTDateResolverImpl(context)
    }

    @Singleton
    @Provides
    fun provideBrandInfo(
        applicationScope: CoroutineScope,
        configRepository: ConfigRepository,
        brandRepository: BrandRepository,
        propertyInfoDao: PropertyInfoDao,
        preLoadPropertyInfoDao: PreLoadPropertyInfoDao
    ): BrandInfo {
        return BrandInfoImpl(
            applicationScope = applicationScope,
            configRepository = configRepository,
            brandRepository = brandRepository,
            propertyInfoDao = propertyInfoDao,
            preLoadPropertyInfoDao = preLoadPropertyInfoDao
        )
    }

    @Singleton
    @Provides
    fun provideBVConversationClient(): BVConversationsClient {
        return BVConversationsClient.Builder(BVSDK.getInstance()).build()
    }

    @Singleton
    @Provides
    fun provideAnalyticBatcher(
        applicationScope: CoroutineScope,
        debugRepository: DebugRepository,
        okHttpClient: OkHttpClient
    ): AnalyticsBatcher {
        return AnalyticsBatcherImpl(applicationScope, debugRepository, okHttpClient)
    }

    @Singleton
    @Provides
    fun provideEdgeOneService(): EdgeOneService = EdgeOneService()

    @Singleton
    @Provides
    fun providePushNotificationProvider(
        @ApplicationContext context: Context,
        @Named("MarriottStatePrefs") preferences: SharedPreferences,
        applicationScope: CoroutineScope
    ): PushNotificationProvider = PushNotificationProviderImpl(
        context = context,
        applicationScope = applicationScope,
        sharedPreferences = preferences,
        consentRequired = MainApplication.getInstance()::isStartUpConsentRequired
    )

    @Singleton
    @Provides
    fun provideKeyManager(
        @ApplicationContext context: Context,
        applicationScope: CoroutineScope,
    ): KeyManager {
        val saflokConfig = SaflokConfig(
            mobileAppId = EndpointConstants.MobileKey.SAFLOK_MOBILE_APP_ID,
            userName = EndpointConstants.MobileKey.SAFLOK_USER_NAME,
            password = AppConfig.SAFLOK_KEY,
            url = AppConfig.SAFLOK_URL
        )

        val vingDelegate = VingDelegate(
            context = context
        )

        val onityDelegate = OnityDelegate(
            context = context,
            onityUrl = AppConfig.ONITY_URL,
        )

        val saflokDelegate = SaflokDelegate(
            context = context,
            saflokConfig = saflokConfig,
        )

        return KeyManager(
            context = context,
            applicationScope = applicationScope,
            onityDelegate = onityDelegate,
            saflokDelegate = saflokDelegate,
            vingDelegate = vingDelegate,
        )
    }

    @Singleton
    @Provides
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager = WorkManager.getInstance(context)

    @Singleton
    @Provides
    fun provideMRTModelStateManager(authManager: AuthManager, applicationScope: CoroutineScope): MRTModelStateManager {
        return MRTModelStateManager(authManager, applicationScope)
    }

    @Singleton
    @Provides
    fun provideApplicationScope(): CoroutineScope {
        return CoroutineScope(ProcessLifecycleOwner.get().lifecycleScope.coroutineContext + Dispatchers.IO)
    }

    @Singleton
    @Provides
    fun provideLocaleManager(): LocaleManager = LocaleManager.INSTANCE

    @Singleton
    @Provides
    fun provideKeyFlagUtils(
        @ApplicationContext context: Context,
        applicationScope: CoroutineScope,
        locationManager: LocationManager,
        localeManager: LocaleManager,
        mrtContentResolver: MRTContentResolver
    ): KeyFlagUtils {
        return KeyFlagUtils(context, applicationScope, locationManager, localeManager, mrtContentResolver)
    }

    @Singleton
    @Named(DISPATCHER_IO)
    @Provides
    fun provideDispatcherIO(): CoroutineDispatcher = Dispatchers.IO

    @Singleton
    @Provides
    fun provideWebViewStorageCleaner(
        impl: DefaultWebViewStorageCleaner
    ): WebViewStorageCleaner = impl
}

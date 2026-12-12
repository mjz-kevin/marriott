package com.marriott.mrt.v10.core.dependency_injection

import com.marriott.mrt.BuildConfig
import com.marriott.mrt.bonvoy_api.gql.GQLAppInterface
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.network.AkamaiBMPInterceptor
import com.marriott.mrt.core.network.SalesforceTokenRefreshAuthenticator
import com.marriott.mrt.core.network.interceptors.AllainzRequestInterceptor
import com.marriott.mrt.core.network.interceptors.DSAPRequestInterceptor
import com.marriott.mrt.core.network.interceptors.DSAPV1RequestInterceptor
import com.marriott.mrt.core.network.interceptors.EdgeOneInterceptor
import com.marriott.mrt.core.network.interceptors.FirstCopyRequestInterceptor
import com.marriott.mrt.core.network.interceptors.MPGRequestInterceptor
import com.marriott.mrt.core.network.interceptors.MarriottRequestInterceptor
import com.marriott.mrt.core.network.interceptors.SalesforceRequestInterceptor
import com.marriott.mrt.core.network.interceptors.SeamlessAuthPartnerRequestInterceptor
import com.marriott.mrt.v10.core.config.EndpointConstants
import com.marriott.mrt.v10.core.config.EndpointConstants.GQL
import com.marriott.mrt.v10.core.networking.CmsConfigResolver
import com.marriott.mrt.v10.core.networking.DynamicEndpointResolver
import com.marriott.mrt.v10.core.networking.common_services.CommonNetworkInterceptor
import com.marriott.mrt.v10.core.networking.graphql_services.core.DSAPNetworkInterceptor
import com.marriott.mrt.v10.core.networking.graphql_services.core.DSAPRefreshAuthenticator
import com.marriott.mrt.v10.core.networking.graphql_services.core.GQLMRTOperationInterceptor
import com.marriott.mrt.v10.core.networking.graphql_services.core.HRTInterceptor
import com.marriott.mrt.v10.core.networking.graphql_services.core.KillSwitchInterceptor
import com.marriott.mrt.v10.core.networking.v3.interceptors.DSAPV3RequestInterceptor
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.CertificatePinner
import okhttp3.OkHttpClient
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton
import javax.net.ssl.X509TrustManager

/**
 * This Module contains all the Endpoint classes used to inject into builders and
 * make Apollo or Retrofit calls.
 *
 * See https://dagger.dev/hilt/components.html for more details on Component Lifecycles and other options
 */

// Following suppresses the SQ warning:"This function has 8 parameters, which is greater than the 7 authorized"
@SuppressWarnings("kotlin:S107", "LongParameterList")
@Module
@InstallIn(SingletonComponent::class)
object NetworkEndpointModule {
    const val MARRIOTT_ENDPOINT = "GQL.MARRIOTT"
    const val CMS_ENDPOINT = "GQL.CMS"
    const val BRIGHTCOVE_ENDPOINT = "Retrofit.BrightCove"
    const val ALLIANZ_ENDPOINT = "Retrofit.Allianz"
    const val DSAP_ENDPOINT = "Retrofit.DSAP"
    const val DSAPV1_ENDPOINT = "Retrofit.DSAPv1"
    const val DSAPV3_ENDPOINT = "Retrofit.DSAPv3"
    const val DSAPCONFIG_ENDPOINT = "Retrofit.DSAPConfig"
    const val MGP_ENDPOINT = "Retrofit.MGP"
    const val MARRIOTT_NETWORK_ENDPOINT = "Retrofit.MGP"
    const val KILLSWITCH_ENDPOINT = "Retrofit.KillSwitch"
    const val SALESFORCE_ENDPOINT = "Retrofit.Salesforce"
    const val PARTNER_ENDPOINT = "Retrofit.HVMB"
    const val GREAT_LANDING_ENDPOINT = "Retrofit.GreatLanding"
    const val MCOM_ENDPOINT = "Retrofit.MCOM"
    const val QRV_CORPORATE_ENDPOINT = "Retrofit.QrvCorporate"
    const val MIDIDI_ENDPOINT = "Retrofit.MiDidi"

    /**
     * GQL ENDPOINTS
     */

    @Provides
    @Singleton
    @Named(MARRIOTT_ENDPOINT)
    fun provideMarriottGQLEndpoint(
            okhttp: OkHttpClient,
            killSwitchInterceptor: KillSwitchInterceptor,
            gqlMRTOperationInterceptor: GQLMRTOperationInterceptor,
            hrtInterceptor: HRTInterceptor,
            certificatePinner: CertificatePinner?,
            trustManager: X509TrustManager,
            refreshAuthenticator: DSAPRefreshAuthenticator,
            featureFlagRepository: FeatureFlagRepository,
            debugRepository: DebugRepository,
            gqlAppCallBack: GQLAppInterface,
            akamaiBMPInterceptor: AkamaiBMPInterceptor,
            edgeOneInterceptor: EdgeOneInterceptor,
            dsapNetworkInterceptor: DSAPNetworkInterceptor,
            dynamicEndpointResolver: DynamicEndpointResolver
    ): GQLEndpoint = GQLEndpoint {
        val gqlEndpoint = dynamicEndpointResolver.gqlEndpoint()
        this.okHttpClient = okhttp
        this.appCallback = gqlAppCallBack
        this.endpoint = when (debugRepository.getOptionalUXLPathParam()) {
            GQL.GQL_CI -> {
                // replace /v1/graph/query with /v1/graph/ci/query when CI is enabled
                gqlEndpoint.replace(GQL.GQL_PATH, GQL.GQL_CI_PATH)
            }

            GQL.GQL_CI_EXPERIMENTAL -> {
                // replace /v1/graph/query with /v1/graph/ci-experimental/query when CI-Exp is enabled
                gqlEndpoint.replace(GQL.GQL_PATH, GQL.GQL_CI_EXPERIMENTAL_PATH)
            }

            GQL.GQL_EXPERIMENTAL -> {
                // replace /v1/graph/query with /v1/graph/experimental/query when Exp is enabled
                gqlEndpoint.replace(GQL.GQL_PATH, GQL.GQL_EXPERIMENTAL_PATH)
            }

            else -> gqlEndpoint
        }
        this.authenticator = refreshAuthenticator
        addNetworkInterceptor(dsapNetworkInterceptor)
        addNetworkInterceptor(CommonNetworkInterceptor)
        addInterceptor(killSwitchInterceptor)
        addInterceptor(gqlMRTOperationInterceptor)
        addInterceptor(hrtInterceptor)
        addInterceptor(akamaiBMPInterceptor)
        addInterceptor(edgeOneInterceptor)

        certPinProvider = {
            //optionally provide cert pinning based on feature flags
            val isCertPinDisabled =
                    featureFlagRepository.isFlagEnabled(FeatureFlagEntry.CERT_PINNING_DISABLED)
            if (!isCertPinDisabled) {
                certificatePinner
            } else {
                null
            }
        }

        // We need to trust default SSL TrustManager for test builds and Production Debug build. This step is not needed
        // for Production release build.We are already trusting all SSL certificates in NetworkModule.java
        if (!BuildConfig.IS_PROD || (BuildConfig.IS_PROD && BuildConfig.DEBUG)) {
            this.trustManager = trustManager
        }
    }

    @Provides
    @Singleton
    @Named(CMS_ENDPOINT)
    fun provideCmsGQLEndpoint(
            okhttp: OkHttpClient,
            certificatePinner: CertificatePinner?,
            trustManager: X509TrustManager,
            refreshAuthenticator: DSAPRefreshAuthenticator,
            featureFlagRepository: FeatureFlagRepository,
            gqlAppCallBack: GQLAppInterface,
            dsapNetworkInterceptor: DSAPNetworkInterceptor,
            cmsConfigResolver: CmsConfigResolver
    ): GQLEndpoint = GQLEndpoint {
        this.okHttpClient = okhttp
        this.appCallback = gqlAppCallBack
        this.endpoint = cmsConfigResolver.endpoint()
        this.authenticator = refreshAuthenticator
        addNetworkInterceptor(dsapNetworkInterceptor)
        addNetworkInterceptor(CommonNetworkInterceptor)

        certPinProvider = {
            //optionally provide cert pinning based on feature flags
            val isCertPinDisabled =
                    featureFlagRepository.isFlagEnabled(FeatureFlagEntry.CERT_PINNING_DISABLED)
            if (!isCertPinDisabled) {
                certificatePinner
            } else {
                null
            }
        }

        // We need to trust default SSL TrustManager for test builds and Production Debug build. This step is not needed
        // for Production release build.We are already trusting all SSL certificates in NetworkModule.java
        if (!BuildConfig.IS_PROD || (BuildConfig.IS_PROD && BuildConfig.DEBUG)) {
            this.trustManager = trustManager
        }
    }

    /**
     * Retrofit Endpoints
     */

    @Provides
    @Singleton
    @Named(BRIGHTCOVE_ENDPOINT)
    fun provideBrightCoveEndpoint(
            converterFactory: GsonConverterFactory,
            okHttpClient: OkHttpClient
    ) = RetrofitEndpoint {
        this.endpoint = EndpointConstants.BrightCove.BRIGHT_COVE_ENDPOINT
        this.converterFactory = converterFactory
        this.okHttpClient = okHttpClient
        addNetworkInterceptor(CommonNetworkInterceptor)
    }

    @Provides
    @Singleton
    @Named(ALLIANZ_ENDPOINT)
    fun provideAllianzEndpoint(
            converterFactory: GsonConverterFactory,
            okHttpClient: OkHttpClient,
            interceptor: AllainzRequestInterceptor
    ) = RetrofitEndpoint {
        this.endpoint = AppConfig.ALLIANZ_BASE_URL
        this.converterFactory = converterFactory
        this.okHttpClient = okHttpClient
        this.interceptors.add(interceptor)
        addNetworkInterceptor(CommonNetworkInterceptor)
    }

    @Provides
    @Singleton
    @Named(DSAP_ENDPOINT)
    fun provideDSAPEndpoint(
            dsapInterceptor: DSAPRequestInterceptor,
            killSwitchInterceptor: KillSwitchInterceptor,
            hrtInterceptor: HRTInterceptor,
            certificatePinner: CertificatePinner?,
            trustManager: X509TrustManager,
            refreshAuthenticator: DSAPRefreshAuthenticator,
            featureFlagRepository: FeatureFlagRepository,
            converterFactory: GsonConverterFactory,
            okHttpClient: OkHttpClient,
            akamaiBMPInterceptor: AkamaiBMPInterceptor,
            edgeOneInterceptor: EdgeOneInterceptor,
            dsapNetworkInterceptor: DSAPNetworkInterceptor,
            dynamicEndpointResolver: DynamicEndpointResolver
    ) = RetrofitEndpoint {
        this.endpoint = dynamicEndpointResolver.dsapBaseUrl()
        this.converterFactory = converterFactory
        this.okHttpClient = okHttpClient
        this.authenticator = refreshAuthenticator
        addNetworkInterceptor(dsapNetworkInterceptor)
        addNetworkInterceptor(CommonNetworkInterceptor)
        addInterceptor(dsapInterceptor)
        addInterceptor(killSwitchInterceptor)
        addInterceptor(hrtInterceptor)
        addInterceptor(akamaiBMPInterceptor)
        addInterceptor(edgeOneInterceptor)

        certPinProvider = {
            //optionally provide cert pinning based on feature flags
            val isCertPinDisabled =
                    featureFlagRepository.isFlagEnabled(FeatureFlagEntry.CERT_PINNING_DISABLED)
            if (!isCertPinDisabled) {
                certificatePinner
            } else {
                null
            }
        }

        // We need to trust default SSL TrustManager for test builds and Production Debug build. This step is not needed
        // for Production release build.We are already trusting all SSL certificates in NetworkModule.java
        if (!BuildConfig.IS_PROD || (BuildConfig.IS_PROD && BuildConfig.DEBUG)) {
            this.trustManager = trustManager
        }
    }

    @Provides
    @Singleton
    @Named(DSAPV1_ENDPOINT)
    fun provideDSAPV1Endpoint(
            dsapV1Interceptor: DSAPV1RequestInterceptor,
            killSwitchInterceptor: KillSwitchInterceptor,
            hrtInterceptor: HRTInterceptor,
            certificatePinner: CertificatePinner?,
            trustManager: X509TrustManager,
            refreshAuthenticator: DSAPRefreshAuthenticator,
            featureFlagRepository: FeatureFlagRepository,
            converterFactory: GsonConverterFactory,
            okHttpClient: OkHttpClient,
            akamaiBMPInterceptor: AkamaiBMPInterceptor,
            edgeOneInterceptor: EdgeOneInterceptor,
            dsapNetworkInterceptor: DSAPNetworkInterceptor,
            dynamicEndpointResolver: DynamicEndpointResolver
    ) = RetrofitEndpoint {
        this.endpoint = dynamicEndpointResolver.dsapBaseUrl()
        this.converterFactory = converterFactory
        this.okHttpClient = okHttpClient
        this.authenticator = refreshAuthenticator
        addNetworkInterceptor(dsapNetworkInterceptor)
        addNetworkInterceptor(CommonNetworkInterceptor)
        addInterceptor(dsapV1Interceptor)
        addInterceptor(killSwitchInterceptor)
        addInterceptor(hrtInterceptor)
        addInterceptor(akamaiBMPInterceptor)
        addInterceptor(edgeOneInterceptor)

        certPinProvider = {
            //optionally provide cert pinning based on feature flags
            val isCertPinDisabled =
                    featureFlagRepository.isFlagEnabled(FeatureFlagEntry.CERT_PINNING_DISABLED)
            if (!isCertPinDisabled) {
                certificatePinner
            } else {
                null
            }
        }

        // We need to trust default SSL TrustManager for test builds and Production Debug build. This step is not needed
        // for Production release build.We are already trusting all SSL certificates in NetworkModule.java
        if (!BuildConfig.IS_PROD || (BuildConfig.IS_PROD && BuildConfig.DEBUG)) {
            this.trustManager = trustManager
        }
    }

    @Provides
    @Singleton
    @Named(DSAPV3_ENDPOINT)
    fun provideDSAPV3Endpoint(
            dsapV3Interceptor: DSAPV3RequestInterceptor,
            killSwitchInterceptor: KillSwitchInterceptor,
            hrtInterceptor: HRTInterceptor,
            certificatePinner: CertificatePinner?,
            trustManager: X509TrustManager,
            refreshAuthenticator: DSAPRefreshAuthenticator,
            featureFlagRepository: FeatureFlagRepository,
            converterFactory: GsonConverterFactory,
            okHttpClient: OkHttpClient,
            akamaiBMPInterceptor: AkamaiBMPInterceptor,
            edgeOneInterceptor: EdgeOneInterceptor,
            dsapNetworkInterceptor: DSAPNetworkInterceptor,
            dynamicEndpointResolver: DynamicEndpointResolver
    ) = RetrofitEndpoint {
        this.endpoint = dynamicEndpointResolver.dsapBaseUrl()
        this.converterFactory = converterFactory
        this.okHttpClient = okHttpClient
        this.authenticator = refreshAuthenticator
        addNetworkInterceptor(dsapNetworkInterceptor)
        addNetworkInterceptor(CommonNetworkInterceptor)
        addInterceptor(dsapV3Interceptor)
        addInterceptor(killSwitchInterceptor)
        addInterceptor(hrtInterceptor)
        addInterceptor(akamaiBMPInterceptor)
        addInterceptor(edgeOneInterceptor)
        certPinProvider = {
            //optionally provide cert pinning based on feature flags
            val isCertPinDisabled =
                    featureFlagRepository.isFlagEnabled(FeatureFlagEntry.CERT_PINNING_DISABLED)
            if (!isCertPinDisabled) {
                certificatePinner
            } else {
                null
            }
        }

        // We need to trust default SSL TrustManager for test builds and Production Debug build. This step is not needed
        // for Production release build.We are already trusting all SSL certificates in NetworkModule.java
        if (!BuildConfig.IS_PROD || (BuildConfig.IS_PROD && BuildConfig.DEBUG)) {
            this.trustManager = trustManager
        }
    }

    @Provides
    @Singleton
    @Named(DSAPCONFIG_ENDPOINT)
    fun provideDSAPConfigEndpoint(
            converterFactory: GsonConverterFactory,
            okHttpClient: OkHttpClient,
    ) = RetrofitEndpoint {
        this.endpoint = AppConfig.DSAP_CONFIG_BASE_URL
        this.converterFactory = converterFactory
        this.okHttpClient = okHttpClient
        addNetworkInterceptor(CommonNetworkInterceptor)
    }

    @Provides
    @Singleton
    @Named(MGP_ENDPOINT)
    fun provideMGPEndpoint(
            mgpInterceptor: MPGRequestInterceptor,
            converterFactory: GsonConverterFactory,
            okHttpClient: OkHttpClient
    ) = RetrofitEndpoint {
        this.endpoint = AppConfig.MPG_API_BASE_URL
        this.converterFactory = converterFactory
        this.okHttpClient = okHttpClient
        addInterceptor(mgpInterceptor)
        addNetworkInterceptor(CommonNetworkInterceptor)
    }

    @Provides
    @Singleton
    @Named(MARRIOTT_NETWORK_ENDPOINT)
    fun provideMarriottNetworkEndpoint(
            marriottRequestInterceptor: MarriottRequestInterceptor,
            converterFactory: GsonConverterFactory,
            okHttpClient: OkHttpClient
    ) = RetrofitEndpoint {
        this.endpoint = AppConfig.MARRIOTT_BASE_URL
        this.converterFactory = converterFactory
        this.okHttpClient = okHttpClient
        addInterceptor(marriottRequestInterceptor)
        addNetworkInterceptor(CommonNetworkInterceptor)
    }

    @Provides
    @Singleton
    @Named(KILLSWITCH_ENDPOINT)
    fun provideKillSwitchEndpoint(
            converterFactory: GsonConverterFactory,
            okHttpClient: OkHttpClient
    ) = RetrofitEndpoint {
        this.endpoint = AppConfig.MARRIOTT_BASE_URL
        this.converterFactory = converterFactory
        this.okHttpClient = okHttpClient
        addNetworkInterceptor(CommonNetworkInterceptor)
    }

    @Provides
    @Singleton
    @Named(SALESFORCE_ENDPOINT)
    fun provideSalesforceEndpoint(
            authenticator: SalesforceTokenRefreshAuthenticator,
            converterFactory: GsonConverterFactory,
            okHttpClient: OkHttpClient,
            salesforceRequestInterceptor: SalesforceRequestInterceptor
    ) = RetrofitEndpoint {
        this.endpoint = AppConfig.SALESFORCE_CFRST_BASE_URL
        this.converterFactory = converterFactory
        this.okHttpClient = okHttpClient
        this.authenticator = authenticator
        addInterceptor(salesforceRequestInterceptor)
        addNetworkInterceptor(CommonNetworkInterceptor)
    }

    @Provides
    @Singleton
    @Named(PARTNER_ENDPOINT)
    fun providePartnerEndpoint(
            dsapInterceptor: DSAPRequestInterceptor,
            killSwitchInterceptor: KillSwitchInterceptor,
            refreshAuthenticator: DSAPRefreshAuthenticator,
            converterFactory: GsonConverterFactory,
            okHttpClient: OkHttpClient,
            dsapNetworkInterceptor: DSAPNetworkInterceptor
    ) = RetrofitEndpoint {
        this.endpoint = AppConfig.PARTNER_SESSION_API_BASE_URL
        this.converterFactory = converterFactory
        this.okHttpClient = with(okHttpClient) {
            newBuilder().followRedirects(false).build()
        }
        this.authenticator = refreshAuthenticator
        addNetworkInterceptor(dsapNetworkInterceptor)
        addInterceptor(dsapInterceptor)
        addInterceptor(killSwitchInterceptor)
        addNetworkInterceptor(CommonNetworkInterceptor)
    }

    @Provides
    @Singleton
    @Named(GREAT_LANDING_ENDPOINT)
    fun provideGreatLandingEndpoint(
            interceptor: FirstCopyRequestInterceptor,
            certificatePinner: CertificatePinner?,
            trustManager: X509TrustManager,
            featureFlagRepository: FeatureFlagRepository,
            converterFactory: GsonConverterFactory,
            okHttpClient: OkHttpClient
    ) = RetrofitEndpoint {
        this.endpoint = AppConfig.FIRST_COPY_BASE_URL
        this.converterFactory = converterFactory
        this.okHttpClient = okHttpClient
        addInterceptor(interceptor)
        addNetworkInterceptor(CommonNetworkInterceptor)

        certPinProvider = {
            //optionally provide cert pinning based on feature flags
            val isCertPinDisabled =
                    featureFlagRepository.isFlagEnabled(FeatureFlagEntry.CERT_PINNING_DISABLED)
            if (!isCertPinDisabled) {
                certificatePinner
            } else {
                null
            }
        }

        // We need to trust default SSL TrustManager for test builds and Production Debug build. This step is not needed
        // for Production release build.We are already trusting all SSL certificates in NetworkModule.java
        if (!BuildConfig.IS_PROD || (BuildConfig.IS_PROD && BuildConfig.DEBUG)) {
            this.trustManager = trustManager
        }
    }

    @Provides
    @Singleton
    @Named(MCOM_ENDPOINT)
    fun provideMcomEndpoint(
        seamlessAuthPartnerRequestInterceptor: SeamlessAuthPartnerRequestInterceptor,
        converterFactory: GsonConverterFactory,
        okHttpClient: OkHttpClient
    ) = RetrofitEndpoint {
        this.endpoint = AppConfig.MCOM_PAR_DOMAIN
        this.converterFactory = converterFactory
        this.okHttpClient = okHttpClient
        addInterceptor(seamlessAuthPartnerRequestInterceptor)
    }

    @Provides
    @Singleton
    @Named(QRV_CORPORATE_ENDPOINT)
    fun provideQrvCorporateEndpoint(
        seamlessAuthPartnerRequestInterceptor: SeamlessAuthPartnerRequestInterceptor,
        converterFactory: GsonConverterFactory,
        okHttpClient: OkHttpClient
    ) = RetrofitEndpoint {
        this.endpoint = AppConfig.QRV_CORPORATE_PAR_DOMAIN
        this.converterFactory = converterFactory
        this.okHttpClient = okHttpClient
        addInterceptor(seamlessAuthPartnerRequestInterceptor)
    }

    @Provides
    @Singleton
    @Named(MIDIDI_ENDPOINT)
    fun provideMiDidiEndpoint(
        seamlessAuthPartnerRequestInterceptor: SeamlessAuthPartnerRequestInterceptor,
        converterFactory: GsonConverterFactory,
        okHttpClient: OkHttpClient
    ) = RetrofitEndpoint {
        this.endpoint = AppConfig.MIDIDI_API_BASE_URL
        this.converterFactory = converterFactory
        this.okHttpClient = okHttpClient
        addInterceptor(seamlessAuthPartnerRequestInterceptor)
    }
}

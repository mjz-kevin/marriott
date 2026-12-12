package com.marriott.mrt.v10.core.dependency_injection

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.gql.GQLAppInterface
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.network.GsonObject
import com.marriott.mrt.core.network.SalesforceTokenRefreshAuthenticator
import com.marriott.mrt.core.network.tls.TLSSocketFactory
import com.marriott.mrt.network.monitoring.api.NetworkMonitoringInfoCollector
import com.marriott.mrt.network.monitoring.api.NetworkMonitoringInterceptor
import com.marriott.mrt.network.monitoring.api.RetentionManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.common_services.CommonNetworkInterceptor
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.debug.VirtualizedServicesInterceptor
import com.marriott.mrt.v10.core.util.DeviceUtils
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import okhttp3.CertificatePinner
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.logging.HttpLoggingInterceptor.Level
import retrofit2.converter.gson.GsonConverterFactory
import java.security.KeyManagementException
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * Network Dependencies to be injected where they are needed in the app.
 *
 * Scoped as SingletonComponent which ensures that instances can be shared across ViewModels/Activities.
 * Dependencies must still declare @Singleton on the providerFunction.
 *
 * See https://dagger.dev/hilt/components.html for more details on Component Lifecycles and other options
 */

/**
 *
 * Suppressing following SQ Warnings
 * kotlin:S4830 : Enable server certificate validation on this SSL/TLS connection.
 * Kotlin:S4423 : Change this code to use a stronger protocol
 *
 * We use this code in DEBUG build only so we dont need to take any action.
 */
@SuppressWarnings("kotlin:S4830", "kotlin:S4423")
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private val TAG = NetworkModule::class.java.simpleName
    const val OKHTTP_NETWORK_MONITORING = "OkHttp.NetworkMonitoring"
    const val NETWORK_EXECUTOR_OKHTTP_CLIENT = "Okhttp.NetworkTaskExecutor"

    @Provides
    @Singleton
    fun provideOkHttpClient(
            easyTrustManager: X509TrustManager?,
            socketFactory: SSLSocketFactory?,
            easyHostnameVerifier: HostnameVerifier,
            httpLoggingInterceptor: HttpLoggingInterceptor,
            cookieJar: CookieJar,
            virtualizedServicesInterceptor: VirtualizedServicesInterceptor,
            networkMonitoringInterceptor: NetworkMonitoringInterceptor,
    ): OkHttpClient {
        val okHttpClientBuilder: OkHttpClient.Builder = OkHttpClient.Builder()
        // If proximity has to be tested, we have to set the TRUST_ALL_SSL_CERTS to false
        if (AppConfig.TRUST_ALL_SSL_CERTS && easyTrustManager != null && socketFactory != null) {
            // **** ONLY TRUST ANY SSL CERT WHEN TESTING IN NON PRODUCTION ENVIRONMENTS ****
            okHttpClientBuilder.sslSocketFactory(socketFactory, easyTrustManager)
            okHttpClientBuilder.hostnameVerifier(easyHostnameVerifier)
        }
        okHttpClientBuilder.connectTimeout(
                AppConfig.RETROFIT_CONNECTION_TIMEOUT_IN_MILLISEC,
                TimeUnit.MILLISECONDS
        )
        okHttpClientBuilder.readTimeout(
                AppConfig.RETROFIT_READ_TIMEOUT_IN_MILLISEC,
                TimeUnit.MILLISECONDS
        )
        okHttpClientBuilder.followRedirects(true)
        okHttpClientBuilder.cookieJar(cookieJar)
        if (!BuildConfig.IS_PROD) {
            //ensure the interceptor never fires for prod runs.
            okHttpClientBuilder.addInterceptor(virtualizedServicesInterceptor)
        }
        if (MainApplication.instance.debugRepository.isDeviceMonitoringEnabled) {
            okHttpClientBuilder.addInterceptor(networkMonitoringInterceptor)
        }

        // Add an additional Http logging interceptor to ok http while in Debug mode
        if (TLogger.isDebugEnabled) {
            okHttpClientBuilder.addInterceptor(httpLoggingInterceptor)
        }
        return okHttpClientBuilder.build()
    }

    @Provides
    @Singleton
    @Named(NETWORK_EXECUTOR_OKHTTP_CLIENT)
    fun provideNetworkExecutorOkHttpClient(
            okHttpClient: OkHttpClient
    ) = okHttpClient.newBuilder().apply {
        addNetworkInterceptor(CommonNetworkInterceptor)
    }.build()

    @Provides
    fun provideEasyX509TrustManager(): X509TrustManager {
        return object : X509TrustManager {
            @SuppressLint("TrustAllX509TrustManager")
            @Throws(CertificateException::class)
            override fun checkClientTrusted(
                    chain: Array<X509Certificate?>?,
                    authType: String?
            ) {
                // Intentionally Empty
            }

            @SuppressLint("TrustAllX509TrustManager")
            @Throws(CertificateException::class)
            override fun checkServerTrusted(
                    chain: Array<X509Certificate?>?,
                    authType: String?
            ) {
                // Intentionally Empty
            }

            override fun getAcceptedIssuers(): Array<X509Certificate> {
                return emptyArray()
            }
        }
    }

    @Provides
    @Singleton
    fun provideCertificatePinner(): CertificatePinner? {
        return if (AppConfig.CERTIFICATE_PINS == null || AppConfig.CERTIFICATE_PINS.isEmpty()) {
            null
        } else {
            CertificatePinner.Builder().add(
                    Uri.parse(AppConfig.DSAP_API_BASE_URL).authority!!,
                    *AppConfig.CERTIFICATE_PINS
            )
                    .add(
                            Uri.parse(AppConfig.MRT_GQL_ENDPOINT).authority!!,
                            *AppConfig.CERTIFICATE_PINS
                    )
                    .add(
                            Uri.parse(AppConfig.FIRST_COPY_BASE_URL).authority!!,
                            *AppConfig.CERTIFICATE_PINS
                    )
                    .build()
        }
    }

    @Provides
    fun provideEasySSLSocketFactory(trustManager: X509TrustManager): SSLSocketFactory? {
        // Create a trust manager that does not validate certificate chains
        val trustAllCerts: Array<TrustManager> = arrayOf(trustManager)
        val sslContext: SSLContext
        try {
            sslContext = SSLContext.getInstance("TLS")
            sslContext.init(null, trustAllCerts, SecureRandom())
            val sslSocketFactory: SSLSocketFactory = TLSSocketFactory(sslContext.socketFactory)
            HttpsURLConnection.setDefaultSSLSocketFactory(sslSocketFactory)
            return sslSocketFactory
        } catch (e: NoSuchAlgorithmException) {
            TLogger.e(TAG, e.message, e)
        } catch (e: KeyManagementException) {
            TLogger.e(TAG, e.message, e)
        }
        return null
    }

    @Provides
    fun provideEasyHostnameVerifier(): HostnameVerifier {
        return HostnameVerifier { _, _ -> true }
    }

    @Provides
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor {
        val loggingInterceptor = HttpLoggingInterceptor()
        loggingInterceptor.setLevel(Level.BODY)
        return loggingInterceptor
    }

    @Provides
    fun provideNetworkMonitoringInterceptor(
            @ApplicationContext context: Context,
            scope: CoroutineScope,
            debugRepository: DebugRepository
    ): NetworkMonitoringInterceptor {
        val collector = NetworkMonitoringInfoCollector(
                context = context,
                showNotification = true,
                retentionPeriod = RetentionManager.Period.ONE_HOUR,
                scope = scope,
                isNetworkMonitoringEnabled = debugRepository.isDeviceMonitoringEnabled
        )

        val builder = NetworkMonitoringInterceptor.Builder(context).apply {
            collector(collector)
            alwaysReadResponseBody(true)
            createShortcut(true)
        }
        return builder.build()
    }

    @Provides
    @Named(OKHTTP_NETWORK_MONITORING)
    fun provideNetworkMonitoringOkHttpClient(
            okHttpClient: OkHttpClient,
            networkMonitoringInterceptor: NetworkMonitoringInterceptor
    ) = okHttpClient.newBuilder().addInterceptor(networkMonitoringInterceptor).build()

    @Provides
    fun provideCookieJar(): CookieJar {
        return object : CookieJar {
            private val cookieStore: HashMap<String, List<Cookie>> = HashMap()

            override fun loadForRequest(url: HttpUrl): List<Cookie> {
                val cookies = cookieStore[url.host]
                return cookies ?: ArrayList()
            }

            override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
                //We will overwrite values for duplicate cookie keys. i.e, If we have two cookies
                // MI_SITE=prod1 and MI_SITE=prod13, we will consider only MI_SITE=prod13 while
                // saving.
                val filteredCookie: MutableMap<String, Cookie> = LinkedHashMap()
                for (cookie in cookies) {
                    if (cookie.name.isNotEmpty()) {
                        filteredCookie[cookie.name] = cookie
                    }
                }
                cookieStore[url.host] = ArrayList(filteredCookie.values)
            }
        }
    }

    @Provides
    fun provideGsonConverterFactory(gson: Gson): GsonConverterFactory {
        return GsonConverterFactory.create(gson)
    }

    @Provides
    fun provideGsonBuilder(): Gson {
        return GsonObject.getGson(false, false)
    }

    @Provides
    fun provideSalesforceTokenAuthenticator(): SalesforceTokenRefreshAuthenticator {
        return SalesforceTokenRefreshAuthenticator()
    }

    @Provides
    @Singleton
    fun provideGQLAppInterface(
            @ApplicationContext context: Context,
    ): GQLAppInterface = object : GQLAppInterface {
        override fun breadCrumb(method: String, details: String) {
            CrashReporter.leaveBreadCrumb(
                    currentClass = GQLAppInterface::class.java,
                    methodName = method,
                    details = details
            )
        }

        override fun isDeviceConnected() = DeviceUtils.isDeviceConnected(context)

        override fun getConnectionError() = context.getString(R.string.APP_OFFLINE)

        override fun trackAPIError(system: String?, errorCode: String?, message: String?) {
            TLogger.d("AdobeTrackAPIError", "NetworkModule: $system, $errorCode, $message")
            //note, statically pulling this in to avoid circular dependency issues
            /*
            TODO - Temporarily disabling Adobe APIError tracking due to call volume issue.
             Will be investigated further as part of APP-41500.

            val analytics = MainApplication.getInstance().marriottAnalytics
            analytics.trackAction(
                    AnalyticsEvent.ActionApiError(
                            pageName = analytics.currentPageLoaded,
                            action = analytics.currentAction,
                            system = system,
                            errorCode = errorCode,
                            message = message
                    )
            )*/
        }
    }

}

package com.marriott.mrt.core.network

import androidx.annotation.MainThread
import com.akamai.botman.CYFMonitor
import com.marriott.mrt.MainApplication
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.network.interceptors.InterceptorUtils
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.Akamai
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * This [Interceptor] uses the AkamaiBMP/CYFMonitor SDK to protect network calls if the
 * [FeatureFlagEntry.MRT_AKAMAI_BMP] feature flag is enabled. When enabled, this will add the
 * [InterceptorUtils.HeaderKeys.AKAMAI_BMP_HEADER_NAME] header to the request with sensor data that
 * Akamai can use to determine if the request is coming from a real user/device.
 */
@Singleton
class AkamaiBMPInterceptor @Inject constructor(
        applicationScope: CoroutineScope
) : Interceptor {

    companion object {
        /**
         * The maximum time to wait for Akamai BMP to initialize before attempting to proceed with
         * the calls regardless. This ensures the app doesn't hang if the SDK fails to initialize in
         * an unexpected way.
         */
        private const val AWAIT_SDK_INIT_MAX_MS: Long = 4000 // 4 seconds

        /**
         * This [CompletableDeferred] is used to track if Akamai BMP initialization has completed
         * and to queue any network requests in this interceptor until it is complete. This ensures
         * calls don't proceed without Akamai headers when Akamai is enabled, which could result in
         * the call failing if it's supposed to be protected.
         */
        private val awaitSDKInitDeferred = CompletableDeferred<Boolean>()

        /**
         * Feature flag value that tracks if Akamai BMP protection is enabled or not. Call the
         * [isAkamaiBMPEnabled] method to get the value of this flag since that will wait for
         * the flag value to be populated before proceeding with any conditional logic.
         */
        @Volatile
        private var _isAkamaiBMPEnabled: Boolean? = null

        /**
         * Initialize Akamai BMP/CYFMonitor. This must be called during app launch to ensure that
         * network calls using this interceptor will populate the header correctly.
         *
         * Per the Akamai documentation, the [CYFMonitor.initializeSDK] call should be made from the
         * Main/UI thread. The SDK also does not work well with Coroutines, even using the Main
         * dispatcher, so this call should not be called from within a Coroutine block or the
         * initialization may not complete successfully.
         */
        @MainThread
        fun initializeAkamaiBMP() {
            CrashReporter.leaveBreadcrumbMessage("Akamai BMP Initializing")
            // note: callback will not be received if initialization is called from a coroutine
            CYFMonitor.setSDKInitCallBack(object : CYFMonitor.CYFSDKInitCallback {
                override fun onSDKInitSuccess() {
                    CrashReporter.stopTrace(Akamai.TRACE_AKAMAI_BMP_INIT)
                    CrashReporter.leaveBreadcrumbMessage("Akamai BMP Init - Success")
                    // SDK init success - continue with any pending network calls
                    awaitSDKInitDeferred.complete(true)
                }

                override fun onSDKInitFailure(message: String?) {
                    CrashReporter.stopTrace(Akamai.TRACE_AKAMAI_BMP_INIT)
                    CrashReporter.logWarning(
                            title = "Akamai BMP Init - Failure",
                            message = message
                    )
                    // SDK init failed - try to continue with any pending network calls
                    awaitSDKInitDeferred.complete(false)
                }
            })

            // allow the Akamai SDK to operate on background threads
            CYFMonitor.enableBackground()
            CrashReporter.startTrace(Akamai.TRACE_AKAMAI_BMP_INIT)
            CYFMonitor.initializeSDK(MainApplication.instance, AppConfig.AKAMAI_API_BASE_URL)
        }

        /**
         * Check if the Akamai BMP feature flag is enabled. If the flag value is not yet available,
         * this will wait for it before returning. This should be called instead of directly using
         * [_isAkamaiBMPEnabled] to ensure an accurate flag value is read.
         */
        private fun isAkamaiBMPEnabled(): Boolean = _isAkamaiBMPEnabled ?: runBlocking {
            // fallback in case flag state hasn't been received yet - we must wait for it
            _isAkamaiBMPEnabled = MainApplication.instance.featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_AKAMAI_BMP
            )
            _isAkamaiBMPEnabled!!
        }
    }

    init {
        applicationScope.launch(Dispatchers.IO) {
            MainApplication.instance.featureFlagRepository.isFlagEnabledFlow(
                    FeatureFlagEntry.MRT_AKAMAI_BMP
            ).collect { isAkamaiBMPEnabled ->
                _isAkamaiBMPEnabled = isAkamaiBMPEnabled
                CrashReporter.addSessionProperty(
                        Akamai.KEY_PROPERTY,
                        if (isAkamaiBMPEnabled) Akamai.ON else Akamai.OFF
                )
            }
        }
    }

    /**
     * Check the [isAkamaiBMPEnabled] flag value and add the
     * [InterceptorUtils.HeaderKeys.AKAMAI_BMP_HEADER_NAME] Akamai header to the request if
     * protection is enabled.
     */
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val request = if (isAkamaiBMPEnabled()) {
            // Akamai protection is enabled - add Akamai header to request after ensuring the SDK
            // initialization has completed
            awaitSDKInitialization()

            try {
                originalRequest.newBuilder().headers(
                        originalRequest.headers.newBuilder().add(
                                name = InterceptorUtils.HeaderKeys.AKAMAI_BMP_HEADER_NAME,
                                value = CYFMonitor.getSensorData()
                        ).build()
                ).build()
            } catch (e: Exception) {
                CrashReporter.logError(
                        title = "Akamai BMP - Exception Accessing Headers",
                        throwable = e
                )
                originalRequest
            }
        } else {
            // Akamai protected is disabled - use original request
            originalRequest
        }

        return chain.proceed(request)
    }

    /**
     * Check if the Akamai BMP SDK has been initialized. If not, this will delay this call's thread
     * until the SDK initialization callback is received or we wait longer than
     * [AWAIT_SDK_INIT_MAX_MS]. Note that these Interceptors operate on the same
     * background thread as the actual network request, so there's no concern with delaying here.
     */
    private fun awaitSDKInitialization() {
        if (!awaitSDKInitDeferred.isCompleted) {
            // SDK is not yet initialized - block this interceptor from proceeding with network
            // calls until SDK initialization is successful or the delay exceeds the max
            runBlocking {
                withTimeoutOrNull(AWAIT_SDK_INIT_MAX_MS) {
                    CrashReporter.logWarning("Akamai BMP Init - Awaiting")
                    CrashReporter.startTrace(Akamai.TRACE_AKAMAI_BMP_AWAIT)
                    awaitSDKInitDeferred.await()
                    CrashReporter.stopTrace(Akamai.TRACE_AKAMAI_BMP_AWAIT)
                } ?: kotlin.run {
                    // timeout exceeded - it's possible the SDK callback wasn't received or the SDK
                    // failed to initialized in an unexpected way - attempt to proceed with calls
                    CrashReporter.stopTrace(Akamai.TRACE_AKAMAI_BMP_AWAIT)
                    CrashReporter.stopTrace(Akamai.TRACE_AKAMAI_BMP_INIT)
                    awaitSDKInitDeferred.complete(false)
                    CrashReporter.logWarning("Akamai BMP Init - Timeout")
                    CrashReporter.leaveBreadcrumbMessage("Awaiting Akamai BMP Init timed out")
                }
            }
        }
    }
}

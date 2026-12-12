package com.marriott.mrt.v10.core.branch

import android.app.Activity
import android.net.Uri
import com.marriott.mrt.MainApplication
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.logging.TLogger.isDebugEnabled
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.network.monitoring.sdk_adapters.BranchNetworkInterceptor
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants
import com.marriott.mrt.v10.core.dependency_injection.NetworkModule
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import io.branch.indexing.BranchUniversalObject
import io.branch.interfaces.IBranchLoggingCallbacks
import io.branch.referral.Branch
import io.branch.referral.BranchError
import io.branch.referral.util.BRANCH_STANDARD_EVENT
import io.branch.referral.util.BranchEvent
import io.branch.referral.util.LinkProperties
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import org.json.JSONObject
import java.lang.Exception
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * [BranchSDKManager] is an interface between the Branch SDK and the application code base. We should
 * not call Branch APIs directly through the app, instead we should utilize this class to facilitate
 * all the interactions with Branch SDK and application code base. This allows us to decouple the
 * SDK and application code base and provides better maintainability.
 */
@Singleton
class BranchSDKManager @Inject constructor(
        private val authManager: AuthManager,
        val debugRepository: DebugRepository,
        @Named(NetworkModule.OKHTTP_NETWORK_MONITORING) val okHttpClient: OkHttpClient,
        private val scope: CoroutineScope,
) {

    private val tag = BranchSDKManager::class.java.simpleName

    companion object {
        /**
         * Method generates the Branch deeplink
         */
        fun generateBranchDeepLink(
                branchDeepLinkData: BranchDeepLinkData,
                callback: (String?, BranchError?) -> Unit,
        ) {
            // Branch Universal Object
            val branchUniversalObject = BranchUniversalObject()
            // Set values in Branch Universal Object
            branchUniversalObject.apply {
                if (!branchDeepLinkData.title.isNullOrEmpty()) {
                    setTitle(branchDeepLinkData.title)
                }
                if (!branchDeepLinkData.contentDescription.isNullOrEmpty()) {
                    setContentDescription(branchDeepLinkData.contentDescription)
                }
                if (!branchDeepLinkData.contentImageUrl.isNullOrEmpty()) {
                    setContentImageUrl(branchDeepLinkData.contentImageUrl)
                }
                if (branchDeepLinkData.contentExpiration != null) {
                    setContentExpiration(branchDeepLinkData.contentExpiration)
                }
            }
            // Branch Link Properties
            val linkProperties = LinkProperties()
            if (!branchDeepLinkData.linkPropertyFeature.isNullOrEmpty()) {
                linkProperties.feature = branchDeepLinkData.linkPropertyFeature
            }
            branchDeepLinkData.linkPropertyParams?.forEach {
                linkProperties.addControlParameter(it.key, it.value)
            }
            // Generate short url with Branch
            branchUniversalObject.generateShortUrl(
                    MainApplication.instance.applicationContext,
                    linkProperties
            ) { url, error ->
                callback(url, error)
            }
        }
    }

    // Branch logging callback
    private val loggingCallback = IBranchLoggingCallbacks { logMessage, severityConstantName ->
        when (severityConstantName) {
            "DEBUG" -> TLogger.d(tag, logMessage)
            "ERROR" -> TLogger.e(tag, logMessage)
            "INFO" -> TLogger.i(tag, logMessage)
            "WARN" -> TLogger.w(tag, logMessage)
        }
    }

    /**
     * Method initializes the Branch SDK
     */
    fun initialize() {
        //initialize SDK
        // Branch.io
        if (isDebugEnabled) {
            Branch.enableLogging(loggingCallback)
        }
        // In addition to initialization of Branch SDK, We also need to enable tracking for all of the
        // users who has it disabled in production during their opt-out of Offer pushes
        Branch.getAutoInstance(MainApplication.instance).disableTracking(false)
         if (debugRepository.isDeviceMonitoringEnabled) {
             Branch.getInstance().branchRemoteInterface =
                     BranchNetworkInterceptor(okHttpClient = okHttpClient)
         }
        scope.launch {
            authManager.customerIdFlow.collect {
                TLogger.d(tag, "Customer ID: $it")
                setRequestMetaData(DeepLinkConstants.BranchIO.KEY_ALTERNATE_CUSTOMER_ID, it)
            }
        }
    }

    /**
     * Method sets the request metadata to be sent to Branch. Meta data is sent in every Branch call thereafter.
     */
    fun setRequestMetaData(key: String, value: String) {
        TLogger.d(tag, "Branch.getInstance():${Branch.getInstance()}")
        Branch.getInstance()?.setRequestMetadata(key, value)
    }

    /**
     * Method reads the Branch deeplink and returns the data
     */
    fun onDeepLinkCall(data: Uri?, activity: Activity, func: (JSONObject?, BranchError?) -> Unit) {
        Branch.sessionBuilder(activity).withCallback { link, error ->
            func(link, error)
        }.withData(data).init()
    }

    /**
     * Method logs the Branch event
     */
    fun logBranchEvent(event: BRANCH_STANDARD_EVENT, func: (BranchEvent.() -> Unit)? = null) {
        val callback = object : BranchEvent.BranchLogEventCallback {
            override fun onSuccess(responseCode: Int) {
                //Do nothing
                TLogger.d(tag, "Branch event $event log success $responseCode")
            }

            override fun onFailure(e: Exception?) {
                TLogger.e(tag, "Branch event $event log failed:${e?.message.orEmpty()}", e)
                CrashReporter.logWarning(
                        "Branch",
                        "Branch event $event log failed : ${e?.message.orEmpty()}"
                )

            }
        }
        BranchEvent(event).apply {
            func?.let { this.it() }
        }.logEvent(MainApplication.instance, callback)

    }

    /**
     * Method disables the Branch tracking..
     */
    fun disableBranchTracking() {
        Branch.getInstance()?.disableTracking(true)
    }

    /**
     * Method enables the Branch tracking..
     */
    fun enableBranchTracking() {
        Branch.getInstance()?.disableTracking(false)
    }
}

package com.marriott.mrt.core.util

import com.adobe.marketing.mobile.Analytics
import com.adobe.marketing.mobile.Assurance
import com.adobe.marketing.mobile.CampaignClassic
import com.adobe.marketing.mobile.Edge
import com.adobe.marketing.mobile.Extension
import com.adobe.marketing.mobile.Identity
import com.adobe.marketing.mobile.Lifecycle
import com.adobe.marketing.mobile.LoggingMode
import com.adobe.marketing.mobile.Messaging
import com.adobe.marketing.mobile.MobileCore
import com.adobe.marketing.mobile.Signal
import com.adobe.marketing.mobile.Target
import com.adobe.marketing.mobile.UserProfile
import com.adobe.marketing.mobile.edge.bridge.EdgeBridge
import com.adobe.marketing.mobile.optimize.Optimize
import com.adobe.marketing.mobile.services.ServiceProvider
import com.adobe.marketing.mobile.target.TargetParameters
import com.adobe.marketing.mobile.target.TargetRequest
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.MainApplication
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.AdobeUtils.registeredExtensions
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.IDENTITY_NAMESPACE
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import com.adobe.marketing.mobile.edge.identity.Identity as AJOIdentity

/**
 * Used for: 1. Handling Adobe Target connection 2. Getting lookups from Adobe Targets for booking
 * screen ads
 */
object AdobeUtils {

    const val AT_PROPERTY = "target.propertyToken"

    @JvmField
    val mRequestDictionary = mapOf(
            "mboxHost" to "marriott.com",
            "mrt.versionCode" to BuildConfig.VERSION_CODE.toString(),
            "mrt.appType" to "china"
    )

    private val TAG = AdobeUtils::class.java.simpleName

    private val registeredExtensions = mutableListOf<Class<out Extension>>()

    /**
     * Description: This method registers the Adobe Enterprise Platform (AEP) extensions. An example
     * an extension would be Target (used for dynamic/mbox content and feature flags). Another
     * example would be Campaign (used to sending personalized push notifications). With AEP, we no
     * longer need .aar library files to access SDK methods. All SDK methods are available via
     * Gradle implementation dependencies.
     *
     *
     * Usage: This method should only be invoked once inside the onCreate method from the app's
     * MainApplication class.
     *
     *
     * Parameter: Our application instance
     */

    suspend fun registerAdobeExtensions(debugRepository: DebugRepository) {
        // Set application instance and logging level for Adobe
        if (debugRepository.isDebugActivityEnabled()) {
            val wrapper = AdobeNetworkingWrapper(
                    ServiceProvider.getInstance().networkService,
                    debugRepository
            )
            ServiceProvider.getInstance().networkService = wrapper
        }
        MobileCore.setApplication(MainApplication.instance)
        MobileCore.setLogLevel(if (TLogger.isDebugEnabled) LoggingMode.DEBUG else LoggingMode.ERROR)
        // Register Adobe Enterprise Platform extensions
        try {
            registeredExtensions.apply {
                add(findTargetExtension())
                add(Identity.EXTENSION)
                //Below extensions are required for targeted push via Adobe Campaigns
                add(CampaignClassic.EXTENSION)
                add(UserProfile.EXTENSION)
                add(Lifecycle.EXTENSION)
                add(Signal.EXTENSION)
                //For AJO
                add(Messaging.EXTENSION)
                add(Edge.EXTENSION)
                add(AJOIdentity.EXTENSION)
                // Griffon is used for real time analytics. Its used in lower
                // environments to help QA/Analytics partners.
                if (BuildConfig.DEBUG || !BuildConfig.IS_GOLD_BUILD) {
                    // disable Adobe Griffon for Gold Release Builds
                    add(Assurance.EXTENSION)
                }

            }
            MobileCore.registerExtensions(registeredExtensions) {
                TLogger.d(TAG, "AEP Mobile SDK is initialized")

                MobileCore.configureWithAppID(AppConfig.ADOBE_ENTERPRISE_PLATFORM_APP_ID)

                /*
                set the Target Property Key, which sets the environment that Target content is loading from.
                This must be set here according to the getting started guide: https://github.com/adobe/aepsdk-target-android/blob/main/Documentation/getting-started.md
                 */
                val configMap = mapOf(
                        AT_PROPERTY to AppConfig.ADOBE_TARGET_PROPERTIES_PARAMETER_MBOX
                )
                MobileCore.updateConfiguration(configMap)

                /**
                 * Clear if there is any identity associated with [IDENTITY_NAMESPACE]
                 *
                 */
                clearIdentityMap()
            }
        } catch (e: Exception) {
            TLogger.e(TAG, e.message, e)
        }
    }

    /**
     * Find right Target extension to be registered for Target calls at the time of app launch.
     * Target call we are required to pull the feature flag state from Target.
     */
    private suspend fun findTargetExtension(): Class<out Extension> {
        return if (shouldCallEdge()) {
            Optimize.EXTENSION// Optimize in case if Edge feature flag is enabled.
        } else {
            Target.EXTENSION // Fallback to older extension
        }
    }

    /**
     * Method determines if we need to use [Optimize.EXTENSION]. Method makes the decision
     * based on following cases:
     *  - If feature flag is on for Target Edge.
     *  - If there is no cache for feature flag then,
     *      - If the Build is global then use Optimize
     *      - If the build is China then use old Target Extension
     */
    suspend fun shouldCallEdge(): Boolean {
        // Find the Target Feature flag
        val model = MainApplication.instance.featureFlagRepository.getFeatureFlagModel(
                FeatureFlagEntry.MRT_TARGET_TO_EDGE
        )
        // If we did not find model, or the Feature flag is not yet fetched from remote then check the build type
        val flag = if (model == null || model.localValue.isNullOrEmpty()) {
            // If build type is China , then we will use the default value
            false
        } else {
            // If feature flag state is already in cache then use older one
            model.isFlagEnabled()
        }
        return flag
    }

    /**
     * Registers the Analytics and Target extensions based on the values of feature flags.
     *
     * This function checks the values of the [FeatureFlagEntry.MRT_ANALYTICS_TO_EDGE] and
     * [FeatureFlagEntry.MRT_TARGET_TO_EDGE] feature flags from the [FeatureFlagRepository].
     * Based on the flag values, it determines which extensions to register.
     *
     * If the [FeatureFlagEntry.MRT_ANALYTICS_TO_EDGE] flag is enabled, it registers the
     * [EdgeBridge.EXTENSION] for analytics. Otherwise, it registers the [Analytics.EXTENSION].
     *
     * If the [FeatureFlagEntry.MRT_TARGET_TO_EDGE]  flag is enabled, it registers the [Optimize.EXTENSION] for Target.
     *
     * The extensions are registered using [MobileCore.registerExtensions], and a success callback is provided
     * to log the initialized extensions.
     *
     * @param featureFlagRepository The repository to retrieve the feature flag values from.
     *
     */

    suspend fun registerAnalyticsAndTargetExtension(featureFlagRepository: FeatureFlagRepository) {
        // Build the list of extensions that still need to be registered
        val extensionList = buildList {
            // Find which analytics extension needs to be registered.
            val analyticsExtension = if (featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_ANALYTICS_TO_EDGE
                )
            ) {
                EdgeBridge.EXTENSION
            } else {
                Analytics.EXTENSION
            }
            // Check if the analytics extension is already registered if not then add
            addExtension(analyticsExtension, this)
            val targetExtension =
                    if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_TARGET_TO_EDGE)) {
                        Optimize.EXTENSION

                    } else {
                        Target.EXTENSION
                    }
            addExtension(targetExtension, this)
        }
        if (extensionList.isNotEmpty()) {
            MobileCore.registerExtensions(extensionList) {
                TLogger.d(TAG, "Extensions initialized: $it")
            }
        }
    }

    /**
     * Add extension into the given [list] if the extension is not yet registered. We maintain
     * registered extensions with Adobe in [registeredExtensions] list.
     */
    private fun addExtension(
            analyticsExtension: Class<out Extension>,
            list: MutableList<Class<out Extension>>
    ) {
        // Check if the extension is already registered
        registeredExtensions.find { it == analyticsExtension } ?: run {
            // Add into registrationExtension also in the given list.
            registeredExtensions.add(analyticsExtension)
            list.add(analyticsExtension)
        }
    }

    /**
     * Function to be called by AuthViewModel to dis-associate a specific alt cust id from the
     * AJO identity tracking. This is needed much like it is for push, to ensure folks don't get
     * messages after they are signed out.
     *
     */
    fun clearIdentityMap() {
        AJOIdentity.getIdentities { map ->
            TLogger.d("AdobeUtils", "GetIdentity : ${map.namespaces} : $map")
            map.getIdentityItemsForNamespace(IDENTITY_NAMESPACE).forEach {
                TLogger.d("AdobeUtils", "GetIdentity : ${it.id} : $it")
                AJOIdentity.removeIdentity(it, IDENTITY_NAMESPACE)
            }
        }
    }

    /**
     * Sends all provided TargetRequest objects in a single batch call to Target. It also provides a
     * base set of parameters including "mboxHost" and "at_property".
     *
     * @param targetRequestList List of TargetRequest objects that we want to batch in a single Target API call.
     */
    fun getTargetContent(targetRequestList: List<TargetRequest>) {
        val targetParameters = TargetParameters.Builder()
                .parameters(mRequestDictionary)
                .build()

        Target.retrieveLocationContent(targetRequestList, targetParameters)
    }

    /**
     * Get the Adobe Experience Cloud ID (ecid) synchronously through the provided higher order
     * function.
     */
    fun getAdobeExperienceCloudId(onEcidReceived: (String) -> Unit) {
        Identity.getExperienceCloudId { ecid ->
            onEcidReceived(ecid.orEmpty())
        }
    }

    /**
     * Get the Adobe Experience Cloud ID (ecid), using a suspendCoroutine to handle the callback
     * and return the value directly.
     */
    suspend fun getAdobeExperienceCloudId(): String = suspendCoroutine { continuation ->
        getAdobeExperienceCloudId { ecid ->
            continuation.resume(ecid)
        }
    }

    /**
     * Get the Adobe TntId, using a suspendCoroutine to handle the callback and return the value
     * directly. The TntId is the primary identifier in Target for a user.
     */
    suspend fun getAdobeTntId(): String = suspendCoroutine { continuation ->
        Target.getTntId { tntId ->
            continuation.resume(tntId)
        }
    }
}

sealed class AJOBlock {

    companion object {
        /**
         * Quick util to block until a duration of time has passed.
         */
        fun blockAJOTemporarily(seconds: Int = 30): BlockUntil {
            return BlockUntil(System.currentTimeMillis() + (seconds * 1000))
        }
    }

    object BlockAll : AJOBlock()
    object DoNotBlock : AJOBlock()
    data class BlockUntil(val timeInMs: Long) : AJOBlock()

    /**
     * Returns true if we are blocking all or if we have a temporary block set AND the time hasn't passed for that temporary set.
     */
    fun shouldBlock(): Boolean {
        return this == BlockAll || (this is BlockUntil && this.timeInMs > System.currentTimeMillis())
    }
}

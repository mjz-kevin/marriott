package com.marriott.mrt.v10.core.analytics

import androidx.annotation.VisibleForTesting
import com.adobe.marketing.mobile.Edge
import com.adobe.marketing.mobile.ExperienceEvent
import com.adobe.marketing.mobile.edge.identity.AuthenticatedState
import com.adobe.marketing.mobile.edge.identity.IdentityItem
import com.adobe.marketing.mobile.edge.identity.IdentityMap
import com.marriott.mrt.MainApplication
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.util.AJOBlock
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import com.marriott.mrt.v10.core.branch.BranchSDKManager
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoiningFromZero
import com.marriott.mrt.v10.core.persistence.models.user.getMemberLevelDescription
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.BiometricUtil
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.features.home.view_model.adapter_model.HomeHeroTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import io.branch.referral.util.BRANCH_STANDARD_EVENT
import io.branch.referral.util.BranchEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import com.adobe.marketing.mobile.edge.identity.Identity as AJOIdentity

/**
 * Should be used to track analytics events throughout the app. This class abstracts away the
 * specifics of how analytics are tracked (currently using an Adobe SDK). It also handles observing
 * and populating data that is tracked globally for all analytics events
 * (ex. pageName, loginStatus, rewardsLevel, etc.).
 *
 * There are two methods that can be called to track analytics events. The requirements for each
 * analytics event on a screen will specify which of these should be called.
 * - trackState([AnalyticsEvent.State])
 * - trackAction([AnalyticsEvent.Action])
 */
@Singleton
class MarriottAnalytics @Inject constructor(
        applicationScope: CoroutineScope,
        private val authManager: AuthManager,
        userRepository: UserRepository,
        biometricUtil: BiometricUtil,
        private val analyticsBatcher: AnalyticsBatcher,
        private val branchSDKManager: BranchSDKManager
) {

    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    val globalContextData = HashMap<String, String>()
    private val singleTrackAnalytics = HashMap<String, Boolean>()

    private val pageEventTrackingMap = HashMap<String, MutableSet<String>>()
    var currentPageLoaded: String? = null
    var previousPageLoaded: String? = null
    var currentAction: String? = null

    companion object {
        private var isAnalyticsEdgeEnabled: Boolean =
            FeatureFlagEntry.MRT_ANALYTICS_TO_EDGE.defaultValueAsBoolean

        /**
         * Determines whether analytics data should be sent to Edge based on the state of the
         * MRT_ANALYTICS_TO_EDGE feature flag.
         *
         * This method we will remove after we 100% migrate to Edge
         *
         * @return [Value.ENABLE] if the MRT_ANALYTICS_TO_EDGE feature flag is enabled,
         * otherwise [Value.DISABLE].
         */
        fun getEdgeContextData() = when {
            (isAnalyticsEdgeEnabled) -> Value.EDGE_BRIDGE_ENABLE
            else -> Value.EDGE_BRIDGE_DISABLE
        }

        var AJO_BLOCK_STATUS: AJOBlock = AJOBlock.DoNotBlock
    }

    init {
        applicationScope.launch {
            // Listen Analytics feature flag state
            launch {
                MainApplication.instance.featureFlagRepository.isFlagEnabledFlow(
                    FeatureFlagEntry.MRT_ANALYTICS_TO_EDGE
                ).collect {
                    isAnalyticsEdgeEnabled = it
                    globalContextData[Key.CONTEXT_DATA_EDGE] = getEdgeContextData()
                }
            }

            globalContextData[Key.MARRIOTT_WEBSITES] =
                Value.PLATFORM_ANDROID + Locale.getDefault().country.uppercase()

            launch {
                authManager.customerIdFlow.collect { customerId ->
                    if (customerId.isEmpty()) {
                        // user is signed out - clear any data from signed in user
                        globalContextData[Key.LOGIN_STATUS] = Value.LOGIN_STATUS_UNAUTHENTICATED
                        globalContextData.remove(Key.REWARDS_CUSTOMER_ID)
                        globalContextData.remove(Key.MEMBER_COUNTRY)
                        globalContextData.remove(Key.MEMBER_STATE)
                        globalContextData.remove(Key.REWARDS_ACCOUNT_NUMBER)
                        globalContextData.remove(Key.REWARDS_MEMBER_LEVEL)
                        globalContextData.remove(Key.ACCOUNT_CREATED_DATE)
                        globalContextData.remove(Key.ACCOUNT_AGE)
                        globalContextData.remove(Key.POINTS_BALANCE)
                        globalContextData[Key.SETTINGS_PREFERENCES] = Value.settingsGlobalEvents(
                                getAdobeTrackingCode(biometricUtil.isBiometricEnabled()), "N", "N",
                                "N"
                        )
                    } else {
                        globalContextData[Key.LOGIN_STATUS] = Value.LOGIN_STATUS_AUTHENTICATED
                        globalContextData[Key.REWARDS_CUSTOMER_ID] = customerId
                    }
                }
            }
            launch {
                userRepository.userInfo
                    .observe(cachePolicyNoExpire, cachePolicyNoExpire)
                    .filterSuccessfulValues()
                    .collect {
                        val address = it.addresses.firstOrNull { address ->
                            address.isPrimaryAddress
                        } ?: it.addresses.firstOrNull()
                        if (address == null) {
                            globalContextData.remove(Key.MEMBER_COUNTRY)
                            globalContextData.remove(Key.MEMBER_STATE)
                        } else {
                            globalContextData[Key.MEMBER_COUNTRY] = address.country
                            globalContextData[Key.MEMBER_STATE] = address.state
                        }

                            globalContextData[Key.SETTINGS_PREFERENCES] =
                                    Value.settingsGlobalEvents(
                                            getAdobeTrackingCode(
                                                    biometricUtil.isBiometricEnabled()
                                            ),
                                            getAdobeTrackingCode(it.isNotificationSubscribed),
                                            getAdobeTrackingCode(it.isSubscribedForOffer),
                                            getAdobeTrackingCode(it.phones.isNotEmpty())
                                    )
                        }
            }
            launch {
                userRepository.rewards
                        .observe(cachePolicyNoExpire, cachePolicyNoExpire)
                        .filterSuccessfulValues()
                        .collect {
                            globalContextData[Key.REWARDS_ACCOUNT_NUMBER] = it.rewardsNumber
                            globalContextData[Key.REWARDS_MEMBER_LEVEL] =
                                    Value.PROGRAM_MARRIOTT + ":" + it.getMemberLevelDescription()
                            it.enrollmentDate?.let { enrollmentDate ->
                                globalContextData[Key.ACCOUNT_CREATED_DATE] = enrollmentDate
                            }
                            globalContextData[Key.ACCOUNT_AGE] = it.daysSinceJoiningFromZero().toString()
                            globalContextData[Key.POINTS_BALANCE] = NumberFormat.getInstance(Locale.US).format(it.availablePoints)
                        }
            }
        }
    }

    /**
     * Should be called whenever the Adobe Track State method is needed. This will filter out
     * previously tracked single-track events and add global context data to events before tracking.
     */
    fun trackState(stateEvent: AnalyticsEvent.State) {
        stateEvent.apply {
            if (!shouldTrack(singleTrackKey)) {
                return
            }
            if (!shouldTrackForPage(singleTrackKeyForPage, pageName)) {
                return
            }
            contextData.putAll(globalContextData)
            // don't update previousPageLoaded if we're just tracking multiple states on the same page
            if (pageName != currentPageLoaded) {
                previousPageLoaded = currentPageLoaded
                currentPageLoaded = pageName
            }
            analyticsBatcher.track(this)
        }
    }

    /**
     * Should be called whenever the Adobe Track Action methods is needed. This will filter out
     * previously tracked single-track events and add global context data to events before tracking.
     */
    fun trackAction(actionEvent: AnalyticsEvent.Action) {
        actionEvent.apply {
            if (!shouldTrack(singleTrackKey)) {
                return
            }
            if (!shouldTrackForPage(singleTrackKeyForPage, pageName)) {
                return
            }
            contextData.putAll(globalContextData)
            currentAction = action
            analyticsBatcher.track(this)
        }
    }

    /**
     * Abstracts away some of the messy map building logic around logging page views for AJO info.
     *
     * Note, that this data is fired instantly and should not be "queued" like the rest of the
     * events. AJO views may display pages within the app and as such we must fire them instantly.
     *
     * @param pageName the page name.
     * @param customPageData optional data to be sent with page data.
     */
    fun trackAJOPageView(pageName: String, customPageData: Map<String, Any>? = null) {
        if (AJO_BLOCK_STATUS.shouldBlock()) {
            //At times we block AJO Page Events from firing to ensure no messages are sent during critical flows.
            return
        }

        val identityMap = IdentityMap()
        //only add to identity map if authenticated
        authManager.customerId?.let {
            identityMap.addItem(
                    IdentityItem(it, AuthenticatedState.AUTHENTICATED, true),
                    Key.IDENTITY_NAMESPACE
            )
        }
        //set AJO identity info
        AJOIdentity.updateIdentities(identityMap)

        //general data about the app and auth state
        val ajoAppData = mutableMapOf<String, Any>().apply {
            put(Key.AJO_LANGUAGE, Locale.getDefault().language)
            if (authManager.customerId.isNullOrEmpty()) {
                put(Key.AJO_AUTH_STATE, Key.AJO_UNAUTHENTICATED)
            } else {
                put(Key.AJO_ALT_ID, authManager.customerIdOrEmpty)
                put(Key.AJO_AUTH_STATE, Key.AJO_AUTHENTICATED)
            }
            if (!customPageData.isNullOrEmpty()) {
                putAll(customPageData)
            }
        }

        //page level data. Map nested within another map.
        val pageData = mutableMapOf<String, Any>().apply {
            val pageDetails = mutableMapOf<String, String>().apply {
                put(Key.AJO_PAGE_NAME, pageName)
            }
            put(Key.AJO_PAGE_DETAILS, pageDetails)
        }

        //adding all previous data into one XDM Data Map.
        val xdmData = mutableMapOf<String, Any>().apply {
            put(Key.AJO_APP_DATA, ajoAppData)
            put(Key.AJO_WEB_KEY, pageData)
            put(Key.AJO_EVENT_TYPE_KEY, Key.AJO_EVENT_TYPE_PAGE)
        }

        val event = ExperienceEvent.Builder()
            .setXdmSchema(xdmData).build()

        Edge.sendEvent(event, null)
    }

    /**
     * @param singleTrackKey optional key used to identify some event that should only be tracked
     *   once per app session
     * @return false if an event was already tracked for the given singleTrackKey
     */
    private fun shouldTrack(singleTrackKey: String?): Boolean {
        if (singleTrackKey != null) {
            if (singleTrackAnalytics.getOrDefault(singleTrackKey, false)) {
                // already tracked this single-track event
                return false
            }
            // haven't tracked this single-track event yet - add it
            singleTrackAnalytics[singleTrackKey] = true
        }
        return true
    }

    /**
     * for each page , will have a pageEventTrackingMap for singleTrackingKey
     * will be reset in onViewCreated() of BaseAnalytics
     */
    private fun shouldTrackForPage(singleTrackKeyForPage: String?, pageName: String): Boolean {
        if (singleTrackKeyForPage != null) {
            val trackKeys = pageEventTrackingMap[pageName]
            if (trackKeys?.contains(singleTrackKeyForPage) ?: false) {
                return false
            }
            trackKeys?.apply {
                add(singleTrackKeyForPage)
                pageEventTrackingMap[pageName] = this
            }
        }
        return true
    }

    /**
     * calling in onViewCreated() of BaseAnalytics to reset pageEventTrackingMap for current page
     */
    fun resetPageEventTrackingMap(pageName: String) {
        pageEventTrackingMap[pageName] = mutableSetOf()
    }

    /**
     * This is added to pass either "Y" or "N" to adobe based on few user enabled settings
     * @param hasUserEnabledFeature - hasUserEnabledFeature parameter tells if user has enabled
     * particular setting or not
     * @return - based on featureEnabled or not "Y" or "N" is returned
     */
    private fun getAdobeTrackingCode(hasUserEnabledFeature: Boolean): String {
        return if (hasUserEnabledFeature) {
            "Y"
        } else {
            "N"
        }
    }

    fun logBranchEvent(eventName: BRANCH_STANDARD_EVENT, func: (BranchEvent.() -> Unit)? = null) {
        branchSDKManager.logBranchEvent(eventName, func)
    }

}

/**
 * Class that helps ensure common analytics values are tracked consistently on each page. This
 * should be used for each analytics event. Any of the available convenience methods can be called
 * to add context data to the analytics event. One-off/screen-specific data can be added
 * directly to the contextData val.
 *
 * @property pageName - pageName of the location where the event took place
 * @property allowBatching - defaults to true. When false will fire to Adobe immediately instead
 * waiting to fire with the rest of the batched requests.
 */
sealed class AnalyticsEvent(val pageName: String, val allowBatching: Boolean) {

    class State(pageName: String, allowBatching: Boolean = true) :
        AnalyticsEvent(pageName, allowBatching)

    open class Action(pageName: String, val action: String, allowBatching: Boolean = true) :
        AnalyticsEvent(
                pageName,
                allowBatching
        )

    /*
     * Define common state or action events here
     */

    /**
     * Common action for back button clicks.
     * - action = "BackButtonClick"
     * - mhr.uri = pageName:loc=Header:linkDescription=Back Button
     */
    class ActionBackButton(pageName: String) : Action(pageName, Value.ACTION_BACK_BUTTON_CLICK) {
        init {
            uri(Value.LOC_HEADER, Value.LINK_DESCRIPTION_BACK_BUTTON)
        }
    }

    /**
     * Common action for clicks.
     *
     * Default will apply Header-Cancel
     * @param pageName eg. Booking Path|Search Options| Room and Guest Selection
     * @param loc eg.Header
     * @param linkDescription eg.Cancel
     * @param action eg.CancelClick
     * - mhr.uri = <pageName>:loc=<loc>:linkDescription=<linkDescription>
     *     eg.Booking Path|Search Options| Room and Guest Selection:loc=Header:linkDescription=Cancel
     */
    class ActionCommonClick(
            pageName: String,
            loc: String = Value.LOC_HEADER,
            linkDescription: String = Value.LINK_DESCRIPTION_CANCEL,
            action: String = Value.ACTION_CANCEL_CLICK
    ) : Action(pageName, action) {
        init {
            uri(loc, linkDescription)
        }
    }

    /**
     * Common action for tracking API errors.
     * - action = APIError
     * - errorDetails = system=system;action=action;num=errorCode;name=message
     */
    class ActionApiError(
            pageName: String?,
            action: String?,
            system: String?,
            errorCode: String?,
            message: String?
    ) :
        Action(pageName ?: "Unknown", Value.ACTION_API_ERROR) {
        init {
            errorDetails(Value.errorDetailsApi(system, action, errorCode, message))
        }
    }

    /**
     * Use to populate data that should be provided provided with this analytics event.
     * Helper methods for commonly tracked data are provided below and should be used.
     */
    val contextData: HashMap<String, String> = HashMap()

    /**
     * If this is an event that should only be tracked once, provide the unique key that can be
     * used to identify it. Typically this will be something like the action or toggleType.
     */
    var singleTrackKey: String? = null

    // during Fragment lifecycle  onCreateView ~ onDestroyView, the event should be tracked only once
    var singleTrackKeyForPage: String? = null

    init {
        // Adds mhr.mobile.pageName = pageName to all tracked events
        contextData[Key.PAGE_NAME] = pageName
    }

    /**
     * Adds the following data:
     *   - mhr.uri = pageName:loc=loc:linkDescription=linkDescription
     *   - mhr.linkClicks = 1
     */
    fun uri(loc: String, linkDescription: String) {
        contextData[Key.URI] = Value.uri(pageName, loc, linkDescription)
        contextData[Key.LINK_CLICKS] = Value.VAL_1
    }

    /**
     * Adds the following data:
     *   - &&products = ;products
     *   - mhr.prodView = 1
     */
    fun products(product: String) {
        contextData[Key.PRODUCTS] = ";$product"
        contextData[Key.PROD_VIEW] = Value.VAL_1
    }

    /**
     * mhr.modalView = 1
     * mhr.modalName = modal
     */
    fun modal(modal: String) {
        contextData[Key.MODAL_NAME] = modal
        contextData[Key.MODAL_VIEW] = Value.VAL_1
    }

    /**
     * This function is used in various trackState and trackAction in rlm and reservation flow
     * to track products with a prefix ROOM which indicates a room is selected.
     *
     * Adds the following data:
     *   - mhr.products = ROOM;products
     *   - &&products = ROOM;products
     *   - mhr.prodView = 1
     *
     * If product is empty then adds
     *   - mhr.products = ""
     *   - &&product = ""
     *   - mhr.prodView = 1
     *
     * Eg.
     *   Room List Screen
     *   - mhr.products = ROOM;marshaCode
     *   - &&products = ROOM;marshaCode
     *   - mhr.prodView = 1
     *
     *   Reservation Confirmation Screen
     *   - mhr.products = ROOM;marshaCode;totalNumNights;subTotalOfRoom
     *   - &&products = ROOM;marshaCode;totalNumNights;subTotalOfRoom
     *   - mhr.prodView = 1
     */
    fun productsWithROOM(product: String) {
        if (product.isNotBlank()) {
            product.uppercase().apply {
                contextData[MHR + "products"] = "ROOM;$this"
                contextData[Key.PRODUCTS] = "ROOM;$this"
            }
        } else {
            contextData[MHR + "products"] = ""
            contextData[Key.PRODUCTS] = ""
        }
        contextData[Key.PROD_VIEW] = Value.VAL_1
    }

    /**
     * Adds the following data:
     *   - mhr.toggleType = toggleType
     *   - mhr.toggleInteraction = 1
     */
    fun toggleType(toggleType: String) {
        contextData[Key.TOGGLE_TYPE] = toggleType
        contextData[Key.TOGGLE_INTERACTION] = Value.VAL_1
    }

    /**
     * Adds the following data:
     *   - mhr.campaign.nck = campaignKey
     *   - mhr.campaign.ck = customerKey
     */
    fun adobeCampaign(campaignKey: String, customerKey: String) {
        contextData[Key.ADOBE_CAMPAIGN_CAMPAIGN] = campaignKey
        contextData[Key.ADOBE_CAMPAIGN_CUSTOMER] = customerKey
    }

    /**
     * Adds the following data:
     *   - mhr.toggleFinalState = 1
     */
    fun toggleFinalState() {
        contextData[Key.TOGGLE_FINAL_STATE] = Value.VAL_1
    }

    /**
     * Adds the following data:
     *   - mhr.errorDetails = errorDetails
     */
    fun errorDetails(errorDetails: String) {
        contextData[Key.ERROR_DETAILS] = errorDetails
    }

    /**
     * Adds the following data:
     *  - mhr.mboxMsgLoad = 1
     *  - mhr.dynamiccontent = $lane,type=$category,msg=$analyticsName,tag=$metaTags,pn=$position
     */
    fun demImpressions(dynamicContent: String, items: List<BaseDEMTileItem>) {
        contextData[Key.MBOX_MESSAGE_LOAD] = Value.VAL_1
        contextData[Key.DYNAMIC_CONTENT] = dynamicContent
        val indexOfHomeHeroTileItemToAdd = items.indexOfFirst {
            it is HomeHeroTileItem
        }
        if (indexOfHomeHeroTileItemToAdd >= 0) {
            addHeroImpressionData(items[indexOfHomeHeroTileItemToAdd])
        } else {
            addHeroImpressionData(items.first())
        }
    }

    /**
     * Adds the following data:
     *   - mhr.mboxMsgClick = 1
     *   - mhr.dynamiccontent = $lane,type=$category,msg=$analyticsName,tag=$metaTags,pn=$position
     */
    fun demClick(dynamicContent: String) {
        contextData[Key.MBOX_MESSAGE_CLICK] = Value.VAL_1
        contextData[Key.DYNAMIC_CONTENT] = dynamicContent
    }

    /**
     * Adds the following data:
     *   - mhr.mboxMsgLoad = 1
     *   - mhr.mboxMsgName = "mbox=$adobeTargetKey; msg=$linkDescription;"
     */
    fun coBrandImpression(
            adobeTargetKey: String,
            linkDescription: String,
            metaTags: String,
            category: String
    ) {
        contextData[Key.MBOX_MESSAGE_LOAD] = Value.VAL_1
        contextData[Key.MBOX_MESSAGE_NAME] =
                Value.mboxMsg(adobeTargetKey, linkDescription, metaTags, category)
    }

    /**
     * Adds the following data:
     *   - mhr.mboxMsgClick = 1
     *   - mhr.mboxMsgName = "mbox=adobeTargetKey; msg=$linkDescription;"
     */
    fun coBrandClick(
            adobeTargetKey: String,
            linkDescription: String,
            metaTags: String,
            category: String
    ) {
        contextData[Key.MBOX_MESSAGE_CLICK] = Value.VAL_1
        contextData[Key.MBOX_MESSAGE_NAME] =
                Value.mboxMsg(adobeTargetKey, linkDescription, metaTags, category)
    }

    /**
     *  Adds the following data:
     *    - mhr.cobrandspotlightexpansion = 1
     *    - mhr.mboxMsgName = "mbox=adobeTargetKey; msg=$linkDescription;"
     */
    fun coBrandSpotlightExpansionClick(
            adobeTargetKey: String,
            linkDescription: String,
            metaTags: String,
            category: String
    ) {
        contextData[Key.COBRAND_SPOTLIGHT_EXPANSION] = Value.VAL_1
        contextData[Key.MBOX_MESSAGE_NAME] =
                Value.mboxMsg(adobeTargetKey, linkDescription, metaTags, category)
    }

    fun bookWithPoints(enable: Boolean) {
        contextData[Key.BOOK_WITH_POINTS] = if (enable) {
            Value.ENABLE
        } else {
            Value.DISABLE
        }
    }

    /**
     * Adds the following data if the item is a hero tile:
     *   - mhr.generalsegment = layoutHint
     */
    private fun addHeroImpressionData(item: BaseDEMTileItem) {
        item.layoutHint?.let {
            contextData[Key.GENERAL_SEGMENT] = it
        }

        contextData[Key.DYNAMIC_LINEUP_NAME] = item.flexibleLineupAnalyticsCategory?.orNull()
            ?: Value.FLEX_LINEUP_ANALYTIC_DEFAULT
    }
}

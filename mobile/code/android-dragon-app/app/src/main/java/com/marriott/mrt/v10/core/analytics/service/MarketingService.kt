package com.marriott.mrt.v10.core.analytics.service

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.core.net.toUri
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DeviceUtils.BonvoyBuildConfig
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.umeng.analytics.MobclickAgent
import com.umeng.commonsdk.UMConfigure
import com.umeng.commonsdk.deeplink.UMCommonDeepLink
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val PARAM_MEMBER_TIER = "member_tier"
private const val PARAM_ALT_CUSTOMER_ID = "altcustomer_id"
private const val PARAM_CAMPAIGN_CODE = "campaign_code"
private const val PARAM_CAMPAIGN_NAME = "campaign_name"

@Singleton
class MarketingService @Inject constructor(
    @param:ApplicationContext
    private val context: Context,
    private val authManager: AuthManager,
    private val userRepository: UserRepository,
    private val applicationScope: CoroutineScope,
) {

    private val globalProperties = mutableMapOf<String, String>()

    fun init() {
        UMConfigure.resetStorePath()
        UMConfigure.setLogEnabled(BonvoyBuildConfig.isDebug())
        UMConfigure.preInit(context, AppConfig.UMENG_APP_KEY, "Android")
        UMConfigure.init(context, AppConfig.UMENG_APP_KEY, "Android", UMConfigure.DEVICE_TYPE_PHONE, "")
        subscribeSignInStatus()
        setupDeepLinkHandlingCallback()
        resetGlobalProperties()
    }

    private fun setupDeepLinkHandlingCallback() {
        UMCommonDeepLink.getInstance().setCallback(
            { params ->
                val installParams = params["install_params"]
                if (installParams is Map<*, *>) {
                    installParams[PARAM_CAMPAIGN_CODE]?.let {
                        globalProperties[PARAM_CAMPAIGN_CODE] = it.toString()
                    }
                    installParams[PARAM_CAMPAIGN_NAME]?.let {
                        globalProperties[PARAM_CAMPAIGN_NAME] = it.toString()
                    }
                }
            },
            Handler(Looper.getMainLooper()),
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun subscribeSignInStatus() {
        applicationScope.launch {
            authManager.signInStatusFlow
                .filter { it == AuthStatus.UserSignedIn }
                .flatMapConcat {
                    userRepository.rewards.observeUser().filterTerminalValues().distinctUntilChanged()
                }
                .collectLatest { rewards ->
                    rewards.value()?.let {
                        onProfileSignIn(
                            userId = it.altCustomerId,
                            memberTier = it.currentLevelType,
                        )
                    }
                }
        }

        applicationScope.launch {
            authManager.signInStatusFlow
                .filter { it == AuthStatus.UserNotSignedIn }
                .collectLatest {
                    onProfileSignOff()
                }
        }
    }

    private fun resetGlobalProperties() {
        globalProperties.clear()
        globalProperties[PARAM_CAMPAIGN_CODE] = ""
        globalProperties[PARAM_CAMPAIGN_NAME] = ""
    }

    private fun onProfileSignIn(
        userId: String,
        memberTier: String,
    ) {
        MobclickAgent.onProfileSignIn(userId)
        MobclickAgent.userProfile(PARAM_MEMBER_TIER, memberTier)
        MobclickAgent.userProfile(PARAM_ALT_CUSTOMER_ID, userId)
    }

    private fun onProfileSignOff() {
        MobclickAgent.onProfileSignOff()
        resetGlobalProperties()
    }

    /**
     * Track event with params via Umeng MobclickAgent.
     *
     * @param eventName event name
     * @param params event information
     */
    fun trackEvent(eventName: String, params: Map<String, String>) {
        val wrapperMap = mutableMapOf<String, String>()
        wrapperMap.putAll(params)
        wrapperMap.putAll(globalProperties)
        MobclickAgent.onEventObject(context, eventName, wrapperMap.toMap())
    }

    /**
     * Parse campaign query params from a deeplink URL and register them as Umeng pre-properties
     * so they are automatically attached to subsequent tracking events.
     */
    fun extractGlobalAttributesFromDeeplink(deeplinkUrl: String?) {
        UMCommonDeepLink.getInstance().handleOpenURL(context, deeplinkUrl?.toUri())
    }
}

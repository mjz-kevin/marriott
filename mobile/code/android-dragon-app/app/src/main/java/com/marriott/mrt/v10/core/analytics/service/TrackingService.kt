package com.marriott.mrt.v10.core.analytics.service

import android.content.Context
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.v10.core.analytics.config.TrackingConfig
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants
import com.marriott.mrt.v10.core.analytics.tracker.TrackingSurface
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DeviceUtils.BonvoyBuildConfig
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.quick.qt.analytics.QtTrackAgent
import com.quick.qt.analytics.monitor.setFloatingButtonVisible
import com.quick.qt.commonsdk.QtConfigure
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TrackingService @Inject constructor(
    @param:ApplicationContext
    private val context: Context,
    private val authManager: AuthManager,
    private val userRepository: UserRepository,
    private val applicationScope: CoroutineScope,
    private val debugRepository: DebugRepository
) {
    /**
     * Stores the active page independently for each tracking surface.
     *
     * A Fragment and a BottomSheet can therefore have different active page names
     * without one surface affecting the other.
     */
    private val activeSurfacePageFlow =
        MutableStateFlow<Map<Int, String>>(emptyMap())

    private val timerEventMap = mutableMapOf<String, String>()

    /**
     * Formal initialization of Quick-Tracking
     * Should be invoked AFTER user granted privacy consent
     * Completes full configurations and enables data reporting for tracking.
     */
    fun init() {
        preInit()
        QtConfigure.init(
            context.applicationContext,
            TrackingConfig.QT_APP_KEY,
            "Android",
            QtConfigure.DEVICE_TYPE_PHONE,
            ""
        )
        subscribeSignInStatus()
        updateMonitorFloatButtonVisibility()
    }

    /**
     * Update visibility state of monitor floating button
     * Query monitor enable configuration from debug repository and apply to floating button
     */
    fun updateMonitorFloatButtonVisibility() {
        val qtMonitorEnabled = debugRepository.isQtMonitorEnabled()
        setFloatingButtonVisible(qtMonitorEnabled)
    }

    /**
     * Pre-initializes Quick-Tracking components,
     */
    private fun preInit() {
        QtConfigure.enableSDKMonitor(true)
        QtConfigure.setCustomDomain(TrackingConfig.QT_APP_DOMAIN_URL, "")
        QtConfigure.setLogEnabled(BonvoyBuildConfig.isDebug())
        QtConfigure.preInit(context.applicationContext, TrackingConfig.QT_APP_KEY, "Android")
        QtTrackAgent.disableActivityPageCollection()
        QtTrackAgent.enableFragmentPageCollection(false)
    }

    /**
     * Track event with params
     *
     * @param eventCode event code
     * @param params event information, map size couldn't be empty
     * @param pageName target page name
     * @param surface tracking surface of the page
     */
    fun trackEvent(
        eventCode: String,
        params: Map<String, String>,
        pageName: String,
        @TrackingSurface surface: Int,
    ) {
        // Ignore events from pages that are no longer active on this surface.
        if (activeSurfacePageFlow.value[surface] != pageName) return
        QtTrackAgent.onEventObject(context, eventCode, params, pageName)
    }

    /**
     * Start a duration-type event timer.
     *
     *  @param eventCode event code reported to analytics
     *  @param timerKey unique key used to track concurrent timers locally
     *  @param params event information, map size couldn't be empty
     */
    fun trackingEventTimeStart(
        eventCode: String,
        timerKey: String,
        params: Map<String, String>
    ) {
        val timerId = QtTrackAgent.eventTimerStart(context, eventCode)
        timerEventMap[timerKey] = timerId
        QtTrackAgent.setTimerProperties(timerId, params)
    }

    /**
     * End a duration-type event timer and report statistics.
     *
     *  @param timerKey unique key passed to [trackingEventTimeStart]
     */
    fun trackingEventTimeEnd(timerKey: String) {
        val timerId = timerEventMap[timerKey] ?: return
        QtTrackAgent.eventTimerEnd(timerId)
        timerEventMap.remove(timerKey)
    }

    /**
     * Entry for tracking page status (Start)
     *
     * @param pageName Unique name of the page to track
     * @param surface tracking surface, such as a Fragment or BottomSheet
     */
    fun trackPageStartStatus(
        pageName: String,
        @TrackingSurface surface: Int
    ) {
        QtTrackAgent.onPageStart(pageName)

        activeSurfacePageFlow.update { current ->
            current + (surface to pageName)
        }
    }

    /**
     * Entry for tracking page status (End)
     *
     * @param pageName Unique name of the page to track
     * @param surface tracking surface, such as a Fragment or BottomSheet
     */
    fun trackPageEndStatus(
        pageName: String,
        @TrackingSurface surface: Int
    ) {
        QtTrackAgent.onPageEnd(pageName)

        activeSurfacePageFlow.update { current ->
            if (current[surface] == pageName) {
                current - surface
            } else {
                current
            }
        }
    }

    /**
     * Set Page level Property
     *
     * @param pageName target page name
     * @param surface tracking surface of the page
     * @param params page information, map size couldn't be empty
     */
    fun setPageProperty(
        pageName: String,
        @TrackingSurface surface: Int,
        params: Map<String, String>
    ) {
        applicationScope.launch(Dispatchers.IO) {
            activeSurfacePageFlow
                .mapNotNull { it[surface] }
                .firstOrNull { it == pageName }
                ?.let { targetPageName ->
                    QtTrackAgent.setPageProperty(context, targetPageName, params)
                }
        }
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
                            memberLevel = RewardLevelTypes.getChineseDescriptionByRewardsLevel(it.currentLevelType)
                        )
                    }
                }
        }

        applicationScope.launch {
            authManager.signInStatusFlow
                .filter {
                    it == AuthStatus.UserNotSignedIn
                }
                .collectLatest {
                    onProfileSignOff()
                }
        }
    }

    private fun onProfileSignIn(
        userId: String,
        memberLevel: String,
    ) {
        QtTrackAgent.onProfileSignIn(userId)
        val map = mutableMapOf<String, String>().apply {
            this[TrackingConstants.PARAM_USER_ID] = userId
            this[TrackingConstants.PARAM_MEMBER_LEVEL] = memberLevel
        }
        QtTrackAgent.onEventObject(context, "$\$_user_profile", map.toMap())
    }

    private fun onProfileSignOff() {
        QtTrackAgent.onProfileSignOff()
    }
}

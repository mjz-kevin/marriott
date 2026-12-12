package com.marriott.mrt.v10.features.loyalty.sub_features.nudges

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.marketing_push_notification.view_model.MarketingPushNotificationNudgeAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.marketing_push_notification.view_model.MarketingPushNotificationNudgeEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.marketing_push_notification.view_model.MarketingPushNotificationNudgeState
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.marketing_push_notification.view_model.MarketingPushNotificationNudgeViewModel
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class MarketingPushNotificationNudgeViewModelTest :
    MarriottBaseViewModelTest<MarketingPushNotificationNudgeState, MarketingPushNotificationNudgeEvents, MarketingPushNotificationNudgeViewModel>() {
    private val pushNotificationRepository: PushNotificationRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val marketingAnalytics: MarketingPushNotificationNudgeAnalytics = mockk(relaxed = true)
    private val nudgeUtils: NudgeUtils = mockk(relaxed = true)
    override fun viewModelProvider() = MarketingPushNotificationNudgeViewModel(
            pushNotificationRepository,
        userRepository,
        authManager,
        marketingAnalytics,
        nudgeUtils
    )

    @Test
    fun `given viewmodel initialized when building initial state then check initial state built correctly`() {
        //given
        setupViewModel()

        //when
        val marketingPushInitialState = viewModel.buildInitialState()

        //then
        marketingPushInitialState.isAllowNotificationButtonLoading isEqualTo false
    }

    @Test
    fun `given notification permission granted when user notification isSubscribed = true then check state updated correctly`() {
        //given
        every { authManager.customerIdOrEmpty } returns ""
        coEvery { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(
                        defaultData<UserInfoModel>().copy(
                                isNotificationSubscribed = true
                        )
                )
        )
        coEvery {
            pushNotificationRepository.initialize(
                    customerId = "", stayPushValue = true, marketingOptIn = true
            )
        } returns true
        coJustRun { userRepository.toggleOffersPush(any(), any()) }
        setupViewModel()

        //when
        viewModel.notificationPermissionReceived(true)
        justRun {
            marketingAnalytics.trackPushConsentNotificationAllowClick()
        }
        justRun {
            marketingAnalytics.trackSkipState()
        }

        //then
        currentState.isAllowNotificationButtonLoading isEqualTo false
        verifyEvent(MarketingPushNotificationNudgeEvents.ClosePromotionNudgeDialog)
        verify { marketingAnalytics.trackPushConsentNotificationAllowClick() }
        verify { marketingAnalytics.trackSkipState() }
    }

    @Test
    fun `given notification permission granted when user notification isSubscribed = false then check state updated correctly`() {
        //given
        every { authManager.customerIdOrEmpty } returns ""
        coEvery { userRepository.userInfo.observeUser() } returns flowOf(LoadingState.Error(null))
        coEvery {
            pushNotificationRepository.initialize(
                    customerId = "", stayPushValue = true, marketingOptIn = true
            )
        } returns true
        coJustRun { userRepository.toggleOffersPush(any(), any()) }
        setupViewModel()

        //when
        viewModel.notificationPermissionReceived(true)
        justRun {
            marketingAnalytics.trackPushConsentNotificationAllowClick()
        }

        //then
        currentState.isAllowNotificationButtonLoading isEqualTo true
        verify { marketingAnalytics.trackPushConsentNotificationAllowClick() }
    }

    @Test
    fun `given given viewmodel is initialized when notification permission denied then check state updated correctly`() {
        //given
        setupViewModel()

        //when
        viewModel.notificationPermissionReceived(false)

        //then
        currentState.isAllowNotificationButtonLoading isEqualTo false
    }

    @Test
    fun `given viewmodel is initialized when request for notification permission then check event correctly triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.registerToPushNotification()

        //then
        verifyEvent(MarketingPushNotificationNudgeEvents.RequestNotificationPermission)
    }

    @Test
    fun `given viewmodel is initialized when stored the current data to shared pref then verify reset last seen promotion nudge time`() {
        //given
        setupViewModel()

        //when
        viewModel.storeCurrentDateToSharedPrefs()
        justRun {
            nudgeUtils.resetLastSeenPromotionNudgeTime()
        }

        //then
        verify { nudgeUtils.resetLastSeenPromotionNudgeTime() }
    }

    @Test
    fun `given viewmodel is initialized when clicked on close button then check event correctly triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onCloseClicked()
        justRun {
            marketingAnalytics.trackSkipState()
        }

        //then
        verify { marketingAnalytics.trackSkipState() }
        verifyEvent(MarketingPushNotificationNudgeEvents.ClosePromotionNudgeDialog)
    }

    @Test
    fun `given viewmodel is initialized when permission denied permanently then check event correctly triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.permissionDeniedPermanently()

        //then
        verifyEvent(MarketingPushNotificationNudgeEvents.DisplayNavigateToAppSettings)
    }
}

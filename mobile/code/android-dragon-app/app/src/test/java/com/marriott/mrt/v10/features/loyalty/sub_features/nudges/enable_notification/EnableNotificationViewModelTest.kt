package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification

import android.content.SharedPreferences
import android.os.Build
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification.view_model.EnableNotificationAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification.view_model.EnableNotificationViewEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification.view_model.EnableNotificationViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification.view_model.EnableNotificationViewState
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.util.Locale

class EnableNotificationViewModelTest :
        MarriottBaseViewModelTest<EnableNotificationViewState, EnableNotificationViewEvent, EnableNotificationViewModel>() {

    private val applicationScope: CoroutineScope = testScope
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val lookupsRepository: LookupsRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val enableNotificationAnalytics: EnableNotificationAnalytics = mockk(relaxed = true)
    private val pushNotificationRepository: PushNotificationRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val nudgeUtils: NudgeUtils = mockk(relaxed = true)
    private val celebrationRepository: CelebrationRepository = mockk(relaxed = true)
    private val notificationPreferences: SharedPreferences = mockk(relaxed = true)

    override fun viewModelProvider() = EnableNotificationViewModel(
            applicationScope = applicationScope,
            mrtContentResolver = contentResolver,
            lookupsRepository = lookupsRepository,
            configRepository = configRepository,
            enableNotificationAnalytics = enableNotificationAnalytics,
            pushNotificationRepository = pushNotificationRepository,
            userRepository = userRepository,
            authManager = authManager,
            nudgeUtils = nudgeUtils,
            celebrationRepository = celebrationRepository,
            notificationPreferences = notificationPreferences
    )

    @Before
    override fun setup() {
        super.setup()
        mockkObject(DeviceUtils.Application)
        mockkObject(EnableNotificationViewModel.SDKUtil)
        coEvery { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(
                        DataDefaults.defaultData<UserInfoModel>()
                )
        )
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given viewmodel is initialized when building initial state then initial state is built correctly`() {
        // given
        setupViewModel()

        //when
        val enableNotificationViewState: EnableNotificationViewState = viewModel.buildInitialState()

        //then
        enableNotificationViewState.isOffersSwitchEnabled isEqualTo false
        enableNotificationViewState.hasTappedRegisterButton isEqualTo false
    }

    @Test
    fun `given is new joiner when setUpAnalytics is called during viewmodel init then page name is set to ON_BOARDING_PUSH`() {
        // given
        every { celebrationRepository.getIsNewJoiner() } returns true
        setupViewModel()

        //then
        verify {
            enableNotificationAnalytics.setPageName(
                    EnableNotificationAnalytics.EnableNotificationPageName.ON_BOARDING_PUSH
            )
        }
    }

    @Test
    fun `given is not a new joiner when setUpAnalytics is called during viewmodel init then page name is set to PUSH_NOTIFICATION_DUAL_NUDGE_SCREEN`() {
        // given
        every { celebrationRepository.getIsNewJoiner() } returns false
        setupViewModel()

        //then
        verify {
            enableNotificationAnalytics.setPageName(
                    EnableNotificationAnalytics.EnableNotificationPageName.PUSH_NOTIFICATION_DUAL_NUDGE_SCREEN
            )
        }
    }

    @Test
    fun `given viewmodel is initialized when getIsNewJoiner is true and notification permission is not denied then button title is set to ENABLE_NOTIFICATION_ALLOW_BUTTON_TITLE`() {
        //given
        every {
            notificationPreferences.getBoolean(
                    SharedPreferenceConstants.NotificationPrefs.Keys.IS_NOTIFICATION_PERMISSION_DENIED_PERMANENTLY,
                    false
            )
        } returns false

        every {
            celebrationRepository.getIsNewJoiner()
        } returns true

        setupViewModel()

        //then
        currentState.buttonTextResId isEqualTo R.string.ENABLE_NOTIFICATION_ALLOW_BUTTON_TITLE
    }

    @Test
    fun `given viewmodel is initialized when getIsNewJoiner is false and notification permission is not denied then allow button title is set to ENABLE_NOTIFICATION_GET_NOTIFIED`() {
        //given
        setupViewModel()

        every {
            notificationPreferences.getBoolean(
                    SharedPreferenceConstants.NotificationPrefs.Keys.IS_NOTIFICATION_PERMISSION_DENIED_PERMANENTLY,
                    false
            )
        } returns false

        every {
            celebrationRepository.getIsNewJoiner()
        } returns false

        //then
        currentState.buttonTextResId isEqualTo R.string.ENABLE_NOTIFICATION_GET_NOTIFIED
    }

    @Test
    fun `given viewmodel is initialized when request for notification permission then check button title is set to GO_TO_SETTINGS`() {
        //given
        justRun {
            enableNotificationAnalytics.trackEnableNotificationClick()
        }

        every { EnableNotificationViewModel.SDKUtil.getVersionSDKInt() } returns Build.VERSION_CODES.TIRAMISU

        setupViewModel()

        //when
        viewModel.registerToPushNotifications()

        //then
        currentState.hasTappedRegisterButton.isTrue()

        verifyEvent(
                EnableNotificationViewEvent.RequestNotificationPermission(
                        isPermissionDeniedPermanently = currentState.buttonTextResId == R.string.GO_TO_SETTINGS
                )
        )
    }

    @Test
    fun `given viewmodel is initialized when permissionDeniedPermanently is called then check button text is updated as GO_TO_SETTINGS`() {
        //given
        setupViewModel()

        //when
        viewModel.permissionDeniedPermanently()

        //then
        currentState.buttonTextResId isEqualTo R.string.GO_TO_SETTINGS
    }

    @Test
    fun `given notificationPermissionGranted is true when notificationPermissionReceived is called then correct events are triggered`() {
        //given
        val notificationPermissionGranted = true
        justRun {
            enableNotificationAnalytics.trackNotificationToggleClick()
        }

        every { EnableNotificationViewModel.SDKUtil.getVersionSDKInt() } returns Build.VERSION_CODES.TIRAMISU

        //when
        setupViewModel()
        viewModel.notificationPermissionReceived(notificationPermissionGranted)

        //then
        notificationPreferences.getBoolean(
                SharedPreferenceConstants.NotificationPrefs.Keys.IS_NOTIFICATION_PERMISSION_DENIED_PERMANENTLY,
                false
        ).isFalse()
    }

    @Test
    fun `given notificationPermissionGranted is false when notificationPermissionReceived is called then correct events are triggered`() {
        //given
        val notificationPermissionGranted = false
        justRun {
            enableNotificationAnalytics.trackNotificationToggleClick()
        }

        every { EnableNotificationViewModel.SDKUtil.getVersionSDKInt() } returns Build.VERSION_CODES.S

        //when
        setupViewModel()
        viewModel.notificationPermissionReceived(notificationPermissionGranted)

        //then
        verify { enableNotificationAnalytics.trackNotificationToggleClick() }
    }

    @Test
    fun `given viewmodel is initialized and onOffersToggleClicked is called then isOffersSwitchEnabled is properly updated`() {
        //given
        setupViewModel()

        //when
        viewModel.onOffersToggleClicked()

        currentState.isOffersSwitchEnabled.isTrue()
    }

    @Test
    fun `given local is china and isSubscribedForOffer of UserInfoModel is false when viewmodel is initialized and then verify isOffersSwitchEnabled`() {
        //given
        coEvery { userRepository.userInfo } returns mockCustomerModelStateSuccess(
                DataDefaults.defaultData<UserInfoModel>().copy(
                        isSubscribedForOffer = false
                )
        )

        val defaultLocal = Locale.getDefault()
        Locale.setDefault(Locale.CHINA)

        //when
        setupViewModel()

        currentState.isOffersSwitchEnabled.isFalse()
        Locale.setDefault(defaultLocal)
    }

    @Test
    fun `given local is china and isSubscribedForOffer of UserInfoModel is true when viewmodel is initialized and then verify isOffersSwitchEnabled`() {
        //given
        coEvery { userRepository.userInfo } returns mockCustomerModelStateSuccess(
                DataDefaults.defaultData<UserInfoModel>().copy(
                        isSubscribedForOffer = true
                )
        )

        val defaultLocal = Locale.getDefault()
        Locale.setDefault(Locale.CHINA)

        //when
        setupViewModel()

        currentState.isOffersSwitchEnabled.isFalse()
        Locale.setDefault(defaultLocal)
    }

    @Test
    fun `given local is not china and isSubscribedForOffer of UserInfoModel is false when viewmodel is initialized and then verify isOffersSwitchEnabled`() {
        //given
        coEvery { userRepository.userInfo } returns mockCustomerModelStateSuccess(
                DataDefaults.defaultData<UserInfoModel>().copy(
                        isSubscribedForOffer = false
                )
        )

        val defaultLocal = Locale.getDefault()
        Locale.setDefault(Locale.JAPAN)

        //when
        setupViewModel()

        currentState.isOffersSwitchEnabled.isFalse()
        Locale.setDefault(defaultLocal)
    }

    @Test
    fun `given local is not china and isSubscribedForOffer of UserInfoModel is true when viewmodel is initialized and then verify isOffersSwitchEnabled`() {
        //given
        coEvery { userRepository.userInfo } returns mockCustomerModelStateSuccess(
                DataDefaults.defaultData<UserInfoModel>().copy(
                        isSubscribedForOffer = true
                )
        )

        val defaultLocal = Locale.getDefault()
        Locale.setDefault(Locale.JAPAN)

        //when
        setupViewModel()

        currentState.isOffersSwitchEnabled.isTrue()
        Locale.setDefault(defaultLocal)
    }

    @Test
    fun `given viewmodel is initialized when storeCurrentDateToSharedPrefs is called then verify resetLastSeenPromotionNudgeTime is triggered`() {
        //given
        justRun {
            nudgeUtils.resetLastSeenPromotionNudgeTime()
        }

        //when
        setupViewModel()
        viewModel.storeCurrentDateToSharedPrefs()

        //then
        verify { nudgeUtils.resetLastSeenPromotionNudgeTime() }
    }

    @Test
    fun `given viewmodel is initialized and customerId is not empty when onDismissDialog is called then DisplayProgressLoader event is triggered`() = runTest {
        //given
        every { authManager.customerId } returns "id"

        coEvery {
            pushNotificationRepository.initialize(
                    customerId = "id", stayPushValue = true, marketingOptIn = true
            )
        } returns true

        coEvery {
            pushNotificationRepository.getGuestServiceId()
        } returns "guestServiceId"

        every {
            DeviceUtils.Application.getDeviceId()
        } returns "deviceId"

        coEvery {
            userRepository.toggleStayPush(
                    stayPushInd = true,
                    deviceId = "deviceId",
                    guestServiceId = "guestServiceId"
            )
        } returns flowOf(
                LoadingState.Success(Unit)
        )

        coJustRun { userRepository.toggleOffersPush(any(), any()) }

        setupViewModel()

        //when
        viewModel.onDismissDialog()

        //then
        verifyEvent(EnableNotificationViewEvent.DisplayProgressLoader(true))
    }

    @Test
    fun `given viewmodel is initialized and isStayPushNotificationGranted is true when onCloseClicked is called then check DismissDialog event is correctly triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onCloseClicked(true)

        //then
        verifyEvent(EnableNotificationViewEvent.DismissDialog)
    }

    @Test
    fun `given viewmodel is initialized and isStayPushNotificationGranted is false when onCloseClicked is called then check DismissDialog event is correctly triggered`() {
        //given
        justRun {
            enableNotificationAnalytics.trackSkipState()
        }
        setupViewModel()

        //when
        viewModel.onCloseClicked(false)

        //then
        verify { enableNotificationAnalytics.trackSkipState() }
        verifyEvent(EnableNotificationViewEvent.DismissDialog)
    }

    @Test
    fun `given SDK_INT version is equal or greater than TIRAMISU and notificationPermission is permanently denied then initializeAllowButtonTitle is set to GO_TO_SETTINGS`() {
        // given
        every { EnableNotificationViewModel.SDKUtil.getVersionSDKInt() } returns Build.VERSION_CODES.TIRAMISU
        every {
            notificationPreferences.getBoolean(
                    SharedPreferenceConstants.NotificationPrefs.Keys.IS_NOTIFICATION_PERMISSION_DENIED_PERMANENTLY,
                    false
            )
        } returns true

        setupViewModel()
        val enableNotificationViewState: EnableNotificationViewState = viewModel.buildInitialState()

        //then
        enableNotificationViewState.buttonTextResId isEqualTo R.string.GO_TO_SETTINGS
    }

    @Test
    fun `given SDK_INT version is lesser than TIRAMISU then initializeAllowButtonTitle is set not set GO_TO_SETTINGS`() {
        // given
        every { EnableNotificationViewModel.SDKUtil.getVersionSDKInt() } returns Build.VERSION_CODES.S

        setupViewModel()
        val enableNotificationViewState: EnableNotificationViewState = viewModel.buildInitialState()

        //then
        enableNotificationViewState.buttonTextResId isNotEqualTo R.string.GO_TO_SETTINGS
    }
}

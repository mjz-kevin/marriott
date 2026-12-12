@file:OptIn(ExperimentalCoroutinesApi::class)

package com.marriott.mrt.v10.features.common.splash_screen

import android.content.SharedPreferences
import com.marriott.mrt.MainApplication
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.config.EnhancedUrgentUpdateModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.kill_switch.KillSwitchModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.feature_highlights.FeatureHighlightsRepository
import com.marriott.mrt.v10.core.repositories.iata.IATARepository
import com.marriott.mrt.v10.core.repositories.kill_switch.KillSwitchRepository
import com.marriott.mrt.v10.core.repositories.kill_switch.observeKillSwitch
import com.marriott.mrt.v10.core.repositories.launch_ads.LaunchAdsRepository
import com.marriott.mrt.v10.core.repositories.properties.PreLoadPropertyRepository
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.repositories.startup_consent.StartUpConsentRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.AdsPageUtils
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SplashScreenViewModelTest : MarriottBaseViewModelTest<SplashScreenState, SplashScreenEvents, SplashScreenViewModel>() {
    private val authManager: AuthManager = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val iataRepository: IATARepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val startUpConsentRepository: StartUpConsentRepository = mockk(relaxed = true)
    private val signInRepository: SignInRepository = mockk(relaxed = true)
    private val analytics: SplashScreenAnalytics = mockk(relaxed = true)
    private val killSwitchRepository: KillSwitchRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val featureHighlightsRepository: FeatureHighlightsRepository = mockk(relaxed = true)
    private val applicationStatePrefs: SharedPreferences = mockk(relaxed = true)
    private val applicationStatePrefsEditor: SharedPreferences.Editor = mockk(relaxed = true)
    private val preLoadPropertyRepository: PreLoadPropertyRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val loyaltySharedPrefs: SharedPreferences = mockk(relaxed = true)
    private val adsPageUtils: AdsPageUtils = mockk(relaxed = true)
    private val launchAdsRepository: LaunchAdsRepository = mockk(relaxed = true)

    override fun setupViewModel() {
        mockkObject(MainApplication)
        every { MainApplication.instance } returns mockk(relaxed = true)

        every { applicationStatePrefs.edit() } returns applicationStatePrefsEditor
        super.setupViewModel()
    }

    override fun viewModelProvider() = SplashScreenViewModel(
            authManager = authManager,
            tripsRepository = tripsRepository,
            bookingRepository = bookingRepository,
            iataRepository = iataRepository,
            featureFlagRepository = featureFlagRepository,
            startUpConsentRepository = startUpConsentRepository,
            signInRepository = signInRepository,
            analytics = analytics,
            killSwitchRepository = killSwitchRepository,
            configRepository = configRepository,
            applicationScope = testScope,
            featureHighlightsRepository = featureHighlightsRepository,
            applicationStatePrefs = applicationStatePrefs,
            preLoadPropertyRepository = preLoadPropertyRepository,
            userRepository = userRepository,
            dateResolver = dateResolver,
            loyaltySharedPrefs = loyaltySharedPrefs,
            adsPageUtils = adsPageUtils,
            launchAdsRepository = launchAdsRepository
    )

    @Test
    fun `check initial state and consent accepted true last opened 1`() {
        val lastOpened = "1.0.0"
        every {
            applicationStatePrefs.getString(
                    SharedPreferenceConstants.ApplicationStatePrefs.Keys.APP_VERSION_OPENED_LATEST,
                    null
            )
        } returns lastOpened

        every {
            startUpConsentRepository.isConsentRequired()
        } returns true

        setupViewModel()

        //verify that we are storing the last opened version because it doesn't match current
        verify {
            applicationStatePrefsEditor.putString(
                    SharedPreferenceConstants.ApplicationStatePrefs.Keys.APP_VERSION_OPENED_PREVIOUS,
                    lastOpened
            )
        }

        //verify that we store the new last opened versions as the current one
        verify {
            applicationStatePrefsEditor.putString(
                    SharedPreferenceConstants.ApplicationStatePrefs.Keys.APP_VERSION_OPENED_LATEST,
                    DeviceUtils.Versions.getSimpleVersionName()
            )
        }

        verify { featureHighlightsRepository.resetBypassInterrupt() }
    }

    @Test
    fun `kill switch on`() {
        every {
            startUpConsentRepository.isConsentRequired()
        } returns false

        setupViewModel()

        //stub out kill switch state to return true.
        val killSwitchState: MRTModelState<KillSwitchModel> = mockk()
        every {
            killSwitchRepository.killSwitch()
        } returns killSwitchState

        val killSwitchModel = mockk<KillSwitchModel>()
        every { killSwitchModel.isKillSwitchOn() } returns true
        every { killSwitchState.observeKillSwitch() } returns flowOf(LoadingState.Success(killSwitchModel))

        runTest {
            viewModel.splashCoreDataRefresh()
            advanceUntilIdle()
            verifyEvent(SplashScreenEvents.NavigateToKillSwitch)
        }
    }

    @Test
    fun `kill switch off`() {
        every {
            startUpConsentRepository.isConsentRequired()
        } returns false

        setupViewModel()

        //stub out kill switch state to return false.
        val killSwitchState: MRTModelState<KillSwitchModel> = mockk()
        every {
            killSwitchRepository.killSwitch()
        } returns killSwitchState

        val killSwitchModel = mockk<KillSwitchModel>()
        every { killSwitchModel.isKillSwitchOn() } returns false
        every { killSwitchState.observeKillSwitch() } returns flowOf(LoadingState.Success(killSwitchModel))

        runTest {
            viewModel.splashCoreDataRefresh()
            advanceUntilIdle()
            verifyEvent(SplashScreenEvents.NavigateToKillSwitch, exactly = 0)
        }
    }

    @Test
    fun `cached urgent upgrade message`() {
        every {
            startUpConsentRepository.isConsentRequired()
        } returns false

        setupViewModel()

        //stub out kill switch state to return false.
        val killSwitchState: MRTModelState<KillSwitchModel> = mockk()
        every {
            killSwitchRepository.killSwitch()
        } returns killSwitchState

        val killSwitchModel = mockk<KillSwitchModel>()
        every { killSwitchModel.isKillSwitchOn() } returns false
        every { killSwitchState.observeKillSwitch() } returns flowOf(LoadingState.Success(killSwitchModel))

        //stub out config model
        val configModel = FakeModels.configModel(
                enhancedUrgentUpdate = EnhancedUrgentUpdateModel(
                        minAppVersion = "30.0.0",
                        title = null,
                        message = null,
                        iconUrl = null,
                        learnMoreUrl = null,
                        storeUrl = null
                )
        )
        coEvery { configRepository.lastKnownConfig() } returns configModel

        runTest {
            viewModel.splashCoreDataRefresh()
            advanceUntilIdle()
            verifyEvent(SplashScreenEvents.RunDefaultCoreDataFlow)
        }
    }

    @Test
    fun `cached urgent upgrade message updated`() {
        every {
            startUpConsentRepository.isConsentRequired()
        } returns false

        setupViewModel()

        //stub out kill switch state to return false.
        val killSwitchState: MRTModelState<KillSwitchModel> = mockk()
        every {
            killSwitchRepository.killSwitch()
        } returns killSwitchState

        val killSwitchModel = mockk<KillSwitchModel>()
        every { killSwitchModel.isKillSwitchOn() } returns false
        every { killSwitchState.observeKillSwitch() } returns flowOf(LoadingState.Success(killSwitchModel))

        //stub out config model
        val configModel = FakeModels.configModel(
                enhancedUrgentUpdate = EnhancedUrgentUpdateModel(
                        minAppVersion = "1.0.0",
                        title = null,
                        message = null,
                        iconUrl = null,
                        learnMoreUrl = null,
                        storeUrl = null
                )
        )
        coEvery { configRepository.lastKnownConfig() } returns configModel

        runTest {
            viewModel.splashCoreDataRefresh()
            advanceUntilIdle()
            verifyEvent(SplashScreenEvents.RunDefaultCoreDataFlow, exactly = 0)
        }
    }

    @Test
    fun `refresh app session user not logged in`() {
        every {
            startUpConsentRepository.isConsentRequired()
        } returns false

        setupViewModel()

        //stub out kill switch state to return false.
        val killSwitchState: MRTModelState<KillSwitchModel> = mockk()
        every {
            killSwitchRepository.killSwitch()
        } returns killSwitchState

        val killSwitchModel = mockk<KillSwitchModel>()
        every { killSwitchModel.isKillSwitchOn() } returns false
        every { killSwitchState.observeKillSwitch() } returns flowOf(LoadingState.Success(killSwitchModel))

        //stub out config model
        val configModel = FakeModels.configModel()
        coEvery { configRepository.lastKnownConfig() } returns configModel

        //user not on device
        every { authManager.refreshToken } returns null

        runTest {
            viewModel.splashCoreDataRefresh()
            advanceUntilIdle()
            verifyEvent(SplashScreenEvents.RunDefaultCoreDataFlow, exactly = 0)

            coVerify(exactly = 0) { signInRepository.signInWithRefreshToken() }
        }
    }

    @Test
    fun `refresh app session failure`() {
        every {
            startUpConsentRepository.isConsentRequired()
        } returns false

        setupViewModel()

        //stub out kill switch state to return false.
        val killSwitchState: MRTModelState<KillSwitchModel> = mockk()
        every {
            killSwitchRepository.killSwitch()
        } returns killSwitchState

        val killSwitchModel = mockk<KillSwitchModel>()
        every { killSwitchModel.isKillSwitchOn() } returns false
        every { killSwitchState.observeKillSwitch() } returns flowOf(LoadingState.Success(killSwitchModel))

        //stub out config model
        val configModel = FakeModels.configModel()
        coEvery { configRepository.lastKnownConfig() } returns configModel

        //user on device
        every { authManager.refreshToken } returns "12345"

        //return an error when refresh is attempted
        coEvery {
            signInRepository.signInWithRefreshToken()
        } returns LoadingState.Error(error = ApiError(message = "error", httpStatus = 401))

        runTest {
            viewModel.splashCoreDataRefresh()
            advanceUntilIdle()
            verifyEvent(SplashScreenEvents.RunDefaultCoreDataFlow, exactly = 0)
            verify {
                authManager.postSignInStatus(AuthStatus.SignInRequired)
            }
        }
    }

    @Test
    fun `refresh app session success`() {
        every {
            startUpConsentRepository.isConsentRequired()
        } returns false

        setupViewModel()

        //stub out kill switch state to return false.
        val killSwitchState: MRTModelState<KillSwitchModel> = mockk()
        every {
            killSwitchRepository.killSwitch()
        } returns killSwitchState

        val killSwitchModel = mockk<KillSwitchModel>()
        every { killSwitchModel.isKillSwitchOn() } returns false
        every { killSwitchState.observeKillSwitch() } returns flowOf(LoadingState.Success(killSwitchModel))

        //stub out config model
        val configModel = FakeModels.configModel()
        coEvery { configRepository.lastKnownConfig() } returns configModel

        //user on device
        every { authManager.refreshToken } returns "12345"

        //refresh successful
        coEvery {
            signInRepository.signInWithRefreshToken()
        } returns LoadingState.Success(Unit)

        runTest {
            viewModel.splashCoreDataRefresh()
            advanceUntilIdle()
            verifyEvent(SplashScreenEvents.RunDefaultCoreDataFlow, exactly = 0)
            verify(exactly = 0) {
                authManager.postSignInStatus(AuthStatus.SignInRequired)
            }

            coVerify { configRepository.refreshConfig() }
        }
    }

    @Test
    fun `start splash screen deeplink, timeout`() {
        every {
            startUpConsentRepository.isConsentRequired()
        } returns false

        setupViewModel()

        //we need to make sure we follow the branch io event flow to allow the timeout to happen.
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.BRANCH_DEEP_LINK) } returns true
        mockkObject(DeviceUtils)
        every { DeviceUtils.isDeviceConnected(any()) } returns true

        runTest {
            viewModel.startSplashScreen(null, null)
            advanceTimeBy(5000)
            verifyEvents(SplashScreenEvents.NavigateToApp(true, null))
        }
    }

    @Test
    fun `start splash screen deeplink, branch enabled device connected`() {
        every {
            startUpConsentRepository.isConsentRequired()
        } returns false

        setupViewModel()

        //branch io enabled and device online
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.BRANCH_DEEP_LINK) } returns true
        mockkObject(DeviceUtils)
        every { DeviceUtils.isDeviceConnected(any()) } returns true

        runTest {
            viewModel.startSplashScreen(null, null)
            verifyEvents(SplashScreenEvents.CheckBranchIOData(false))
        }
    }

    @Test
    fun `handle deeplink not normalized url`() {
        every {
            startUpConsentRepository.isConsentRequired()
        } returns false

        setupViewModel()

        runTest {
            viewModel.handleDeepLinks(null, null, null)

            //verifying that if we deeplink with empty data that we are opening the app
            verifyEvent(SplashScreenEvents.NavigateToApp(false, null, null))
        }
    }
}

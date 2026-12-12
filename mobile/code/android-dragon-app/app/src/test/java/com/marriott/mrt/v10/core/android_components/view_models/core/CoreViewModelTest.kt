package com.marriott.mrt.v10.core.android_components.view_models.core

import com.marriott.mrt.MainApplication
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.config.EnhancedUrgentUpdateModel
import com.marriott.mrt.v10.core.persistence.models.config.NotificationModel
import com.marriott.mrt.v10.core.persistence.models.config.SoftUpdateModel
import com.marriott.mrt.v10.core.persistence.models.config.UrgentUpdateModel
import com.marriott.mrt.v10.core.persistence.models.hasExpired
import com.marriott.mrt.v10.core.persistence.models.kill_switch.KillSwitchModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.kill_switch.KillSwitchRepository
import com.marriott.mrt.v10.core.repositories.kill_switch.killSwitchCachePolicy
import com.marriott.mrt.v10.core.repositories.kill_switch.observeKillSwitch
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class CoreViewModelTest : MarriottBaseViewModelTest<CoreState, CoreEvents, CoreViewModel>() {

    private val killSwitchRepository: KillSwitchRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val brandInfo: BrandInfo = mockk(relaxed = true)

    private val baseModelFileLocation = "com.marriott.mrt.v10.core.persistence.models.BaseModelKt"

    override fun viewModelProvider(): CoreViewModel = CoreViewModel(
            killSwitchRepository,
            configRepository,
            featureFlagRepository,
            brandInfo
    )

    @Test
    fun `kill switch on - not expired`() {
        val killSwitchModel: KillSwitchModel = mockk(relaxed = true)
        every { killSwitchRepository.killSwitchFlow() } returns flowOf(killSwitchModel)
        mockkStatic(baseModelFileLocation)
        every { any<KillSwitchModel>().hasExpired(killSwitchCachePolicy) } returns false
        every { killSwitchModel.isKillSwitchOn() } returns true

        setupViewModel()
        verifyEvent(CoreEvents.NavigateToKillSwitch)
        unmockkStatic(baseModelFileLocation)
    }

    @Test
    fun `kill switch on - language changed`() {
        every { killSwitchRepository.killSwitchFlow() } returns flowOf(
                KillSwitchModel(
                        lastModified = null,
                        killSwitch = true,
                        killSwitchByLanguage = emptyMap(),
                        killTiers = emptyList(),
                        killFlags = emptyMap(),
                        killFlagsTiers = emptyMap(),
                        killFlagsMessages = emptyMap(),
                ).addDefaultModelData().apply {
                    modelLanguage = "en"
                }
        )
        mockkObject(MainApplication)
        every { MainApplication.instance.keyFlagUtils } returns mockk(relaxed = true)
        every { MainApplication.instance.debugRepository.isModelCachingDisabled } returns false
        mockkObject(LocaleUtils)
        every { LocaleUtils.getDeviceLanguageOrTag() } returns "fr"

        setupViewModel()
        verifyEvent(CoreEvents.NavigateToKillSwitch)
        unmockkObject(MainApplication)
        unmockkObject(LocaleUtils)
    }

    @Test
    fun `kill switch on - expired`() {
        val killSwitchModel: KillSwitchModel = mockk(relaxed = true)
        every { killSwitchRepository.killSwitchFlow() } returns flowOf(killSwitchModel)
        mockkStatic(baseModelFileLocation)
        every { any<KillSwitchModel>().hasExpired(killSwitchCachePolicy) } returns true
        every { killSwitchModel.isKillSwitchOn() } returns true

        setupViewModel()
        verifyEvent(CoreEvents.NavigateToKillSwitch, 0)
        unmockkStatic(baseModelFileLocation)
    }

    @Test
    fun `kill switch off`() {
        val killSwitchModel: KillSwitchModel = mockk(relaxed = true)
        every { killSwitchRepository.killSwitchFlow() } returns flowOf(killSwitchModel)
        mockkStatic(baseModelFileLocation)
        every { any<KillSwitchModel>().hasExpired(killSwitchCachePolicy) } returns false
        every { killSwitchModel.isKillSwitchOn() } returns false

        setupViewModel()
        verifyEvent(CoreEvents.NavigateToKillSwitch, 0)
        unmockkStatic(baseModelFileLocation)
    }

    @Test
    fun `core data refresh - completed`() {
        val killSwitchModel: KillSwitchModel = mockk(relaxed = true)
        every { killSwitchRepository.killSwitch().observeKillSwitch() } returns flowOf(LoadingState.Success(killSwitchModel))
        every { killSwitchModel.isKillSwitchOn() } returns false

        setupViewModel()
        viewModel.refreshCoreData()
        coVerify { configRepository.refreshConfig() }
        coVerify { featureFlagRepository.refreshAllFeatureFlags() }
        verifyEvent(CoreEvents.OnInitialRefreshComplete)
    }

    @Test
    fun `core data refresh - kill switch on`() {
        val killSwitchModel: KillSwitchModel = mockk(relaxed = true)
        every { killSwitchRepository.killSwitch().observeKillSwitch() } returns flowOf(LoadingState.Success(killSwitchModel))
        every { killSwitchModel.isKillSwitchOn() } returns true

        setupViewModel()
        viewModel.refreshCoreData()
        coVerify(exactly = 0) { configRepository.refreshConfig() }
        coVerify(exactly = 0) { featureFlagRepository.refreshAllFeatureFlags() }
        verifyEvent(CoreEvents.OnInitialRefreshComplete, 0)
    }

    @Test
    fun `core data refresh - enhanced update shown`() {
        val killSwitchModel: KillSwitchModel = mockk(relaxed = true)
        every { killSwitchRepository.killSwitch().observeKillSwitch() } returns flowOf(LoadingState.Success(killSwitchModel))
        every { killSwitchModel.isKillSwitchOn() } returns false
        val enhancedUrgentUpdateModel = EnhancedUrgentUpdateModel(
                minAppVersion = "1.0.0",
                title = "Some Title",
                message = "Some message",
                iconUrl = "https://www.marriott.com",
                learnMoreUrl = "https://www.marriott.com",
                storeUrl = "https://www.marriott.com"
        )
        coEvery { configRepository.refreshConfig() } returns FakeModels.configModel(
                enhancedUrgentUpdate = enhancedUrgentUpdateModel
        )
        mockkObject(DeviceUtils.Versions)
        every { DeviceUtils.Versions.isNewerVersion(enhancedUrgentUpdateModel.minAppVersion, any()) } returns true

        setupViewModel()
        viewModel.refreshCoreData()
        coVerify { configRepository.refreshConfig() }
        coVerify { featureFlagRepository.refreshAllFeatureFlags() }
        verifyEvent(
            CoreEvents.DisplayEnhancedUrgentUpdate(
                title = enhancedUrgentUpdateModel.title,
                message = enhancedUrgentUpdateModel.message,
                iconUrl = enhancedUrgentUpdateModel.iconUrl,
                learnMoreUrl = enhancedUrgentUpdateModel.learnMoreUrl,
                storeUrl = enhancedUrgentUpdateModel.storeUrl
        )
        )
        verifyEvent(CoreEvents.OnInitialRefreshComplete, 0)
        unmockkObject(DeviceUtils.Versions)
    }

    @Test
    fun `core data refresh - urgent update shown`() {
        val killSwitchModel: KillSwitchModel = mockk(relaxed = true)
        every { killSwitchRepository.killSwitch().observeKillSwitch() } returns flowOf(LoadingState.Success(killSwitchModel))
        every { killSwitchModel.isKillSwitchOn() } returns false
        val urgentUpdateModel = UrgentUpdateModel(
                minAppVersion = "2.0.0",
                message = "Some message"
        )
        coEvery { configRepository.refreshConfig() } returns FakeModels.configModel(
                urgentUpdate = urgentUpdateModel
        )
        mockkObject(DeviceUtils.Versions)
        every { DeviceUtils.Versions.isNewerVersion(urgentUpdateModel.minAppVersion, any()) } returns true

        setupViewModel()
        viewModel.refreshCoreData()
        coVerify { configRepository.refreshConfig() }
        coVerify { featureFlagRepository.refreshAllFeatureFlags() }
        verifyEvent(CoreEvents.DisplayUrgentUpdate(message = urgentUpdateModel.message))
        verifyEvent(CoreEvents.OnInitialRefreshComplete, 0)
        unmockkObject(DeviceUtils.Versions)
    }

    @Test
    fun `core data refresh - soft update shown`() {
        val killSwitchModel: KillSwitchModel = mockk(relaxed = true)
        every { killSwitchRepository.killSwitch().observeKillSwitch() } returns flowOf(LoadingState.Success(killSwitchModel))
        every { killSwitchModel.isKillSwitchOn() } returns false
        val softUpdateModel = SoftUpdateModel(
                minAppVersion = "3.0.0",
                message = "Some message"
        )
        coEvery { configRepository.refreshConfig() } returns FakeModels.configModel(
                softUpdate = softUpdateModel
        )
        mockkObject(DeviceUtils.Versions)
        every { DeviceUtils.Versions.isNewerVersion(softUpdateModel.minAppVersion, any()) } returns true

        setupViewModel()
        viewModel.refreshCoreData()
        coVerify { configRepository.refreshConfig() }
        coVerify { featureFlagRepository.refreshAllFeatureFlags() }
        verifyEvent(CoreEvents.DisplaySoftUpdate(message = softUpdateModel.message))
        verifyEvent(CoreEvents.OnInitialRefreshComplete, 0)
        unmockkObject(DeviceUtils.Versions)
    }

    @Test
    fun `core data refresh - config notification shown`() {
        val killSwitchModel: KillSwitchModel = mockk(relaxed = true)
        every { killSwitchRepository.killSwitch().observeKillSwitch() } returns flowOf(LoadingState.Success(killSwitchModel))
        every { killSwitchModel.isKillSwitchOn() } returns false
        val notificationModel = NotificationModel(
                messageVersion = "4",
                message = "Some message"
        )
        val lastShownNotificationVersion = "3"
        coEvery { configRepository.refreshConfig() } returns FakeModels.configModel(
                notification = notificationModel,
                lastShownNotificationVersion = lastShownNotificationVersion
        )
        mockkObject(DeviceUtils.Versions)
        every {
            DeviceUtils.Versions.isNewerVersion(notificationModel.messageVersion, lastShownNotificationVersion)
        } returns true

        setupViewModel()
        viewModel.refreshCoreData()
        coVerify { configRepository.refreshConfig() }
        coVerify { featureFlagRepository.refreshAllFeatureFlags() }
        verifyEvent(CoreEvents.DisplayMessage(message = notificationModel.message.orEmpty()))
        verifyEvent(CoreEvents.OnInitialRefreshComplete, 0)
        unmockkObject(DeviceUtils.Versions)
    }

    @Test
    fun `core data refresh - config notification already shown`() {
        val killSwitchModel: KillSwitchModel = mockk(relaxed = true)
        every { killSwitchRepository.killSwitch().observeKillSwitch() } returns flowOf(LoadingState.Success(killSwitchModel))
        every { killSwitchModel.isKillSwitchOn() } returns false
        val lastShownNotificationVersion = "5"
        val notificationModel = NotificationModel(
                messageVersion = lastShownNotificationVersion,
                message = "Some message"
        )
        coEvery { configRepository.refreshConfig() } returns FakeModels.configModel(
                notification = notificationModel,
                lastShownNotificationVersion = lastShownNotificationVersion
        )
        mockkObject(DeviceUtils.Versions)
        every {
            DeviceUtils.Versions.isNewerVersion(notificationModel.messageVersion, lastShownNotificationVersion)
        } returns false

        setupViewModel()
        viewModel.refreshCoreData()
        coVerify { configRepository.refreshConfig() }
        coVerify { featureFlagRepository.refreshAllFeatureFlags() }
        verifyEvent(CoreEvents.DisplayMessage(message = notificationModel.message.orEmpty()), 0)
        verifyEvent(CoreEvents.OnInitialRefreshComplete)
        unmockkObject(DeviceUtils.Versions)
    }

    @Test
    fun `core data refresh - timed out - kill switch off`() {
        val killSwitchModel: KillSwitchModel = mockk(relaxed = true)
        coEvery { killSwitchRepository.lastKnownKillSwitch() } returns killSwitchModel
        every { killSwitchModel.isKillSwitchOn() } returns false

        setupViewModel()
        viewModel.refreshCoreData(0)
        coVerify { killSwitchRepository.lastKnownKillSwitch() }
        coVerify { configRepository.lastKnownConfig() }
        coVerify(exactly = 0) { featureFlagRepository.refreshAllFeatureFlags() }
        verifyEvent(CoreEvents.OnInitialRefreshComplete)
    }

    @Test
    fun `core data refresh - timed out - kill switch on`() {
        val killSwitchModel: KillSwitchModel = mockk(relaxed = true)
        coEvery { killSwitchRepository.lastKnownKillSwitch() } returns killSwitchModel
        every { killSwitchModel.isKillSwitchOn() } returns true

        setupViewModel()
        viewModel.refreshCoreData(0)
        coVerify { killSwitchRepository.lastKnownKillSwitch() }
        coVerify(exactly = 0) { configRepository.lastKnownConfig() }
        coVerify(exactly = 0) { featureFlagRepository.refreshAllFeatureFlags() }
        verifyEvent(CoreEvents.NavigateToKillSwitch)
    }

    @Test
    fun `core data refresh - timed out - no Config`() {
        val killSwitchModel: KillSwitchModel = mockk(relaxed = true)
        coEvery { killSwitchRepository.lastKnownKillSwitch() } returns killSwitchModel
        every { killSwitchModel.isKillSwitchOn() } returns false
        coEvery { configRepository.lastKnownConfig() } returns null

        setupViewModel()
        viewModel.refreshCoreData(0)
        coVerify { killSwitchRepository.lastKnownKillSwitch() }
        coVerify { configRepository.lastKnownConfig() }
        coVerify(exactly = 0) { featureFlagRepository.refreshAllFeatureFlags() }
        verifyEvent(CoreEvents.OnInitialRefreshComplete)
    }

    @Test
    fun `core data refresh - no duplicate dialogs`() {
        val killSwitchModel: KillSwitchModel = mockk(relaxed = true)
        every { killSwitchRepository.killSwitch().observeKillSwitch() } returns flowOf(LoadingState.Success(killSwitchModel))
        every { killSwitchModel.isKillSwitchOn() } returns false
        val enhancedUrgentUpdateModel = EnhancedUrgentUpdateModel(
                minAppVersion = "1.0.0",
                title = "Some Title",
                message = "Some message",
                iconUrl = "https://www.marriott.com",
                learnMoreUrl = "https://www.marriott.com",
                storeUrl = "https://www.marriott.com"
        )
        coEvery { configRepository.refreshConfig() } returns FakeModels.configModel(
                enhancedUrgentUpdate = enhancedUrgentUpdateModel
        )
        mockkObject(DeviceUtils.Versions)
        every { DeviceUtils.Versions.isNewerVersion(enhancedUrgentUpdateModel.minAppVersion, any()) } returns true

        setupViewModel()
        viewModel.refreshCoreData()
        // call second time to simulate resuming app - ensure duplicate dialogs aren't shown
        viewModel.refreshCoreData()
        coVerify(exactly = 2) { configRepository.refreshConfig() }
        coVerify(exactly = 2) { featureFlagRepository.refreshAllFeatureFlags() }
        verifyEvent(
                CoreEvents.DisplayEnhancedUrgentUpdate(
                        title = enhancedUrgentUpdateModel.title,
                        message = enhancedUrgentUpdateModel.message,
                        iconUrl = enhancedUrgentUpdateModel.iconUrl,
                        learnMoreUrl = enhancedUrgentUpdateModel.learnMoreUrl,
                        storeUrl = enhancedUrgentUpdateModel.storeUrl
                ),
                1
        )
        verifyEvent(CoreEvents.OnInitialRefreshComplete, 0)
        unmockkObject(DeviceUtils.Versions)
    }

    @Test
    fun `on dismiss config soft update`() {
        setupViewModel()
        viewModel.onDismissConfigSoftUpdate()
        coVerify { configRepository.updateLastShownSoftUpdateVersion() }
        verifyEvent(CoreEvents.OnInitialRefreshComplete)
    }

    @Test
    fun `on dismiss config message`() {
        setupViewModel()
        viewModel.onDismissConfigMessage()
        coVerify { configRepository.updateLastShownNotification() }
        verifyEvent(CoreEvents.OnInitialRefreshComplete)
    }

    @Test
    fun `initialize brand info`() {
        setupViewModel()
        viewModel.initializeBrandInfo()
        verify { brandInfo.initialize() }
    }
}

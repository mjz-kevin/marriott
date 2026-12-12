package com.marriott.mrt.v10.features.common.config

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.v10.core.persistence.models.kill_switch.KillSwitchModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.kill_switch.KillSwitchRepository
import com.marriott.mrt.v10.core.repositories.kill_switch.observeKillSwitch
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.KeyFlagUtils
import com.marriott.mrt.v10.features.common.kill_switch.KillSwitchEvents
import com.marriott.mrt.v10.features.common.kill_switch.KillSwitchState
import com.marriott.mrt.v10.features.common.kill_switch.KillSwitchViewModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class KillSwitchViewModelTest : MarriottBaseViewModelTest<KillSwitchState, KillSwitchEvents, KillSwitchViewModel>() {

    private val killSwitchRepository: KillSwitchRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val keyUtils: KeyFlagUtils = mockk(relaxed = true)

    private val mrtModelState: MRTModelState<KillSwitchModel> = mockk(relaxed = true)
    private val killSwitchModel: KillSwitchModel = mockk(relaxed = true)

    override fun viewModelProvider(): KillSwitchViewModel = KillSwitchViewModel(
            killSwitchRepository = killSwitchRepository,
            configRepository = configRepository,
            mrtContentResolver = mrtContentResolver,
            keyFlagUtils = keyUtils
    )

    override fun setupViewModel() {
        every { killSwitchRepository.killSwitch() } returns mrtModelState
        super.setupViewModel()
    }

    @Test
    fun `verify init state when kill-switch is on`() {
        val apologyMsg = "Maintenance Message Apology"
        every { killSwitchModel.isKillSwitchOn() } returns true
        every { mrtModelState.observeKillSwitch() } returns flowOf(LoadingState.Success(killSwitchModel))
        every { mrtContentResolver.getString(R.string.MAINTENANCE_MESSAGE_APOLOGY) } returns apologyMsg
        setupViewModel()
        verifyState(
                KillSwitchState(
                        message = apologyMsg,
                        isLoading = false
                )
        )
    }

    @Test
    fun `verify init state when kill-switch is off`() {
        every { killSwitchModel.isKillSwitchOn() } returns false
        every { mrtModelState.observeKillSwitch() } returns flowOf(LoadingState.Success(killSwitchModel))
        setupViewModel()
        verifyEvent(KillSwitchEvents.NavigateToApp)
    }

    @Test
    fun `verify init when state is loading`() {
        every { mrtModelState.observeKillSwitch() } returns flowOf(LoadingState.Loading(killSwitchModel))
        setupViewModel()
        verifyState(KillSwitchState(message = "", isLoading = true))
    }

    @Test
    fun `verify init when state is error`() {
        every { mrtModelState.observeKillSwitch() } returns flowOf(LoadingState.Error(killSwitchModel))
        setupViewModel()
        verifyState(KillSwitchState(message = "", isLoading = false))
    }

    @Test
    fun `test book on Web`() {
        setupViewModel()
        val configModel = FakeModels.configModel()
        every { configRepository.config() } returns flowOf(configModel)
        viewModel.bookOnWeb()
        verifyEvent(KillSwitchEvents.NavigateToBookOnWeb(configModel.baseUrl))

    }

    @Test
    fun `test refresh kill switch status if cache is not expired`() {
        setupViewModel()
        viewModel.refreshKillSwitchStatus()
        verify(inverse = true) {
            mrtModelState.forceUpdate()
        }

    }

    @Test
    fun `test refresh kill switch status if cache is  expired`() {
        mockkObject(DeviceUtils.Application)
        every { DeviceUtils.Application.currentSystemTimeInMillis() } returns 21000
        setupViewModel()
        every { DeviceUtils.Application.currentSystemTimeInMillis() } returns 41000
        viewModel.refreshKillSwitchStatus()
        verify {
            mrtModelState.forceUpdate()
        }
        unmockkObject(DeviceUtils.Application)
    }
}

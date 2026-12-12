package com.marriott.mrt.v10.features.loyalty.account_hub

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsHubAnalytics
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsInfoDialogEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsInfoDialogState
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsInfoDialogViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import org.junit.Test
import java.util.Date

class RewardsInfoDialogViewModelTest :
    MarriottBaseViewModelTest<RewardsInfoDialogState, RewardsInfoDialogEvent, RewardsInfoDialogViewModel>() {
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val rewardsAnalytics: RewardsHubAnalytics = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    override fun viewModelProvider(): RewardsInfoDialogViewModel = RewardsInfoDialogViewModel(
        featureFlagRepository = featureFlagRepository,
        bookingRepository = bookingRepository,
        rewardsAnalytics = rewardsAnalytics,
        configRepository = configRepository,
        contentResolver = mrtContentResolver
    )

    @Test
    fun `Initial state check`() {
        //given
        setupViewModel()
        //when
        val viewState = viewModel.buildInitialState()
        //then
        viewState isEqualTo RewardsInfoDialogState()
    }

    @Test
    fun `Given Rewards Info Dialog is loaded when user click on back button then dialog should dismiss`() {
        //given
        setupViewModel()
        //when
        viewModel.onBackPressed()
        //then
        verifyEvent(RewardsInfoDialogEvent.DismissDialog)
    }

    @Test
    fun `Given Rewards Info Dialog is loaded when search location redesign ff is on and user click on redeem now button then Booking screen should be shown with true`() {
        //given
        setupFeatureFlagMocks(searchLocationRedesign = true)
        setupViewModel()

        //when
        viewModel.onBookFreeNightsPressed()
        //then
        verifyEvent(RewardsInfoDialogEvent.NavigateToBooking(true))
    }

    @Test
    fun `Given Rewards Info Dialog is loaded when search location redesign ff is off and user click on redeem now button then Booking screen should be shown with false`() {
        //given
        setupFeatureFlagMocks(searchLocationRedesign = false)
        setupViewModel()

        //when
        viewModel.onBookFreeNightsPressed()
        //then
        verifyEvent(RewardsInfoDialogEvent.NavigateToBooking(false))
    }

    @Test
    fun `given feature flag MRT_LOYALTY_ENABLE_NUA_FIVE_DAY_WINDOW is true when buildDialogItem is called then noteText is set to REWARDS_NUA_NOTE_FIVE_DAYS`() {
        //given
        setupNUAFiveDaysFeatureFlagMock(true)
        setupViewModel()

        //when
        viewModel.buildDialogItem(
                rewardName = "NUA",
                rewardLevelCode = "",
                rewardsTypeIcon = R.drawable.ic_suite_night_awards_10,
                expireDate = Date().toString()
        )

        //then
        currentState.noteText isEqualTo "NUA five days note"
    }

    @Test
    fun `given feature flag MRT_LOYALTY_ENABLE_NUA_FIVE_DAY_WINDOW is false when buildDialogItem is called then noteText is set to REWARDS_NUA_NOTE`() {
        //given
        setupNUAFiveDaysFeatureFlagMock(false)
        setupViewModel()

        //when
        viewModel.buildDialogItem(
                rewardName = "NUA",
                rewardLevelCode = "",
                rewardsTypeIcon = R.drawable.ic_suite_night_awards_10,
                expireDate = Date().toString()
        )

        //then
        currentState.noteText isEqualTo "NUA note"
    }

    private fun setupFeatureFlagMocks(
            searchLocationRedesign: Boolean = FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN.defaultValueAsBoolean
    ) {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN
            )
        } returns searchLocationRedesign
    }

    private fun setupNUAFiveDaysFeatureFlagMock(
            enableNUAFiveDayWindow: Boolean = FeatureFlagEntry.MRT_LOYALTY_ENABLE_NUA_FIVE_DAY_WINDOW.defaultValueAsBoolean
    ) {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_LOYALTY_ENABLE_NUA_FIVE_DAY_WINDOW
            )
        } returns enableNUAFiveDayWindow
        every {
            mrtContentResolver.getString(
                if (enableNUAFiveDayWindow) R.string.REWARDS_NUA_NOTE_FIVE_DAYS else R.string.REWARDS_NUA_NOTE
            )
        } returns if (enableNUAFiveDayWindow) "NUA five days note" else "NUA note"
    }
}

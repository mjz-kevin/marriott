package com.marriott.mrt.v10.features.loyalty.sub_features.account_hub.welcome_to_the_program.view_model

import com.marriott.components.media.MRTMediaPlayer
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.features.loyalty.account_hub.welcome_to_the_program.viewModel.WelcomeToTheProgramEvents
import com.marriott.mrt.v10.features.loyalty.account_hub.welcome_to_the_program.viewModel.WelcomeToTheProgramState
import com.marriott.mrt.v10.features.loyalty.account_hub.welcome_to_the_program.viewModel.WelcomeToTheProgramViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.common.MemberPointUtils
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test

class WelcomeToTheProgramViewModelTest :
    MarriottBaseViewModelTest<WelcomeToTheProgramState, WelcomeToTheProgramEvents, WelcomeToTheProgramViewModel>() {

    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val memberPointUtils: MemberPointUtils = mockk(relaxed = true)

    override fun viewModelProvider() = WelcomeToTheProgramViewModel(
            mrtContentResolver = contentResolver,
            memberPointUtils = memberPointUtils
    )

    @Test
    fun `given viewmodel is initialized when initial state is setup then verify initial state`() {
        // given
        setupViewModel()
        // when
        val viewState = viewModel.buildInitialState()
        // then
        viewState.buttonText isEqualTo contentResolver.getString(R.string.DONE_BUTTON_TITLE)
        viewState.videoUrl isEqualTo ""
        viewState.videoId isEqualTo ""
        viewState.shouldAutoplay.isFalse()
    }

    @Test
    fun `given viewModel is initialized when setVideo called then verify state build correctly`() {
        // given
        setupViewModel()
        // when
        viewModel.setVideo("Welcome Video", "videoUrl", "123123", true)
        // then
        currentState.buttonText isEqualTo contentResolver.getString(R.string.DONE_BUTTON_TITLE)
        currentState.videoTitle isEqualTo "Welcome Video"
        currentState.videoUrl isEqualTo "videoUrl"
        currentState.videoId isEqualTo "123123"
        currentState.shouldAutoplay.isTrue()
    }

    @Test
    fun `given viewModel is initialized when navigateBack called then verify NavigateBack event`() {
        // given
        setupViewModel()
        // when
        viewModel.navigateBack()
        // then
        verifyEvent(WelcomeToTheProgramEvents.NavigateBack)
    }

    @Test
    fun `given viewModel initialized when Play state media player callback then verify saveCompletedLastWelcomeToProgram is called`() {
        // given
        setupViewModel()
        // when
        viewModel.onMediaCallback(MRTMediaPlayer.PlaybackState.Playing)
        // then
        verify {
            memberPointUtils.saveCompletedLastWelcomeToProgram()
        }
    }

    @Test
    fun `given viewModel initialized when Play error state media player callback then verify saveCompletedLastWelcomeToProgram is not called`() {
        // given
        setupViewModel()
        // when
        viewModel.onMediaCallback(MRTMediaPlayer.PlaybackState.Playback_Error)
        // then
        verify(exactly = 0) {
            memberPointUtils.saveCompletedLastWelcomeToProgram()
        }
    }

    @Test
    fun `given viewModel initialized when Play ready state media player callback then verify saveCompletedLastWelcomeToProgram is not called`() {
        // given
        setupViewModel()
        // when
        viewModel.onMediaCallback(MRTMediaPlayer.PlaybackState.Ready_To_Play)
        // then
        verify(exactly = 0) {
            memberPointUtils.saveCompletedLastWelcomeToProgram()
        }
    }
}

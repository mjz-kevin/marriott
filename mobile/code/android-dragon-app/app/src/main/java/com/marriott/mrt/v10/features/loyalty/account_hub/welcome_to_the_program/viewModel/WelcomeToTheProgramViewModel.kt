package com.marriott.mrt.v10.features.loyalty.account_hub.welcome_to_the_program.viewModel

import com.marriott.components.media.MRTMediaPlayer
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.common.MemberPointUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class WelcomeToTheProgramViewModel @Inject constructor(
        private val mrtContentResolver: MRTContentResolver,
        private val memberPointUtils: MemberPointUtils,
) : MarriottBaseViewModel<WelcomeToTheProgramState, WelcomeToTheProgramEvents>() {

    override fun buildInitialState() = WelcomeToTheProgramState(
            buttonText = mrtContentResolver.getString(R.string.DONE_BUTTON_TITLE),
            videoUrl = "",
            videoId = "",
            shouldAutoplay = false
    )

    fun setVideo(videoTitle: String, videoUrl: String, videoId: String, shouldAutoplay: Boolean) {
        updateState {
            copy(
                    videoTitle = videoTitle,
                    videoUrl = videoUrl,
                    videoId = videoId,
                    shouldAutoplay = shouldAutoplay
            )
        }
    }

    val onMediaCallback: (MRTMediaPlayer.PlaybackState) -> Unit = { mediaPlayerState ->
        if (mediaPlayerState == MRTMediaPlayer.PlaybackState.Playing) {
            memberPointUtils.saveCompletedLastWelcomeToProgram()
        }
    }

    fun navigateBack() {
        sendEvent(WelcomeToTheProgramEvents.NavigateBack)
    }
}

package com.marriott.mrt.v10.features.loyalty.account_hub.welcome_to_the_program.view

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.components.media.MRTMediaPlayer
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.welcome_to_the_program.viewModel.WelcomeToTheProgramEvents
import com.marriott.mrt.v10.features.loyalty.account_hub.welcome_to_the_program.viewModel.WelcomeToTheProgramViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WelcomeToTheProgramFragment : MarriottBaseComposeFragment<WelcomeToTheProgramViewModel>() {

    private val args: WelcomeToTheProgramFragmentArgs by navArgs()

    /**
     * Media State Saver is an object used to hold onto state of the video player
     * This is helpful so that as the video is paused, stopped, etc it will restart in the same spot.
     */
    private val mediaStateSaver = MRTMediaPlayer.MediaStateSaver()

    @Composable
    override fun Content() {
        WelcomeToTheProgramView(viewModel = viewModel, mediaStateSaver)
    }
    
    override val rvRestorationId: Int = R.layout.loyalty_fragment_my_account_welcome_to_the_program

    override val viewModel: WelcomeToTheProgramViewModel by viewModels()

    override fun getSignInDestinationId() = R.id.myAccountSignedOutFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.setVideo(
                videoTitle = args.videoTitle,
                videoUrl = args.videoUrl,
                videoId = args.videoId,
                shouldAutoplay = args.shouldAutoplay
        )
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                WelcomeToTheProgramEvents.NavigateBack -> {
                    navigateBack()
                }
            }
        }
    }
}

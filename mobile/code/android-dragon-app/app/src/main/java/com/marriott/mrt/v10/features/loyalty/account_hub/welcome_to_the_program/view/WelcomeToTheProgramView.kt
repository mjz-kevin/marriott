package com.marriott.mrt.v10.features.loyalty.account_hub.welcome_to_the_program.view


import android.annotation.SuppressLint
import androidx.annotation.OptIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import com.marriott.components.media.MRTMediaPlayer
import com.marriott.components.media.setAutoplay
import com.marriott.components.media.setMediaUrlType
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SecondaryButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.account_hub.welcome_to_the_program.viewModel.WelcomeToTheProgramState
import com.marriott.mrt.v10.features.loyalty.account_hub.welcome_to_the_program.viewModel.WelcomeToTheProgramViewModel

@Composable
fun WelcomeToTheProgramView(viewModel: WelcomeToTheProgramViewModel, stateSaver: MRTMediaPlayer.MediaStateSaver? = null) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    WelcomeToTheProgramViewContent(
            state = state, stateSaver, viewModel.onMediaCallback, viewModel::navigateBack
    )

}

@SuppressLint("PrivateResource", "ResourceType")
@OptIn(UnstableApi::class)
@Composable
fun WelcomeToTheProgramViewContent(
        state: WelcomeToTheProgramState,
        stateSaver: MRTMediaPlayer.MediaStateSaver? = null,
        onMediaCallback: (MRTMediaPlayer.PlaybackState) -> Unit,
        onClick: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        AndroidView(
                factory = { context ->
                    val playerView = MRTMediaPlayer(context)
                    val styleableTypedAttrArray = context.theme.obtainStyledAttributes(R.style.EducationalPlayer, R.styleable.MRTMediaPlayer)
                    val otherAttributes = context.theme.obtainStyledAttributes(
                            R.style.EducationalPlayer,
                            intArrayOf(
                                    R.attr.auto_show,
                                    R.attr.show_buffering,
                                    R.attr.show_fastforward_button,
                                    R.attr.show_next_button,
                                    R.attr.show_previous_button,
                                    R.attr.show_rewind_button,
                                    R.attr.show_subtitle_button
                            )
                    )
                    playerView.apply {
                        showMute = styleableTypedAttrArray.getBoolean(R.styleable.MRTMediaPlayer_show_mute_button, true)
                        loopVideo = styleableTypedAttrArray.getBoolean(R.styleable.MRTMediaPlayer_loop_video, false)
                        controllerAutoShow = otherAttributes.getBoolean(0, false)
                        setShowBuffering(otherAttributes.getInteger(1, PlayerView.SHOW_BUFFERING_WHEN_PLAYING))
                        setShowFastForwardButton(otherAttributes.getBoolean(2, false))
                        setShowNextButton(otherAttributes.getBoolean(3, false))
                        setShowPreviousButton(otherAttributes.getBoolean(4, false))
                        setShowRewindButton(otherAttributes.getBoolean(5, false))
                        setShowSubtitleButton(otherAttributes.getBoolean(6, true))
                    }
                    styleableTypedAttrArray.recycle()
                    otherAttributes.recycle()
                    
                    playerView.setMediaUrlType(
                            mediaUri = state.videoUrl, mediaType = state.videoId,
                            cacheKey = state.videoId
                    )
                    playerView.setAutoplay(state.shouldAutoplay)
                    playerView.mediaPlayerCallback = onMediaCallback
                    stateSaver?.let { playerView.setStateSaver(stateSaver) }
                    playerView
                },
                modifier = Modifier.aspectRatio(101 / 180f).align(Alignment.Center)
        )
        SecondaryButton(
                type = SecondaryButton.Type.SMALL, label = state.buttonText,
                modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(
                                top = generalDimens.space_xxlarge, end = generalDimens.space_xlarge
                        )
        ) {
            onClick()
        }
    }

}

@MrtPreview
@Composable
fun WelcomeToTheProgramViewPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxSize()) {
            WelcomeToTheProgramViewContent(
                    state = WelcomeToTheProgramState(
                            "Welcome Video", "Done", "test", "videoId", true
                    ), null, {}, {})
        }
    }
}
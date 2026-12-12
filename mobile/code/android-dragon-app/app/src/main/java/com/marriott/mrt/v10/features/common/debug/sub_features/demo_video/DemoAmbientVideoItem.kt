package com.marriott.mrt.v10.features.common.debug.sub_features.demo_video

import androidx.databinding.ViewDataBinding
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.media.MRTMediaPlayer
import com.marriott.mrt.R
import com.marriott.mrt.databinding.ListItemDemoAmbientVideoTile10Binding
import com.marriott.mrt.v10.core.repositories.bright_cove.BCRepository
import com.marriott.mrt.v10.core.repositories.bright_cove.observeVideoModel
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Demo Generic Item that portrays Educational Video loading a video via the Video ID.
 * While the video is loading a default image will be shown and will be removed
 * once the video is ready to play (first frame loads).
 *
 * This demo also includes custom play/pause and mute/unmute buttons. The assumption, based on
 * business rules, is all ambient videos will have ADA compliant sound and no CC will be required.
 *
 * Video will auto play assuming the user's accessibility preferences allow for it.
 * When it does play, audio will default to muted.
 */
data class DemoAmbientVideoItem(
        val videoId: String,
        val defaultImageURL: String = "https://www.marriott.com/content/dam/marriott-renditions/dm-static-renditions/continents/us-canada/en_us/bonvoy-organic/photo/2022-photoshoot/unlimited/assets/pdt-mountain-and-lake-view-657434200115027-wide-hor.jpg?fit=around%7C1500%3A1000",
        private val bcRepoProvider: () -> BCRepository
) : GenericItem() {

    private val _pausePlayButton = MutableLiveData(R.drawable.ic_play)
    val pausePlayButton: LiveData<Int> = _pausePlayButton

    private val _muteButton = MutableLiveData(R.drawable.ic_mute)
    val muteButton: LiveData<Int> = _muteButton

    private val _videoUrl = MutableLiveData<String?>()
    val videoUrl: LiveData<String?> = _videoUrl

    private val _videoType = MutableLiveData<String?>()
    val videoType: LiveData<String?> = _videoType

    private val _defaultImageVisibility = MutableLiveData(true)
    val defaultImageVisibility: LiveData<Boolean> = _defaultImageVisibility

    val onMediaCallback: (MRTMediaPlayer.PlaybackState) -> Unit = {
        when (it) {
            MRTMediaPlayer.PlaybackState.Initial_Load -> _defaultImageVisibility.value = true
            MRTMediaPlayer.PlaybackState.Ready_To_Play -> {
                _defaultImageVisibility.value = false
                _pausePlayButton.value = R.drawable.ic_pause
            }

            MRTMediaPlayer.PlaybackState.Playing -> {
                _defaultImageVisibility.value = false
                _pausePlayButton.value = R.drawable.ic_play
            }

            MRTMediaPlayer.PlaybackState.Playback_Error -> {
                //playback error, show default image.
                _defaultImageVisibility.value = true
            }
        }
    }

    val onAudioCallback: (MRTMediaPlayer.AudioState) -> Unit = {
        when (it) {
            MRTMediaPlayer.AudioState.NO_AUDIO -> _muteButton.value = null
            MRTMediaPlayer.AudioState.AUDIO_PLAYING -> _muteButton.value = R.drawable.ic_volume
            MRTMediaPlayer.AudioState.AUDIO_MUTED -> _muteButton.value = R.drawable.ic_mute
        }
    }

    /**
     * Media State Saver is an object used to hold onto state of the video player
     * This is helpful so that as the video is paused, stopped, etc it will restart in the same spot.
     */
    private val mediaStateSaver = MRTMediaPlayer.MediaStateSaver()
    override fun getLayoutId() = R.layout.list_item_demo_ambient_video_tile_10

    override fun onItemCreated() {
        super.onItemCreated()
        lifecycleScope.launch {
            val video = bcRepoProvider().getVideoContent(videoId)
                    .observeVideoModel()
                    .filterTerminalValues()
                    .first().value()?.getPreferredVideo()
            video?.let {
                _videoUrl.value = it.first
                _videoType.value = it.second
            }
        }
    }

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)
        (binding as? ListItemDemoAmbientVideoTile10Binding)?.apply {
            this.homeHeroVideoView.setStateSaver(mediaStateSaver)
            this.muteButton.setOnClickListener {
                this.homeHeroVideoView.toggleAudio()
            }

            this.pausePlayButton.setOnClickListener {
                this.homeHeroVideoView.togglePlayPause()
            }
        }
    }
}

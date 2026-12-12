package com.marriott.mrt.v10.features.common.debug.sub_features.demo_video

import androidx.databinding.ViewDataBinding
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.media.MRTMediaPlayer
import com.marriott.mrt.R
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.databinding.ListItemDemoEducationalVideoTile10Binding
import com.marriott.mrt.v10.core.repositories.bright_cove.BCRepository
import com.marriott.mrt.v10.core.repositories.bright_cove.observeVideoModel
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 *
 * Demo Generic Item that portrays Ambient Video loading a video via the Video ID.
 * While the video is loading a skeleton loader is displayed until after a valid URL
 * is retrieved AND the video's first frame loads.
 *
 * Video will not auto play. After it loads, it will pause on the first frame.
 * When it does play, audio will default to on. UI will update as user pauses/plays video.
 */
data class DemoEducationalVideoItem(
        val videoId: String,
        private val bcRepoProvider: () -> BCRepository
) : GenericItem() {

    private val _videoUrl = MutableLiveData<String?>()
    val videoUrl: LiveData<String?> = _videoUrl

    private val _videoType = MutableLiveData<String?>()
    val videoType: LiveData<String?> = _videoType

    private val _skeletonVisibility = MutableLiveData(true)
    val skeletonVisibility: LiveData<Boolean> = _skeletonVisibility

    val onMediaCallback: (MRTMediaPlayer.PlaybackState) -> Unit = {
        when (it) {
            MRTMediaPlayer.PlaybackState.Initial_Load -> _skeletonVisibility.value = true
            MRTMediaPlayer.PlaybackState.Ready_To_Play,
            MRTMediaPlayer.PlaybackState.Playing -> _skeletonVisibility.value = false

            MRTMediaPlayer.PlaybackState.Playback_Error -> {
                TLogger.d("Error", "Something went wrong loading video")
            }
        }
    }

    /**
     * Media State Saver is an object used to hold onto state of the video player
     * This is helpful so that as the video is paused, stopped, etc it will restart in the same spot.
     */
    private val mediaStateSaver = MRTMediaPlayer.MediaStateSaver()
    override fun getLayoutId() = R.layout.list_item_demo_educational_video_tile_10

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
        (binding as? ListItemDemoEducationalVideoTile10Binding)
                ?.homeHeroVideoView?.setStateSaver(mediaStateSaver)
    }
}

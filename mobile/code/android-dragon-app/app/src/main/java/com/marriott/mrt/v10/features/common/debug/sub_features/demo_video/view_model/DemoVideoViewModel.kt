package com.marriott.mrt.v10.features.common.debug.sub_features.demo_video.view_model

import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.bright_cove.BCRepository
import com.marriott.mrt.v10.features.common.debug.sub_features.demo_video.DemoAmbientVideoItem
import com.marriott.mrt.v10.features.common.debug.sub_features.demo_video.DemoEducationalVideoItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Documentation on Android's Video Player for Bonvoy can be found here: https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/450300036/Android+Video+Player
 */
@HiltViewModel
class DemoVideoViewModel @Inject constructor(
        private val bcRepository: BCRepository
) : MarriottBaseViewModel<DemoVideoState, DemoVideoEvents>() {
    override fun buildInitialState() = DemoVideoState()

    val onVideoIdChanged = fun(id: String?) {
        updateState {
            copy(videoId = id.orEmpty())
        }
    }

    /**
     * Called by View when the educational selection is made.
     */
    fun onEducationalSelected() {
        updateState { copy(isEducational = true) }
    }

    /**
     * Called by View when the ambient selection is made.
     */
    fun onAmbientSelected() {
        updateState { copy(isEducational = false) }
    }

    /**
     * Called by fragment when user wants to apply a video id to display
     */
    fun showVideo() {
        val video = if (currentState.isEducational) {
            DemoEducationalVideoItem(videoId = currentState.videoId) { bcRepository }
        } else {
            DemoAmbientVideoItem(videoId = currentState.videoId) { bcRepository }
        }

        updateState {
            copy(videoContent = listOf(video))
        }
    }

    fun navigateBack() {
        sendEvent(DemoVideoEvents.NavigateBack)
    }
}

package com.marriott.mrt.v10.features.common.config

import com.marriott.mrt.core.vm.MarriottBaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class EnhancedUrgentUpdateViewModel @Inject constructor() : MarriottBaseViewModel<EnhancedUrgentUpdateState, EnhancedUrgentUpdateEvents>() {

    override fun buildInitialState() = EnhancedUrgentUpdateState()

    fun setDialogValues(
            title: String?,
            message: String?,
            iconImageUrl: String?,
            learnMoreUrl: String?,
            downloadUrl: String?
    ) {
        updateState {
            copy(
                    title = title,
                    message = message,
                    iconImageUrl = iconImageUrl,
                    learnMoreUrl = learnMoreUrl,
                    downloadUrl = downloadUrl
            )
        }
    }

    fun onLearnMoreClicked() {
        currentState.learnMoreUrl?.let { learnMoreUrl ->
            sendEvent(EnhancedUrgentUpdateEvents.NavigateToLearnMore(learnMoreUrl))
        }
    }

    fun onDownloadNowClicked() {
        currentState.downloadUrl?.let { downloadUrl ->
            sendEvent(EnhancedUrgentUpdateEvents.NavigateToDownloadNow(downloadUrl))
        }
    }
}

package com.marriott.mrt.v10.features.common.config

import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import org.junit.Test
import org.mockito.ArgumentMatchers.anyString

class EnhancedUrgentUpdateViewModelTest : MarriottBaseViewModelTest<EnhancedUrgentUpdateState, EnhancedUrgentUpdateEvents, EnhancedUrgentUpdateViewModel>() {
    override fun viewModelProvider() = EnhancedUrgentUpdateViewModel()

    @Test
    fun `verify initial state`() {
        setupViewModel()
        viewModel.buildInitialState() isEqualTo EnhancedUrgentUpdateState()
    }

    @Test
    fun `verify state after dialog values set`() {
        setupViewModel()
        viewModel.setDialogValues(
                title = "title",
                message = "message",
                iconImageUrl = "icon image url",
                learnMoreUrl = "learn more url",
                downloadUrl = "download url"
        )

        verifyState(
                EnhancedUrgentUpdateState(
                        title = "title",
                        message = "message",
                        iconImageUrl = "icon image url",
                        learnMoreUrl = "learn more url",
                        downloadUrl = "download url"
                )
        )
    }

    @Test
    fun `verify learn more without url present`() {
        setupViewModel()
        viewModel.onLearnMoreClicked()
        verifyEvent(EnhancedUrgentUpdateEvents.NavigateToLearnMore(anyString()), 0)
    }

    @Test
    fun `verify learn more with url present`() {
        setupViewModel()
        viewModel.setDialogValues(
                title = "title",
                message = "message",
                iconImageUrl = "icon image url",
                learnMoreUrl = "learn more url",
                downloadUrl = "download url"
        )
        viewModel.onLearnMoreClicked()
        verifyEvent(EnhancedUrgentUpdateEvents.NavigateToLearnMore("learn more url"), 1)
    }

    @Test
    fun `verify download without url present`() {
        setupViewModel()
        viewModel.onDownloadNowClicked()
        verifyEvent(EnhancedUrgentUpdateEvents.NavigateToDownloadNow(anyString()), 0)
    }

    @Test
    fun `verify download with url present`() {
        setupViewModel()
        viewModel.setDialogValues(
                title = "title",
                message = "message",
                iconImageUrl = "icon image url",
                learnMoreUrl = "learn more url",
                downloadUrl = "download url"
        )

        viewModel.onDownloadNowClicked()

        verifyEvent(EnhancedUrgentUpdateEvents.NavigateToDownloadNow("download url"), 1)
    }
}

package com.marriott.mrt.v10.features.common.on_launch_consent.viewmodel

import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.repositories.startup_consent.StartUpConsentModel
import com.marriott.mrt.v10.core.repositories.startup_consent.StartUpConsentRepository
import com.marriott.mrt.v10.features.common.splash_screen.consent.StartUpConsentEvents
import com.marriott.mrt.v10.features.common.splash_screen.consent.StartUpConsentState
import com.marriott.mrt.v10.features.common.splash_screen.consent.StartUpConsentTileItem
import com.marriott.mrt.v10.features.common.splash_screen.consent.StartUpConsentViewModel
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Test

class StartUpConsentViewModelTest :
        MarriottBaseViewModelTest<StartUpConsentState, StartUpConsentEvents, StartUpConsentViewModel>() {

    private val startUpConsentRepository: StartUpConsentRepository = mockk(relaxed = true)

    private val headerString = "someHeaderString"
    private val startUpConsentModels = listOf(
            StartUpConsentModel(
                    bulletPoint = "someBulletPoint1",
                    content = "someContent1"
            ),
            StartUpConsentModel(
                    bulletPoint = "someBulletPoint2",
                    content = "someContent2"
            )
    )
    private val startUpConsentTileItemList = mutableListOf<StartUpConsentTileItem>().apply {
        startUpConsentModels.forEach {
            add(
                    StartUpConsentTileItem(
                            bulletPoint = it.bulletPoint,
                            content = it.content
                    )
            )
        }
    }

    override fun viewModelProvider(): StartUpConsentViewModel = StartUpConsentViewModel(
            startUpConsentRepository
    )

    override fun setup() {
        super.setup()
        coEvery { startUpConsentRepository.getStartUpConsentData() } returns Pair(headerString, startUpConsentModels)
    }

    @Test
    fun `initial state check`() {
        setupViewModel()
        viewModel.buildInitialState() isEqualTo StartUpConsentState()
    }

    @Test
    fun `process consent response uses CN consent text`() {
        setupViewModel()
        verifyState(
                StartUpConsentState(
                        startUpConsentTileItems = startUpConsentTileItemList,
                        headerString = headerString,
                        agreeButtonText = "我同意",
                        rejectButtonText = "我不同意"
                )
        )
    }

    @Test
    fun `on agree button clicked`() {
        setupViewModel()
        viewModel.onAgreeButtonClicked()
        verifyEvent(StartUpConsentEvents.AgreeButtonClicked)
    }

    @Test
    fun `on reject button clicked`() {
        setupViewModel()
        viewModel.onRejectButtonClicked()
        verifyEvent(StartUpConsentEvents.RejectButtonClicked)
    }
}

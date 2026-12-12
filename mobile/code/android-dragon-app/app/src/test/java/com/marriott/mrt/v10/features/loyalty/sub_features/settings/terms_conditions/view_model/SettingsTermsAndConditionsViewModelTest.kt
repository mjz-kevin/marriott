package com.marriott.mrt.v10.features.loyalty.sub_features.settings.terms_conditions.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class SettingsTermsAndConditionsViewModelTest :
    MarriottBaseViewModelTest<SettingsTermsAndConditionsViewState, SettingsTermsAndConditionsEvents, SettingsTermsAndConditionsViewModel>() {
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)

    override fun viewModelProvider() = SettingsTermsAndConditionsViewModel(
            configRepository = configRepository,
            mrtContentResolver = mrtContentResolver
    )

    @Test
    fun `given viewModel is initialized when building initial state then initial state build correctly`() {
        //given
        setupViewModel()
        //when
        val settingsTermsAndConditionsViewState = viewModel.buildInitialState()
        //then
        settingsTermsAndConditionsViewState.isLoading isEqualTo false
        settingsTermsAndConditionsViewState.bulletList.isEmpty() isEqualTo true
    }

    @Test
    fun `given bullet list having value when viewModel is initialized then state build correctly`() {
        //given
        every {
            mrtContentResolver.getStringArray(
                    R.array.ABOUT_TERMS_TEXT_BULLET_ARRAY
            )
        } returns arrayOf("1", "2", "3")
        //when
        setupViewModel()
        //then
        currentState.isLoading isEqualTo false
        currentState.bulletList.isEmpty() isEqualTo false
        currentState.bulletList[0].bulletText isEqualTo "1"
    }

    @Test
    fun `given viewModel is initialized when back button clicked then event shall be NavigateBack`() {
        //given
        setupViewModel()
        //when
        viewModel.onBackClicked()
        //then
        verifyEvent(SettingsTermsAndConditionsEvents.NavigateBack)
    }

    @Test
    fun `given viewModel is initialized when got it thanks button clicked then event shall be NavigateBack`() {
        //given
        setupViewModel()
        //when
        viewModel.onGotItThanksClicked()
        //then
        verifyEvent(SettingsTermsAndConditionsEvents.NavigateBack)
    }

    @Test
    fun `given viewModel is initialized when all terms conditions clicked then event shall be NavigateToTermsAndConditions`() {
        //given
        every {
            configRepository.config()
        } returns flowOf(
                defaultData<ConfigModel>().copy(
                        mobileNativeAppLinks = mapOf(
                                Pair(
                                        ConfigModelKeys.KEY_TERMS_CONDITIONS_PAGE_TERMS_URL,
                                        "key terms conditions url"
                                )
                        )
                )
        )
        setupViewModel()
        //when
        viewModel.onClickAllBonvoyTermsAndConditions()
        //then
        verifyEvent(
                SettingsTermsAndConditionsEvents.NavigateToTermsAndConditions(
                        "key terms conditions url"
                )
        )
    }

    @Test
    fun `given viewModel is initialized when other terms conditions clicked then event shall be NavigateToTermsAndConditions`() {
        //given
        every {
            configRepository.config()
        } returns flowOf(
                defaultData<ConfigModel>().copy(
                        mobileNativeAppLinks = mapOf(
                                Pair(
                                        ConfigModelKeys.KEY_TERMS_CONDITIONS_PAGE_TERMS_OF_USE_URL,
                                        "other terms conditions url"
                                )
                        )
                )
        )
        setupViewModel()
        //when
        viewModel.onClickTermsAndConditions()
        //then
        verifyEvent(
                SettingsTermsAndConditionsEvents.NavigateToTermsAndConditions(
                        "other terms conditions url"
                )
        )
    }
}

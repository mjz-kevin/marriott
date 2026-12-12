package com.marriott.mrt.v10.features.loyalty.sub_features.logged_out_change_password

import android.widget.CompoundButton
import com.google.gson.GsonBuilder
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.network.services.config.response.ContentResponse
import com.marriott.mrt.core.network.services.contents.common.models.Rules
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.BiometricUtil
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.change_password.view_model.LoggedOutChangePasswordEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.change_password.view_model.LoggedOutChangePasswordState
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.change_password.view_model.LoggedOutChangePasswordViewModel
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesListWrapper
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesTileListItem
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class LoggedOutChangePasswordViewModelTest :
    MarriottBaseViewModelTest<LoggedOutChangePasswordState, LoggedOutChangePasswordEvent, LoggedOutChangePasswordViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val biometricUtil: BiometricUtil = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)

    override fun viewModelProvider(): LoggedOutChangePasswordViewModel =
            LoggedOutChangePasswordViewModel(
                    configRepository = configRepository,
                    userRepository = userRepository,
                    contentResolver = contentResolver,
                    biometricUtil = biometricUtil,
                    authManager = authManager
            )

    @Test
    fun `given view model initialized when build Initial State then check state object's default state`() {
        //given
        setupViewModel()
        //when
        val initialState = viewModel.buildInitialState()
        //then
        initialState.showPasswordRules isEqualTo false
        initialState.passwordRulesWrapper.passwordRulesList isEqualTo emptyList<PasswordRulesTileListItem>()
        initialState.passwordRulesWrapper isInstanceOf PasswordRulesListWrapper::class.java
        initialState.isValidPassword isEqualTo true
        initialState.password isEqualTo ""
        initialState.confirmPassword isEqualTo ""
        initialState.confirmPasswordErrorMsg isEqualTo R.string.text_empty_string
        initialState.isSubmitReady isEqualTo false
        initialState.isSubmitButtonLoading isEqualTo false
        initialState.apiError isEqualTo ""
        initialState.isBiometricEnabled isEqualTo false

    }

    @Test
    fun `given biometric enabled when viewmodel initialized then verify state object`() {
        //given
        every { biometricUtil.isBiometricEnabled() } returns true
        //when
        setupViewModel()
        //then
        currentState.isBiometricEnabled isEqualTo true
    }

    @Test
    fun `given biometric disabled when viewmodel initialized then verify state object`() {
        //given
        every { biometricUtil.isBiometricEnabled() } returns false
        //when
        setupViewModel()
        //then
        currentState.isBiometricEnabled isEqualTo false
    }

    @Test
    fun `given config model when viewmodel initialized then join rules list has created and validate lower case char`() {
        //given
        setupRulesWrapper()

        //when
        setupViewModel()

        viewModel.passwordTextWatcher.invoke("Password")
        //then
        val lowerCaseRule = currentState.passwordRulesWrapper.passwordRulesList[1].title
        assert(currentState.password.contains(lowerCaseRule.toRegex()))

    }

    @Test
    fun `given config model when viewmodel initialized then join rules list has created and validate upper case char`() {
        //given
        setupRulesWrapper()

        //when
        setupViewModel()

        viewModel.passwordTextWatcher.invoke("Password")
        //then
        val upperCaseRule = currentState.passwordRulesWrapper.passwordRulesList[2].title
        assert(currentState.password.contains(upperCaseRule.toRegex()))

    }

    @Test
    fun `given config model when viewmodel initialized then join rules list has created and validate password has number, special char, acceptable char`() {
        //given
        setupRulesWrapper()

        //when
        setupViewModel()

        viewModel.passwordTextWatcher.invoke("Password123")
        //then
        val acceptableCharOrNumberRule = currentState.passwordRulesWrapper.passwordRulesList[3].title
        assert(currentState.password.contains(acceptableCharOrNumberRule.toRegex()))

    }

    @Test
    fun `given config model when viewmodel initialized then join rules list has created and validate length`() {
        //given
        setupRulesWrapper()

        //when
        setupViewModel()

        viewModel.passwordTextWatcher.invoke("Password123")
        //then
        val validLengthRule = currentState.passwordRulesWrapper.passwordRulesList[0].title
        assert(currentState.password.contains(validLengthRule.toRegex()))

    }

    @Test
    fun `given config model with no rules when viewmodel initialized then join rules list has created`() {
        //given
        coEvery { configRepository.config() } returns flowOf(
                DataDefaults.defaultData<ConfigModel>().copy(
                        mobilePasswordRulesHashMap = null
                )
        )

        //when
        setupViewModel()

        //then
        currentState.passwordRulesWrapper.passwordRulesList isEqualTo emptyList<PasswordRulesTileListItem>()
    }

    @Test
    fun `given view model initialized when invoke password change, confirm text watcher then verify state object`() {
        //given
        setupRulesWrapper()

        setupViewModel()
        //when
        provideValidInputsToChangePassword()
        //then
        currentState.passwordRulesWrapper.passwordRulesList isNotEqualTo emptyList<PasswordRulesTileListItem>()
        currentState.isValidPassword isEqualTo true
        currentState.password isEqualTo "Password1"
        currentState.apiError isEqualTo ""

        currentState.confirmPasswordErrorMsg isEqualTo null
        currentState.confirmPassword isEqualTo "Password1"
        currentState.apiError isEqualTo ""

    }

    @Test
    fun `given view model initialized when invoke text watchers and pass wrong confirm password text then verify state object`() {
        //given
        setupRulesWrapper()

        setupViewModel()
        //when
        viewModel.passwordTextWatcher.invoke("Password1")
        viewModel.confirmPasswordTextWatcher.invoke("Password123")
        //then
        currentState.passwordRulesWrapper.passwordRulesList isNotEqualTo emptyList<PasswordRulesTileListItem>()
        currentState.isValidPassword isEqualTo true
        currentState.password isEqualTo "Password1"
        currentState.apiError isEqualTo ""

        currentState.confirmPassword isEqualTo "Password123"
        currentState.confirmPasswordErrorMsg isEqualTo R.string.JOIN_NOW_CONFIRM_PASSWORD_MATCH_ERROR_TITLE

    }

    @Test
    fun `given view model initialized when invoke password text watcher with invalid password then verify state object`() {
        //given
        setupViewModel()
        //when
        viewModel.passwordTextWatcher.invoke("123")
        //then
        currentState.isValidPassword isEqualTo false
    }

    @Test
    fun `given view model initialized when show password rules {passwordFocused()} function invoked then showPasswordRules state set to true`() {
        //given
        setupViewModel()
        //when
        viewModel.passwordFocused()
        //then
        currentState.showPasswordRules isEqualTo true
    }

    @Test
    fun `given view model initialized when touch id initiated then verify update touch event {UpdateTouchId} triggered`() {
        //given
        val compoundButton: CompoundButton = mockk(relaxed = true)
        setupViewModel()
        //when
        viewModel.onEnableTouchIdCheckedChanged(compoundButton, true)
        //then
        currentState.isBiometricEnabled isEqualTo true
        verifyEvent(LoggedOutChangePasswordEvent.UpdateTouchId(true))
    }

    @Test
    fun `given view model initialized when biometric hardware not available then verify isBiometricEnabled state should false`() {
        //given
        every { biometricUtil.isBiometricHardwareAvailable() } returns false
        setupViewModel()
        //when
        viewModel.setBiometricOptions()
        //then
        currentState.isBiometricEnabled isEqualTo false
    }

    @Test
    fun `given view model initialized when biometric hardware available and biometric not registered then verify event {ShowErrorEvent} triggered`() {
        //given
        every { biometricUtil.isBiometricHardwareAvailable() } returns true
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.createKey() } returns false
        setupViewModel()
        //when
        viewModel.setBiometricOptions()
        //then
        verifyEvent(LoggedOutChangePasswordEvent.ShowErrorEvent(""))
    }

    @Test
    fun `given view model initialized and biometric not available when submit {handleSubmitButtonClick} clicked then perform change password`() {
        //given
        every { biometricUtil.isBiometricHardwareAvailable() } returns false
        setupViewModel()
        //when
        viewModel.handleSubmitButtonClick()
        //then
        coVerify {
            userRepository.completeCustomerPasswordReset(
                    password = "",
                    resetToken = ""
            )
        }
    }

    @Test
    fun `given view model initialized and biometric available but not registered when submit {handleSubmitButtonClick} clicked then ShowErrorEvent event should triggered`() {
        //given
        every { biometricUtil.isBiometricHardwareAvailable() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricRegistered() } returns false

        setupViewModel()
        //when
        viewModel.handleSubmitButtonClick()
        //then
        verifyEvent(LoggedOutChangePasswordEvent.ShowErrorEvent(""))
    }

    @Test
    fun `given view model initialized and biometric available, registered and cipher init when submit {handleSubmitButtonClick} clicked then NavigateToBiometricDialog event should triggered`() {
        //given
        every { biometricUtil.isBiometricHardwareAvailable() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.initCipher() } returns true

        setupViewModel()
        //when
        viewModel.handleSubmitButtonClick()
        //then
        verifyEvent(LoggedOutChangePasswordEvent.NavigateToBiometricDialog)
    }

    @Test
    fun `given view model initialized and biometric available, registered and cipher not init when submit {handleSubmitButtonClick} clicked then ShowErrorEvent event should triggered`() {
        //given
        every { biometricUtil.isBiometricHardwareAvailable() } returns true
        every { biometricUtil.isBiometricEnabled() } returns true
        every { biometricUtil.isBiometricRegistered() } returns true
        every { biometricUtil.initCipher() } returns false

        setupViewModel()
        //when
        viewModel.handleSubmitButtonClick()
        //then
        verifyEvent(LoggedOutChangePasswordEvent.ShowErrorEvent(""))
        currentState.isBiometricEnabled isEqualTo false
    }

    @Test
    fun `given view model initialized when onBiometricCancelled called then verify state object`() {
        //given
        setupViewModel()
        //when
        viewModel.onBiometricCancelled()
        //then
        currentState.isBiometricEnabled isEqualTo false
    }

    @Test
    fun `given view model initialized when onBiometricError called then verify state object`() {
        //given
        setupViewModel()
        //when
        viewModel.onBiometricError()
        //then
        currentState.isBiometricEnabled isEqualTo false
        verifyEvent(LoggedOutChangePasswordEvent.ShowErrorEvent(""))
    }

    @Test
    fun `given view model initialized when onBiometricAuthenticated called then perform change password called`() {
        //given
        setupViewModel()
        //when
        viewModel.onBiometricAuthenticated()
        //then
        coVerify {
            userRepository.completeCustomerPasswordReset(
                    password = "",
                    resetToken = ""
            )
        }
    }

    @Test
    fun `given view model initialized when onCloseClicked then verify back event`() {
        //given
        setupViewModel()
        //when
        viewModel.onCloseClicked()
        //then
        verifyEvents(
                LoggedOutChangePasswordEvent.NavigateBackEvent
        )
    }

    @Test
    fun `given view model initialized when perform change password {performChangePassword} called then verify Success State`() {
        //given
        val responseEmail = "user@gmail.com"
        coEvery {
            userRepository.completeCustomerPasswordReset(
                    password = any(),
                    resetToken = any()
            )
        } returns LoadingState.Success(responseEmail)

        setupViewModel()
        //when
        viewModel.performChangePassword()
        //then
        currentState.isSubmitButtonLoading isEqualTo false
        verifyEvent(LoggedOutChangePasswordEvent.NavigateToSignIn)
    }

    @Test
    fun `given view model initialized when perform change password {performChangePassword} called then verify Loading State`() {
        //given
        coEvery {
            userRepository.completeCustomerPasswordReset(
                    password = any(),
                    resetToken = any()
            )
        } returns LoadingState.Loading()

        setupViewModel()
        //when
        viewModel.performChangePassword()
        //then
        currentState.isSubmitButtonLoading isEqualTo true
    }

    @Test
    fun `given view model initialized when perform change password {performChangePassword} called then verify Error State`() {
        //given
        val errorRes = "Token expired"
        coEvery {
            userRepository.completeCustomerPasswordReset(
                    password = any(),
                    resetToken = any()
            )
        } returns LoadingState.Error(error = ApiError(message = errorRes))

        setupViewModel()
        //when
        viewModel.performChangePassword()
        //then
        currentState.isSubmitButtonLoading isEqualTo false
        currentState.apiError isEqualTo errorRes
    }

    @Test
    fun `given view model initialized and provided valid inputs when checkIsSubmitReady() func called then verify isSubmitReady is TRUE`() {
        //given
        setupRulesWrapper()
        setupViewModel()
        provideValidInputsToChangePassword()
        //when
        viewModel.checkIsSubmitReady()
        //then
        currentState.isSubmitReady isEqualTo true
    }

    private fun provideValidInputsToChangePassword() {
        viewModel.passwordTextWatcher.invoke("Password1")
        viewModel.confirmPasswordTextWatcher.invoke("Password1")
    }

    private fun createRules(): Rules {
        val json = "{\n" +
                "            \"character.requirement.form.text\" : \"^.{8,20}\$\",\n" +
                "            \"upper.case.required.form.text\": \"^(?=.*[A-Z]).*\$\",\n" +
                "            \"lower.case.required.form.text\": \"^(?=.*[a-z]).*\$\",\n" +
                "            \"number.special.character.required.form.text\": \"^(?=.*[0-9\$!#&@?%=_-])[A-Za-z0-9\$!#&@?%=_-]*\$\",\n" +
                "            \"password.matches.number.special.character.required.form.textwith.history\": \"^(?=.*[0-9\$!#&@?%=_-])[A-Za-z0-9\$!#&@?%=_-]*\$\"\n" +
                "        }"
        val gson = GsonBuilder().serializeNulls().create()
        return gson.fromJson(json, Rules::class.java)
    }

    private fun setupRulesWrapper() {
        coEvery { configRepository.config() } returns flowOf(
                DataDefaults.defaultData<ConfigModel>().copy(
                        mobilePasswordRulesHashMap = mapOf(
                                Pair(ContentResponse.KEY_LINK_SIGNUP + ("_en"), createRules())
                        )
                )
        )
    }

}

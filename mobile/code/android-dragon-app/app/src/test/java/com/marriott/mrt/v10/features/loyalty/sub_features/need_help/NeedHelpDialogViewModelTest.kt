package com.marriott.mrt.v10.features.loyalty.sub_features.need_help

import android.telephony.PhoneNumberUtils
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.need_help.view_model.NeedHelpDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.need_help.view_model.NeedHelpDialogState
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.need_help.view_model.NeedHelpDialogViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class NeedHelpDialogViewModelTest :
    MarriottBaseViewModelTest<NeedHelpDialogState, NeedHelpDialogEvent, NeedHelpDialogViewModel>() {
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val configModel: ConfigModel = mockk(relaxed = true)

    override fun viewModelProvider() = NeedHelpDialogViewModel(
            configRepository = configRepository,
            contentResolver = contentResolver,
            featureFlagRepository = featureFlagRepository
    )

    override fun setup() {
        super.setup()
        mockkObject(LocaleUtils)
        mockkStatic(PhoneNumberUtils::class)
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given need help dialog is loaded when building initial state then current state is correct`() {
        // given
        setUpDataMock()
        setupViewModel()

        //when
        val viewState = viewModel.buildInitialState()

        //then
        viewState isEqualTo NeedHelpDialogState(
                phoneNumber = "",
                helpCenterTitle = null,
                helpCenterEndImageIcon = null,
                resetPasswordHintText = null
        )
    }

    @Test
    fun `given need help dialog is loaded when MRTMobilePhoneAuthFeature and MRTMobilePhoneResetPasswordFeature both are on then check the resetPasswordHintText`() {
        // given
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE
            )
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_RESETPASSWORD_FEATURE
            )
        } returns true

        setUpDataMock()
        setupViewModel()

        //then
        currentState.resetPasswordHintText.isEqualTo(
                R.string.NEED_HELP_PAGE_FORGOT_PASSWORD_PHONE_OR_EMAIL_SUBTITLE
        )
    }

    @Test
    fun `given need help dialog is loaded when MRTMobilePhoneAuthFeature is off and MRTMobilePhoneResetPasswordFeature is on then check the resetPasswordHintText`() {
        // given
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE
            )
        } returns false
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_RESETPASSWORD_FEATURE
            )
        } returns true

        setUpDataMock()
        setupViewModel()

        //then
        currentState.resetPasswordHintText.isEqualTo(
                R.string.NEED_HELP_PAGE_FORGOT_PASSWORD_SUBTITLE
        )
    }

    @Test
    fun `given need help dialog is loaded when MRTMobilePhoneAuthFeature is on and MRTMobilePhoneResetPasswordFeature is off then check the resetPasswordHintText`() {
        // given
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE
            )
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_RESETPASSWORD_FEATURE
            )
        } returns false

        setUpDataMock()
        setupViewModel()

        //then
        currentState.resetPasswordHintText.isEqualTo(
                R.string.NEED_HELP_PAGE_FORGOT_PASSWORD_SUBTITLE
        )
    }

    @Test
    fun `given need help dialog is loaded when MRTMobilePhoneAuthFeature and MRTMobilePhoneResetPasswordFeature both are off then check the resetPasswordHintText`() {
        // given
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE
            )
        } returns false
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_RESETPASSWORD_FEATURE
            )
        } returns false

        setUpDataMock()
        setupViewModel()

        //then
        currentState.resetPasswordHintText.isEqualTo(
                R.string.NEED_HELP_PAGE_FORGOT_PASSWORD_SUBTITLE
        )
    }

    @Test
    fun `given need help dialog is loaded when locale is CN then current state is correct`() {
        // given
        every { LocaleUtils.isCNLocale() } returns true
        every { LocaleUtils.isEnglishLocale() } returns false
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        every { PhoneNumberUtils.formatNumber("9123456789", any()) } returns "call us at 9123456789"
        every {
            contentResolver.getString(
                    R.string.NEED_HELP_PAGE_FORGOT_EMAIL_ADDRESS_SUBTITLE
            )
        } returns "Call us at %s."
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE
            )
        } returns true
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_RESETPASSWORD_FEATURE
            )
        } returns true

        setUpDataMock()
        setupViewModel()

        //then
        currentState.helpCenterTitle.isEqualTo(R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE)
        currentState.helpCenterEndImageIcon.isEqualTo(R.drawable.ic_call_10)
        currentState.resetPasswordHintText.isEqualTo(
                R.string.NEED_HELP_PAGE_FORGOT_PASSWORD_PHONE_OR_EMAIL_SUBTITLE
        )
    }

    @Test
    fun `given need help dialog is loaded when locale is English then current state is correct`() {
        // given
        every { LocaleUtils.isCNLocale() } returns false
        every { LocaleUtils.isEnglishLocale() } returns true
        every { LocaleUtils.isMainlandChinaLocale() } returns true
        every { PhoneNumberUtils.formatNumber("9123456789", any()) } returns "call us at 9123456789"
        every {
            contentResolver.getString(
                    R.string.NEED_HELP_PAGE_FORGOT_EMAIL_ADDRESS_SUBTITLE
            )
        } returns "Call us at %s."
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_MOBILE_PHONE_AUTH_FEATURE
            )
        } returns false

        setUpDataMock()
        setupViewModel()

        //then
        currentState.helpCenterTitle.isEqualTo(R.string.VISIT_HELP_CENTER_TEXT)
        currentState.helpCenterEndImageIcon.isEqualTo(R.drawable.ic_arrow_right_10)
        currentState.resetPasswordHintText.isEqualTo(
                R.string.NEED_HELP_PAGE_FORGOT_PASSWORD_SUBTITLE
        )
    }

    @Test
    fun `given on back is clicked when method is called then correct event is sent`() {
        // given
        setUpDataMock()
        setupViewModel()

        // when
        viewModel.onBackClicked()

        // then
        verifyEvent(NeedHelpDialogEvent.NavigateBackEvent)
    }

    @Test
    fun `given on forgot password is clicked when method is called then correct event is sent`() {
        // given
        setUpDataMock()
        setupViewModel()

        // when
        viewModel.onForgotPasswordClicked()

        // then
        verifyEvent(NeedHelpDialogEvent.NavigateForgotPasswordEvent)
    }

    @Test
    fun `given on forgot member number is clicked when method is called then correct event is sent`() {
        // given
        setUpDataMock()
        setupViewModel()

        // when
        viewModel.onForgotMemberNumberClicked()

        // then
        verifyEvent(NeedHelpDialogEvent.NavigateForgotMemberNumberEvent)
    }

    @Test
    fun `given on forgot email is clicked when method is called then correct event is sent`() {
        // given
        setUpDataMock()
        setupViewModel()

        // when
        viewModel.onForgotEmailClicked()

        // then
        verifyEvent(NeedHelpDialogEvent.NavigateToDialerEvent(""))
    }

    @Test
    fun `given on visit help center is clicked when method is called with locale as english then correct event is sent`() {
        // given
        every { LocaleUtils.isEnglishLocale() } returns true
        setUpDataMock()
        setupViewModel()

        // when
        viewModel.onVisitHelpCenterClicked()

        // then
        verifyEvent(NeedHelpDialogEvent.NavigateVisitHelpCenterEvent(""))
    }

    @Test
    fun `given on visit help center is clicked when method is called and locale is not english then correct event is sent`() {
        // given
        every { LocaleUtils.isEnglishLocale() } returns false
        setUpDataMock()
        setupViewModel()

        // when
        viewModel.onVisitHelpCenterClicked()

        // then
        verifyEvent(NeedHelpDialogEvent.NavigateToDialerEvent(""))
    }

    private fun setUpDataMock() {
        coEvery {
            configRepository.config()
        } returns flowOf(
                DataDefaults.defaultData<ConfigModel>()
        )

        every {
            configModel.getGenericMobileNativeAppPhoneNumbers(
                    key = ConfigModelKeys.REWARDS_LOGIN_HELP_CN,
                    contentResolver = contentResolver
            )
        } returns "9123456789"

        every {
            configModel.getGenericMobileNativeAppPhoneNumbers(
                    key = any(),
                    contentResolver = contentResolver
            )
        } returns "9123456789"
    }
}

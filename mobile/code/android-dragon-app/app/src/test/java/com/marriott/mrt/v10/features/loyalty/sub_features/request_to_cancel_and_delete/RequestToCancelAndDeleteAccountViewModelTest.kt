package com.marriott.mrt.v10.features.loyalty.sub_features.request_to_cancel_and_delete

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model.RequestToCancelAndDeleteAccountAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model.RequestToCancelAndDeleteAccountViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model.RequestToCancelAndDeleteEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model.RequestToCancelAndDeleteViewState
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import java.util.Locale

class RequestToCancelAndDeleteAccountViewModelTest :
    MarriottBaseViewModelTest<RequestToCancelAndDeleteViewState, RequestToCancelAndDeleteEvents, RequestToCancelAndDeleteAccountViewModel>() {

    val configRepository: ConfigRepository = mockk(relaxed = true)
    val analytics: RequestToCancelAndDeleteAccountAnalytics = mockk(relaxed = true)
    val contentResolver: MRTContentResolver = mockk(relaxed = true)
    val configModel: ConfigModel = mockk(relaxed = true)

    override fun viewModelProvider(): RequestToCancelAndDeleteAccountViewModel =
            RequestToCancelAndDeleteAccountViewModel(
                    configRepository = configRepository,
                    analytics = analytics,
                    contentResolver = contentResolver
            )

    override fun setup() {
        super.setup()
        mockkObject(LocaleUtils)
        setupConfigModelMocks()
    }

    override fun tearDown() {
        unmockkObject(LocaleUtils)
        super.tearDown()
    }

    @Test
    fun `given viewModel is initialized when isEnglishLocale is true then verify state is correct`() {
        //given
        every { LocaleUtils.isEnglishLocale() } returns true
        every { LocaleUtils.isCNLocale() } returns false

        //when
        setupViewModel()

        //then
        currentState.helpCenterTitle isEqualTo R.string.VISIT_HELP_CENTER_TEXT
        currentState.helpCenterEndImageIcon isEqualTo R.drawable.ic_arrow_right_10

    }

    @Test
    fun `given viewModel is initialized when isEnglishLocale is false then verify state is correct`() {
        //given
        every { LocaleUtils.isEnglishLocale() } returns false
        every { LocaleUtils.isCNLocale() } returns true

        //when
        setupViewModel()

        //then
        currentState.helpCenterTitle isEqualTo R.string.LOGIN_PAGE_CUSTOMER_SUPPORT_BUTTON_TITLE
        currentState.helpCenterEndImageIcon isEqualTo R.drawable.ic_call_10

    }

    @Test
    fun `given viewModel is initialized when onCancelAccount Clicked and NavigateToCancelAccount event is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onCancelAccountClicked()

        //then
        verifyEvent(
                RequestToCancelAndDeleteEvents.NavigateToCancelAccount(
                        "https://help.marriott.com/s/article/Article-22149"
                )
        )
    }

    @Test
    fun `given viewModel is initialized when isEnglishLocale is true and onVisitHelpCenterClicked then verify NavigateToVisitHelpCenter event is triggered`() {
        //given
        every { LocaleUtils.isEnglishLocale() } returns true
        setupViewModel()

        //when
        viewModel.onVisitHelpCenterClicked()

        //then
        verifyEvent(
                RequestToCancelAndDeleteEvents.NavigateToVisitHelpCenter(
                        "https://help.marriott.com"
                )
        )
    }

    @Test
    fun `given viewModel is initialized when isEnglishLocale is false and onVisitHelpCenterClicked then verify NavigateToDialer event is triggered`() {
        //given
        every { LocaleUtils.isEnglishLocale() } returns false
        setupViewModel()

        //when
        viewModel.onVisitHelpCenterClicked()

        //then
        verifyEvent(RequestToCancelAndDeleteEvents.NavigateToDialer("9012345678"))
    }

    @Test
    fun `given viewModel is initialized when onDeleteAccountClicked then verify NavigateToDeleteAccount event is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onDeleteAccountClicked()

        //then
        verifyEvent(
                RequestToCancelAndDeleteEvents.NavigateToDeleteAccount(
                        "https://www.uat03.marriott.com/about/privacy.mi#data-choices-privacy-pref-rights"
                )
        )
    }

    @Test
    fun `given viewModel is initialized when onBackClicked then verify NavigateBack event is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onBackClicked()

        //then
        verifyEvent(RequestToCancelAndDeleteEvents.NavigateBackEvent)
    }

    private fun setupConfigModelMocks() {
        coEvery {
            configRepository.config()
        } returns flowOf(
                defaultData<ConfigModel>().copy(
                        mobileNativeAppLinks = mapOf(
                                Pair(
                                        ConfigModelKeys.KEY_CONTACT_MEMBER_SUPPORT_URL,
                                        "https://help.marriott.com"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_CANCEL_ACCOUNT_URL,
                                        "https://help.marriott.com/s/article/Article-22149"
                                ),
                                Pair(
                                        ConfigModelKeys.KEY_DELETE_ACCOUNT_URL,
                                        "https://www.uat03.marriott.com/about/privacy.mi#data-choices-privacy-pref-rights"
                                )
                        ),
                        mNativeAppPhoneNumbers = mapOf(
                                Pair(
                                        "${ConfigModelKeys.CURRENT_LOCALE}${Locale.getDefault().country}",
                                        "9012345678"
                                ),
                                Pair(
                                        ConfigModelKeys.REWARDS_LOGIN_HELP_CN,
                                        "9123456789"
                                )
                        ),
                )
        )
    }
}
